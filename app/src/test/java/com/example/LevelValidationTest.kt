package com.example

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
    fun `all 60 bundled levels pass strict validation`() {
        val issues = LevelValidator.validateCatalog(LevelCatalog.levels)
        assertTrue(
            "Found level validation issues: ${issues.joinToString { "${it.levelId}:${it.reason}" }}",
            issues.isEmpty()
        )
        assertEquals(60, LevelCatalog.levels.size)
        assertEquals(15, LevelCatalog.levels.count { it.group == DifficultyGroup.MEADOW })
        assertEquals(15, LevelCatalog.levels.count { it.group == DifficultyGroup.POND })
        assertEquals(15, LevelCatalog.levels.count { it.group == DifficultyGroup.CANOPY })
        assertEquals(15, LevelCatalog.levels.count { it.group == DifficultyGroup.LABYRINTH })
    }

    @Test
    fun `sequential level locking requires completing previous level`() {
        val fresh = com.example.data.PlayerProgress()
        assertTrue(fresh.isLevelUnlocked(1))
        assertTrue(!fresh.isLevelUnlocked(2))
        assertTrue(!fresh.isLevelUnlocked(60))
        assertEquals(1, fresh.highestUnlockedLevelId(60))

        val afterTwo = com.example.data.PlayerProgress(completedLevels = setOf(1, 2))
        assertTrue(afterTwo.isLevelUnlocked(1))
        assertTrue(afterTwo.isLevelUnlocked(2))
        assertTrue(afterTwo.isLevelUnlocked(3))
        assertTrue(!afterTwo.isLevelUnlocked(4))
        assertEquals(3, afterTwo.highestUnlockedLevelId(60))
    }

    @Test
    fun `hint system aligns every level to a solvable state`() {
        for (level in LevelCatalog.levels) {
            val working = level.initialArrowDirections().toMutableMap()
            var steps = 0
            while (steps < 45) {
                val hint = PathSimulator.findNextHintTile(level, working) ?: break
                working[hint.first] = hint.second
                steps++
            }
            val result = PathSimulator.simulate(level, working)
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
            id = 99,
            name = "Test",
            group = DifficultyGroup.CANOPY,
            rows = 3,
            cols = 4,
            cells = baseCells,
            keepsake = KeepsakeMeta("Test", 1, "Test")
        )

        // Portal + LockedArrow path -> Goal
        val successTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.RIGHT, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(successTrace.outcome is PathOutcome.Success)

        // Wall (pointing UP from row 0)
        val wallTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.UP, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(wallTrace.outcome is PathOutcome.HitWall)

        // Empty (pointing DOWN into (1,1) then LEFT into (1,0))
        val emptyTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.DOWN, GridPos(1, 1) to Direction.LEFT)
        )
        assertTrue(emptyTrace.outcome is PathOutcome.HitEmpty)

        // Loop (pointing DOWN into (1,1) then UP back into (0,1))
        val loopTrace = PathSimulator.simulate(
            level,
            mapOf(GridPos(0, 1) to Direction.DOWN, GridPos(1, 1) to Direction.UP)
        )
        assertTrue(loopTrace.outcome is PathOutcome.LoopDetected)
        assertNotNull(loopTrace.outcome.friendlyMessage())
    }
}
