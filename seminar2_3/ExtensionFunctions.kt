package seminar_2_3

// Exercise 10.1 — String.shout()

fun String.shout(): String {
    return this.uppercase() + "!!!"
}

// Exercise 10.2 — Int.isPrime()

fun Int.isPrime(): Boolean {
    if (this < 2) return false

    for (divisor in 2 until this) {
        if (this % divisor == 0) return false
    }

    return true
}

fun runExtensionExercises() {
    println("=== Exercise 10.1 ===")

    println("hello".shout())
    println("kotlin is fun".shout())

    println("\n=== Exercise 10.2 ===")

    for (n in 2..20) {
        if (n.isPrime()) {
            println(n)
        }
    }
}
