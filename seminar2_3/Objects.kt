package seminar_2_3

object AppConfig {
    val appName = "GradeBook"
    var isDebug = false

    fun toggleDebug() {
        isDebug = !isDebug
    }
}

class User private constructor(val name: String) {
    companion object {
        fun create(name: String): User = User(name)
    }
}

fun runObjectExercises() {
    println("=== Exercise 14.1 — AppConfig ===")
    println(AppConfig.appName)

    AppConfig.toggleDebug()
    println(AppConfig.isDebug)

    println("=== Exercise 14.2 — Companion Object ===")
    val user = User.create("Amin")
    println(user.name)
}