package com.example.game

data class TraceStep(
    val pos: GridPos,
    val outgoingDirection: Direction,
    val isPortalExit: Boolean = false,
    val collectedDewdropsCount: Int = 0,
    val gateOpen: Boolean = false
)

sealed class PathOutcome {
    data class Success(val goalPos: GridPos) : PathOutcome()
    data class HitWall(val lastPos: GridPos, val outOfBoundsPos: GridPos) : PathOutcome()
    data class HitBlocked(val lastPos: GridPos, val blockedPos: GridPos) : PathOutcome()
    data class HitEmpty(val emptyPos: GridPos) : PathOutcome()
    data class LoopDetected(val loopStartStepIndex: Int, val repeatPos: GridPos) : PathOutcome()
    data class MissedDewdrops(val goalPos: GridPos, val remainingCount: Int) : PathOutcome()
    data class HitClosedGate(val lastPos: GridPos, val gatePos: GridPos) : PathOutcome()

    fun friendlyMessage(): String = when (this) {
        is Success -> "Lantern lit! The firefly arrived safely home."
        is HitWall -> "The firefly reached the garden wall. Try turning a tile inward."
        is HitBlocked -> "A mossy stone boulder blocks the path ahead."
        is HitEmpty -> "The firefly drifted onto an empty patch with nothing to guide it."
        is LoopDetected -> "The firefly is dancing in a loop! Adjust one of the glowing tiles."
        is MissedDewdrops -> {
            val plural = if (remainingCount == 1) "1 dewdrop remains" else "$remainingCount dewdrops remain"
            "The lantern needs every dewdrop first ($plural)."
        }
        is HitClosedGate -> "A thorn gate blocks the path! Visit the Blossom Switch first."
    }
}

data class TraceResult(
    val steps: List<TraceStep>,
    val outcome: PathOutcome,
    val collectedDewdrops: Set<GridPos> = emptySet(),
    val gateOpened: Boolean = false
)

sealed class HintAction {
    data class RotateArrow(val pos: GridPos, val targetDirection: Direction) : HintAction()
    data class FlipMirror(val pos: GridPos, val targetTilt: MirrorTilt) : HintAction()
}

object PathSimulator {

    private data class SimVisitKey(
        val pos: GridPos,
        val dir: Direction,
        val dewdrops: Set<GridPos>,
        val gateOpen: Boolean
    )

    fun simulate(
        level: LevelDefinition,
        arrowDirections: Map<GridPos, Direction>,
        mirrorTilts: Map<GridPos, MirrorTilt> = emptyMap()
    ): TraceResult {
        val (startPos, launchDir) = level.startEntry()
            ?: return TraceResult(emptyList(), PathOutcome.HitEmpty(GridPos(0, 0)))

        val requiredDewdrops = level.dewdropPositions()
        val collectedDewdrops = mutableSetOf<GridPos>()
        var gateOpen = false

        val steps = mutableListOf<TraceStep>()
        val visitedAtStep = mutableMapOf<SimVisitKey, Int>()

        var currentPos = startPos
        var currentDir = launchDir
        var currentIsPortalExit = false

        val maxSteps = level.rows * level.cols * 4 + 12

        for (stepCount in 0 until maxSteps) {
            steps.add(
                TraceStep(
                    pos = currentPos,
                    outgoingDirection = currentDir,
                    isPortalExit = currentIsPortalExit,
                    collectedDewdropsCount = collectedDewdrops.size,
                    gateOpen = gateOpen
                )
            )
            visitedAtStep[SimVisitKey(currentPos, currentDir, collectedDewdrops.toSet(), gateOpen)] = steps.lastIndex
            currentIsPortalExit = false

            val nextPos = GridPos(
                row = currentPos.row + currentDir.dRow,
                col = currentPos.col + currentDir.dCol
            )

            if (nextPos.row !in 0 until level.rows || nextPos.col !in 0 until level.cols) {
                return TraceResult(
                    steps = steps,
                    outcome = PathOutcome.HitWall(currentPos, nextPos),
                    collectedDewdrops = collectedDewdrops.toSet(),
                    gateOpened = gateOpen
                )
            }

            when (val cell = level.cells[nextPos]) {
                is CellType.Goal -> {
                    steps.add(
                        TraceStep(
                            pos = nextPos,
                            outgoingDirection = currentDir,
                            collectedDewdropsCount = collectedDewdrops.size,
                            gateOpen = gateOpen
                        )
                    )
                    val remaining = requiredDewdrops.size - collectedDewdrops.size
                    val outcome = if (remaining > 0) {
                        PathOutcome.MissedDewdrops(nextPos, remaining)
                    } else {
                        PathOutcome.Success(nextPos)
                    }
                    return TraceResult(
                        steps = steps,
                        outcome = outcome,
                        collectedDewdrops = collectedDewdrops.toSet(),
                        gateOpened = gateOpen
                    )
                }
                is CellType.Blocked -> {
                    return TraceResult(
                        steps = steps,
                        outcome = PathOutcome.HitBlocked(currentPos, nextPos),
                        collectedDewdrops = collectedDewdrops.toSet(),
                        gateOpened = gateOpen
                    )
                }
                is CellType.Empty, null -> {
                    steps.add(
                        TraceStep(
                            pos = nextPos,
                            outgoingDirection = currentDir,
                            collectedDewdropsCount = collectedDewdrops.size,
                            gateOpen = gateOpen
                        )
                    )
                    return TraceResult(
                        steps = steps,
                        outcome = PathOutcome.HitEmpty(nextPos),
                        collectedDewdrops = collectedDewdrops.toSet(),
                        gateOpened = gateOpen
                    )
                }
                is CellType.Start -> {
                    steps.add(
                        TraceStep(
                            pos = nextPos,
                            outgoingDirection = currentDir,
                            collectedDewdropsCount = collectedDewdrops.size,
                            gateOpen = gateOpen
                        )
                    )
                    return TraceResult(
                        steps = steps,
                        outcome = PathOutcome.LoopDetected(0, nextPos),
                        collectedDewdrops = collectedDewdrops.toSet(),
                        gateOpened = gateOpen
                    )
                }
                is CellType.Arrow -> {
                    val nextDir = arrowDirections[nextPos] ?: cell.initialDirection
                    val key = SimVisitKey(nextPos, nextDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, nextDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                    currentDir = nextDir
                }
                is CellType.LockedArrow -> {
                    val nextDir = cell.direction
                    val key = SimVisitKey(nextPos, nextDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, nextDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                    currentDir = nextDir
                }
                is CellType.Mirror -> {
                    val tilt = mirrorTilts[nextPos] ?: cell.initialTilt
                    val nextDir = tilt.reflect(currentDir)
                    val key = SimVisitKey(nextPos, nextDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, nextDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                    currentDir = nextDir
                }
                is CellType.Overpass -> {
                    val key = SimVisitKey(nextPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                }
                is CellType.Dewdrop -> {
                    collectedDewdrops.add(nextPos)
                    val key = SimVisitKey(nextPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                }
                is CellType.Switch -> {
                    gateOpen = true
                    val key = SimVisitKey(nextPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                }
                is CellType.Gate -> {
                    if (!gateOpen) {
                        return TraceResult(
                            steps = steps,
                            outcome = PathOutcome.HitClosedGate(currentPos, nextPos),
                            collectedDewdrops = collectedDewdrops.toSet(),
                            gateOpened = gateOpen
                        )
                    }
                    val key = SimVisitKey(nextPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    currentPos = nextPos
                }
                is CellType.Portal -> {
                    val key = SimVisitKey(nextPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val prevIndex = visitedAtStep[key]
                    if (prevIndex != null) {
                        steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(prevIndex, nextPos), collectedDewdrops.toSet(), gateOpen)
                    }
                    steps.add(TraceStep(nextPos, currentDir, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                    visitedAtStep[key] = steps.lastIndex

                    val twinPos = level.cells.entries.firstOrNull { (pos, candidate) ->
                        pos != nextPos && candidate is CellType.Portal && candidate.pairId == cell.pairId
                    }?.key

                    if (twinPos == null) {
                        return TraceResult(steps, PathOutcome.HitEmpty(nextPos), collectedDewdrops.toSet(), gateOpen)
                    }

                    val twinKey = SimVisitKey(twinPos, currentDir, collectedDewdrops.toSet(), gateOpen)
                    val twinPrev = visitedAtStep[twinKey]
                    if (twinPrev != null) {
                        steps.add(TraceStep(twinPos, currentDir, isPortalExit = true, collectedDewdropsCount = collectedDewdrops.size, gateOpen = gateOpen))
                        return TraceResult(steps, PathOutcome.LoopDetected(twinPrev, twinPos), collectedDewdrops.toSet(), gateOpen)
                    }

                    currentPos = twinPos
                    currentIsPortalExit = true
                }
            }
        }

        return TraceResult(steps, PathOutcome.LoopDetected(0, currentPos), collectedDewdrops.toSet(), gateOpen)
    }

    /**
     * Walks the intended solution path and returns the first rotatable Arrow or Mirror
     * that does not match its solution state.
     */
    fun findNextHintAction(
        level: LevelDefinition,
        currentArrows: Map<GridPos, Direction>,
        currentMirrors: Map<GridPos, MirrorTilt> = emptyMap()
    ): HintAction? {
        val (startPos, launchDir) = level.startEntry() ?: return null
        val collected = mutableSetOf<GridPos>()
        var gateOpen = false
        val visited = mutableSetOf<SimVisitKey>()
        var pos = startPos
        var dir = launchDir

        while (visited.add(SimVisitKey(pos, dir, collected.toSet(), gateOpen))) {
            val next = GridPos(pos.row + dir.dRow, pos.col + dir.dCol)
            if (next.row !in 0 until level.rows || next.col !in 0 until level.cols) break
            when (val cell = level.cells[next]) {
                is CellType.Arrow -> {
                    val current = currentArrows[next] ?: cell.initialDirection
                    if (current != cell.solutionDirection) {
                        return HintAction.RotateArrow(next, cell.solutionDirection)
                    }
                    pos = next
                    dir = cell.solutionDirection
                }
                is CellType.Mirror -> {
                    val current = currentMirrors[next] ?: cell.initialTilt
                    if (current != cell.solutionTilt) {
                        return HintAction.FlipMirror(next, cell.solutionTilt)
                    }
                    pos = next
                    dir = cell.solutionTilt.reflect(dir)
                }
                is CellType.LockedArrow -> {
                    pos = next
                    dir = cell.direction
                }
                is CellType.Overpass -> {
                    pos = next
                }
                is CellType.Dewdrop -> {
                    collected.add(next)
                    pos = next
                }
                is CellType.Switch -> {
                    gateOpen = true
                    pos = next
                }
                is CellType.Gate -> {
                    if (!gateOpen) break
                    pos = next
                }
                is CellType.Portal -> {
                    val twinPos = level.cells.entries.firstOrNull { (p, c) ->
                        p != next && c is CellType.Portal && c.pairId == cell.pairId
                    }?.key ?: break
                    visited.add(SimVisitKey(next, dir, collected.toSet(), gateOpen))
                    pos = twinPos
                }
                else -> break
            }
        }
        return null
    }

    /** Backwards-compatible wrapper for arrow-only callers/tests. */
    fun findNextHintTile(
        level: LevelDefinition,
        currentArrows: Map<GridPos, Direction>
    ): Pair<GridPos, Direction>? {
        return when (val action = findNextHintAction(level, currentArrows, emptyMap())) {
            is HintAction.RotateArrow -> action.pos to action.targetDirection
            else -> null
        }
    }
}
