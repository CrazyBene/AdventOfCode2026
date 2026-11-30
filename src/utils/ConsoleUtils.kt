package utils

import java.io.OutputStream
import java.io.PrintStream

private const val ANSI_ESCAPE_PREFIX = "\u001B"
private const val ANSI_RESET_ALL_MODES = "$ANSI_ESCAPE_PREFIX[0m"
private const val ANSI_ERASE_CURRENT_LINE = "$ANSI_ESCAPE_PREFIX[2K"

/**
 * Colors and overwriting lines only work in a real terminal. When the output goes into a file or
 * pipe, the escape codes would end up as raw text, so they are left out.
 */
private val isTerminal = System.console()?.isTerminal == true

enum class ConsoleColor(code: Int) {
    RED(31),
    GREEN(32),
    YELLOW(33),
    MAGENTA(35),
    CYAN(36);

    val asAnsiString = "$ANSI_ESCAPE_PREFIX[${code}m"
}

/** Print the [message] in the [textColor], followed by a line break. */
fun println(
    message: Any,
    textColor: ConsoleColor,
) {
    println(colored(message, textColor))
}

/**
 * Replace the current console line with the [message], without a line break. Call [clearLine]
 * before printing anything else, otherwise it gets appended to this line.
 */
fun overwriteLine(message: Any, textColor: ConsoleColor? = null) {
    if (!isTerminal) return
    clearLine()
    print(colored(message, textColor))
}

/** Empty the current console line and move the cursor to its start. */
fun clearLine() {
    if (!isTerminal) return
    print("\r$ANSI_ERASE_CURRENT_LINE")
}

/**
 * Run [block] with the standard output thrown away, e.g. to hide debug prints. The original output
 * is restored afterward, even when [block] throws.
 *
 * @return The result of [block] and whether [block] tried to print anything.
 */
fun <T> withoutOutput(block: () -> T): Pair<T, Boolean> {
    var printed = false
    val discardingStream =
        object : OutputStream() {
            override fun write(b: Int) {
                printed = true
            }

            override fun write(b: ByteArray, off: Int, len: Int) {
                if (len > 0) printed = true
            }
        }

    val originalOut = System.out
    System.setOut(PrintStream(discardingStream))
    try {
        return block() to printed
    } finally {
        System.setOut(originalOut)
    }
}

/**
 * Wrap the [message] in the escape codes for the [textColor], or return it as is without a color.
 */
private fun colored(message: Any, textColor: ConsoleColor?): String {
    return if (textColor == null || !isTerminal) message.toString()
    else "${textColor.asAnsiString}$message$ANSI_RESET_ALL_MODES"
}
