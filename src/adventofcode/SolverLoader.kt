package adventofcode

import utils.findKotlinObject

/**
 * Load the `DayXX` objects for all [days] from the package [packageName]. Days without an object
 * are left out, so the map only contains the existing solvers, by day number.
 */
fun loadSolvers(packageName: String, days: IntRange) =
    days
        .mapNotNull {
            val className = "$packageName.Day%02d".format(it)

            val objectInstance = findKotlinObject(className) as? AdventDay
            if (objectInstance != null) it to objectInstance else null
        }
        .toMap()
