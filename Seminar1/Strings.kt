package seminar_1

fun runStringExercises() {
    println("=== Exercise 2.1: Order Confirmation ===")

    val customer = "Diyor"
    val total = 145000

    println("Hello, $customer!")
    println("Your order total is $total UZS.")
    println("Free delivery: ${if (total >= 100000) "Yes" else "No"}")

    println("\n=== Exercise 2.2: Receipt ===")

    fun printReceipt(item: String, price: Int) {
        val receipt = """
            ===== RECEIPT =====
            Item: "$item"
            Price: $$price
            Thank you for your purchase!
        """.trimIndent()

        println(receipt)
    }

    printReceipt("Notebook", 25000)
    printReceipt("Pen", 5000)
}