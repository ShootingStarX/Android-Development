/*
 * Task 15 — tracing one heart tap through all layers (CleanFlow logs, removed afterwards).
 *
 * (1) Order of calls when one heart is tapped (what Logcat showed, filtered by "CleanFlow"):
 *     1. UI:           MovieItem heart IconButton onClick
 *     2. Presentation: MovieListViewModel.onFavoriteClick(id)
 *     3. Domain:       ToggleFavoriteUseCase.invoke(id)         (println -> tag System.out)
 *     4. Data:         MovieRepositoryImpl.toggleFavorite(id)
 *     5. Data source:  SharedPrefsMovieLocalDataSource.setFavorite(id, true/false)
 *     The answer (the new Boolean) then travels back out: 5 -> 4 -> 3 -> 2, and the ViewModel
 *     publishes a new state that the UI draws.
 *
 * (2) Source-code dependency arrows between the same five classes:
 *     MovieItem/MovieListScreen -> MovieListViewModel -> ToggleFavoriteUseCase -> MovieRepository (interface, domain)
 *     MovieRepositoryImpl -> MovieRepository (implements it)
 *     MovieRepositoryImpl -> MovieLocalDataSource <- SharedPrefsMovieLocalDataSource
 *     The arrow between the use case and the repository points the OPPOSITE way to the call:
 *     at run time the use case calls MovieRepositoryImpl (inward -> outward), but in the source
 *     code MovieRepositoryImpl depends on the domain's MovieRepository interface (outward -> inward).
 *     That is Dependency Inversion: the interface lives in the domain, so the flow of control can
 *     go out to the data layer while the dependency still points in.
 *
 * (3) Why the use case cannot call Log.d: the domain is a pure Kotlin module with no Android on its
 *     classpath, so android.util.Log does not even compile there (and it shouldn't: the domain must
 *     not depend on a framework). The clean way: declare `interface Logger { fun d(tag: String, msg: String) }`
 *     in the domain, pass it to the use case, and implement it in an outer layer (e.g. AndroidLogger
 *     that calls Log.d), wired in AppContainer. That is Dependency Inversion again.
 */
package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,   // Task 14
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private var favoritesOnly = false

    init { load() }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val isFavorite = toggleFavorite(movieId)
            val current = _state.value as? MovieListUiState.Success ?: return@launch
            val updated = current.movies
                .map { if (it.id == movieId) it.copy(isFavorite = isFavorite) else it }
                // In the Favorites view an un-favorited movie disappears immediately.
                .filter { !current.favoritesOnly || it.isFavorite }
            _state.value = current.copy(movies = updated)   // no network reload
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                val result = if (favoritesOnly) getFavoriteMovies() else getMovies()
                MovieListUiState.Success(result.movies, result.isFromCache, favoritesOnly)
            } catch (e: IOException) {
                MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }
}
