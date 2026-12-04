package seminar_1

fun runControlFlowExercises() {
    println("=== Exercise 5.1: Grade Calculator ===")

    val score = 85

    val grade = when {
        score >= 90 -> "A"
        score >= 80 -> "B"
        score >= 70 -> "C"
        score >= 60 -> "D"
        else -> "F"
    }

    println("Score: $score, Grade: $grade")

    println("\n=== Exercise 5.2: Countdown ===")

    for (i in 25 downTo 0 step 5) {
        println(i)
    }

    println("Liftoff!")

    println("\n=== Exercise 5.3: PIN Attempts ===")

    val attempts = listOf(1111, 4321, 9999)
    val correctPin = 4321

    var index = 0
    var unlocked = false

    while (index < attempts.size && !unlocked) {
        val enteredPin = attempts[index]

        if (enteredPin == correctPin) {
            unlocked = true
        } else {
            println("Wrong PIN: $enteredPin")
        }

        index++
    }

    if (unlocked) {
        println("Unlocked!")
    } else {
        println("Locked!")
    }

    // A do-while loop executes before checking its condition.
    // With an empty list, accessing attempts[0] would cause an error.

    println("\n=== Exercise 5.4: FizzBuzz ===")

    for (n in 1..30) {
        when {
            n % 15 == 0 -> println("FizzBuzz")
            n % 3 == 0 -> println("Fizz")
            n % 5 == 0 -> println("Buzz")
            else -> println(n)
        }
    }
}