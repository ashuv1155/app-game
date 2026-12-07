package com.example.game

data class TraceStep(
    val pos: GridPos,
    val outgoingDirection: Direction,
    val isPortalExit: Boolean = false
)

sealed class PathOutcome {
    data class Success(val goalPos: GridPos) : PathOutcome()
    data class HitWall(val lastPos: GridPos, val outOfBoundsPos: GridPos) : PathOutcome()
    data class HitBlocked(val lastPos: GridPos, val blockedPos: GridPos) : PathOutcome()
    data class HitEmpty(val emptyPos: GridPos) : PathOutcome()
    data class LoopDetected(val loopStartStepIndex: Int, val repeatPos: GridPos) : PathOutcome()

    fun friendlyMessage(): String = when (this) {
        is Success -> "Lantern lit! The firefly arrived safely home."
        is HitWall -> "The firefly reached the garden wall. Try turning an arrow inward."
        is HitBlocked -> "A mossy stone hedge blocks the path ahead."
        is HitEmpty -> "The firefly drifted onto an empty patch with no arrow to guide it."
        is LoopDetected -> "The firefly is dancing in a loop! Turn one of the glowing arrows."
    }
}

data class TraceResult(
    val steps: List<TraceStep>,
    val outcome: PathOutcome
)

object PathSimulator {
    fun simulate(
        level: LevelDefinition,
        arrowDirections: Map<GridPos, Direction>
    ): TraceResult {
        val (startPos, launchDir) = level.startEntry()
            ?: return TraceResult(emptyList(), PathOutcome.HitEmpty(GridPos(0, 0)))

        val steps = mutableListOf<TraceStep>()
        val visitedAtStep = mutableMapOf<Pair<GridPos, Direction>, Int>()

        var currentPos = startPos
        var currentDir = launchDir
        var currentIsPortalExit = false

        val maxSteps = level.rows * level.cols * 2 + 6

        for (stepCount in 0 until maxSteps) {
            steps.add(TraceStep(currentPos, currentDir, isPortalExit = currentIsPortalExit))
            visitedAtStep[currentPos to currentDir] = steps.lastIndex
            currentIsPortalExit = false

            val nextPos = GridPos(
                row = currentPos.row + currentDir.dRow,
                col = currentPos.col + currentDir.dCol
            )

            if (nextPos.row !in 0 until level.rows || nextPos.col !in 0 until level.cols) {
                return TraceResult(steps, PathOutcome.HitWall(currentPos, nextPos))
            }

            when (val cell = level.cells[nextPos]) {
                is CellType.Goal -> {
                    steps.add(TraceStep(nextPos, currentDir))
                    return TraceResult(steps, PathOutcome.Success(nextPos))
                }
                is CellType.Blocked -> {
                    return TraceResult(steps, PathOutcome.HitBlocked(currentPos, nextPos))
                }
                is CellType.Empty, null -> {
                    steps.add(TraceStep(nextPos, currentDir))
                    return TraceResult(steps, PathOutcome.HitEmpty(nextPos))
                }
                is CellType.Start -> {
                    steps.add(TraceStep(nextPos, currentDir))
                    return TraceResult(steps, PathOutcome.LoopDetected(0, nextPos))
                }
                is CellType.Arrow -> {
                    val nextDir = arrowDirections[nextPos] ?: cell.initialDirection
                    val prevIndex = visitedAtStep[nextPos to nextDir]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, nextDir))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos))
                    }
                    currentPos = nextPos
                    currentDir = nextDir
                }
                is CellType.LockedArrow -> {
                    val nextDir = cell.direction
                    val prevIndex = visitedAtStep[nextPos to nextDir]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, nextDir))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos))
                    }
                    currentPos = nextPos
                    currentDir = nextDir
                }
                is CellType.Portal -> {
                    val prevIndex = visitedAtStep[nextPos to currentDir]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos))
                    }
                    // Record arrival at portal entry
                    steps.add(TraceStep(nextPos, currentDir))
                    visitedAtStep[nextPos to currentDir] = steps.lastIndex

                    val twinPos = level.cells.entries.firstOrNull { (pos, candidate) ->
                        pos != nextPos && candidate is CellType.Portal && candidate.pairId == cell.pairId
                    }?.key

                    if (twinPos == null) {
                        return TraceResult(steps, PathOutcome.HitEmpty(nextPos))
                    }

                    val twinPrev = visitedAtStep[twinPos to currentDir]
                    if (twinPrev != null) {
                        steps.add(TraceStep(twinPos, currentDir, isPortalExit = true))
                        return TraceResult(steps, PathOutcome.LoopDetected(twinPrev, twinPos))
                    }

                    currentPos = twinPos
                    currentIsPortalExit = true
                }
            }
        }

        return TraceResult(steps, PathOutcome.LoopDetected(0, currentPos))
    }

    /**
     * Finds the first rotatable arrow cell along the intended solution path that does not
     * currently match its solution direction. Supports LockedArrows and Portals.
     */
    fun findNextHintTile(
        level: LevelDefinition,
        currentArrows: Map<GridPos, Direction>
    ): Pair<GridPos, Direction>? {
        val (startPos, launchDir) = level.startEntry() ?: return null
        val visited = mutableSetOf<Pair<GridPos, Direction>>()
        var pos = startPos
        var dir = launchDir

        while (visited.add(pos to dir)) {
            val next = GridPos(pos.row + dir.dRow, pos.col + dir.dCol)
            if (next.row !in 0 until level.rows || next.col !in 0 until level.cols) break
            when (val cell = level.cells[next]) {
                is CellType.Arrow -> {
                    val current = currentArrows[next] ?: cell.initialDirection
                    if (current != cell.solutionDirection) {
                        return next to cell.solutionDirection
                    }
                    pos = next
                    dir = cell.solutionDirection
                }
                is CellType.LockedArrow -> {
                    pos = next
                    dir = cell.direction
                }
                is CellType.Portal -> {
                    val twinPos = level.cells.entries.firstOrNull { (p, c) ->
                        p != next && c is CellType.Portal && c.pairId == cell.pairId
                    }?.key ?: break
                    visited.add(next to dir)
                    pos = twinPos
                }
                else -> break
            }
        }
        return null
    }
}
