package seminar_1

fun runNullSafetyExercises() {
    println("=== Exercise 8.1: Nullable Variables ===")

    var nickname: String? = null

    println("Nickname length: ${nickname?.length ?: 0}")

    nickname = "Nova"

    println("Updated nickname length: ${nickname?.length ?: 0}")

    println("\n=== Exercise 8.2: Null Checks ===")

    fun describeString(maybeString: String?): String {
        return if (maybeString != null && maybeString.length > 0) {
            "String length: ${maybeString.length}"
        } else {
            "String is empty or null"
        }
    }

    fun describeStringWithElvis(maybeString: String?): String {
        return maybeString?.takeIf { it.isNotEmpty() }?.let {
            "String length: ${it.length}"
        } ?: "String is empty or null"
    }

    println(describeString("Kotlin"))
    println(describeString(null))

    println(describeStringWithElvis("Android"))
    println(describeStringWithElvis(null))

    println("\n=== Exercise 8.3: First Non-Null Value ===")

    val readings: List<String?> = listOf(null, null, "Temperature: 25°C", "Humidity: 60%")

    val firstReading = readings.firstOrNull { it != null } ?: "No data"

    println(firstReading)
}