package com.example.game

object LevelCatalog {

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

    val levels: List<LevelDefinition> = listOf(
        // ============================================================
        // CHAPTER 1: DEWDROP MEADOW (Levels 1-15)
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
                "S>  >   ^   <",
                ".   #   .   v",
                ".   #   .   v",
                ".   .   .   G"
            ),
            keepsake = KeepsakeMeta("Moonflower Bud", 1, "A tender white blossom opens at dusk."),
            tip = "Tap a glowing arrow tile to rotate it 90° clockwise, then tap Test Path."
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
                "v   >   <   <",
                "^   #   #   v",
                "S^  .   .   G",
                ".   .   .   ."
            ),
            keepsake = KeepsakeMeta("Dewdrop Fern", 2, "Silver droplets cling to curled fronds."),
            tip = "Watch the firefly's starting chevron to see which way it launches."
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
                "S>  <   #   .",
                ".   ^   v   <",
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
                "G   ^   <   v",
                "#   #   .   >",
                ".   v   >   <",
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
                "v   >   <   .",
                ">   #   ^   .",
                "^   S<  >   #",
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
                "S>  >   v   .",
                ".   v   <   #",
                "#   >   ^   .",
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
                "v   >   ^   >   <",
                ">   #   #   .   v",
                "^   .   G   v   ^",
                "<   #   #   >   v",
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
                ".   #   <   .   .",
                "S>  v   >   #   .",
                ".   #   ^   v   <",
                ".   >   #   .   ^",
                ".   .   G   ^   v"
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
                "G   ^   v   <   .",
                "#   #   .   >   .",
                "v   >   <   v   #",
                ">   #   ^   <   .",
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
                "S>  >   ^   .   .",
                ".   v   <   >   #",
                "#   >   #   <   .",
                ".   v   G   ^   .",
                ".   .   #   <   ."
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
                "S>  v   <   ^   .",
                ".   #   v   <   #",
                "#   >   #   ^   .",
                ".   G   ^   v   .",
                ".   #   <   .   ."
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
                ".   v   <   <   .",
                "v   >   #   ^   .",
                ">   #   G   v   .",
                "<   ^   #   >   .",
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
                "G   ^   v   .   .",
                "#   #   >   #   .",
                ".   v   <   #   .",
                ".   ^   >   .   .",
                ".   >   ^   v   S<"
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
                ".   .   #   v   <",
                "S>  v   <   >   ^",
                ".   #   v   <   <",
                ".   G   ^   v   ^",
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
                "v   <   ^   <   <",
                ">   #   .   #   ^",
                "<   G   #   <   ^",
                ">   >   ^   v   #",
                "S^  .   #   .   ."
            ),
            keepsake = KeepsakeMeta("Meadow Garland", 15, "Fifteen meadow lanterns twinkling together.")
        ),

        // ============================================================
        // CHAPTER 2: MOONLIT POND (Levels 16-30) — Locked Stone Arrows
        // ============================================================
        buildLevel(
            id = 16,
            name = "Lily Crossing",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   #   >   v   .",
                ">   >   ^   v   #",
                "S^  #   .   >   v",
                ".   .   #   ^   v",
                ".   .   .   G   <"
            ),
            initialRows = listOf(
                ".   #   v   <   .",
                "v   ^   >   <   #",
                "S^  #   .   ^   <",
                ".   .   #   >   ^",
                ".   .   .   G   v"
            ),
            keepsake = KeepsakeMeta("Lily Pad", 16, "Cool dewdrops roll gently across broad leaves.")
        ),
        buildLevel(
            id = 17,
            name = "Koi Ripple",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   >   >   >   v",
                "S>  ^   #   #   v",
                ">   v   <   <   <",
                "#   v   #   .   .",
                ".   >   >   G   ."
            ),
            initialRows = listOf(
                ".   v   <   >   <",
                "S>  >   #   #   ^",
                "^   <   ^   v   ^",
                "#   >   #   .   .",
                ".   ^   v   G   ."
            ),
            keepsake = KeepsakeMeta("Golden Koi", 17, "Shimmering scales glide beneath the moon.")
        ),
        buildLevel(
            id = 18,
            name = "Stone Bridge",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                "G   <   <   .   .",
                "#   #   ^   #   .",
                ".   >   ^   v   S<",
                "#   ^   #   v   .",
                ".   ^   <   <   ."
            ),
            initialRows = listOf(
                "G   ^   v   .   .",
                "#   #   >   #   .",
                ".   v   <   <   S<",
                "#   >   #   ^   .",
                ".   >   ^   v   ."
            ),
            keepsake = KeepsakeMeta("Arch Bridge", 18, "Mossy stone arches over quiet dark water.")
        ),
        buildLevel(
            id = 19,
            name = "Carved Stone",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   v   G   <   .",
                "^   #   #   ^   .",
                "S>  >   Lv  ^   .",
                ".   #   >   ^   #",
                ".   .   ^   .   ."
            ),
            initialRows = listOf(
                ".   <   G   v   .",
                ">   #   #   <   .",
                "S>  v   Lv  >   .",
                ".   #   v   <   #",
                ".   .   >   .   ."
            ),
            keepsake = KeepsakeMeta("Night Lotus", 19, "Soft pink petals illuminated from within."),
            tip = "Locked stone arrows cannot be turned — guide the firefly to flow with them!"
        ),
        buildLevel(
            id = 20,
            name = "Reed Maze",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ">   >   v   .   G",
                "^   #   L>  v   ^",
                "^   S<  #   v   ^",
                "^   .   .   >   ^",
                ".   #   .   .   ."
            ),
            initialRows = listOf(
                "v   <   <   .   G",
                ">   #   L>  <   >",
                "<   S<  #   ^   v",
                ">   .   .   v   <",
                ".   #   .   .   ."
            ),
            keepsake = KeepsakeMeta("Pond Cattail", 20, "Tall reeds swaying in the midnight breeze.")
        ),
        buildLevel(
            id = 21,
            name = "Moon Reflection",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                "S>  >   v   <   .",
                ".   #   Lv  #   .",
                ".   G   v   ^   .",
                "#   ^   v   #   .",
                ".   L^  <   .   ."
            ),
            initialRows = listOf(
                "S>  v   <   v   .",
                ".   #   Lv  #   .",
                ".   G   <   >   .",
                "#   >   ^   #   .",
                ".   L^  ^   .   ."
            ),
            keepsake = KeepsakeMeta("Crescent Reflection", 21, "A silver crescent mirrored in still water."),
            isTricky = true
        ),
        buildLevel(
            id = 22,
            name = "Willow Arch",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   >   >   >   v",
                ".   ^   #   #   v",
                ".   ^   <   S<  v",
                "#   .   #   .   v",
                "G   <   L<  <   <"
            ),
            initialRows = listOf(
                ".   v   <   ^   <",
                ".   >   #   #   ^",
                ".   <   v   S<  <",
                "#   .   #   .   ^",
                "G   ^   L<  >   v"
            ),
            keepsake = KeepsakeMeta("Weeping Willow", 22, "Trailing branches dip toward the pond.")
        ),
        buildLevel(
            id = 23,
            name = "Pebble Spiral",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ">   >   L>  >   v",
                "^   #   v   .   v",
                "^   >   v   #   Lv",
                "^   #   G   <   <",
                "S^  .   #   .   ."
            ),
            initialRows = listOf(
                "v   <   L>  >   <",
                ">   #   <   .   ^",
                "<   v   ^   #   Lv",
                ">   #   G   v   ^",
                "S^  .   #   .   ."
            ),
            keepsake = KeepsakeMeta("River Shell", 23, "Pearlescent spiral tucked along the shore."),
            isTricky = true
        ),
        buildLevel(
            id = 24,
            name = "Water Strider",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ">   v   .   >   v",
                "^   >   >   L^  v",
                "^   #   #   #   v",
                "S^  .   G   <   <",
                ".   #   .   .   ."
            ),
            initialRows = listOf(
                "v   <   .   v   <",
                ">   v   ^   L^  ^",
                "<   #   #   #   <",
                "S^  .   G   v   ^",
                ".   #   .   .   ."
            ),
            keepsake = KeepsakeMeta("Pond Dragonfly", 24, "Iridescent wings hovering over ripples.")
        ),
        buildLevel(
            id = 25,
            name = "Pond Lantern",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   .   #   .   .",
                "S>  v   .   L>  v",
                ".   >   v   ^   v",
                "#   #   >   ^   Lv",
                ".   G   <   <   <"
            ),
            initialRows = listOf(
                ".   .   #   .   .",
                "S>  <   .   L>  <",
                ".   v   <   >   ^",
                "#   #   ^   <   Lv",
                ".   G   ^   v   ^"
            ),
            keepsake = KeepsakeMeta("Stone Toro", 25, "An ancient stone lantern warmly ablaze."),
            isTricky = true
        ),
        buildLevel(
            id = 26,
            name = "Sunken Arch",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                "S>  >   Lv  .   .",
                ".   #   v   #   .",
                ".   .   v   >   v",
                "#   .   >   L^  v",
                ".   .   G   <   <"
            ),
            initialRows = listOf(
                "S>  v   Lv  .   .",
                ".   #   <   #   .",
                ".   .   <   ^   <",
                "#   .   v   L^  ^",
                ".   .   G   ^   v"
            ),
            keepsake = KeepsakeMeta("Sunken Pebble", 26, "Smooth indigo stones beneath clear ripples.")
        ),
        buildLevel(
            id = 27,
            name = "Rippling Gate",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   >   >   L>  v",
                ">   ^   #   #   v",
                "^   #   G   <   v",
                "^   .   #   ^   <",
                "S^  .   .   .   ."
            ),
            initialRows = listOf(
                ".   v   <   L>  <",
                "v   >   #   #   ^",
                ">   #   G   v   <",
                "<   .   #   >   ^",
                "S^  .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Silver Ripple", 27, "Concentric rings glowing in moonlight.")
        ),
        buildLevel(
            id = 28,
            name = "Jade Stepping",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                "G   <   L<  <   .",
                "#   #   #   ^   .",
                "S>  >   v   ^   #",
                ".   #   >   ^   .",
                ".   .   .   .   ."
            ),
            initialRows = listOf(
                "G   ^   L<  v   .",
                "#   #   #   >   .",
                "S>  v   <   <   #",
                ".   #   v   >   .",
                ".   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Jade Leaf", 28, "Emerald sheen catching lantern warmth.")
        ),
        buildLevel(
            id = 29,
            name = "Raindrop Bend",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                ".   #   >   >   v",
                ">   >   ^   #   Lv",
                "^   #   .   v   <",
                "S^  .   #   v   #",
                ".   .   G   <   ."
            ),
            initialRows = listOf(
                ".   #   v   <   <",
                "v   ^   >   #   Lv",
                ">   #   .   <   ^",
                "S^  .   #   >   #",
                ".   .   G   ^   ."
            ),
            keepsake = KeepsakeMeta("Raindrop Bell", 29, "Crystal drops chiming softly on moss."),
            isTricky = true
        ),
        buildLevel(
            id = 30,
            name = "Toadstool Pier",
            group = DifficultyGroup.POND,
            solutionRows = listOf(
                "S>  v   #   >   v",
                ".   >   v   ^   v",
                "#   #   >   L^  v",
                ".   G   <   #   v",
                ".   #   ^   <   <"
            ),
            initialRows = listOf(
                "S>  <   #   v   <",
                ".   v   <   >   ^",
                "#   #   ^   L^  <",
                ".   G   ^   #   ^",
                ".   #   >   v   ^"
            ),
            keepsake = KeepsakeMeta("Pier Lantern", 30, "Warm amber beacon reflected across the pond."),
            isTricky = true
        ),

        // ============================================================
        // CHAPTER 3: STARLIGHT CANOPY (Levels 31-45) — Portals & Traps
        // ============================================================
        buildLevel(
            id = 31,
            name = "Portal Whisper",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  >   P1  #   .   .",
                ".   #   #   v   .   .",
                ".   #   P1  >   v   .",
                ".   .   #   .   Lv  .",
                ".   .   #   G   <   .",
                ".   .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  v   P1  #   .   .",
                ".   #   #   <   .   .",
                ".   #   P1  ^   <   .",
                ".   .   #   .   Lv  .",
                ".   .   #   G   ^   .",
                ".   .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Canopy Vine", 31, "Hanging tendrils dotted with dew."),
            tip = "Dewdrop Portals warp the firefly to the matching portal while keeping its direction!"
        ),
        buildLevel(
            id = 32,
            name = "Mossy Bough",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  >   v   .   #   .",
                ".   #   P1  #   .   .",
                ".   #   #   #   .   .",
                ".   #   P1  #   G   <",
                ".   .   >   >   L>  ^",
                ".   .   .   #   .   ."
            ),
            initialRows = listOf(
                "S>  v   <   .   #   .",
                ".   #   P1  #   .   .",
                ".   #   #   #   .   .",
                ".   #   P1  #   G   v",
                ".   .   ^   <   L>  <",
                ".   .   .   #   .   ."
            ),
            keepsake = KeepsakeMeta("Oak Acorn", 32, "Nestled in soft velvet woodland moss.")
        ),
        buildLevel(
            id = 33,
            name = "Starlit Vine",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   >   P1  #   .",
                ">   ^   #   #   .   .",
                "^   #   G   <   .   .",
                "^   >   ^   P1  >   v",
                "S^  #   ^   #   #   v",
                ".   .   ^   <   <   <"
            ),
            initialRows = listOf(
                ".   v   <   P1  #   .",
                "v   >   #   #   .   .",
                ">   #   G   v   .   .",
                "<   <   >   P1  ^   <",
                "S^  #   <   #   #   ^",
                ".   .   >   v   ^   v"
            ),
            keepsake = KeepsakeMeta("Glowcap Cluster", 33, "Tiny forest mushrooms shining softly teal."),
            isTricky = true
        ),
        buildLevel(
            id = 34,
            name = "Owl Perch",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  v   #   P1  >   Lv",
                ".   v   #   #   ^   v",
                ".   >   P1  #   G   <",
                ".   #   ^   <   #   .",
                ".   .   .   .   .   .",
                ".   .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  <   #   P1  v   Lv",
                ".   <   #   #   >   <",
                ".   ^   P1  #   G   ^",
                ".   #   >   ^   #   .",
                ".   .   .   .   .   .",
                ".   .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Silver Feather", 34, "Drifted down from the highest oak branch.")
        ),
        buildLevel(
            id = 35,
            name = "Forest Glade",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ">   >   L>  >   >   G",
                "^   #   #   #   #   .",
                "^   P1  v   .   .   .",
                ".   #   #   #   #   .",
                "S>  >   >   v   <   .",
                ".   .   P1  <   <   ."
            ),
            initialRows = listOf(
                "v   <   L>  v   <   G",
                ">   #   #   #   #   .",
                "<   P1  <   .   .   .",
                ".   #   #   #   #   .",
                "S>  v   ^   <   >   .",
                ".   .   P1  ^   v   ."
            ),
            keepsake = KeepsakeMeta("Pinecone Charm", 35, "Warm amber resin glistening in moonlight."),
            isTricky = true
        ),
        buildLevel(
            id = 36,
            name = "Nightshade Twist",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   >   L>  v   .",
                ">   ^   #   #   v   .",
                "^   #   .   G   <   .",
                "^   P1  #   #   #   .",
                "#   #   ^   <   .   .",
                ".   .   #   P1  <   S<"
            ),
            initialRows = listOf(
                ".   v   <   L>  <   .",
                "v   >   #   #   ^   .",
                ">   #   .   G   v   .",
                "<   P1  #   #   #   .",
                "#   #   >   ^   .   .",
                ".   .   #   P1  ^   S<"
            ),
            keepsake = KeepsakeMeta("Bellflower Chime", 36, "Delicate indigo bells ring in silence."),
            isTricky = true
        ),
        buildLevel(
            id = 37,
            name = "Twisted Roots",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  v   .   >   >   Lv",
                ".   >   v   ^   #   v",
                "#   .   >   ^   #   v",
                ".   G   #   #   .   v",
                ".   ^   #   .   .   v",
                ".   ^   <   L<  <   <"
            ),
            initialRows = listOf(
                "S>  <   .   v   <   Lv",
                ".   v   <   >   #   ^",
                "#   .   v   <   #   <",
                ".   G   #   #   .   ^",
                ".   >   #   .   .   <",
                ".   >   ^   L<  ^   v"
            ),
            keepsake = KeepsakeMeta("Ancient Root", 37, "Gnarled cedar roots sheltering fireflies."),
            isTricky = true
        ),
        buildLevel(
            id = 38,
            name = "Lantern Grove",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   Lv  <   #   .",
                ".   ^   >   P1  #   .",
                "S>  ^   #   #   .   .",
                ".   #   G   #   P1  v",
                ".   .   L^  <   <   <",
                ".   .   .   #   .   ."
            ),
            initialRows = listOf(
                ".   v   Lv  ^   #   .",
                ".   >   <   P1  #   .",
                "S>  <   #   #   .   .",
                ".   #   G   #   P1  <",
                ".   .   L^  ^   v   ^",
                ".   .   .   #   .   ."
            ),
            keepsake = KeepsakeMeta("Paper Lantern", 38, "Hand-folded amber glow hung among leaves.")
        ),
        buildLevel(
            id = 39,
            name = "Whispering Pines",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ">   >   L>  >   >   v",
                "^   #   #   .   .   v",
                "^   .   >   v   #   v",
                "^   #   ^   G   #   v",
                "^   .   L^  <   <   <",
                "S^  .   #   .   .   ."
            ),
            initialRows = listOf(
                "v   <   L>  <   v   <",
                ">   #   #   .   .   ^",
                "<   .   v   <   #   <",
                ">   #   <   G   #   ^",
                "<   .   L^  v   ^   v",
                "S^  .   #   .   .   ."
            ),
            keepsake = KeepsakeMeta("Cedar Bough", 39, "Fragrant evergreens framing the night sky."),
            isTricky = true
        ),
        buildLevel(
            id = 40,
            name = "Starlight Crown",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   >   L>  >   v",
                ">   ^   #   .   #   v",
                "^   #   G   <   P1  v",
                "^   .   #   #   #   v",
                "^   #   P1  <   <   <",
                "S^  .   .   #   .   ."
            ),
            initialRows = listOf(
                ".   v   <   L>  <   <",
                "v   >   #   .   #   ^",
                ">   #   G   v   P1  <",
                "<   .   #   #   #   ^",
                ">   #   P1  ^   v   ^",
                "S^  .   .   #   .   ."
            ),
            keepsake = KeepsakeMeta("Starlight Crown", 40, "Glowing canopy wreath shimmered in dew."),
            isTricky = true
        ),
        buildLevel(
            id = 41,
            name = "Sapphire Gate",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  >   P1  #   G   <",
                ".   #   #   P2  >   ^",
                ".   #   P1  >   P2  #",
                ".   v   #   #   <   .",
                ".   .   .   >   ^   .",
                ".   .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  v   P1  #   G   v",
                ".   #   #   P2  ^   <",
                ".   #   P1  v   P2  #",
                ".   >   #   #   ^   .",
                ".   .   .   ^   <   .",
                ".   .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Sapphire Dew", 41, "Twin pools reflecting constellations above."),
            isTricky = true,
            tip = "Cyan and Violet portals each connect to their matching color twin!"
        ),
        buildLevel(
            id = 42,
            name = "Twilight Bridge",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   >   v   #   .",
                "S>  ^   #   P1  #   .",
                ".   v   #   #   .   .",
                "G   <   P2  #   P1  #",
                "#   #   #   #   v   ^",
                ".   .   P2  L<  <   <"
            ),
            initialRows = listOf(
                ".   v   <   <   #   .",
                "S>  >   #   P1  #   .",
                ".   <   #   #   .   .",
                "G   ^   P2  #   P1  #",
                "#   #   #   #   <   >",
                ".   .   P2  L<  ^   v"
            ),
            keepsake = KeepsakeMeta("Twilight Moth", 42, "Velvet wings dusted with amber gold."),
            isTricky = true
        ),
        buildLevel(
            id = 43,
            name = "Silver Dew",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                "S>  >   P1  #   G   <",
                ".   #   #   v   #   ^",
                ".   #   P1  >   L>  ^",
                ".   .   #   >   ^   .",
                ".   .   .   .   ^   .",
                ".   .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  v   P1  #   G   v",
                ".   #   #   <   #   <",
                ".   #   P1  ^   L>  >",
                ".   .   #   v   <   .",
                ".   .   .   .   >   .",
                ".   .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Silver Droplet", 43, "Captured dew shining in the canopy mist.")
        ),
        buildLevel(
            id = 44,
            name = "Mist Weaver",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ".   >   >   v   #   .",
                "S>  ^   #   P1  #   .",
                ".   .   #   #   .   .",
                "G   L<  P2  #   P1  .",
                "#   #   #   #   v   .",
                ".   .   P2  <   <   ."
            ),
            initialRows = listOf(
                ".   v   <   <   #   .",
                "S>  >   #   P1  #   .",
                ".   .   #   #   .   .",
                "G   L<  P2  #   P1  .",
                "#   #   #   #   <   .",
                ".   .   P2  ^   v   ."
            ),
            keepsake = KeepsakeMeta("Weaver Silk", 44, "Gossamer threads sparkling with dew."),
            isTricky = true
        ),
        buildLevel(
            id = 45,
            name = "Canopy Summit",
            group = DifficultyGroup.CANOPY,
            solutionRows = listOf(
                ">   >   L>  P1  #   .",
                "^   #   #   #   #   .",
                "^   .   G   <   P2  .",
                "S^  #   #   #   #   .",
                ".   .   P1  >   >   v",
                ".   .   .   .   P2  <"
            ),
            initialRows = listOf(
                "v   <   L>  P1  #   .",
                ">   #   #   #   #   .",
                "<   .   G   v   P2  .",
                "S^  #   #   #   #   .",
                ".   .   P1  v   <   <",
                ".   .   .   .   P2  ^"
            ),
            keepsake = KeepsakeMeta("Summit Blossom", 45, "Blooms crowning the highest forest bough."),
            isTricky = true
        ),

        // ============================================================
        // CHAPTER 4: OBSIDIAN LABYRINTH (Levels 46-60) — Master Puzzles
        // ============================================================
        buildLevel(
            id = 46,
            name = "Obsidian Arch",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ">   >   L>  v   #   .",
                "^   #   #   P1  #   .",
                "^   .   #   #   #   .",
                "S^  #   .   G   <   P2",
                ".   P1  #   #   P2  ^",
                ".   >   >   >   >   ^"
            ),
            initialRows = listOf(
                "v   <   L>  <   #   .",
                ">   #   #   P1  #   .",
                "<   .   #   #   #   .",
                "S^  #   .   G   v   P2",
                ".   P1  #   #   P2  <",
                ".   ^   v   <   ^   <"
            ),
            keepsake = KeepsakeMeta("Obsidian Pebble", 1, "Volcanic glass polished by night rain."),
            isTricky = true
        ),
        buildLevel(
            id = 47,
            name = "Shadow Mirror",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "S>  >   P1  #   G   #",
                ".   #   #   #   ^   <",
                ".   #   P1  >   v   ^",
                ".   .   #   #   P2  ^",
                "P2  #   L>  .   >   ^",
                ">   >   >   >   ^   ."
            ),
            initialRows = listOf(
                "S>  v   P1  #   G   #",
                ".   #   #   #   >   v",
                ".   #   P1  v   <   <",
                ".   .   #   #   P2  >",
                "P2  #   L>  .   v   <",
                "^   v   <   ^   <   ."
            ),
            keepsake = KeepsakeMeta("Night Prism", 2, "Splits starlight into teal and gold beams."),
            isTricky = true
        ),
        buildLevel(
            id = 48,
            name = "Twin Ripple",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "S>  >   v   #   Lv  P2",
                ".   #   P1  #   G   .",
                ".   #   #   #   #   .",
                "P2  <   L<  P1  <   .",
                ".   ^   <   <   ^   .",
                ".   .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  v   <   #   Lv  P2",
                ".   #   P1  #   G   .",
                ".   #   #   #   #   .",
                "P2  ^   L<  P1  v   .",
                ".   >   ^   v   <   .",
                ".   .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Echo Shell", 3, "Whispers softly when fireflies pass by."),
            isTricky = true
        ),
        buildLevel(
            id = 49,
            name = "Spiral Nexus",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "P1  >   >   L>  >   v",
                "#   #   #   #   #   v",
                "S>  >   v   P2  #   v",
                ".   #   >   ^   #   v",
                ".   >   P1  #   .   v",
                ".   P2  .   .   .   G"
            ),
            initialRows = listOf(
                "P1  v   <   L>  ^   <",
                "#   #   #   #   #   ^",
                "S>  v   <   P2  #   <",
                ".   #   v   <   #   ^",
                ".   ^   P1  #   .   <",
                ".   P2  .   .   .   G"
            ),
            keepsake = KeepsakeMeta("Vortex Bloom", 4, "Petals spiraled tight around a golden heart."),
            isTricky = true
        ),
        buildLevel(
            id = 50,
            name = "Crosswind Gate",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ">   >   v   #   G   <",
                "^   #   P1  #   >   ^",
                "^   .   #   .   L^  P2",
                "S^  #   P1  #   #   .",
                ".   .   >   >   v   .",
                ".   .   P2  L<  <   ."
            ),
            initialRows = listOf(
                "v   <   <   #   G   v",
                ">   #   P1  #   v   <",
                "<   .   #   .   L^  P2",
                "S^  #   P1  #   #   .",
                ".   .   v   <   <   .",
                ".   .   P2  L<  ^   ."
            ),
            keepsake = KeepsakeMeta("Wind Chime", 5, "Glass chimes catch the midnight breeze."),
            isTricky = true
        ),
        buildLevel(
            id = 51,
            name = "Moonstone Lock",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "S>  >   Lv  #   >   v",
                ".   #   v   #   ^   v",
                ".   #   P1  #   ^   v",
                ".   .   #   P1  ^   v",
                ".   P2  #   L>  ^   v",
                ".   G   .   .   .   P2"
            ),
            initialRows = listOf(
                "S>  v   Lv  #   v   <",
                ".   #   <   #   >   ^",
                ".   #   P1  #   <   <",
                ".   .   #   P1  >   ^",
                ".   P2  #   L>  <   <",
                ".   G   .   .   .   P2"
            ),
            keepsake = KeepsakeMeta("Moonstone Ring", 6, "Luminous silver halo in deep slate."),
            isTricky = true
        ),
        buildLevel(
            id = 52,
            name = "Amethyst Loop",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ".   >   >   v   #   G",
                "S>  ^   #   P1  #   ^",
                ".   .   #   #   P2  ^",
                "#   P1  #   #   ^   .",
                ".   v   #   >   ^   .",
                ".   L>  P2  <   <   ."
            ),
            initialRows = listOf(
                ".   v   <   <   #   G",
                "S>  >   #   P1  #   <",
                ".   .   #   #   P2  >",
                "#   P1  #   #   <   .",
                ".   <   #   ^   >   .",
                ".   L>  P2  ^   v   ."
            ),
            keepsake = KeepsakeMeta("Amethyst Fern", 7, "Violet-tipped fronds in shadow."),
            isTricky = true
        ),
        buildLevel(
            id = 53,
            name = "Lantern Vault",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "G   <   L<  <   <   P2",
                "#   #   #   #   #   .",
                "S>  >   >   P1  #   .",
                ".   #   #   #   #   .",
                ".   P1  >   >   v   .",
                ".   #   P2  <   <   ."
            ),
            initialRows = listOf(
                "G   ^   L<  v   ^   P2",
                "#   #   #   #   #   .",
                "S>  v   <   P1  #   .",
                ".   #   #   #   #   .",
                ".   P1  v   <   <   .",
                ".   #   P2  ^   v   ."
            ),
            keepsake = KeepsakeMeta("Vault Key", 8, "Golden filigree forged in firefly light."),
            isTricky = true
        ),
        buildLevel(
            id = 54,
            name = "Stardust Relay",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ".   >   >   Lv  #   .",
                ">   ^   #   v   #   .",
                "^   #   G   <   P2  .",
                "^   #   #   #   #   .",
                "S^  .   P1  >   >   v",
                ".   .   #   P1  L<  P2"
            ),
            initialRows = listOf(
                ".   v   <   Lv  #   .",
                "v   >   #   <   #   .",
                ">   #   G   v   P2  .",
                "<   #   #   #   #   .",
                "S^  .   P1  v   <   <",
                ".   .   #   P1  L<  P2"
            ),
            keepsake = KeepsakeMeta("Stardust Jar", 9, "Captured gleams swirling inside glass."),
            isTricky = true
        ),
        buildLevel(
            id = 55,
            name = "Deep Canopy",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "S>  v   #   >   >   v",
                ".   >   P1  ^   #   v",
                "#   #   #   #   #   v",
                ".   P1  >   v   #   P2",
                "G   #   #   >   L>  ^",
                "P2  .   .   .   .   ."
            ),
            initialRows = listOf(
                "S>  <   #   v   <   <",
                ".   v   P1  >   #   ^",
                "#   #   #   #   #   <",
                ".   P1  v   <   #   P2",
                "G   #   #   ^   L>  <",
                "P2  .   .   .   .   ."
            ),
            keepsake = KeepsakeMeta("Canopy Crown", 10, "Intertwined branches high above the mist."),
            isTricky = true
        ),
        buildLevel(
            id = 56,
            name = "Mirage Path",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ">   >   L>  v   #   .",
                "^   #   #   v   #   .",
                "^   .   P1  <   .   .",
                "^   #   #   #   #   .",
                "S^  .   P2  #   .   G",
                ".   .   ^   <   P1  P2"
            ),
            initialRows = listOf(
                "v   <   L>  <   #   .",
                ">   #   #   ^   #   .",
                "<   .   P1  v   .   .",
                ">   #   #   #   #   .",
                "S^  .   P2  #   .   G",
                ".   .   >   ^   P1  P2"
            ),
            keepsake = KeepsakeMeta("Mirage Blossom", 11, "Shimmering petals over dark mirror stones."),
            isTricky = true
        ),
        buildLevel(
            id = 57,
            name = "Clockwork Moss",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "G   <   P2  #   >   v",
                "#   #   #   #   ^   v",
                "S>  >   Lv  .   ^   v",
                ".   #   >   P1  #   v",
                ".   #   #   #   P2  <",
                ".   .   P1  >   >   ^"
            ),
            initialRows = listOf(
                "G   ^   P2  #   v   <",
                "#   #   #   #   >   ^",
                "S>  v   Lv  .   <   <",
                ".   #   v   P1  #   ^",
                ".   #   #   #   P2  v",
                ".   .   P1  v   <   >"
            ),
            keepsake = KeepsakeMeta("Moss Compass", 12, "Always points toward the warmest lantern."),
            isTricky = true
        ),
        buildLevel(
            id = 58,
            name = "Celestial Loom",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                "S>  >   Lv  #   G   <",
                ".   #   P1  #   #   ^",
                ".   #   #   #   P2  ^",
                ".   P1  #   <   ^   .",
                ".   v   #   >   ^   .",
                ".   >   >   P2  .   ."
            ),
            initialRows = listOf(
                "S>  v   Lv  #   G   v",
                ".   #   P1  #   #   <",
                ".   #   #   #   P2  >",
                ".   P1  #   v   <   .",
                ".   <   #   ^   >   .",
                ".   ^   v   P2  .   ."
            ),
            keepsake = KeepsakeMeta("Starlight Loom", 13, "Woven constellations glowing through the mist."),
            isTricky = true
        ),
        buildLevel(
            id = 59,
            name = "Eclipse Mirror",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ".   >   >   v   #   G",
                "S>  ^   #   L>  v   ^",
                ".   .   #   #   P1  ^",
                "P1  >   v   .   #   ^",
                "v   #   #   .   P2  ^",
                ">   >   >   >   P2  ."
            ),
            initialRows = listOf(
                ".   v   <   <   #   G",
                "S>  >   #   L>  <   <",
                ".   .   #   #   P1  >",
                "P1  v   <   .   #   <",
                "<   #   #   .   P2  >",
                "^   v   ^   <   P2  ."
            ),
            keepsake = KeepsakeMeta("Eclipse Orb", 14, "Golden corona encircling a midnight moon."),
            isTricky = true
        ),
        buildLevel(
            id = 60,
            name = "Grand Sanctuary",
            group = DifficultyGroup.LABYRINTH,
            solutionRows = listOf(
                ".   >   >   L>  >   v",
                ">   ^   #   #   #   v",
                "^   #   G   <   P2  v",
                "^   #   #   #   #   v",
                "^   P1  <   <   L<  <",
                "S^  #   P2  <   P1  ."
            ),
            initialRows = listOf(
                ".   v   <   L>  <   <",
                "v   >   #   #   #   ^",
                ">   #   G   v   P2  <",
                "<   #   #   #   #   ^",
                ">   P1  ^   v   L<  ^",
                "S^  #   P2  ^   P1  ."
            ),
            keepsake = KeepsakeMeta("Sanctuary Crest", 15, "All sixty garden lanterns shine as one."),
            isTricky = true
        )
    )

    fun byId(id: Int): LevelDefinition = levels.firstOrNull { it.id == id } ?: levels.first()
}
