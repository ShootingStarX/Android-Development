package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository

// Task 5 comment (written BEFORE Task 6):
// Right now GetMoviesUseCase (domain) depends on MovieRepositoryImpl, a class from the data layer:
// the import pointed from domain -> data. That contradicts the Dependency Rule, because source-code
// dependencies must point INWARD (data -> domain), never from an inner layer to an outer one.
// A change in the data layer could break business logic, and the use case could not be tested
// without the real data sources.
//
// Task 6 fix: the use case now depends on the MovieRepository interface owned by the domain,
// and MovieRepositoryImpl implements it (Dependency Inversion). Find in Files for
// "movieshelf.data" inside domain gives 0 results.
class GetMoviesUseCase(private val repository: MovieRepository) {

    // Business rule: best-rated first; ties sorted alphabetically by title.
    suspend operator fun invoke(): MoviesResult {
        val result = repository.getMovies()
        return result.copy(
            movies = result.movies.sortedWith(
                compareByDescending<Movie> { it.rating }
                    .thenBy { it.title }
            )
        )
    }
}
