package seminar_2_3.shapeinterface

interface Shape {
    fun area(): Double

    fun describe(): String =
        "This shape has an area of ${area()}"
}

class Circle(val radius: Double) : Shape {
    override fun area(): Double =
        Math.PI * radius * radius
}

class Rectangle(val width: Double, val height: Double) : Shape {
    override fun area(): Double =
        width * height
}

fun runShapeInterfaceExercise() {
    println("=== Exercise 13.2 — Interface ===")
    println(Circle(2.0).describe())
    println(Rectangle(3.0, 4.0).describe())
}

// Lost: an interface cannot have a constructor or hold its own state.
// Gained: a class can implement multiple interfaces.
