package seminar_1

fun runNamingConventionsExercise() {
    println("=== Exercise 9.1: Naming Conventions ===")

    // user_name       -> userName
    // MAX-RETRIES     -> MAX_RETRIES
    // get_user_name   -> getUserName()
    // circle          -> Circle
    // PI_value        -> PI_VALUE
    // is_logged_in    -> isLoggedIn
    // DEFAULT-TIMEOUT -> DEFAULT_TIMEOUT

    val userName = "Diyor"
    val MAX_RETRIES = 3

    fun getUserName(): String = userName

    class Circle

    val PI_VALUE = 3.14159
    val isLoggedIn = true
    val DEFAULT_TIMEOUT = 30

    println("Username: ${getUserName()}")
    println("Maximum retries: $MAX_RETRIES")
    println("PI value: $PI_VALUE")
    println("Is logged in: $isLoggedIn")
    println("Default timeout: $DEFAULT_TIMEOUT")
    println("Class: ${Circle::class.simpleName}")
}