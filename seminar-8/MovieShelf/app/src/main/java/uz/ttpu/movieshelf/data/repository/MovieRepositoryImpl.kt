package uz.ttpu.movieshelf.data.repository

import uz.ttpu.movieshelf.data.local.MovieLocalDataSource
import uz.ttpu.movieshelf.data.mapper.toDomain
import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import java.io.IOException

class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : MovieRepository {

    // Conflict rule: fresh remote data wins; if the network fails, the cache is the fallback.
    override suspend fun getMovies(): MoviesResult {
        // Local storage is the source of truth for favorites.
        val favoriteIds = local.getFavoriteIds()
        return try {
            val fresh = remote.fetchMovies()
            local.saveMovies(fresh)
            MoviesResult(fresh.toDomain(favoriteIds), isFromCache = false)
        } catch (e: IOException) {
            // Only IOException is caught: CancellationException must keep propagating.
            val cached = local.getCachedMovies() ?: throw e
            MoviesResult(cached.toDomain(favoriteIds), isFromCache = true)
        }
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val newValue = movieId !in local.getFavoriteIds()
        local.setFavorite(movieId, newValue)
        return newValue
    }

    // No DTO leaves the data layer.
    private fun List<MovieDto>.toDomain(favoriteIds: Set<Int>) =
        map { it.toDomain(isFavorite = it.id in favoriteIds) }
}
