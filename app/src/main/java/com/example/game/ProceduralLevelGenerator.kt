package com.example.game

import java.util.Calendar
import java.util.Random
import kotlin.math.abs

data class ChapterRecipe(
    val group: DifficultyGroup,
    val rows: Int,
    val cols: Int,
    val minPathLen: Int,
    val maxPathLen: Int,
    val portals: Int = 0,
    val lockedArrows: Int = 0,
    val blockedCount: Int = 3,
    val decoyDensity: Float = 0.28f,
    val preAlignedRatio: Float = 0f
)

object ProceduralLevelGenerator {

    private data class WalkNode(
        val pos: GridPos,
        val inDir: Direction?,
        var outDir: Direction? = null
    )

    private val levelAdjectives = listOf(
        "Velvet", "Silver", "Moonlit", "Amber", "Dewdrop", "Willow", "Starlit", "Whispering",
        "Emerald", "Briar", "Twilight", "Lantern", "Quiet", "Misty", "Obsidian", "Aurora",
        "Clover", "Saffron", "Indigo", "Celestial", "Fern", "Glimmer", "Mossy", "Dusk"
    )

    private val levelNouns = listOf(
        "Bend", "Crossing", "Glade", "Path", "Sanctuary", "Hollow", "Terrace", "Archway",
        "Drift", "Spiral", "Trail", "Garden", "Beacon", "Stream", "Canopy", "Reed",
        "Clearing", "Creek", "Spire", "Winding", "Courtyard", "Thicket", "Meadow", "Chamber"
    )

    private val keepsakeAdjectives = listOf(
        "Pressed", "Silver", "Moon", "Golden", "Crystal", "Velvet", "Twilight", "Dewy",
        "Wild", "Night", "Amber", "Frosted", "Starlight", "Whisper", "Emerald", "Shadow"
    )

    private val keepsakePlants = listOf(
        "Fern", "Moonflower", "Clover", "Lotus", "Night Moth", "Violet", "Iris", "Sage",
        "Willow Leaf", "Foxglove", "Jasmine", "Thistle", "Moss", "Orchid", "Lily", "Seedpod"
    )

    fun recipeForLevel(id: Int): ChapterRecipe {
        val group = groupForLevelId(id)
        val indexInChapter = (id - 1) % 30
        val late = indexInChapter >= 15
        return when (group) {
            DifficultyGroup.MEADOW -> ChapterRecipe(
                group = group,
                rows = if (id <= 22) 4 else 5,
                cols = if (id <= 22) 4 else 5,
                minPathLen = if (id <= 22) 5 else 6,
                maxPathLen = if (id <= 22) 7 else 9,
                lockedArrows = 0,
                blockedCount = 2,
                decoyDensity = 0f,
                preAlignedRatio = 0.45f
            )
            DifficultyGroup.POND -> ChapterRecipe(
                group = group, rows = 5, cols = 5, minPathLen = 7, maxPathLen = 11,
                lockedArrows = if (late) 1 else 0,
                blockedCount = 3, decoyDensity = 0.08f, preAlignedRatio = 0.35f
            )
            DifficultyGroup.WILLOW -> ChapterRecipe(
                group = group, rows = if (late) 6 else 5, cols = 5,
                minPathLen = if (late) 10 else 8, maxPathLen = if (late) 14 else 12,
                lockedArrows = 1, blockedCount = 3, decoyDensity = 0.14f, preAlignedRatio = 0.28f
            )
            DifficultyGroup.CANOPY -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 11, maxPathLen = 16,
                portals = 1, lockedArrows = 2, blockedCount = 4, decoyDensity = 0.18f, preAlignedRatio = 0.22f
            )
            DifficultyGroup.HOLLOW -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 12, maxPathLen = 18,
                portals = 1, lockedArrows = 2, blockedCount = 4, decoyDensity = 0.22f, preAlignedRatio = 0.16f
            )
            DifficultyGroup.BRIAR -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 14, maxPathLen = 20,
                portals = if (late) 1 else 0, lockedArrows = 3, blockedCount = 5, decoyDensity = 0.25f, preAlignedRatio = 0.12f
            )
            DifficultyGroup.RUINS -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 15, maxPathLen = 22,
                portals = 1, lockedArrows = 3, blockedCount = 5, decoyDensity = 0.28f, preAlignedRatio = 0.10f
            )
            DifficultyGroup.GLADE -> ChapterRecipe(
                group = group, rows = 7, cols = 6, minPathLen = 16, maxPathLen = 23,
                portals = 1, lockedArrows = 2, blockedCount = 5, decoyDensity = 0.30f, preAlignedRatio = 0.08f
            )
            DifficultyGroup.FERNS -> ChapterRecipe(
                group = group, rows = 7, cols = 6, minPathLen = 17, maxPathLen = 25,
                portals = 1, lockedArrows = 3, blockedCount = 5, decoyDensity = 0.33f, preAlignedRatio = 0.05f
            )
            DifficultyGroup.TWILIGHT -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 19, maxPathLen = 27,
                portals = if (late) 2 else 1, lockedArrows = 3, blockedCount = 6, decoyDensity = 0.36f
            )
            DifficultyGroup.LAKE -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 20, maxPathLen = 28,
                portals = 1, lockedArrows = 3, blockedCount = 6, decoyDensity = 0.38f
            )
            DifficultyGroup.SANCTUARY -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 21, maxPathLen = 29,
                portals = 2, lockedArrows = 3, blockedCount = 6, decoyDensity = 0.40f
            )
            DifficultyGroup.THICKET -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 22, maxPathLen = 30,
                portals = 2, lockedArrows = 4, blockedCount = 6, decoyDensity = 0.42f
            )
            DifficultyGroup.TERRACE -> ChapterRecipe(
                group = group, rows = 8, cols = 7, minPathLen = 23, maxPathLen = 32,
                portals = 1, lockedArrows = 3, blockedCount = 7, decoyDensity = 0.44f
            )
            DifficultyGroup.EMERALD_MAZE -> ChapterRecipe(
                group = group, rows = 8, cols = 7, minPathLen = 24, maxPathLen = 34,
                portals = 2, lockedArrows = 4, blockedCount = 7, decoyDensity = 0.45f
            )
            DifficultyGroup.LABYRINTH -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 25, maxPathLen = 35,
                portals = 1, lockedArrows = 4, blockedCount = 7, decoyDensity = 0.46f
            )
            DifficultyGroup.NEBULA -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 26, maxPathLen = 36,
                portals = 2, lockedArrows = 4, blockedCount = 7, decoyDensity = 0.48f
            )
            DifficultyGroup.CITADEL -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 27, maxPathLen = 38,
                portals = 2, lockedArrows = 4, blockedCount = 8, decoyDensity = 0.48f
            )
            DifficultyGroup.AURORA -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 28, maxPathLen = 39,
                portals = 2, lockedArrows = 4, blockedCount = 8, decoyDensity = 0.50f
            )
            DifficultyGroup.CELESTIAL -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 30, maxPathLen = 42,
                portals = 2, lockedArrows = 4, blockedCount = 7, decoyDensity = 0.52f
            )
        }
    }

    fun groupForLevelId(id: Int): DifficultyGroup {
        val chapterIndex = ((id - 1) / 30).coerceIn(0, DifficultyGroup.entries.size - 1)
        return DifficultyGroup.entries[chapterIndex]
    }

    fun generateCampaignLevel(id: Int): LevelDefinition {
        val recipe = recipeForLevel(id)
        val indexInChapter = (id - 1) % 30
        val tip = when (id) {
            31 -> "Carved stone arrows stay fixed — guide your path through them."
            91 -> "Teal portals warp the firefly cleanly to their matching twin."
            271 -> "7×7 twilight gardens! Follow the trail patiently one turn at a time."
            451 -> "8×8 night labyrinths — weave through portals and carved stones."
            else -> null
        }

        val name = "${levelAdjectives[(id * 7) % levelAdjectives.size]} ${levelNouns[(id * 11 + indexInChapter) % levelNouns.size]}"
        val keepsake = KeepsakeMeta(
            title = "${keepsakeAdjectives[(id * 5) % keepsakeAdjectives.size]} ${keepsakePlants[(id * 13) % keepsakePlants.size]}",
            botanicalKind = ((id - 1) % 60) + 1,
            caption = "Collected in ${recipe.group.title} • Level $id"
        )

        val baseSeed = id.toLong() * 0x5E3779B97F4A7C15L xor 0x517CC1B727220A95L
        return generateWithSeed(
            id = id,
            name = name,
            keepsake = keepsake,
            recipe = recipe,
            baseSeed = baseSeed,
            tip = tip,
            isTricky = id >= 91
        )
    }

    fun generateDailyPuzzleForToday(): Pair<String, LevelDefinition> {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dateKey = "%04d-%02d-%02d".format(year, month, day)

        val seed = (year.toLong() * 1000L + dayOfYear.toLong()) * 0x5E3779B97F4A7C15L
        val recipe = ChapterRecipe(
            group = DifficultyGroup.CELESTIAL,
            rows = 7,
            cols = 7,
            minPathLen = 20,
            maxPathLen = 28,
            portals = 1,
            lockedArrows = 2,
            blockedCount = 5,
            decoyDensity = 0.42f
        )
        val level = generateWithSeed(
            id = 9001,
            name = "Daily Garden • $dateKey",
            keepsake = KeepsakeMeta(
                title = "Daily Solstice Bloom",
                botanicalKind = (dayOfYear % 60) + 1,
                caption = "Earned in the offline Daily Night-Garden challenge ($dateKey)."
            ),
            recipe = recipe,
            baseSeed = seed,
            tip = "Daily 7×7 Challenge: Rotate the arrows to light today's lantern.",
            isTricky = true
        )
        return dateKey to level
    }

    private fun generateWithSeed(
        id: Int,
        name: String,
        keepsake: KeepsakeMeta,
        recipe: ChapterRecipe,
        baseSeed: Long,
        tip: String?,
        isTricky: Boolean
    ): LevelDefinition {
        for (attempt in 0 until 45) {
            val candidate = tryBuildLevel(
                id = id,
                name = name,
                keepsake = keepsake,
                recipe = recipe,
                seed = baseSeed + attempt * 104729L,
                tip = tip,
                isTricky = isTricky,
                requireAllFeatures = true
            )
            if (candidate != null && LevelValidator.validateLevel(candidate).isEmpty()) {
                return candidate
            }
        }

        val relaxed = recipe.copy(
            minPathLen = (recipe.minPathLen - 4).coerceAtLeast(5),
            portals = recipe.portals.coerceAtMost(1)
        )
        for (attempt in 0 until 60) {
            val candidate = tryBuildLevel(
                id = id,
                name = name,
                keepsake = keepsake,
                recipe = relaxed,
                seed = baseSeed + 5_000_000L + attempt * 130363L,
                tip = tip,
                isTricky = isTricky,
                requireAllFeatures = false
            )
            if (candidate != null && LevelValidator.validateLevel(candidate).isEmpty()) {
                return candidate
            }
        }

        return buildGuaranteedSnakeFallback(id, name, keepsake, recipe, baseSeed, tip, isTricky)
    }

    private fun tryBuildLevel(
        id: Int,
        name: String,
        keepsake: KeepsakeMeta,
        recipe: ChapterRecipe,
        seed: Long,
        tip: String?,
        isTricky: Boolean,
        requireAllFeatures: Boolean
    ): LevelDefinition? {
        val rng = Random(seed)
        val rows = recipe.rows
        val cols = recipe.cols

        fun inBounds(p: GridPos) = p.row in 0 until rows && p.col in 0 until cols
        fun step(p: GridPos, d: Direction) = GridPos(p.row + d.dRow, p.col + d.dCol)

        val startPos = GridPos(rng.nextInt(rows), rng.nextInt(cols))
        val validStartDirs = Direction.entries.filter { inBounds(step(startPos, it)) }
        if (validStartDirs.isEmpty()) return null
        val startDir = validStartDirs[rng.nextInt(validStartDirs.size)]

        val walk = mutableListOf<WalkNode>()
        val used = mutableSetOf<GridPos>()
        val portalPairs = mutableListOf<Pair<GridPos, GridPos>>()
        val portalCells = mutableSetOf<GridPos>()

        val firstNext = step(startPos, startDir)
        walk.add(WalkNode(startPos, null, startDir))
        used.add(startPos)
        var curr = firstNext
        var prevDir = startDir
        used.add(curr)
        walk.add(WalkNode(curr, prevDir, null))

        val targetLen = recipe.minPathLen + rng.nextInt((recipe.maxPathLen - recipe.minPathLen + 1).coerceAtLeast(1))
        var portalsPlaced = 0

        var guard = 0
        while (walk.size < targetLen && guard < rows * cols * 4) {
            guard++

            if (portalsPlaced < recipe.portals && walk.size >= 4 && walk.size < targetLen - 4 && rng.nextInt(4) == 0) {
                val portalDirs = Direction.entries.filter { d ->
                    val entry = step(curr, d)
                    inBounds(entry) && entry !in used
                }.shuffled(rng)
                var jumped = false
                for (d in portalDirs) {
                    val entry = step(curr, d)
                    val candidates = mutableListOf<GridPos>()
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val exit = GridPos(r, c)
                            val after = step(exit, d)
                            val dist = abs(exit.row - entry.row) + abs(exit.col - entry.col)
                            if (exit !in used && exit != entry && dist >= 3 && inBounds(after) && after !in used && after != entry) {
                                val hasOnward = Direction.entries.any { nd ->
                                    val np = step(after, nd)
                                    inBounds(np) && np !in used && np != entry && np != exit
                                }
                                if (hasOnward) candidates.add(exit)
                            }
                        }
                    }
                    if (candidates.isNotEmpty()) {
                        val exit = candidates[rng.nextInt(candidates.size)]
                        val after = step(exit, d)
                        walk.last().outDir = d
                        used.add(entry)
                        used.add(exit)
                        used.add(after)
                        portalPairs.add(entry to exit)
                        portalCells.add(entry)
                        portalCells.add(exit)
                        curr = after
                        prevDir = d
                        walk.add(WalkNode(curr, prevDir, null))
                        portalsPlaced++
                        jumped = true
                        break
                    }
                }
                if (jumped) continue
            }

            val neighbors = Direction.entries.mapNotNull { d ->
                val np = step(curr, d)
                if (!inBounds(np) || np in used) null
                else {
                    val deg = Direction.entries.count { d2 ->
                        val np2 = step(np, d2)
                        inBounds(np2) && np2 !in used && np2 != np
                    }
                    Triple(d, np, deg)
                }
            }
            if (neighbors.isEmpty()) break

            val nonDead = neighbors.filter { it.third > 0 }.ifEmpty { neighbors }
            val chosen = nonDead.minByOrNull { (_, _, deg) ->
                deg.toDouble() + rng.nextDouble() * 0.70
            } ?: break

            walk.last().outDir = chosen.first
            curr = chosen.second
            prevDir = chosen.first
            used.add(curr)
            walk.add(WalkNode(curr, prevDir, null))
        }

        if (walk.size < recipe.minPathLen) return null
        if (requireAllFeatures && portalsPlaced < recipe.portals) return null

        val cells = LinkedHashMap<GridPos, CellType>()
        cells[walk.first().pos] = CellType.Start(walk.first().outDir ?: startDir)
        cells[walk.last().pos] = CellType.Goal

        portalPairs.forEachIndexed { idx, (entry, exit) ->
            cells[entry] = CellType.Portal(idx + 1)
            cells[exit] = CellType.Portal(idx + 1)
        }

        val internalIndices = (1 until walk.lastIndex).filter { idx ->
            walk[idx].pos !in portalCells
        }

        var lockedPlaced = 0
        var scrambledCount = 0
        val shuffledInternal = internalIndices.shuffled(rng)
        for (idx in shuffledInternal) {
            val pos = walk[idx].pos
            val outD = walk[idx].outDir ?: continue
            if (lockedPlaced < recipe.lockedArrows && (internalIndices.size - lockedPlaced) > 4) {
                cells[pos] = CellType.LockedArrow(outD)
                lockedPlaced++
            } else {
                val keepAligned = scrambledCount >= 2 && rng.nextFloat() < recipe.preAlignedRatio
                val initD = if (keepAligned) outD else {
                    scrambledCount++
                    scrambleDirection(outD, rng)
                }
                cells[pos] = CellType.Arrow(
                    initialDirection = initD,
                    solutionDirection = outD
                )
            }
        }

        val arrowCount = cells.values.count { it is CellType.Arrow }
        if (arrowCount < 1) return null

        val emptyGridCells = mutableListOf<GridPos>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p = GridPos(r, c)
                if (p !in cells) emptyGridCells.add(p)
            }
        }
        emptyGridCells.shuffle(rng)

        var blockedLeft = recipe.blockedCount.coerceAtMost(emptyGridCells.size)
        for (p in emptyGridCells) {
            if (blockedLeft > 0) {
                cells[p] = CellType.Blocked
                blockedLeft--
            } else if (rng.nextFloat() < recipe.decoyDensity) {
                val d1 = Direction.entries[rng.nextInt(4)]
                val d2 = scrambleDirection(d1, rng)
                cells[p] = CellType.Arrow(initialDirection = d1, solutionDirection = d2)
            } else {
                cells[p] = CellType.Empty
            }
        }

        val level = LevelDefinition(
            id = id,
            name = name,
            group = recipe.group,
            rows = rows,
            cols = cols,
            cells = cells,
            keepsake = keepsake,
            isTricky = isTricky,
            tip = tip
        )

        val initRes = PathSimulator.simulate(level, level.initialArrowDirections())
        if (initRes.outcome is PathOutcome.Success) {
            return null
        }

        return level
    }

    private fun scrambleDirection(sol: Direction, rng: Random): Direction {
        val turns = 1 + rng.nextInt(3)
        var d = sol
        repeat(turns) { d = d.rotateClockwise() }
        return d
    }

    private fun buildGuaranteedSnakeFallback(
        id: Int,
        name: String,
        keepsake: KeepsakeMeta,
        recipe: ChapterRecipe,
        seed: Long,
        tip: String?,
        isTricky: Boolean
    ): LevelDefinition {
        val rng = Random(seed)
        val rows = recipe.rows
        val cols = recipe.cols
        val cells = LinkedHashMap<GridPos, CellType>()

        val snake = mutableListOf<GridPos>()
        for (r in 0 until rows) {
            if (r % 2 == 0) {
                for (c in 0 until cols) snake.add(GridPos(r, c))
            } else {
                for (c in cols - 1 downTo 0) snake.add(GridPos(r, c))
            }
        }
        val trimmedLen = (rows * cols * 2 / 3).coerceIn(6, snake.size)
        val path = snake.take(trimmedLen)

        for (i in path.indices) {
            val p = path[i]
            when (i) {
                0 -> cells[p] = CellType.Start(dirBetween(p, path[1]))
                path.lastIndex -> cells[p] = CellType.Goal
                else -> {
                    val outD = dirBetween(p, path[i + 1])
                    val keepAligned = i > 2 && rng.nextFloat() < recipe.preAlignedRatio
                    val initD = if (keepAligned) outD else scrambleDirection(outD, rng)
                    cells[p] = CellType.Arrow(initD, outD)
                }
            }
        }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p = GridPos(r, c)
                if (p !in cells) {
                    cells[p] = if ((r + c) % 3 == 0) CellType.Blocked else CellType.Empty
                }
            }
        }
        return LevelDefinition(id, name, recipe.group, rows, cols, cells, keepsake, isTricky, tip)
    }

    private fun dirBetween(a: GridPos, b: GridPos): Direction = when {
        b.row < a.row -> Direction.UP
        b.row > a.row -> Direction.DOWN
        b.col > a.col -> Direction.RIGHT
        else -> Direction.LEFT
    }
}
