package seminar_1

fun runFunctionExercises() {
    println("=== Exercise 6.1: Default Parameters ===")

    fun notify(message: String, channel: String = "Email"): String {
        return "Sending '$message' through $channel"
    }

    println(notify("Your order is ready"))
    println(notify("Payment received", "SMS"))
    println(notify(channel = "WhatsApp", message = "Hello!"))

    println("\n=== Exercise 6.2: Single-Expression Function ===")

    fun absoluteValue(x: Int): Int = if (x < 0) -x else x

    println(absoluteValue(-15))
    println(absoluteValue(20))

    println("\n=== Exercise 6.3: Filtering Scores ===")

    fun isPassing(score: Int): Boolean {
        return score >= 60
    }

    val scores = listOf(45, 60, 82, 59, 91, 60, 33)
    val passingScores = scores.filter { isPassing(it) }

    println("Passing scores: $passingScores")

    println("\n=== Exercise 6.4: Digit Sum ===")

    fun digitSum(number: Int): Int {
        var remaining = number
        var sum = 0

        while (remaining > 0) {
            sum += remaining % 10
            remaining /= 10
        }

        return sum
    }

    println("Digit sum of 1234: ${digitSum(1234)}")
    println("Digit sum of 507: ${digitSum(507)}")
}