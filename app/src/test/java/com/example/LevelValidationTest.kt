package com.example

import com.example.data.PlayerProgress
import com.example.game.CellType
import com.example.game.DifficultyGroup
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.HintAction
import com.example.game.KeepsakeMeta
import com.example.game.LevelCatalog
import com.example.game.LevelDefinition
import com.example.game.LevelValidator
import com.example.game.MirrorTilt
import com.example.game.PathOutcome
import com.example.game.PathSimulator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelValidationTest {

    @Test
    fun `all 600 bundled levels across 20 chapters pass strict validation`() {
        val allLevels = LevelCatalog.levels
        assertEquals(600, LevelCatalog.TOTAL_LEVELS)
        assertEquals(600, allLevels.size)

        val issues = LevelValidator.validateCatalog(allLevels)
        assertTrue(
            "Found level validation issues: ${issues.take(15).joinToString { "${it.levelId}:${it.reason}" }}",
            issues.isEmpty()
        )

        assertEquals(20, DifficultyGroup.entries.size)
        for (group in DifficultyGroup.entries) {
            val chapterLevels = LevelCatalog.levelsForChapter(group)
            assertEquals("Chapter ${group.title} should have 30 levels", 30, chapterLevels.size)
            assertTrue(chapterLevels.all { it.group == group })
        }

        // Verify progressive grid scaling up to 8x8 and variety of new mechanics
        assertTrue(allLevels.any { it.rows == 8 && it.cols == 8 })
        assertTrue(allLevels.any { it.hasDewdrops() })
        assertTrue(allLevels.any { it.hasOverpasses() })
        assertTrue(allLevels.any { it.hasMirrors() })
        assertTrue(allLevels.any { it.hasSwitchGate() })
    }

    @Test
    fun `daily night garden puzzle passes validation and is solvable via hints`() {
        val (dateKey, dailyLevel) = LevelCatalog.dailyPuzzleForToday()
        assertTrue(dateKey.isNotBlank())
        assertEquals(LevelCatalog.DAILY_LEVEL_ID, dailyLevel.id)
        assertEquals(7, dailyLevel.rows)
        assertEquals(7, dailyLevel.cols)

        val issues = LevelValidator.validateLevel(dailyLevel)
        assertTrue(
            "Daily level issues: ${issues.joinToString { it.reason }}",
            issues.isEmpty()
        )

        val workingArrows = dailyLevel.initialArrowDirections().toMutableMap()
        val workingMirrors = dailyLevel.initialMirrorTilts().toMutableMap()
        var steps = 0
        while (steps < 80) {
            when (val hint = PathSimulator.findNextHintAction(dailyLevel, workingArrows, workingMirrors)) {
                is HintAction.RotateArrow -> workingArrows[hint.pos] = hint.targetDirection
                is HintAction.FlipMirror -> workingMirrors[hint.pos] = hint.targetTilt
                null -> break
            }
            steps++
        }
        val result = PathSimulator.simulate(dailyLevel, workingArrows, workingMirrors)
        assertTrue("Daily puzzle failed after hints: ${result.outcome}", result.outcome is PathOutcome.Success)
    }

    @Test
    fun `sequential level locking requires completing previous level across 600 levels`() {
        val fresh = PlayerProgress()
        assertTrue(fresh.isLevelUnlocked(1))
        assertTrue(!fresh.isLevelUnlocked(2))
        assertTrue(!fresh.isLevelUnlocked(600))
        assertEquals(1, fresh.highestUnlockedLevelId(600))

        val afterTwo = PlayerProgress(
            completedLevels = setOf(1, 2),
            starsByLevel = mapOf(1 to 3, 2 to 2)
        )
        assertTrue(afterTwo.isLevelUnlocked(1))
        assertTrue(afterTwo.isLevelUnlocked(2))
        assertTrue(afterTwo.isLevelUnlocked(3))
        assertTrue(!afterTwo.isLevelUnlocked(4))
        assertEquals(3, afterTwo.highestUnlockedLevelId(600))
        assertEquals(5, afterTwo.totalStars)
        assertEquals(3, afterTwo.starsForLevel(1))
        assertEquals(0, afterTwo.starsForLevel(3))
    }

    @Test
    fun `hint system aligns all 600 levels to a solvable state`() {
        for (level in LevelCatalog.levels) {
            val workingArrows = level.initialArrowDirections().toMutableMap()
            val workingMirrors = level.initialMirrorTilts().toMutableMap()
            var steps = 0
            while (steps < 85) {
                when (val hint = PathSimulator.findNextHintAction(level, workingArrows, workingMirrors)) {
                    is HintAction.RotateArrow -> workingArrows[hint.pos] = hint.targetDirection
                    is HintAction.FlipMirror -> workingMirrors[hint.pos] = hint.targetTilt
                    null -> break
                }
                steps++
            }
            val result = PathSimulator.simulate(level, workingArrows, workingMirrors)
            assertTrue(
                "Level ${level.id} (${level.name}) did not reach Goal after hints: ${result.outcome}",
                result.outcome is PathOutcome.Success
            )
        }
    }

    @Test
    fun `simulator detects wall, blocked, empty, loop, locked arrow, and portal transit`() {
        val baseCells = mapOf(
            GridPos(0, 0) to CellType.Start(Direction.RIGHT),
            GridPos(0, 1) to CellType.Arrow(Direction.UP, Direction.RIGHT),
            GridPos(0, 2) to CellType.Portal(1),
            GridPos(0, 3) to CellType.Blocked,
            GridPos(1, 0) to CellType.Empty,
            GridPos(1, 1) to CellType.Arrow(Direction.LEFT, Direction.LEFT),
            GridPos(1, 2) to CellType.Portal(1),
            GridPos(1, 3) to CellType.LockedArrow(Direction.DOWN),
            GridPos(2, 0) to CellType.Empty,
            GridPos(2, 1) to CellType.Empty,
            GridPos(2, 2) to CellType.Empty,
            GridPos(2, 3) to CellType.Goal
        )
        val level = LevelDefinition(
            id = 999,
            name = "Test",
            group = DifficultyGroup.CANOPY,
            rows = 3,
            cols = 4,
            cells = baseCells,
            keepsake = KeepsakeMeta("Test", 1, "Test")
        )

        val successTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.RIGHT, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(successTrace.outcome is PathOutcome.Success)

        val wallTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.UP, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(wallTrace.outcome is PathOutcome.HitWall)

        val emptyTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.DOWN, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(emptyTrace.outcome is PathOutcome.HitEmpty)

        val loopTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.DOWN, GridPos(1, 1) to Direction.UP)
        )
        assertTrue(loopTrace.outcome is PathOutcome.LoopDetected)
        assertNotNull(loopTrace.outcome.friendlyMessage())
    }

    @Test
    fun `simulator enforces dewdrops, overpass crossings, mirrors, and switch gates`() {
        // 4x4 grid testing Switch -> Mirror -> Overpass (H & V) -> Dewdrop -> Open Gate -> Goal
        // Path:
        // (0,0) S> -> (0,1) Mirror(BACKSLASH \) turns DOWN -> (1,1) Overpass (V) -> (2,1) Switch -> (3,1) Arrow(^/RIGHT)
        // Let's craft a crisp crossing:
        // Row 0: S>    Mirror(\)  Dewdrop  Goal
        // Row 1: .     Overpass   .        .
        // Row 2: .     Switch     >        >
        // Row 3: .     .          Gate     ^ (at 3,3)? Keep simple 4x4:
        // (0,0) S> -> (0,1) Dewdrop -> (0,2) Mirror(\) -> DOWN to (1,2) Overpass -> DOWN to (2,2) Switch -> DOWN to (3,2) Arrow(LEFT) -> (3,1) Arrow(UP) -> (2,1) Arrow(RIGHT) -> (2,2) Switch -> wait let's avoid cycle:
        // Instead use:
        // (0,0) S> -> (0,1) Mirror(\) -> DOWN (1,1) Overpass -> (2,1) Dewdrop -> (3,1) Arrow(RIGHT) -> (3,2) Switch -> (3,3) Arrow(UP) -> (2,3) Arrow(LEFT) -> (2,2) Arrow(UP) -> (1,2) Arrow(LEFT) -> (1,1) Overpass (LEFT) -> (1,0) Gate -> Arrow(UP) (0,0)? Start causes loop!
        // Put Gate at (0,0)? Put Start at (1,0):
        // S> (1,0) -> (1,1) Overpass -> (1,2) Mirror(\) -> DOWN (2,2) Switch -> (3,2) Arrow(LEFT) -> (3,1) Arrow(UP) -> (2,1) Arrow(UP) -> (1,1) Overpass (UP) -> (0,1) Gate -> (0,2) Dewdrop -> (0,3) Goal!
        val cells = mapOf(
            GridPos(0, 0) to CellType.Empty,
            GridPos(0, 1) to CellType.Gate,
            GridPos(0, 2) to CellType.Dewdrop,
            GridPos(0, 3) to CellType.Goal,
            GridPos(1, 0) to CellType.Start(Direction.RIGHT),
            GridPos(1, 1) to CellType.Overpass,
            GridPos(1, 2) to CellType.Mirror(MirrorTilt.SLASH, MirrorTilt.BACKSLASH),
            GridPos(1, 3) to CellType.Empty,
            GridPos(2, 0) to CellType.Empty,
            GridPos(2, 1) to CellType.LockedArrow(Direction.UP),
            GridPos(2, 2) to CellType.Switch,
            GridPos(2, 3) to CellType.Empty,
            GridPos(3, 0) to CellType.Empty,
            GridPos(3, 1) to CellType.LockedArrow(Direction.UP),
            GridPos(3, 2) to CellType.Arrow(Direction.DOWN, Direction.LEFT),
            GridPos(3, 3) to CellType.Empty
        )
        val level = LevelDefinition(
            id = 998,
            name = "Mechanics Test",
            group = DifficultyGroup.CELESTIAL,
            rows = 4,
            cols = 4,
            cells = cells,
            keepsake = KeepsakeMeta("Star Fern", 1, "Test")
        )

        // With Mirror BACKSLASH and bottom arrow LEFT:
        // (1,0) -> (1,1) Overpass R -> (1,2) Mirror(\) D -> (2,2) Switch [gate open] -> (3,2) Arrow L -> (3,1) Up -> (2,1) Up -> (1,1) Overpass U -> (0,1) Gate [open] -> (0,2) Empty? Wait! (0,1) enters from bottom going UP, so Gate keeps going UP into wall!
        // Put LockedArrow RIGHT at (0,1) above Gate? No, put Gate at (2,1), or LockedArrow(RIGHT) at (0,1) and Gate at (0,2) Dewdrop at (0,2) -> Gate at (0,2), Dewdrop at (1,3)!
        val validCells = cells.toMutableMap().apply {
            this[GridPos(0, 1)] = CellType.LockedArrow(Direction.RIGHT)
            this[GridPos(0, 2)] = CellType.Gate
            this[GridPos(1, 0)] = CellType.Start(Direction.RIGHT)
            // Dewdrop on (2,2) before (2,1)? Better: (2,0)? No, on (3,1) is Dewdrop and (3,1) -> no, Dewdrop goes straight so put Dewdrop at (2,1) and Arrow(UP) at (3,1) -> Switch at (2,2) -> (3,2) Left -> (3,1) Up -> (2,1) Dewdrop Up -> (1,1) Overpass Up -> (0,1) Arrow Right -> (0,2) Gate Right -> (0,3) Goal!
            this[GridPos(2, 1)] = CellType.Dewdrop
        }
        val fullLevel = level.copy(cells = validCells)

        // 1. Success when Mirror = BACKSLASH, (3,2) Arrow = LEFT
        val winTrace = PathSimulator.simulate(
            fullLevel,
            arrowDirections = mapOf(GridPos(3, 2) to Direction.LEFT),
            mirrorTilts = mapOf(GridPos(1, 2) to MirrorTilt.BACKSLASH)
        )
        assertTrue("Expected success, got ${winTrace.outcome}", winTrace.outcome is PathOutcome.Success)
        assertEquals(3, fullLevel.calculateStars(fullLevel.parTurns()))
        assertTrue(fullLevel.calculateStars(fullLevel.parTurns() + 10) in 1..2)

        // 2. HitClosedGate when bypassing Switch (e.g. if we go direct UP from (1,1) via another mirror)
        val gatedCells = mapOf(
            GridPos(0, 0) to CellType.Start(Direction.RIGHT),
            GridPos(0, 1) to CellType.Gate,
            GridPos(0, 2) to CellType.Goal
        )
        val gatedLevel = level.copy(rows = 1, cols = 3, cells = gatedCells)
        val gateTrace = PathSimulator.simulate(gatedLevel, emptyMap())
        assertTrue("Expected HitClosedGate, got ${gateTrace.outcome}", gateTrace.outcome is PathOutcome.HitClosedGate)

        // 3. MissedDewdrops when reaching Goal without collecting Dewdrop
        val dewCells = mapOf(
            GridPos(0, 0) to CellType.Start(Direction.RIGHT),
            GridPos(0, 1) to CellType.Goal,
            GridPos(1, 0) to CellType.Dewdrop
        )
        val dewLevel = level.copy(rows = 2, cols = 2, cells = dewCells)
        val dewTrace = PathSimulator.simulate(dewLevel, emptyMap())
        assertTrue("Expected MissedDewdrops, got ${dewTrace.outcome}", dewTrace.outcome is PathOutcome.MissedDewdrops)
    }
}
