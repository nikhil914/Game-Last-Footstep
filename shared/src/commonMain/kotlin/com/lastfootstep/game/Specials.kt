package com.lastfootstep.game

/**
 * Special plates: picture-shaped boards, opened from their own card on the map.
 * Same rule as the main levels. Every one is checked by [Solver] in the tests.
 */
object Specials {
    val all: List<Level> = listOf(
        Level(
            1, "Key", "Unlock it in one go.",
            listOf(
                ".##E.....",
                ".#.######",
                ".###..S##",
            ),
        ),
        Level(
            2, "Dog bone", "Both knobs, then the middle.",
            listOf(
                "#S....##",
                "########",
                "##E#####",
                "##....##",
            ),
        ),
        Level(
            3, "Heart", "Every bit of it, once.",
            listOf(
                ".##.E#.",
                "#######",
                "#######",
                ".S#.##.",
                "..###..",
                "..##...",
            ),
        ),
        Level(
            4, "Soup bowl", "Clear the bowl, finish on the rim.",
            listOf(
                ".......E",
                "######S#",
                "########",
                ".######.",
                "..####..",
            ),
        ),
        Level(
            5, "Candy", "Twist the wrapper both ends.",
            listOf(
                "######S.E#",
                "##########",
                "##.####.##",
            ),
        ),
        Level(
            6, "Ice cream cone", "Scoop first, cone last.",
            listOf(
                ".####.",
                "######",
                "##S##E",
                ".####.",
                ".####.",
                "..##..",
                "..##..",
            ),
        ),
        Level(
            7, "Glass", "Down the stem and back up.",
            listOf(
                "######",
                "#.##.#",
                "######",
                ".####.",
                "..##..",
                "..##..",
                ".S##E.",
            ),
        ),
        Level(
            8, "Mushroom", "Cap and stalk, nothing left.",
            listOf(
                ".#####.",
                "#######",
                "#.S##.#",
                "##E####",
                "..###..",
                "..###..",
            ),
        ),
        Level(
            9, "Smiley", "Mind the eyes.",
            listOf(
                "##E###.",
                "##.#.#S",
                "#######",
                "#.###.#",
                "##...##",
                ".#####.",
            ),
        ),
        Level(
            10, "Teapot", "Lid, spout and handle.",
            listOf(
                "...##...",
                "..####..",
                "#######E",
                "###.###.",
                "#######.",
                ".S####..",
            ),
        ),
    )
}
