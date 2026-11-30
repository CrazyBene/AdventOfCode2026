package utils

/**
 * Whether the whole [text] matches this regex, so `text in regex` can be used, e.g. in a `when`.
 */
operator fun Regex.contains(text: CharSequence): Boolean = matches(text)

/**
 * Fit the string into a specific [width]: line breaks become `↵`, too long text is cut off with `…`
 * and shorter text is padded with spaces, on the left when [alignRight] is set.
 */
fun String.fitTo(width: Int, alignRight: Boolean = false): String {
    val singleLine = replace("\n", "↵")
    return when {
        singleLine.length > width -> singleLine.take(width - 1) + "…"
        alignRight -> singleLine.padStart(width)
        else -> singleLine.padEnd(width)
    }
}
