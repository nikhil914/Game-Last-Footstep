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
    )
}
