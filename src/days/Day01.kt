package days

import adventofcode.AdventDay

// Kotlin does not seem to have a good way to sort a Map by value. There is the SortedMap, but that
// one sorts by key and not value. By taking the entries of the Map, which is a Set, it can easily
// be sorted. A cleaner solution would be a struct like SortedMap for Maps sorted by a custom
// comparator.

object Day01 : AdventDay() {
    override val expectedTestSolutionPart1 = 186276
    override val expectedTestSolutionPart2 = 193050

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        val list = input.map { it.toInt() }
        val itemsWithCount = list.groupingBy { it }.eachCount()

        return itemsWithCount.entries
            .sortedByDescending { it.value }
            .apply { this.validityCheck() }
            .take(3)
            .productOf {
                it.key
            }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val list = input.map { it.toInt() }
        val itemsWithCount = list.groupingBy { it }.eachCount()

        return itemsWithCount.entries
            .sortedBy { it.value }
            .apply { this.validityCheck() }
            .take(3)
            .productOf {
                it.key
            }
    }

    inline fun <T> Iterable<T>.productOf(selector: (T) -> Int): Int {
        return this.fold(1) { acc, element -> Math.multiplyExact(acc, selector(element)) }
    }

    fun List<Map.Entry<Int, Int>>.validityCheck() {
        if (this.size < 3) error("Not enough distinct items!")
        if (this[2].value == this[3].value)
            error(
                "No distinct solution possible! The 3rd and 4th most/least item occur the same amount of times.",
            )
    }
}
