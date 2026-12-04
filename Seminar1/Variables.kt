package seminar_1

fun runVariablesExercises() {
    println("=== Exercise 1.1: Sensor Log ===")

    val city = "Tashkent"
    var temperature = 18.5

    println("City: $city")
    println("Temperature: $temperature")

    temperature = 22.0
    println("Updated temperature: $temperature")

    // city = "Samarkand"
    // Error: Val cannot be reassigned.

    println("\n=== Exercise 1.2: Vending Machine ===")

    val price = 3000
    var stock = 10
    var totalCollected = 0

    stock--
    totalCollected += price
    println("Purchase 1: Stock = $stock, Collected = $totalCollected")

    stock--
    totalCollected += price
    println("Purchase 2: Stock = $stock, Collected = $totalCollected")

    stock--
    totalCollected += price
    println("Purchase 3: Stock = $stock, Collected = $totalCollected")

    println("Grand total: $totalCollected")
}