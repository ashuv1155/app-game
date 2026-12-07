package com.example.game

data class LevelValidationIssue(
    val levelId: Int,
    val levelName: String,
    val reason: String
)

object LevelValidator {
    fun validateLevel(level: LevelDefinition): List<LevelValidationIssue> {
        val issues = mutableListOf<LevelValidationIssue>()
        fun issue(msg: String) = issues.add(LevelValidationIssue(level.id, level.name, msg))

        if (level.rows !in 4..6 || level.cols !in 4..6) {
            issue("Grid dimensions ${level.rows}x${level.cols} are outside 4..6 bounds")
        }

        if (level.cells.size != level.rows * level.cols) {
            issue("Expected ${level.rows * level.cols} cells, got ${level.cells.size}")
        }

        for (r in 0 until level.rows) {
            for (c in 0 until level.cols) {
                if (GridPos(r, c) !in level.cells) {
                    issue("Missing cell at ($r, $c)")
                }
            }
        }

        val starts = level.cells.values.count { it is CellType.Start }
        if (starts != 1) issue("Expected 1 Start cell, found $starts")

        val goals = level.cells.values.count { it is CellType.Goal }
        if (goals != 1) issue("Expected 1 Goal cell, found $goals")

        val arrows = level.cells.values.count { it is CellType.Arrow }
        if (arrows < 1) issue("Expected at least 1 rotatable Arrow cell")

        val portalsByPair = level.cells.values.filterIsInstance<CellType.Portal>().groupBy { it.pairId }
        portalsByPair.forEach { (pairId, list) ->
            if (list.size != 2) {
                issue("Portal pair $pairId must have exactly 2 endpoints, found ${list.size}")
            }
        }

        val solvedResult = PathSimulator.simulate(level, level.solutionArrowDirections())
        if (solvedResult.outcome !is PathOutcome.Success) {
            issue("Solution path does not reach Goal: ${solvedResult.outcome}")
        }

        val initialResult = PathSimulator.simulate(level, level.initialArrowDirections())
        if (initialResult.outcome is PathOutcome.Success) {
            issue("Level is already solved in its initial state")
        }

        return issues
    }

    fun validateCatalog(levels: List<LevelDefinition>): List<LevelValidationIssue> {
        val issues = mutableListOf<LevelValidationIssue>()
        if (levels.size != 60) {
            issues.add(LevelValidationIssue(0, "Catalog", "Expected 60 levels, found ${levels.size}"))
        }
        val ids = levels.map { it.id }
        if (ids.toSet().size != levels.size || ids != (1..60).toList()) {
            issues.add(LevelValidationIssue(0, "Catalog", "Level IDs must be sequential 1..60"))
        }
        for (level in levels) {
            issues.addAll(validateLevel(level))
        }
        return issues
    }
}
