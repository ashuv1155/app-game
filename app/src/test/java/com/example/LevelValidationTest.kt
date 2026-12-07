package com.example

import com.example.data.PlayerProgress
import com.example.game.CellType
import com.example.game.DifficultyGroup
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.KeepsakeMeta
import com.example.game.LevelCatalog
import com.example.game.LevelDefinition
import com.example.game.LevelValidator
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

        // Verify gentle onboarding on 4x4 grids before progressive growth up to 8x8
        val level1 = LevelCatalog.byId(1)
        assertEquals(4, level1.rows)
        assertEquals(4, level1.cols)
        assertTrue("Level 1 should take at most 2 turns, got ${level1.parTurns()}", level1.parTurns() <= 2)

        val level16 = LevelCatalog.byId(16)
        assertEquals(4, level16.rows)
        assertEquals(4, level16.cols)

        assertTrue(allLevels.any { it.rows == 4 && it.cols == 4 })
        assertTrue(allLevels.any { it.rows == 5 && it.cols == 5 })
        assertTrue(allLevels.any { it.rows == 6 && it.cols == 6 })
        assertTrue(allLevels.any { it.rows == 7 && it.cols == 7 })
        assertTrue(allLevels.any { it.rows == 8 && it.cols == 8 })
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
        var steps = 0
        while (steps < 80) {
            val hint = PathSimulator.findNextHintTile(dailyLevel, workingArrows) ?: break
            workingArrows[hint.first] = hint.second
            steps++
        }
        val result = PathSimulator.simulate(dailyLevel, workingArrows)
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
            val working = level.initialArrowDirections().toMutableMap()
            var steps = 0
            while (steps < 85) {
                val hint = PathSimulator.findNextHintTile(level, working) ?: break
                working[hint.first] = hint.second
                steps++
            }
            val result = PathSimulator.simulate(level, working)
            assertTrue(
                "Level ${level.id} (${level.name}) did not reach Goal after hints: ${result.outcome}",
                result.outcome is PathOutcome.Success
            )
            assertEquals(3, level.calculateStars(level.parTurns()))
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
}
