package utils

import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.readText

/**
 * Read the file at [filePath], relative to the working directory, and return its lines. Returns
 * null when the file does not exist.
 */
fun readFile(filePath: String): List<String>? {
    val path = Path(filePath)
    return if (path.exists()) path.readText().trimEnd().lines() else null
}
