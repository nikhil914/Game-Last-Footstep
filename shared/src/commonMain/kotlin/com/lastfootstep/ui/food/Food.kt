package com.lastfootstep.ui.food

import androidx.compose.ui.graphics.Color

/**
 * Every food in the game. The first 50 are the level foods, in level order (one food per level).
 * The last six are the world desserts, served under the cloche on the exit.
 * [crumb] colours the crumbs, the belly meter and the confetti.
 */
enum class Food(val label: String, val crumb: Color, val isDessert: Boolean = false, val line: String = "") {
    // Orchard 1-9
    Apple("Apple", Color(0xFFE8443A), line = "Crunch first, questions later."),
    Pear("Pear", Color(0xFFC5D94A), line = "Shaped like a very polite bell."),
    Cherry("Cherries", Color(0xFFC81D3A), line = "They come in pairs. So do mistakes."),
    Strawberry("Strawberry", Color(0xFFF0433A), line = "Seeds on the outside, sweet inside."),
    Orange("Orange", Color(0xFFFF9A1F), line = "Named after a colour, or the other way round."),
    Banana("Banana", Color(0xFFFFD23F), line = "Comes with its own wrapper."),
    Grapes("Grapes", Color(0xFF8E4FC1), line = "A bunch of tiny decisions."),
    Peach("Peach", Color(0xFFFFB07A), line = "Fuzzy, but sure of itself."),
    Lemon("Lemon", Color(0xFFFFE14D), line = "Sour now, sweet victory later."),

    // Bakery 10-16
    Croissant("Croissant", Color(0xFFE8A64B), line = "Flaky, but never lets you down."),
    Cookie("Cookie", Color(0xFFD9A15B), line = "Chips counted: never enough."),
    Donut("Donut", Color(0xFFF58FB5), line = "The hole is the best part. Don't eat it."),
    Cupcake("Cupcake", Color(0xFFF7A8C8), line = "A cake that fits in one bite. Nearly."),
    Pretzel("Pretzel", Color(0xFFB8702E), line = "Knotted, like a tricky level."),
    Bread("Bread loaf", Color(0xFFD9964A), line = "The best thing since itself."),
    Muffin("Blueberry muffin", Color(0xFF6C5BB8), line = "A cupcake that went to the gym."),

    // Garden 17-24
    Carrot("Carrot", Color(0xFFFF8A1F), line = "Good for seeing the whole board."),
    Broccoli("Broccoli", Color(0xFF3E9E3E), line = "A tiny tree. A brave snack."),
    Tomato("Tomato", Color(0xFFF0503C), line = "Fruit or vegetable? Food."),
    Corn("Corn", Color(0xFFFFD23F), line = "Rows and rows, like a good plan."),
    PeaPod("Pea pod", Color(0xFF7CC44A), line = "Three friends in a boat."),
    Mushroom("Mushroom", Color(0xFFE0453A), line = "Fancy hat, simple taste."),
    Eggplant("Eggplant", Color(0xFF6A3A8C), line = "Neither egg nor plant. Well, plant."),
    Pepper("Bell pepper", Color(0xFF46A846), line = "Crisp, green and loud."),

    // Sweet shop 25-29
    Candy("Wrapped candy", Color(0xFFFF6FA8), line = "Unwrap, then think."),
    Lollipop("Lollipop", Color(0xFFFF5C8A), line = "Swirls all the way down."),
    IceCream("Ice cream cone", Color(0xFF7FD6B6), line = "Eat it before it plans an escape."),
    Chocolate("Chocolate bar", Color(0xFF6B3A1F), line = "Snap, square by square."),
    Macaron("Macaron", Color(0xFFB79CE8), line = "Two cookies holding hands."),

    // Street food 30-39
    Pizza("Pizza slice", Color(0xFFFFC94A), line = "Point first."),
    Burger("Burger", Color(0xFF8A4B2A), line = "Layers on layers."),
    Taco("Taco", Color(0xFFF2C14E), line = "A sandwich that bent."),
    HotDog("Hot dog", Color(0xFFC8553D), line = "Long, like the long way round."),
    Dumpling("Dumpling", Color(0xFFF1E6D0), line = "Pleated with care."),
    Onigiri("Onigiri", Color(0xFFF4F4F0), line = "A rice triangle in a seaweed jacket."),
    Sushi("Sushi roll", Color(0xFFFF8C5A), line = "Rolled tight, eaten whole."),
    FriedEgg("Fried egg", Color(0xFFFFC21A), line = "Sunny side up, plan side down."),
    Cheese("Cheese wedge", Color(0xFFFFCF40), line = "Full of holes, unlike your route."),
    Pancakes("Pancake stack", Color(0xFFE0A25A), line = "Stack them, then sweep them."),

    // Grand feast 40-50
    Watermelon("Watermelon", Color(0xFFF2545B), line = "Mostly water, entirely fun."),
    Pineapple("Pineapple", Color(0xFFF4B940), line = "Spiky crown, sweet heart."),
    Avocado("Avocado", Color(0xFF7FB24A), line = "Ripe for exactly one minute."),
    Coconut("Coconut", Color(0xFF7A5232), line = "Hard shell, soft centre."),
    Kiwi("Kiwi", Color(0xFF8CC63F), line = "Fuzzy outside, starry inside."),
    Pumpkin("Pumpkin", Color(0xFFFF8F1F), line = "Round, ridged and ready."),
    Honey("Honey pot", Color(0xFFF2A81D), line = "Sticky situations, sweet outcomes."),
    Popcorn("Popcorn", Color(0xFFFFF1C9), line = "Pop, pop, plan."),
    Waffle("Waffle", Color(0xFFE6A84E), line = "A grid you can eat."),
    Pie("Berry pie", Color(0xFF9B2F5C), line = "Lattice on top, berries below."),
    Cake("Cake slice", Color(0xFFF7B8D2), line = "The last bite of the last level."),

    // Desserts
    ApplePie("Apple pie", Color(0xFFE0A050), isDessert = true, line = "Orchard dessert."),
    CreamPuff("Cream puff", Color(0xFFF2D19A), isDessert = true, line = "Bakery dessert."),
    CarrotCake("Carrot cake", Color(0xFFE08A3C), isDessert = true, line = "Garden dessert."),
    Sundae("Sundae", Color(0xFFF7A8C8), isDessert = true, line = "Sweet shop dessert."),
    Churro("Churro", Color(0xFFC88438), isDessert = true, line = "Street food dessert."),
    BirthdayCake("Birthday cake", Color(0xFFF6C1D9), isDessert = true, line = "The grand finale."),
    ;

    companion object {
        val levelFoods: List<Food> = entries.filter { !it.isDessert }

        /**
         * The food served on every plate of level [index] (0-based). After the first round each
         * round reshuffles the order (stride 17 is coprime to 50), so a world never repeats one food.
         */
        fun forLevel(index: Int): Food {
            val n = levelFoods.size
            val round = index / n
            return if (round == 0) levelFoods[index] else levelFoods[(index * 17 + round * 7).mod(n)]
        }
    }
}
