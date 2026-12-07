package com.example.game

import kotlin.math.roundToInt

enum class Direction(
    val dRow: Int,
    val dCol: Int,
    val degrees: Float,
    val label: String
) {
    UP(-1, 0, 0f, "Up"),
    RIGHT(0, 1, 90f, "Right"),
    DOWN(1, 0, 180f, "Down"),
    LEFT(0, -1, 270f, "Left");

    fun rotateClockwise(): Direction = when (this) {
        UP -> RIGHT
        RIGHT -> DOWN
        DOWN -> LEFT
        LEFT -> UP
    }
}

enum class MirrorTilt(val degrees: Float, val symbol: String, val label: String) {
    /** Bottom-left to top-right `/` */
    SLASH(45f, "/", "Forward Mirror"),
    /** Top-left to bottom-right `\` */
    BACKSLASH(135f, "\\", "Back Mirror");

    fun toggle(): MirrorTilt = when (this) {
        SLASH -> BACKSLASH
        BACKSLASH -> SLASH
    }

    fun reflect(incoming: Direction): Direction = when (this) {
        SLASH -> when (incoming) {
            Direction.RIGHT -> Direction.UP
            Direction.UP -> Direction.RIGHT
            Direction.LEFT -> Direction.DOWN
            Direction.DOWN -> Direction.LEFT
        }
        BACKSLASH -> when (incoming) {
            Direction.RIGHT -> Direction.DOWN
            Direction.DOWN -> Direction.RIGHT
            Direction.LEFT -> Direction.UP
            Direction.UP -> Direction.LEFT
        }
    }

    companion object {
        fun forTurn(incoming: Direction, outgoing: Direction): MirrorTilt? = when {
            SLASH.reflect(incoming) == outgoing -> SLASH
            BACKSLASH.reflect(incoming) == outgoing -> BACKSLASH
            else -> null
        }
    }
}

data class GridPos(val row: Int, val col: Int)

enum class DifficultyGroup(
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val difficultyLabel: String
) {
    MEADOW(1, "Dewdrop Meadow", "Gentle twilight paths to awaken your first lanterns", "Chapter I • Lv. 1–30"),
    POND(2, "Moonlit Pond", "Carved stone arrows and glowing dewdrop checkpoints", "Chapter II • Lv. 31–60"),
    BRIDGES(3, "Willow Bridges", "Overpass bridges letting paths cross horizontally and vertically", "Chapter III • Lv. 61–90"),
    CANOPY(4, "Starlight Canopy", "Dewdrop portals and winding forest corridors", "Chapter IV • Lv. 91–120"),
    CRYSTAL(5, "Crystal Hollow", "Moonstone mirrors deflecting fireflies 90° on impact", "Chapter V • Lv. 121–150"),
    BRIAR(6, "Briar Archway", "Blossom switches that unlock sealed thorn gates", "Chapter VI • Lv. 151–180"),
    RUINS(7, "Mossy Ruins", "Overpasses paired with multi-dewdrop detours", "Chapter VII • Lv. 181–210"),
    PRISM(8, "Prism Glade", "Mirrors and portals weaving intersecting reflections", "Chapter VIII • Lv. 211–240"),
    FERNS(9, "Whispering Ferns", "Long switch-gated routes across tall 6×7 gardens", "Chapter IX • Lv. 241–270"),
    TWILIGHT(10, "Twilight Crossing", "Expansive 7×7 gardens with multi-bridge crossings", "Chapter X • Lv. 271–300"),
    MIRROR_LAKE(11, "Mirror Lake", "Perpendicular mirror passes and timber bridges", "Chapter XI • Lv. 301–330"),
    SANCTUARY(12, "Thorned Sanctuary", "Teleporting past thorn gates with twin portals", "Chapter XII • Lv. 331–360"),
    THICKET(13, "Silver Thicket", "Dual-portal chains and distant dewdrop shrines", "Chapter XIII • Lv. 361–390"),
    TERRACE(14, "Lantern Terrace", "Tall 7×8 terraces blending mirrors and bridges", "Chapter XIV • Lv. 391–420"),
    EMERALD_MAZE(15, "Emerald Maze", "Carved stone labyrinths guarded by blossom gates", "Chapter XV • Lv. 421–450"),
    LABYRINTH(16, "Obsidian Labyrinth", "Full 8×8 night gardens with portals and overpasses", "Chapter XVI • Lv. 451–480"),
    NEBULA(17, "Nebula Conservatory", "8×8 star-mirror puzzles with triple dewdrop keys", "Chapter XVII • Lv. 481–510"),
    CITADEL(18, "Midnight Citadel", "Switch gates, bridges, and mirrors in tight mazes", "Chapter XVIII • Lv. 511–540"),
    AURORA(19, "Aurora Crossing", "Long serpentine routes weaving across 8×8 fields", "Chapter XIX • Lv. 541–570"),
    CELESTIAL(20, "Celestial Conservatory", "Grand finale combining every night-garden mechanic", "Chapter XX • Lv. 571–600")
}

sealed class CellType {
    data class Start(val launchDirection: Direction) : CellType()
    data object Goal : CellType()
    data object Blocked : CellType()
    data object Empty : CellType()
    data class Arrow(
        val initialDirection: Direction,
        val solutionDirection: Direction
    ) : CellType()
    data class LockedArrow(val direction: Direction) : CellType()
    data class Portal(val pairId: Int) : CellType()
    /** Mandatory checkpoint: firefly flies straight through & collects it. */
    data object Dewdrop : CellType()
    /** Two-way straight crossing bridge (supports one horizontal + one vertical pass). */
    data object Overpass : CellType()
    /** Diagonal mirror `/` or `\` that deflects 90° based on incoming direction. */
    data class Mirror(
        val initialTilt: MirrorTilt,
        val solutionTilt: MirrorTilt
    ) : CellType()
    /** Blossom switch pad: flying through opens all Thorn Gates. */
    data object Switch : CellType()
    /** Thorn gate: blocks until a Switch is triggered, then lets firefly pass straight through. */
    data object Gate : CellType()
}

data class KeepsakeMeta(
    val title: String,
    val botanicalKind: Int,
    val caption: String
)

data class LevelDefinition(
    val id: Int,
    val name: String,
    val group: DifficultyGroup,
    val rows: Int,
    val cols: Int,
    val cells: Map<GridPos, CellType>,
    val keepsake: KeepsakeMeta,
    val isTricky: Boolean = false,
    val tip: String? = null
) {
    fun initialArrowDirections(): Map<GridPos, Direction> =
        cells.mapNotNull { (pos, cell) ->
            if (cell is CellType.Arrow) pos to cell.initialDirection else null
        }.toMap()

    fun solutionArrowDirections(): Map<GridPos, Direction> =
        cells.mapNotNull { (pos, cell) ->
            if (cell is CellType.Arrow) pos to cell.solutionDirection else null
        }.toMap()

    fun initialMirrorTilts(): Map<GridPos, MirrorTilt> =
        cells.mapNotNull { (pos, cell) ->
            if (cell is CellType.Mirror) pos to cell.initialTilt else null
        }.toMap()

    fun solutionMirrorTilts(): Map<GridPos, MirrorTilt> =
        cells.mapNotNull { (pos, cell) ->
            if (cell is CellType.Mirror) pos to cell.solutionTilt else null
        }.toMap()

    fun startEntry(): Pair<GridPos, Direction>? =
        cells.entries.firstNotNullOfOrNull { (pos, cell) ->
            if (cell is CellType.Start) pos to cell.launchDirection else null
        }

    fun dewdropPositions(): Set<GridPos> =
        cells.entries.mapNotNull { (pos, cell) ->
            if (cell is CellType.Dewdrop) pos else null
        }.toSet()

    fun hasPortals(): Boolean = cells.values.any { it is CellType.Portal }
    fun hasLockedArrows(): Boolean = cells.values.any { it is CellType.LockedArrow }
    fun hasDewdrops(): Boolean = cells.values.any { it is CellType.Dewdrop }
    fun hasOverpasses(): Boolean = cells.values.any { it is CellType.Overpass }
    fun hasMirrors(): Boolean = cells.values.any { it is CellType.Mirror }
    fun hasSwitchGate(): Boolean = cells.values.any { it is CellType.Switch || it is CellType.Gate }

    fun parTurns(): Int {
        val arrowTurns = cells.values.sumOf { cell ->
            if (cell is CellType.Arrow) {
                var d = cell.initialDirection
                var clicks = 0
                while (d != cell.solutionDirection && clicks < 4) {
                    d = d.rotateClockwise()
                    clicks++
                }
                clicks
            } else 0
        }
        val mirrorTurns = cells.values.count { cell ->
            cell is CellType.Mirror && cell.initialTilt != cell.solutionTilt
        }
        return (arrowTurns + mirrorTurns).coerceAtLeast(1)
    }

    fun calculateStars(moves: Int): Int {
        val par = parTurns()
        return when {
            moves <= par -> 3
            moves <= (par * 1.45f).roundToInt().coerceAtLeast(par + 2) -> 2
            else -> 1
        }
    }
}
