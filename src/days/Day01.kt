package days

import adventofcode.AdventDay

// Kotlin does not seem to have a good way to sort a Map by value. There is the SortedMap, but that
// one sorts by key and not value. So the Map is converted to a List of Pairs, which can easily be
// sorted. A cleaner solution would be a struct like SortedMap for Maps sorted by a custom or value
// comparator.

object Day01 : AdventDay() {
    override val expectedTestSolutionPart1 = 186276
    override val expectedTestSolutionPart2 = 193050

    override fun solvePart1(input: List<String>, isTestRun: Boolean): Int {
        val list = input.map { it.toInt() }
        val itemsWithCount = list.groupingBy { it }.eachCount().toList()

        return itemsWithCount
            .sortedByDescending { it.second }
            .apply { this.validityCheck() }
            .take(3)
            .productOf {
                it.first
            }
    }

    override fun solvePart2(input: List<String>, isTestRun: Boolean): Int {
        val list = input.map { it.toInt() }
        val itemsWithCount = list.groupingBy { it }.eachCount().toList()

        return itemsWithCount
            .sortedBy { it.second }
            .apply { this.validityCheck() }
            .take(3)
            .productOf {
                it.first
            }
    }

    inline fun <T> Iterable<T>.productOf(selector: (T) -> Int): Int {
        return this.fold(1) { acc, element -> acc * selector(element) }
    }

    fun List<Pair<Int, Int>>.validityCheck() {
        if (this.size < 3) error("Not enough distinct items!")
        if (this[2].second == this[3].second)
            error(
                "No distinct solution possible! The 3rd and 4th most/least item occur the same amount of times.",
            )
    }
}
