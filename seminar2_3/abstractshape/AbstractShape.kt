package seminar_2_3.abstractshape

abstract class Shape {
    abstract fun area(): Double

    fun describe(): String =
        "This shape has an area of ${area()}"
}

class Circle(val radius: Double) : Shape() {
    override fun area(): Double =
        Math.PI * radius * radius
}

class Rectangle(val width: Double, val height: Double) : Shape() {
    override fun area(): Double =
        width * height
}

fun runAbstractShapeExercise() {
    println("=== Exercise 13.1 — Abstract Class ===")
    println(Circle(2.0).describe())
    println(Rectangle(3.0, 4.0).describe())
}
