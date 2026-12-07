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

data class GridPos(val row: Int, val col: Int)

enum class DifficultyGroup(
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val difficultyLabel: String
) {
    MEADOW(1, "Dewdrop Meadow", "4×4 & 5×5 gentle twilight paths to awaken your first lanterns", "Chapter I • Lv. 1–30"),
    POND(2, "Moonlit Pond", "5×5 gardens introducing fixed carved stone arrows", "Chapter II • Lv. 31–60"),
    WILLOW(3, "Willow Bend", "5×5 & 5×6 winding routes with mossy boulders", "Chapter III • Lv. 61–90"),
    CANOPY(4, "Starlight Canopy", "5×6 & 6×6 forest corridors with swirling portals", "Chapter IV • Lv. 91–120"),
    HOLLOW(5, "Fern Hollow", "6×6 clearings with stone arrows and portal leaps", "Chapter V • Lv. 121–150"),
    BRIAR(6, "Briar Glade", "6×6 interlocking arrow loops and decoy turns", "Chapter VI • Lv. 151–180"),
    RUINS(7, "Mossy Ruins", "6×6 twilight courtyards with longer winding trails", "Chapter VII • Lv. 181–210"),
    GLADE(8, "Amber Glade", "6×7 tall gardens with carved stones and twin portals", "Chapter VIII • Lv. 211–240"),
    FERNS(9, "Whispering Ferns", "6×7 serpentine paths threading past boulders", "Chapter IX • Lv. 241–270"),
    TWILIGHT(10, "Twilight Crossing", "Expansive 7×7 gardens with 20+ step journeys", "Chapter X • Lv. 271–300"),
    LAKE(11, "Mirror Lake", "7×7 lakeside paths with fixed directional stones", "Chapter XI • Lv. 301–330"),
    SANCTUARY(12, "Night Sanctuary", "7×7 sanctuaries with twin portal warps", "Chapter XII • Lv. 331–360"),
    THICKET(13, "Silver Thicket", "7×7 woodland mazes with dual portal pairs", "Chapter XIII • Lv. 361–390"),
    TERRACE(14, "Lantern Terrace", "Tall 8×7 terraces with sweeping long paths", "Chapter XIV • Lv. 391–420"),
    EMERALD_MAZE(15, "Emerald Maze", "8×7 carved stone trails with rich decoy grids", "Chapter XV • Lv. 421–450"),
    LABYRINTH(16, "Obsidian Labyrinth", "Full 8×8 night gardens with portals and stone paths", "Chapter XVI • Lv. 451–480"),
    NEBULA(17, "Nebula Garden", "8×8 starlit grids with dual-portal jumps", "Chapter XVII • Lv. 481–510"),
    CITADEL(18, "Midnight Citadel", "8×8 stone corridors demanding clean planning", "Chapter XVIII • Lv. 511–540"),
    AURORA(19, "Aurora Crossing", "Long 8×8 serpentine trails across the meadow", "Chapter XIX • Lv. 541–570"),
    CELESTIAL(20, "Celestial Finale", "Grand 8×8 night-garden finale paths up to 40 steps", "Chapter XX • Lv. 571–600")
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

    fun startEntry(): Pair<GridPos, Direction>? =
        cells.entries.firstNotNullOfOrNull { (pos, cell) ->
            if (cell is CellType.Start) pos to cell.launchDirection else null
        }

    fun hasPortals(): Boolean = cells.values.any { it is CellType.Portal }
    fun hasLockedArrows(): Boolean = cells.values.any { it is CellType.LockedArrow }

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
        return arrowTurns.coerceAtLeast(1)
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
