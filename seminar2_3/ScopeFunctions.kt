package seminar_2_3

// Shared Book class for Exercises 11.2–11.4

class Book(
    var title: String = "",
    var author: String = "",
    var pages: Int = 0
)

fun runScopeExercises() {

    println("=== Exercise 11.1 — let ===")

    var maybeName: String? = "Amin"

    maybeName?.let {
        println(it.uppercase())
    }

    println("\n=== Exercise 11.2 — apply ===")

    val book1 = Book().apply {
        title = "Kotlin in Action"
        author = "Dmitry Jemerov"
        pages = 360
    }

    println(book1.title)

    println("\n=== Exercise 11.3 — also ===")

    val book2 = Book(
        title = "Atomic Habits",
        author = "James Clear",
        pages = 320
    ).also {
        println("Created book: ${it.title}")
    }

    println("Book assigned: ${book2.title}")

    println("\n=== Exercise 11.4 — let vs apply vs also ===")

    // let: useful when transforming or returning a value.
    val b1 = Book(
        title = "Sample",
        author = "Someone"
    ).let {
        it.pages = 400
        it
    }

    println("let: ${b1.title}")

    // apply: best for configuring an object after creation.
    val b2 = Book(
        title = "Sample",
        author = "Someone"
    ).apply {
        pages = 400
    }

    println("apply: ${b2.title}")

    // also: useful for side effects such as logging.
    val b3 = Book(
        title = "Sample",
        author = "Someone",
        pages = 400
    ).also {
        println("Created: ${it.title}")
    }

    println("also: ${b3.title}")

    // Best fit: apply, because this task focuses on configuring an object.
}