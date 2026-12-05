package com.lastfootstep.game

/**
 * The level set. Every level is checked by [Solver] in the tests:
 * it passes the parity check and has at least one route that visits every tile and ends on the exit.
 */
object Levels {
    val all: List<Level> = listOf(
        Level(
            1, "Corridor", "Every step removes the way back.",
            listOf("S###E"),
        ),
        Level(
            2, "Bend", "The same rule holds through turns.",
            listOf(
                "S###",
                "...#",
                "...#",
                "...E",
            ),
        ),
        Level(
            3, "Loop", "The exit is right there. Reaching it early is not winning.",
            listOf(
                "S##",
                "E##",
            ),
        ),
        Level(
            4, "Square room", "Open rooms give you choices. Sweep every tile.",
            listOf(
                "S##",
                "###",
                "##E",
            ),
        ),
        Level(
            5, "Long room", "Some sweeps strand a corner. Find the one that doesn't.",
            listOf(
                "S###",
                "####",
                "#E##",
            ),
        ),
        Level(
            6, "Pillar", "Walk around the gap without cutting off a side.",
            listOf(
                "#S##",
                "#.##",
                "####",
                "E###",
            ),
        ),
        Level(
            7, "Courtyard", "Start in the middle. Plan from the exit backward.",
            listOf(
                "#####",
                "###S#",
                "#.###",
                "#E###",
            ),
        ),
        Level(
            8, "Doorstep", "The exit is one step away again. Take the whole room first.",
            listOf(
                "###S#",
                "###E#",
                "##.##",
                "#####",
                "#####",
            ),
        ),
        Level(
            9, "Bridge", "Clear everything behind you before you cross.",
            listOf(
                "###....",
                "#S#....",
                "######.",
                "...####",
                "....#E#",
                "....###",
            ),
        ),
        Level(
            10, "Two rooms", "Clear the first room completely before you cross.",
            listOf(
                "###",
                "S##",
                ".#.",
                "##E",
                "###",
            ),
        ),
        Level(
            11, "Hook", "A bridge is one-way. Leave nothing behind it.",
            listOf(
                "###...",
                "S##...",
                ".#....",
                ".####.",
                "...##.",
                "...#E.",
            ),
        ),
        Level(
            12, "Three rooms", "Cross each bridge only once the room behind you is empty.",
            listOf(
                "#S..##",
                "##..#E",
                ".####.",
                "..##..",
                "..##..",
            ),
        ),
        Level(
            13, "Offset", "The bridge is off-centre. Sweep toward it.",
            listOf(
                "#S##..",
                "####..",
                "...#..",
                "...###",
                "...###",
                "...##E",
            ),
        ),
        Level(
            14, "Corner rooms", "Two rooms, one long hallway between them.",
            listOf(
                "S##....",
                "###....",
                "###....",
                "..#....",
                "..#####",
                "....##E",
            ),
        ),
        Level(
            15, "Chain", "Three rooms in a row. Plan where you enter each one.",
            listOf(
                "#S.....",
                "######.",
                "##..##.",
                "....###",
                "....##E",
            ),
        ),
        Level(
            16, "Twin halls", "The exit is close, across the bridge. Come back for it last.",
            listOf(
                "###.###",
                "##S.E##",
                "#######",
                "###.###",
            ),
        ),
        Level(
            17, "Ring", "A loop has two ways round. Pick one and commit.",
            listOf(
                "SE###",
                "#...#",
                "#...#",
                "#####",
            ),
        ),
        Level(
            18, "Figure eight", "Two loops share a middle. Cross it once.",
            listOf(
                "##S.E##",
                "#.###.#",
                "###.###",
            ),
        ),
        Level(
            19, "Loop and tail", "Run the tail before the loop closes on you.",
            listOf(
                "####..",
                "#..S..",
                "####E#",
                "...#.#",
                "...###",
            ),
        ),
        Level(
            20, "Twin loops", "Enter each loop where you can also leave it.",
            listOf(
                "####.",
                "#..#S",
                "#..##",
                "#####",
                "..#..",
                "..##E",
            ),
        ),
        Level(
            21, "Spiral", "Follow the curl without cutting it short.",
            listOf(
                "######",
                "#....#",
                "#.S#.#",
                "#..#.#",
                "####.#",
                "....E#",
            ),
        ),
        Level(
            22, "Ladder", "Every rung is a shortcut. Most of them are traps.",
            listOf(
                "####",
                "#..S",
                "####",
                "...#",
                "##E#",
                "#..#",
                "####",
            ),
        ),
        Level(
            23, "Donut", "The inside ring and the outside ring meet in one place.",
            listOf(
                "#S####",
                "#.#..#",
                "#.#E.#",
                "#.##.#",
                "#....#",
                "######",
            ),
        ),
        Level(
            24, "Gallery", "Rooms within rooms. Think from the exit backward.",
            listOf(
                "#######",
                "#.....#",
                "#.###.#",
                "#.S.#.#",
                "###E###",
            ),
        ),
        Level(
            25, "Two halls", "A wide crossing tempts you early. Wait.",
            listOf(
                "####.###",
                "####.##S",
                "E#######",
                "####.###",
            ),
        ),
        Level(
            26, "Lake", "Walk the shore all the way around.",
            listOf(
                ".###S#E",
                "##...##",
                "#.....#",
                "##...##",
                "#######",
                "###.###",
            ),
        ),
        Level(
            27, "Keep", "Walls inside walls. Find the order of the rings.",
            listOf(
                "#S#####",
                "#.#...#",
                "#.#E#.#",
                "#.#.#.#",
                "#.###.#",
                "#.....#",
                "#######",
            ),
        ),
        Level(
            28, "Long hall", "Pillars make shortcuts everywhere. Take none of them early.",
            listOf(
                "########",
                "#..##..#",
                "S######E",
                "##.##.##",
                "########",
            ),
        ),
        Level(
            29, "Finale", "Everything at once. Start from where you must finish.",
            listOf(
                "########",
                "#...##.#",
                "#.S....#",
                "#####E##",
                "##.##.##",
                "########",
            ),
        ),
        Level(
            30, "Open floor", "A big open floor. The exit sits in the middle of it.",
            listOf(
                "######",
                "######",
                "##S##E",
                "######",
                "##..##",
                "######",
            ),
        ),
        Level(
            31, "Tall room", "Tall rooms reward sweeping across, not down.",
            listOf(
                "####.",
                "#####",
                "#####",
                "E####",
                "#.###",
                "##S##",
                "##.##",
                "#####",
            ),
        ),
        Level(
            32, "Broken wall", "Every gap in the floor changes which sweeps work.",
            listOf(
                ".######",
                "#######",
                "######E",
                ".###S.#",
                "#######",
                "####.##",
            ),
        ),
        Level(
            33, "Stepping out", "Start on the edge, end in the corner pocket.",
            listOf(
                "###.##",
                "###.##",
                "###S##",
                "E#####",
                "######",
                "###.##",
                "######",
            ),
        ),
        Level(
            34, "Notch", "A notch in the floor is a turn you must take.",
            listOf(
                "######",
                "######",
                "####.#",
                "S#####",
                "######",
                "#####.",
                "###.#E",
            ),
        ),
        Level(
            35, "Cracked hall", "The cracks split the room into lanes.",
            listOf(
                "########",
                "#.######",
                "#####S##",
                "##.####E",
                "##.##..#",
                "##.#####",
            ),
        ),
        Level(
            36, "Corner start", "Start in a corner pocket. Keep a way back to the exit.",
            listOf(
                "S.####",
                "####.#",
                "######",
                "######",
                "######",
                "######",
                "####E#",
                "###...",
            ),
        ),
        Level(
            37, "Scattered stones", "Holes make dead ends. Visit them on the way past.",
            listOf(
                "##S#####",
                "########",
                ".####..#",
                "########",
                "########",
                "##.###E#",
            ),
        ),
        Level(
            38, "Low tide", "The exit hides by the shore. Approach it last.",
            listOf(
                "#####.##",
                "########",
                "#.######",
                "#####S##",
                ".#######",
                "E##.####",
            ),
        ),
        Level(
            39, "Two pillars", "Pass between the pillars only once.",
            listOf(
                "E######.",
                "##S#####",
                "########",
                "#.######",
                "#####.##",
                "#####.##",
            ),
        ),
        Level(
            40, "Neighbours", "Start and exit almost touch. Go the long way.",
            listOf(
                "########",
                "##.###.#",
                "########",
                "#####S##",
                "####.###",
                "###E####",
            ),
        ),
        Level(
            41, "Fault line", "The floor splits along a crack. Clear one side first.",
            listOf(
                ".######",
                "##.####",
                "##E#S##",
                "#######",
                ".######",
                "####.##",
                "#######",
            ),
        ),
        Level(
            42, "Narrows", "Narrow necks between wide floors.",
            listOf(
                ".######",
                "#####.#",
                "#####.#",
                "..##.##",
                "S######",
                ".####.#",
                "#######",
                "##E####",
            ),
        ),
        Level(
            43, "Long way round", "Start in a cut-off corner. The only way is the long way.",
            listOf(
                "S..####",
                "#####.#",
                "#######",
                "#..####",
                "#####.#",
                "####.##",
                "E######",
                "#######",
            ),
        ),
        Level(
            44, "Deep water", "Holes cluster in the middle. Circle them.",
            listOf(
                "#######",
                "####.##",
                ".#.####",
                "##.S###",
                "E######",
                "#######",
                "#######",
                "######.",
            ),
        ),
        Level(
            45, "Islands", "One route only. Plan from the exit.",
            listOf(
                ".#######",
                ".#######",
                "########",
                "#######S",
                "#####.##",
                "##..####",
                "####E###",
            ),
        ),
        Level(
            46, "Crossroads", "The exit is on the edge, the start deep inside.",
            listOf(
                "#####.##",
                "##S#####",
                ".##.####",
                "########",
                "########",
                "#####.##",
                "##E#####",
            ),
        ),
        Level(
            47, "Drift", "Holes drift across the floor. Follow the gaps.",
            listOf(
                "###.###",
                "#######",
                "#S##.##",
                "#######",
                "E######",
                "######.",
                "##.####",
                "#######",
            ),
        ),
        Level(
            48, "Far corners", "Start and exit share a row. Everything else lies between.",
            listOf(
                "E##S###.",
                ".#######",
                "########",
                "########",
                "########",
                "#.######",
                "####.###",
            ),
        ),
        Level(
            49, "Tide pools", "The longest walk yet. Trust the backward plan.",
            listOf(
                "###.###",
                "#.#####",
                "#####S#",
                "#######",
                "#######",
                ".######",
                "######E",
                "###.###",
            ),
        ),
        Level(
            50, "Last footstep", "Leave nothing behind.",
            listOf(
                "S.###E##",
                "####.###",
                "##.#####",
                "########",
                "..######",
                "##.####.",
                "####.###",
                "########",
            ),
        ),
    )
}
