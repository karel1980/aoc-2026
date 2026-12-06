package info.vervaeke.aoc2026

sealed interface Button {
    fun press(displayValue: Int): Int
}

data class NumberButton(val number: Int) : Button {
    override fun press(displayValue: Int): Int =
        if (displayValue == 0) number
        else {
            "${displayValue}${number}".toInt()
        }

    override fun toString(): String {
        return "[$number]"
    }
}

data class MultiplyButton(val factor: Int) : Button {
    override fun press(displayValue: Int): Int = displayValue * factor
    override fun toString(): String {
        return "[*$factor]"
    }
}

data class DivideButton(val nominator: Int) : Button {
    override fun press(displayValue: Int): Int = displayValue / nominator
    override fun toString(): String {
        return "[/$nominator]"
    }
}

class OctButton : Button {
    override fun press(displayValue: Int): Int = displayValue.toString(8).toInt()
    override fun toString(): String {
        return "[oct]"
    }
}

class BackspaceButton : Button {
    override fun press(displayValue: Int): Int = displayValue.toString().dropLast(1).toIntOrNull() ?: 0
    override fun toString(): String {
        return "[bksp]"
    }
}

class ReplaceButton(val oldNumber: Int, val newNumber: Int) : Button {
    override fun press(displayValue: Int): Int =
        displayValue.toString().map { if (it.digitToInt() == oldNumber) newNumber else it.digitToInt() }
            .joinToString("").toInt()

    override fun toString(): String {
        return "[$oldNumber->$newNumber]"
    }
}

class Day5() {
    val exampleButtons = listOf(
        NumberButton(9),
        MultiplyButton(9),
        DivideButton(2),
        ReplaceButton(1, 9),
        OctButton(),
        BackspaceButton(),
    )

    fun part1(buttons: List<Button>): Int {
        return buildSet {
            for (i in 0..3) {
                buttons.tuples(i).forEach { combination ->
                    val result = combination.fold(0) { acc, button -> button.press(acc) }
                    println("$result: ${combination.joinToString("")}")
                    add(result)
                }
            }
        }.sum()
    }

    fun part2(buttons: List<Button>): Int {
        val queue = ArrayDeque(listOf(0 to emptyList<Button>()))
        val seen = mutableSetOf<Int>(0)

        var total = 0

        while (queue.isNotEmpty()) {
            val (currentValue, currentSequence) = queue.removeFirst()

            for (button in buttons) {
                var newValue = button.press(currentValue)
                val newSequence = currentSequence + button
                if (newValue > 9999) {
                    newValue = currentValue
                }
                if (newValue !in seen) {
                    seen.add(newValue)
                    queue.addLast(newValue to newSequence)
                    if (newValue < 10000) {
                        total += newValue
                    }
                }
            }
        }
        return total
    }
}

fun <T> List<T>.combinationsSequence(k: Int): Sequence<List<T>> = sequence {
    when {
        k == 0 -> yield(emptyList())
        size < k -> {}
        k == 1 -> forEach { yield(listOf(it)) }
        else -> {
            forEachIndexed { index, element ->
                drop(index + 1)
                    .combinationsSequence(k - 1)
                    .forEach { yield(listOf(element) + it) }
            }
        }
    }
}

fun <T> List<T>.combinationsWithReplacement(k: Int): Sequence<List<T>> = sequence {
    suspend fun SequenceScope<List<T>>.generate(
        start: Int,
        remaining: Int,
        current: List<T>
    ) {
        if (remaining == 0) {
            yield(current)
            return
        }

        for (i in start until size) {
            generate(
                i,                  // note: i, not i + 1
                remaining - 1,
                current + this@combinationsWithReplacement[i]
            )
        }
    }

    generate(0, k, emptyList())
}

private fun String.sayHello() {
    println("Hello, $this!")
}

fun something() {
    "Karel".sayHello()
}

fun <T> List<T>.tuples(k: Int): Sequence<List<T>> = sequence {
    suspend fun SequenceScope<List<T>>.generate(
        remaining: Int,
        current: List<T>
    ) {
        if (remaining == 0) {
            yield(current)
            return
        }

        for (item in this@tuples) {
            generate(
                remaining - 1,
                current + item
            )
        }
    }

    generate(k, emptyList())
}

fun main() {
    val day5 = Day5()

    println("Part 1: ${day5.part1(listOf(
        //[1->9] [5] [/3] [0->1] [oct] [9] [*7] [bksp] [*9]
        ReplaceButton(1, 9),
        NumberButton(5),
        DivideButton(3),
        ReplaceButton(0, 1),
        OctButton(),
        NumberButton(9),
        MultiplyButton(7),
        BackspaceButton(),
        MultiplyButton(9)
    ))}")

    println("Part 2: ${day5.part2(listOf(
        ReplaceButton(1, 9),
        NumberButton(5),
        DivideButton(3),
        ReplaceButton(0, 1),
        OctButton(),
        NumberButton(9),
        MultiplyButton(7),
        BackspaceButton(),
        MultiplyButton(9)
    ))}")
}