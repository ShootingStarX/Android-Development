package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.MoviesResult

// Task 14: reuses GetMoviesUseCase (keeps its sorting rule), does not touch the repository.
class GetFavoriteMoviesUseCase(private val getMovies: GetMoviesUseCase) {
    suspend operator fun invoke(): MoviesResult {
        val result = getMovies()
        return result.copy(movies = result.movies.filter { it.isFavorite })
    }
}
