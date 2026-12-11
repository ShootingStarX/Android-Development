package uz.ttpu.movieshelf.domain.repository

import uz.ttpu.movieshelf.domain.model.MoviesResult

// Task 6: the interface "C" from the lecture. It is OWNED by the domain layer,
// and the data layer (MovieRepositoryImpl) implements it.
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}
