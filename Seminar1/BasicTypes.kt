package seminar_1

fun runBasicTypesExercise() {
    println("=== Exercise 3.1: Basic Types ===")

    val a = 9 / 4
    val b = 9.0 / 4
    val c = 9 % 4
    val d = 9 / 4.0
    val e = 2 + 3 * 5
    val f = (2 + 3) * 5

    println("a = $a, Type: ${a::class.simpleName}")
    println("b = $b, Type: ${b::class.simpleName}")
    println("c = $c, Type: ${c::class.simpleName}")
    println("d = $d, Type: ${d::class.simpleName}")
    println("e = $e, Type: ${e::class.simpleName}")
    println("f = $f, Type: ${f::class.simpleName}")
}
