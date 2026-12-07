package com.example.game

import androidx.annotation.DrawableRes
import com.example.R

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
    val title: String,
    val subtitle: String,
    val difficultyLabel: String,
    @param:DrawableRes val bannerResId: Int
) {
    MEADOW(
        title = "Dewdrop Meadow",
        subtitle = "Gentle twilight paths to awaken your first lanterns",
        difficultyLabel = "Easy • Levels 1–15",
        bannerResId = R.drawable.img_chapter_meadow
    ),
    POND(
        title = "Moonlit Pond",
        subtitle = "Stepping stones and carved stone arrows",
        difficultyLabel = "Medium • Levels 16–30",
        bannerResId = R.drawable.img_chapter_pond
    ),
    CANOPY(
        title = "Starlight Canopy",
        subtitle = "Dewdrop portals and winding forest traps",
        difficultyLabel = "Tricky • Levels 31–45",
        bannerResId = R.drawable.img_chapter_canopy
    ),
    LABYRINTH(
        title = "Obsidian Labyrinth",
        subtitle = "Dual portals, stone channels, and master twists",
        difficultyLabel = "Master • Levels 46–60",
        bannerResId = R.drawable.img_hero_garden
    )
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
        return cells.values.sumOf { cell ->
            if (cell is CellType.Arrow) {
                var d = cell.initialDirection
                var clicks = 0
                while (d != cell.solutionDirection && clicks < 4) {
                    d = d.rotateClockwise()
                    clicks++
                }
                clicks
            } else 0
        }.coerceAtLeast(1)
    }
}
