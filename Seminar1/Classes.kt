package seminar_1

fun runClassExercises() {
    println("=== Exercise 7.1: Book Class ===")

    class Book(
        val title: String,
        val author: String,
        val pages: Int
    )

    val book1 = Book("Atomic Habits", "James Clear", 320)
    val book2 = Book("The Alchemist", "Paulo Coelho", 208)

    println("${book1.title} by ${book1.author}")
    println("${book2.title} by ${book2.author}")

    println("\n=== Exercise 7.2: Data Class ===")

    data class DataBook(
        val title: String,
        val author: String,
        val pages: Int
    )

    val firstBook = DataBook("Atomic Habits", "James Clear", 320)
    val secondBook = DataBook("Atomic Habits", "James Clear", 320)

    println(firstBook)
    println("Are books equal? ${firstBook == secondBook}")

    val updatedBook = firstBook.copy(pages = 340)
    println("Updated book: $updatedBook")

    println("\n=== Exercise 7.3: Student Class ===")

    class Student(
        val name: String,
        val grades: List<Int>
    ) {
        fun average(): Double {
            return grades.sumOf { it }.toDouble() / grades.size
        }
    }

    val student1 = Student("Ali", listOf(85, 90, 78))
    val student2 = Student("Sara", listOf(95, 88, 92))

    println("${student1.name}: ${student1.average()}")
    println("${student2.name}: ${student2.average()}")
}