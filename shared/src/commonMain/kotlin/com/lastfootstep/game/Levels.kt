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
    )
}
