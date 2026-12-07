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
    val dewdrops: Int = 0,
    val bridges: Int = 0,
    val portals: Int = 0,
    val mirrors: Int = 0,
    val useSwitchGate: Boolean = false,
    val lockedArrows: Int = 0,
    val blockedCount: Int = 3,
    val decoyDensity: Float = 0.28f
)

object ProceduralLevelGenerator {

    private data class WalkNode(
        val pos: GridPos,
        val inDir: Direction?,
        var outDir: Direction? = null
    )

    private val levelAdjectives = listOf(
        "Velvet", "Silver", "Moonlit", "Amber", "Dewdrop", "Willow", "Starlit", "Crystal",
        "Emerald", "Briar", "Twilight", "Lantern", "Whispering", "Misty", "Obsidian", "Aurora",
        "Clover", "Saffron", "Indigo", "Celestial", "Fern", "Glimmer", "Mossy", "Dusk"
    )

    private val levelNouns = listOf(
        "Bend", "Crossing", "Glade", "Path", "Sanctuary", "Hollow", "Terrace", "Archway",
        "Drift", "Spiral", "Bridge", "Garden", "Beacon", "Trail", "Canopy", "Reed",
        "Gate", "Reflector", "Spire", "Winding", "Courtyard", "Thicket", "Vortex", "Chamber"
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
                group = group, rows = 5, cols = 5, minPathLen = 9, maxPathLen = 13,
                lockedArrows = if (indexInChapter >= 22) 1 else 0,
                blockedCount = 3, decoyDensity = 0.18f
            )
            DifficultyGroup.POND -> ChapterRecipe(
                group = group, rows = 5, cols = 5, minPathLen = 10, maxPathLen = 15,
                dewdrops = if (late) 2 else 1, lockedArrows = 2,
                blockedCount = 3, decoyDensity = 0.25f
            )
            DifficultyGroup.BRIDGES -> ChapterRecipe(
                group = group, rows = if (late) 6 else 5, cols = if (late) 6 else 5,
                minPathLen = if (late) 14 else 11, maxPathLen = if (late) 20 else 16,
                bridges = 1, lockedArrows = 1, blockedCount = 3, decoyDensity = 0.28f
            )
            DifficultyGroup.CANOPY -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 13, maxPathLen = 19,
                portals = 1, lockedArrows = 2, blockedCount = 4, decoyDensity = 0.30f
            )
            DifficultyGroup.CRYSTAL -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 13, maxPathLen = 20,
                mirrors = if (late) 3 else 2, lockedArrows = 1, blockedCount = 4, decoyDensity = 0.32f
            )
            DifficultyGroup.BRIAR -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 14, maxPathLen = 21,
                useSwitchGate = true, lockedArrows = 2, blockedCount = 4, decoyDensity = 0.32f
            )
            DifficultyGroup.RUINS -> ChapterRecipe(
                group = group, rows = 6, cols = 6, minPathLen = 15, maxPathLen = 22,
                dewdrops = 2, bridges = 1, lockedArrows = 2, blockedCount = 4, decoyDensity = 0.35f
            )
            DifficultyGroup.PRISM -> ChapterRecipe(
                group = group, rows = if (late) 7 else 6, cols = 6, minPathLen = 15, maxPathLen = 23,
                mirrors = 3, portals = 1, lockedArrows = 1, blockedCount = 4, decoyDensity = 0.35f
            )
            DifficultyGroup.FERNS -> ChapterRecipe(
                group = group, rows = 7, cols = 6, minPathLen = 16, maxPathLen = 24,
                useSwitchGate = true, dewdrops = 2, bridges = 1, lockedArrows = 2,
                blockedCount = 5, decoyDensity = 0.36f
            )
            DifficultyGroup.TWILIGHT -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 19, maxPathLen = 27,
                bridges = if (late) 2 else 1, dewdrops = 1, lockedArrows = 3,
                blockedCount = 5, decoyDensity = 0.38f
            )
            DifficultyGroup.MIRROR_LAKE -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 19, maxPathLen = 27,
                mirrors = 4, bridges = 1, lockedArrows = 2, blockedCount = 5, decoyDensity = 0.40f
            )
            DifficultyGroup.SANCTUARY -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 20, maxPathLen = 28,
                useSwitchGate = true, portals = 1, dewdrops = 2, lockedArrows = 2,
                blockedCount = 5, decoyDensity = 0.40f
            )
            DifficultyGroup.THICKET -> ChapterRecipe(
                group = group, rows = 7, cols = 7, minPathLen = 20, maxPathLen = 29,
                portals = 2, dewdrops = 2, lockedArrows = 3, blockedCount = 6, decoyDensity = 0.42f
            )
            DifficultyGroup.TERRACE -> ChapterRecipe(
                group = group, rows = 8, cols = 7, minPathLen = 22, maxPathLen = 32,
                mirrors = 4, bridges = 2, lockedArrows = 2, blockedCount = 6, decoyDensity = 0.42f
            )
            DifficultyGroup.EMERALD_MAZE -> ChapterRecipe(
                group = group, rows = 8, cols = 7, minPathLen = 23, maxPathLen = 33,
                useSwitchGate = true, dewdrops = 3, lockedArrows = 3, blockedCount = 7, decoyDensity = 0.44f
            )
            DifficultyGroup.LABYRINTH -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 24, maxPathLen = 34,
                bridges = 2, portals = 1, lockedArrows = 3, blockedCount = 7, decoyDensity = 0.45f
            )
            DifficultyGroup.NEBULA -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 25, maxPathLen = 35,
                mirrors = 5, dewdrops = 3, portals = 1, lockedArrows = 3,
                blockedCount = 7, decoyDensity = 0.46f
            )
            DifficultyGroup.CITADEL -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 26, maxPathLen = 36,
                useSwitchGate = true, bridges = 2, mirrors = 4, lockedArrows = 3,
                blockedCount = 7, decoyDensity = 0.48f
            )
            DifficultyGroup.AURORA -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 27, maxPathLen = 38,
                portals = 2, bridges = 2, dewdrops = 2, lockedArrows = 4,
                blockedCount = 7, decoyDensity = 0.48f
            )
            DifficultyGroup.CELESTIAL -> ChapterRecipe(
                group = group, rows = 8, cols = 8, minPathLen = 28, maxPathLen = 40,
                useSwitchGate = true, bridges = 2, portals = 2, mirrors = 4, dewdrops = 3,
                lockedArrows = 4, blockedCount = 6, decoyDensity = 0.50f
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
            31 -> "Glowing Dewdrops must all be collected before the Lantern can light!"
            61 -> "Wooden Overpass Bridges let paths cross both horizontally and vertically."
            91 -> "Teal portals warp the firefly cleanly to their matching twin."
            121 -> "Moonstone Mirrors (/ and \\) deflect the firefly 90°. Tap to flip!"
            151 -> "Fly over the Blossom Switch to bloom open the Thorn Gate ahead."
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
            dewdrops = 2,
            bridges = 1,
            portals = 1,
            mirrors = 3,
            useSwitchGate = true,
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
            tip = "Daily Challenge: Combine bridges, mirrors, portals, and dewdrops at your own pace.",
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
        // Phase 1: Try full recipe (up to 45 seeds)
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
        // Phase 2: Relax optional feature count slightly if path was tight (still strictly validated)
        val relaxed = recipe.copy(
            minPathLen = (recipe.minPathLen - 4).coerceAtLeast(7),
            bridges = recipe.bridges.coerceAtMost(1),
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

        // Phase 3: Guaranteed deterministic snake fallback (never fails)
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
        val overpassCells = mutableSetOf<GridPos>()
        val specialCells = mutableSetOf<GridPos>()

        val firstNext = step(startPos, startDir)
        walk.add(WalkNode(startPos, null, startDir))
        used.add(startPos)
        var curr = firstNext
        var prevDir = startDir
        used.add(curr)
        walk.add(WalkNode(curr, prevDir, null))

        val targetLen = recipe.minPathLen + rng.nextInt((recipe.maxPathLen - recipe.minPathLen + 1).coerceAtLeast(1))
        var bridgesPlaced = 0
        var portalsPlaced = 0

        var guard = 0
        while (walk.size < targetLen && guard < rows * cols * 4) {
            guard++

            // Try Portal jump periodically after initial steps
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
                                // Make sure after has at least one onward neighbor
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
                        specialCells.add(entry)
                        specialCells.add(exit)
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

            // Try Overpass Bridge crossing if desired
            if (bridgesPlaced < recipe.bridges && walk.size >= 5 && walk.size < targetLen - 2) {
                val bridgeDirs = Direction.entries.shuffled(rng)
                var bridged = false
                for (d in bridgeDirs) {
                    val cross = step(curr, d)
                    val after = step(cross, d)
                    if (!inBounds(after) || after in used) continue
                    // cross must appear strictly once in walk as an internal straight-through perpendicular node
                    val matches = walk.withIndex().filter { it.value.pos == cross }
                    if (matches.size == 1) {
                        val node = matches.first().value
                        val nIn = node.inDir
                        val nOut = node.outDir
                        if (nIn != null && nOut != null && nIn == nOut &&
                            cross !in specialCells &&
                            (nIn.dRow == 0) != (d.dRow == 0) // perpendicular
                        ) {
                            walk.last().outDir = d
                            overpassCells.add(cross)
                            specialCells.add(cross)
                            used.add(after)
                            curr = after
                            prevDir = d
                            walk.add(WalkNode(curr, prevDir, null))
                            bridgesPlaced++
                            bridged = true
                            break
                        }
                    }
                }
                if (bridged) continue
            }

            // Warnsdorff heuristic step among unvisited neighbors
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

            // Prefer straight-through slightly to give Dewdrop / Switch / Gate slots, and avoid dead-ends (deg == 0) unless closing
            val nonDead = neighbors.filter { it.third > 0 }.ifEmpty { neighbors }
            val chosen = nonDead.minByOrNull { (d, _, deg) ->
                val straightBonus = if (d == prevDir) -0.45 else 0.0
                deg.toDouble() + straightBonus + rng.nextDouble() * 0.65
            } ?: break

            walk.last().outDir = chosen.first
            curr = chosen.second
            prevDir = chosen.first
            used.add(curr)
            walk.add(WalkNode(curr, prevDir, null))
        }

        if (walk.size < recipe.minPathLen) return null
        if (requireAllFeatures) {
            if (bridgesPlaced < recipe.bridges || portalsPlaced < recipe.portals) return null
        }

        val cells = LinkedHashMap<GridPos, CellType>()
        cells[walk.first().pos] = CellType.Start(walk.first().outDir ?: startDir)
        cells[walk.last().pos] = CellType.Goal

        portalPairs.forEachIndexed { idx, (entry, exit) ->
            cells[entry] = CellType.Portal(idx + 1)
            cells[exit] = CellType.Portal(idx + 1)
        }
        overpassCells.forEach { op ->
            cells[op] = CellType.Overpass
        }

        val internalIndices = (1 until walk.lastIndex).filter { idx ->
            walk[idx].pos !in specialCells
        }
        val straightIndices = internalIndices.filter { idx ->
            val n = walk[idx]
            n.inDir != null && n.outDir != null && n.inDir == n.outDir
        }

        // Place Switch & Gate on straight segments (Switch strictly before Gate)
        var switchIdx: Int? = null
        var gateIdx: Int? = null
        if (recipe.useSwitchGate) {
            val earlyMax = (walk.size * 0.50).toInt().coerceAtLeast(2)
            val lateMin = (walk.size * 0.60).toInt().coerceAtMost(walk.lastIndex - 1)
            val earlyStraights = straightIndices.filter { it <= earlyMax }
            val lateStraights = straightIndices.filter { it >= lateMin }
            if (earlyStraights.isNotEmpty() && lateStraights.isNotEmpty()) {
                val s = earlyStraights[rng.nextInt(earlyStraights.size)]
                val gCandidates = lateStraights.filter { it > s + 1 }
                if (gCandidates.isNotEmpty()) {
                    switchIdx = s
                    gateIdx = gCandidates[rng.nextInt(gCandidates.size)]
                    cells[walk[s].pos] = CellType.Switch
                    cells[walk[gateIdx].pos] = CellType.Gate
                }
            }
            if (requireAllFeatures && (switchIdx == null || gateIdx == null)) return null
        }

        // Place Dewdrops on remaining straight segments
        val remainingStraights = straightIndices.filter { it != switchIdx && it != gateIdx }.shuffled(rng)
        val dewdropsToPlace = recipe.dewdrops.coerceAtMost(remainingStraights.size)
        if (requireAllFeatures && dewdropsToPlace < recipe.dewdrops) return null
        for (i in 0 until dewdropsToPlace) {
            cells[walk[remainingStraights[i]].pos] = CellType.Dewdrop
        }

        // Collect turning nodes for Mirrors / Arrows / LockedArrows
        var mirrorsPlaced = 0
        var lockedPlaced = 0
        val turningIndices = internalIndices.filter { idx ->
            val n = walk[idx]
            walk[idx].pos !in cells && n.inDir != null && n.outDir != null && n.inDir != n.outDir
        }.shuffled(rng)

        for (idx in turningIndices) {
            val n = walk[idx]
            val pos = n.pos
            val inD = n.inDir!!
            val outD = n.outDir!!
            if (mirrorsPlaced < recipe.mirrors) {
                val tilt = MirrorTilt.forTurn(inD, outD)
                if (tilt != null) {
                    val initTilt = if (rng.nextInt(10) < 7) tilt.toggle() else tilt
                    cells[pos] = CellType.Mirror(initialTilt = initTilt, solutionTilt = tilt)
                    mirrorsPlaced++
                    continue
                }
            }
            if (lockedPlaced < recipe.lockedArrows && (internalIndices.size - lockedPlaced) > 5) {
                cells[pos] = CellType.LockedArrow(outD)
                lockedPlaced++
            } else {
                val initDir = scrambleDirection(outD, rng)
                cells[pos] = CellType.Arrow(initialDirection = initDir, solutionDirection = outD)
            }
        }
        if (requireAllFeatures && mirrorsPlaced < recipe.mirrors) return null

        // Fill remaining unassigned walk nodes with Arrows or LockedArrows
        for (idx in internalIndices) {
            val pos = walk[idx].pos
            if (pos !in cells) {
                val outD = walk[idx].outDir ?: continue
                if (lockedPlaced < recipe.lockedArrows && rng.nextInt(4) == 0 && cells.values.count { it is CellType.Arrow || it is CellType.Mirror } >= 4) {
                    cells[pos] = CellType.LockedArrow(outD)
                    lockedPlaced++
                } else {
                    cells[pos] = CellType.Arrow(initialDirection = scrambleDirection(outD, rng), solutionDirection = outD)
                }
            }
        }

        // Guarantee at least one rotatable tile is scrambled away from solution
        val rotatablePositions = cells.entries.filter { it.value is CellType.Arrow || it.value is CellType.Mirror }
        if (rotatablePositions.isEmpty()) return null

        // Fill remaining unused grid cells with Blocked boulders, Decoy Arrows/Mirrors, and Empty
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
                if (recipe.mirrors > 0 && rng.nextInt(6) == 0) {
                    val t = if (rng.nextBoolean()) MirrorTilt.SLASH else MirrorTilt.BACKSLASH
                    cells[p] = CellType.Mirror(t, t.toggle())
                } else {
                    val d1 = Direction.entries[rng.nextInt(4)]
                    val d2 = scrambleDirection(d1, rng)
                    cells[p] = CellType.Arrow(initialDirection = d1, solutionDirection = d2)
                }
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

        // Ensure not accidentally pre-solved
        val initRes = PathSimulator.simulate(level, level.initialArrowDirections(), level.initialMirrorTilts())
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

        // Serpentine path across top half to guarantee valid solvable puzzle
        val snake = mutableListOf<GridPos>()
        for (r in 0 until rows) {
            if (r % 2 == 0) {
                for (c in 0 until cols) snake.add(GridPos(r, c))
            } else {
                for (c in cols - 1 downTo 0) snake.add(GridPos(r, c))
            }
        }
        val trimmedLen = (rows * cols * 2 / 3).coerceIn(8, snake.size)
        val path = snake.take(trimmedLen)

        for (i in path.indices) {
            val p = path[i]
            when (i) {
                0 -> {
                    val d = dirBetween(p, path[1])
                    cells[p] = CellType.Start(d)
                }
                path.lastIndex -> cells[p] = CellType.Goal
                else -> {
                    val outD = dirBetween(p, path[i + 1])
                    cells[p] = CellType.Arrow(scrambleDirection(outD, rng), outD)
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
