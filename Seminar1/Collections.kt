package seminar_1

fun runCollectionsExercises() {
    println("=== Exercise 4.1: Playlists ===")

    val defaultPlaylist = listOf(
        "Blinding Lights",
        "Perfect",
        "Believer",
        "Shape of You",
        "Counting Stars"
    )

    println("Default playlist: $defaultPlaylist")

    // defaultPlaylist.add("New Song")
    // Error: Unresolved reference: add

    val likedSongs = mutableListOf<String>()

    likedSongs.add("Night Changes")
    likedSongs.add("Photograph")
    likedSongs.add("Memories")

    println("Liked songs: $likedSongs")

    println("\n=== Exercise 4.2: Menu ===")

    val menu = mapOf(
        "Burger" to 35000,
        "Pizza" to 60000,
        "Coffee" to 15000,
        "Sandwich" to 25000
    )

    for ((name, price) in menu) {
        println("$name: $price UZS")
    }

    println("Total: ${menu.values.sum()} UZS")
    println("Cheapest: ${menu.minByOrNull { it.value }}")
    println("Most expensive: ${menu.maxByOrNull { it.value }}")

    println("\n=== Exercise 4.3: Unique Names ===")

    val names = listOf("Ali", "Sara", "Ali", "John", "Sara", "Diyor")

    val uniqueNames = names.toSet()
    val nameStatus = uniqueNames.associateWith { true }

    println("Unique names: $uniqueNames")
    println("Name status: $nameStatus")
    println("Unique name count: ${uniqueNames.size}")
}