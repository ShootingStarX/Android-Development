package uz.ttpu.movieshelf.data.remote

data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

// Why suspend? Every data-source call is I/O (network, disk, database). I/O is slow and must
// never block the main (UI) thread, otherwise the app freezes or gets an ANR. A suspend function
// can wait for the result without blocking the thread that called it.
interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}
