package utils

/**
 * Splits this list into sublists around elements matching the given [predicate].
 *
 * Elements that satisfy [predicate] act as delimiters and are excluded from the resulting sublists.
 * Consecutive matching elements, or matching elements at the start or end of the list, produce
 * empty sublists. If the receiver list is empty, the returned sequence is empty.
 */
fun <T> List<T>.splitBy(predicate: (T) -> Boolean): Sequence<List<T>> = sequence {
    if (isEmpty()) return@sequence
    var last = 0
    forEachIndexed { i, v ->
        if (predicate(v)) {
            yield(subList(last, i))
            last = i + 1
        }
    }
    yield(subList(last, size))
}
