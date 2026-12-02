package utils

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
