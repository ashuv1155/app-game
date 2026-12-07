package com.example.game

object LevelCatalog {

    const val TOTAL_LEVELS: Int = 600
    const val DAILY_LEVEL_ID: Int = 9001

    private fun buildLevel(
        id: Int,
        name: String,
        group: DifficultyGroup,
        solutionRows: List<String>,
        initialRows: List<String>,
        keepsake: KeepsakeMeta,
        isTricky: Boolean = false,
        tip: String? = null
    ): LevelDefinition {
        val solTokens = solutionRows.map { it.trim().split(Regex("\\s+")) }
        val initTokens = initialRows.map { it.trim().split(Regex("\\s+")) }
        val rows = solTokens.size
        val cols = solTokens.first().size
        require(initTokens.size == rows) { "Level $id row count mismatch" }

        val cells = LinkedHashMap<GridPos, CellType>()
        for (r in 0 until rows) {
            require(solTokens[r].size == cols && initTokens[r].size == cols) {
                "Level $id col count mismatch on row $r"
            }
            for (c in 0 until cols) {
                val solTok = solTokens[r][c]
                val initTok = initTokens[r][c]
                val pos = GridPos(r, c)
                val cell = when (solTok) {
                    "S^" -> {
                        require(initTok == "S^") { "Level $id mismatch at $pos" }
                        CellType.Start(Direction.UP)
                    }
                    "S>" -> {
                        require(initTok == "S>") { "Level $id mismatch at $pos" }
                        CellType.Start(Direction.RIGHT)
                    }
                    "Sv" -> {
                        require(initTok == "Sv") { "Level $id mismatch at $pos" }
                        CellType.Start(Direction.DOWN)
                    }
                    "S<" -> {
                        require(initTok == "S<") { "Level $id mismatch at $pos" }
                        CellType.Start(Direction.LEFT)
                    }
                    "G" -> {
                        require(initTok == "G") { "Level $id mismatch at $pos" }
                        CellType.Goal
                    }
                    "#" -> {
                        require(initTok == "#") { "Level $id mismatch at $pos" }
                        CellType.Blocked
                    }
                    "." -> {
                        require(initTok == ".") { "Level $id mismatch at $pos" }
                        CellType.Empty
                    }
                    "L^" -> {
                        require(initTok == "L^") { "Level $id mismatch at $pos" }
                        CellType.LockedArrow(Direction.UP)
                    }
                    "L>" -> {
                        require(initTok == "L>") { "Level $id mismatch at $pos" }
                        CellType.LockedArrow(Direction.RIGHT)
                    }
                    "Lv" -> {
                        require(initTok == "Lv") { "Level $id mismatch at $pos" }
                        CellType.LockedArrow(Direction.DOWN)
                    }
                    "L<" -> {
                        require(initTok == "L<") { "Level $id mismatch at $pos" }
                        CellType.LockedArrow(Direction.LEFT)
                    }
                    "P1" -> {
                        require(initTok == "P1") { "Level $id mismatch at $pos" }
                        CellType.Portal(pairId = 1)
                    }
                    "P2" -> {
                        require(initTok == "P2") { "Level $id mismatch at $pos" }
                        CellType.Portal(pairId = 2)
                    }
                    else -> {
                        val solDir = parseArrow(solTok, id, pos)
                        val initDir = parseArrow(initTok, id, pos)
                        CellType.Arrow(initialDirection = initDir, solutionDirection = solDir)
                    }
                }
                cells[pos] = cell
            }
        }

        return LevelDefinition(
            id = id,
            name = name,
            group = group,
            rows = rows,
            cols = cols,
            cells = cells,
            keepsake = keepsake,
            isTricky = isTricky,
            tip = tip
        )
    }

    private fun parseArrow(token: String, levelId: Int, pos: GridPos): Direction = when (token) {
        "^" -> Direction.UP
        ">" -> Direction.RIGHT
        "v" -> Direction.DOWN
        "<" -> Direction.LEFT
        else -> error("Unknown token '$token' in level $levelId at $pos")
    }

    private val handcraftedIntroLevels: List<LevelDefinition> = listOf(
        // ============================================================
        // CHAPTER 1: DEWDROP MEADOW (Levels 1-15 handcrafted onboarding)
        // ============================================================
        buildLevel(
            id = 1,
            name = "First Spark",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "S>  >   >   v",
                ".   #   .   v",
                ".   #   .   v",
                ".   .   .   G"
            ),
            initialRows = listOf(
                "S>  >   >   >",
                ".   #   .   v",
                ".   #   .   v",
                ".   .   .   G"
            ),
            keepsake = KeepsakeMeta("Moonflower Bud", 1, "A tender white blossom opens at dusk."),
            tip = "Tap the glowing top-right arrow once to point it Down, then tap Test Path."
        ),
        buildLevel(
            id = 2,
            name = "Corner Lantern",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ">   >   >   v",
                "^   #   #   v",
                "S^  .   .   G",
                ".   .   .   ."
            ),
            initialRows = listOf(
                ">   >   >   >",
                "^   #   #   >",
                "S^  .   .   G",
                ".   .   .   ."
            ),
            keepsake = KeepsakeMeta("Dewdrop Fern", 2, "Silver droplets cling to curled fronds."),
            tip = "Turn the two right-edge arrows downward so the firefly reaches the lantern."
        ),
        buildLevel(
            id = 3,
            name = "Stepping Stones",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ".   #   .   .",
                "S>  v   #   .",
                ".   >   >   v",
                ".   #   .   G"
            ),
            initialRows = listOf(
                ".   #   .   .",
                "S>  >   #   .",
                ".   >   ^   >",
                ".   #   .   G"
            ),
            keepsake = KeepsakeMeta("Mossy Pebble", 3, "Smooth garden stone warmed by lantern light.")
        ),
        buildLevel(
            id = 4,
            name = "Clover Bend",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "G   <   <   <",
                "#   #   .   ^",
                ".   >   >   ^",
                ".   S^  #   ."
            ),
            initialRows = listOf(
                "G   <   <   v",
                "#   #   .   ^",
                ".   ^   >   <",
                ".   S^  #   ."
            ),
            keepsake = KeepsakeMeta("Four-Leaf Clover", 4, "Tucked quietly beside the stone path.")
        ),
        buildLevel(
            id = 5,
            name = "Dewdrop Detour",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ">   >   v   .",
                "^   #   v   .",
                "^   S<  v   #",
                ".   #   G   ."
            ),
            initialRows = listOf(
                "^   >   >   .",
                "^   #   v   .",
                "^   S<  v   #",
                ".   #   G   ."
            ),
            keepsake = KeepsakeMeta("Evening Violet", 5, "Deep indigo petals catching starlight.")
        ),
        buildLevel(
            id = 6,
            name = "Moth Wing",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "S>  v   <   .",
                ".   >   v   #",
                "#   ^   v   .",
                ".   G   <   ."
            ),
            initialRows = listOf(
                "S>  >   <   .",
                ".   >   >   #",
                "#   ^   v   .",
                ".   G   ^   ."
            ),
            keepsake = KeepsakeMeta("Luna Moth", 6, "Pale seafoam wings resting near the glow.")
        ),
        buildLevel(
            id = 7,
            name = "Fern Spiral",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ">   >   >   >   v",
                "^   #   #   .   v",
                "^   .   G   <   v",
                "^   #   #   ^   <",
                "S^  .   .   .   ."
            ),
            initialRows = listOf(
                ">   >   >   >   >",
                "^   #   #   .   v",
                "^   .   G   <   v",
                ">   #   #   ^   ^",
                "S^  .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Spiral Sprout", 7, "A young fiddlehead unfurling at midnight.")
        ),
        buildLevel(
            id = 8,
            name = "Garden Gate",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ".   #   v   .   .",
                "S>  >   v   #   .",
                ".   #   >   >   v",
                ".   ^   #   .   v",
                ".   .   G   <   <"
            ),
            initialRows = listOf(
                ".   #   v   .   .",
                "S>  >   >   #   .",
                ".   #   >   >   >",
                ".   ^   #   .   v",
                ".   .   G   <   ^"
            ),
            keepsake = KeepsakeMeta("Wooden Trellis", 8, "Climbing ivy wraps the twilight archway.")
        ),
        buildLevel(
            id = 9,
            name = "Silver Clover",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "G   <   <   <   .",
                "#   #   .   ^   .",
                ">   >   v   ^   #",
                "^   #   >   ^   .",
                "S^  .   .   .   ."
            ),
            initialRows = listOf(
                "G   <   <   v   .",
                "#   #   .   ^   .",
                ">   >   >   ^   #",
                ">   #   >   <   .",
                "S^  .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Starry Jasmine", 9, "Fragrant blossoms guide nocturnal travelers.")
        ),
        buildLevel(
            id = 10,
            name = "Meadow Crown",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "S>  v   <   .   .",
                ".   >   >   v   #",
                "#   ^   #   v   .",
                ".   >   G   <   .",
                ".   .   #   ^   ."
            ),
            initialRows = listOf(
                "S>  >   <   .   .",
                ".   >   >   >   #",
                "#   ^   #   v   .",
                ".   >   G   ^   .",
                ".   .   #   ^   ."
            ),
            keepsake = KeepsakeMeta("Meadow Wreath", 10, "Woven grasses crowned with golden fireflies.")
        ),
        buildLevel(
            id = 11,
            name = "Morning Mist",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "S>  >   v   <   .",
                ".   #   >   v   #",
                "#   ^   #   v   .",
                ".   G   <   <   .",
                ".   #   ^   .   ."
            ),
            initialRows = listOf(
                "S>  >   >   <   .",
                ".   #   >   v   #",
                "#   ^   #   <   .",
                ".   G   ^   <   .",
                ".   #   ^   .   ."
            ),
            keepsake = KeepsakeMeta("Mist Dewdrop", 11, "Cool silver pearls resting on velvet sage.")
        ),
        buildLevel(
            id = 12,
            name = "Firefly Waltz",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ".   >   >   v   .",
                ">   ^   #   v   .",
                "^   #   G   <   .",
                "^   <   #   ^   .",
                ".   S^  .   .   ."
            ),
            initialRows = listOf(
                ".   >   >   >   .",
                ">   <   #   v   .",
                "^   #   G   <   .",
                ">   <   #   ^   .",
                ".   S^  .   .   ."
            ),
            keepsake = KeepsakeMeta("Waltz Petal", 12, "Soft petals spinning in an evening breeze.")
        ),
        buildLevel(
            id = 13,
            name = "Bramble Curve",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                "G   <   <   .   .",
                "#   #   ^   #   .",
                ".   >   ^   #   .",
                ".   >   ^   .   .",
                ".   ^   <   <   S<"
            ),
            initialRows = listOf(
                "G   <   v   .   .",
                "#   #   ^   #   .",
                ".   >   ^   #   .",
                ".   >   ^   .   .",
                ".   <   <   ^   S<"
            ),
            keepsake = KeepsakeMeta("Bramble Berry", 13, "Wild blackberry blossoms glowing softly.")
        ),
        buildLevel(
            id = 14,
            name = "Sunlit Reed",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ".   .   #   >   v",
                "S>  >   v   ^   v",
                ".   #   >   ^   v",
                ".   G   <   <   <",
                ".   #   .   .   ."
            ),
            initialRows = listOf(
                ".   .   #   >   >",
                "S>  >   >   ^   v",
                ".   #   >   <   v",
                ".   G   <   <   ^",
                ".   #   .   .   ."
            ),
            keepsake = KeepsakeMeta("Golden Reed", 14, "Slender stalks swaying beside the stream.")
        ),
        buildLevel(
            id = 15,
            name = "Meadow Finale",
            group = DifficultyGroup.MEADOW,
            solutionRows = listOf(
                ">   >   >   >   v",
                "^   #   .   #   v",
                "^   G   #   v   <",
                "^   ^   <   <   #",
                "S^  .   #   .   ."
            ),
            initialRows = listOf(
                ">   >   >   >   >",
                "^   #   .   #   v",
                "^   G   #   v   ^",
                "^   >   <   ^   #",
                "S^  .   #   .   ."
            ),
            keepsake = KeepsakeMeta("Meadow Garland", 15, "Fifteen meadow lanterns twinkling together.")
        )
    )

    val levels: List<LevelDefinition> by lazy {
        handcraftedIntroLevels + (16..TOTAL_LEVELS).map { id ->
            ProceduralLevelGenerator.generateCampaignLevel(id)
        }
    }

    fun levelsForChapter(group: DifficultyGroup): List<LevelDefinition> {
        val startIdx = (group.chapterNumber - 1) * 30
        val endIdx = (startIdx + 30).coerceAtMost(levels.size)
        return if (startIdx in levels.indices) levels.subList(startIdx, endIdx) else emptyList()
    }

    fun dailyPuzzleForToday(): Pair<String, LevelDefinition> =
        ProceduralLevelGenerator.generateDailyPuzzleForToday()

    fun byId(id: Int): LevelDefinition {
        if (id == DAILY_LEVEL_ID) {
            return dailyPuzzleForToday().second
        }
        return levels.getOrNull(id - 1) ?: levels.first()
    }
}
