package seminar_2_3

open class Vehicle(val make: String, val model: String) {
    open fun honk(): String = "Beep!"
}

class Car(
    make: String,
    model: String,
    val numberOfDoors: Int
) : Vehicle(make, model) {
    override fun honk(): String = "Honk honk!"
}

fun runVehicleExercise() {
    val car = Car("Chevrolet", "Cobalt", 4)

    println("${car.make} ${car.model}: ${car.honk()}")
    println("Doors: ${car.numberOfDoors}")
}