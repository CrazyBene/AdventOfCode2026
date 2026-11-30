package utils

/**
 * Find the instance of the kotlin object with the fully qualified [objectName]. Returns null when
 * no such class exists.
 */
fun findKotlinObject(objectName: String): Any? {
    try {
        val dayClass = Class.forName(objectName).kotlin
        return dayClass.objectInstance
    } catch (_: ClassNotFoundException) {
        return null
    }
}
