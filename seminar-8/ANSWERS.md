# Seminar 8 — Clean Architecture on Android (MovieShelf)

Task sheet: *Laboratory Work 9 — Clean Architecture on Android* (Lecture 9).
Project: [`MovieShelf/`](MovieShelf) — package `uz.ttpu.movieshelf`, Kotlin, Jetpack Compose, Material 3, min SDK 24.
Modules: `:app` (data, presentation, di) and `:domain` (pure Kotlin library).

```
uz.ttpu.movieshelf
├── data
│   ├── remote        MovieDto, MovieRemoteDataSource, FakeMovieRemoteDataSource
│   ├── local         MovieLocalDataSource, InMemoryMovieLocalDataSource, SharedPrefsMovieLocalDataSource
│   ├── mapper        MovieMappers.kt
│   └── repository    MovieRepositoryImpl
├── domain            (separate :domain module)
│   ├── model         Movie, MoviesResult
│   ├── repository    MovieRepository
│   └── usecase       GetMoviesUseCase, ToggleFavoriteUseCase, GetFavoriteMoviesUseCase
├── presentation
│   └── movies        MovieListViewModel, MovieListScreen
├── di                AppContainer
├── MovieShelfApp.kt
└── MainActivity.kt
```

## Part A — Layers and the Dependency Rule

**Task 1.** Project created with the four top-level packages `data`, `domain`, `presentation`, `di`.

**Task 2.** Why are all data-source functions `suspend`? Because they do I/O (network, disk). I/O is slow and must not block the main thread, or the UI freezes and Android shows an ANR. A `suspend` function waits for the result without blocking the calling thread. (Comment in `MovieRemoteDataSource.kt` and `MovieLocalDataSource.kt`.)

**Task 3.** `MovieDto.toDomain(isFavorite)` in `data/mapper/MovieMappers.kt` (`releaseYear → year`, `score → rating`). Find Usages on `Movie` showed it used only inside `data/mapper` at that point.
Why is the mapper in the data layer? The domain must not know about DTOs. A DTO mirrors the server's JSON, which is a data-layer detail. The data layer knows both types, so it does the conversion at the boundary.

**Task 4.** `MovieRepositoryImpl.getMovies()`: reads favorite ids from local (the source of truth for favorites), tries remote, saves to cache and returns `isFromCache = false`. On `IOException` it returns the cache with `isFromCache = true`, or rethrows if there is no cache. Only `IOException` is caught, so `CancellationException` is never swallowed. `toggleFavorite()` flips the stored flag and returns the new value.

**Task 5.** Comment above `GetMoviesUseCase`: before Task 6 the use case (domain) imported `MovieRepositoryImpl` (data). So the inner layer depended on an outer one. That breaks the Dependency Rule: source-code dependencies must point inward only.

**Task 6.** Refactor → Extract Interface → `MovieRepository` in `uz.ttpu.movieshelf.domain.repository`. `MovieRepositoryImpl : MovieRepository`, and both use cases now depend on the interface. Find in Files for `movieshelf.data` in `domain` gives **0 results**.

## Part B — Presentation and wiring

**Task 7.** `MovieListViewModel` with sealed `MovieListUiState` (Loading / Success / Error) and `StateFlow`. `onFavoriteClick` calls `ToggleFavoriteUseCase` and changes only that movie's `isFavorite` in the current Success state, with no network reload. Find in Files: **0** imports of `movieshelf.data` in `presentation`.

**Task 8.** `MovieListScreen` + `MovieItem`, with four `@Preview`s: Loading, Success, Success from cache (shows the "Offline — showing saved data" banner) and Error.

**Task 9.** `AppContainer` (composition root) + `MovieShelfApp` registered in the manifest (`android:name=".MovieShelfApp"`). The debug Switch "Fake network online" sits in `MainActivity` (the outermost layer).
- Run 1: spinner for about 0.8 s, then the list. The order starts Echoes of Khiva (9.0), Registan Rhapsody (8.4), The Silk Road Express (8.4); the tie at 8.4 is sorted by title.
- Run 2: heart a movie, switch OFF, Refresh. The list stays, the offline banner appears and the heart is still filled (favorites come from local).
- Run 3: with `isOnline = false` as the default there is no cache yet, so the Error screen shows. Switch ON → Retry → the list loads.

## Part C — Proving that the architecture works

**Task 10.** The domain is now its own pure Kotlin module `:domain` (`java-library` + `kotlin-jvm`), and `app` has `implementation(project(":domain"))`. The domain classes compiled with no changes. Experiment: `import android.util.Log` in `GetMoviesUseCase` turns red (no Android on the classpath). An import of any `uz.ttpu.movieshelf.data.*` class also turns red (`:domain` doesn't depend on `:app`). Both were removed afterwards.

**Task 11.** New `SharedPrefsMovieLocalDataSource`: favorites are stored as a `Set<String>` under key `"favorites"`, copied with `toMutableSet()` before changing and saved with `putStringSet(...).apply()`. `AppContainer(context)` uses it and is created in `MovieShelfApp.onCreate()` with `applicationContext`. Favorites survive Stop → Run. Device Explorer → `data/data/uz.ttpu.movieshelf/shared_prefs/movieshelf.xml` shows something like:
```xml
<map>
    <set name="favorites">
        <string>6</string>
        <string>3</string>
    </set>
</map>
```
**Changed files:** `SharedPrefsMovieLocalDataSource.kt` (new, data), `AppContainer.kt` (di) and `MovieShelfApp.kt`. **Nothing in domain or presentation.**

**Task 12.** `GetMoviesUseCaseTest` with `FakeMovieRepository`:
- `movies_are_sorted_by_rating_desc_then_title`: B (8.0), A (8.0), C (9.1) → C, A, B
- `is_from_cache_flag_is_passed_through`

Both run on the JVM in well under a second. With the `.thenBy { it.title }` tie-break removed, the sorting test fails (it gets C, B, A). Then the tie-break was restored.

**Task 13.** `MovieRepositoryImplTest` with `FakeRemote`:
- `online_returns_fresh_data_with_favorite_flags`
- `offline_after_a_successful_load_returns_cache`
- `offline_with_empty_cache_throws` (`@Test(expected = IOException::class)`)
- `toggle_returns_new_state`

Breaking it on purpose (`isFromCache = false` in the catch branch) makes `offline_after_a_successful_load_returns_cache` fail. Then it was reverted.

**Task 14.** "Favorites only" filter:

| Layer | Added | Modified |
|---|---|---|
| domain | `GetFavoriteMoviesUseCase.kt` | — |
| presentation | — | `MovieListViewModel.kt` (`favoritesOnly`, `onFavoritesOnlyChange`), `MovieListScreen.kt` (FilterChip) |
| di | — | `AppContainer.kt`, `MainActivity.kt` (factory) |
| tests | — | `GetMoviesUseCaseTest.kt` (new test for the favorites use case) |
| **data** | **0** | **0** |

**The data layer needed no change at all.** (In Task 11 it was the opposite: only data/di changed.) The tests from Tasks 12 and 13 passed with no edits. Heart two movies → Favorites only → exactly two remain; un-heart one and it disappears immediately.

**Task 15.** The five `CleanFlow` logs (UI → ViewModel → use case (`println`, tag `System.out`) → repository → SharedPrefs data source) appeared in this order. The analysis (call order, dependency arrows, why the domain can't use `Log.d` and the `Logger` interface solution) is the comment block at the top of [`MovieListViewModel.kt`](MovieShelf/app/src/main/java/uz/ttpu/movieshelf/presentation/movies/MovieListViewModel.kt). All the logs were removed afterwards.

## Tests
```
./gradlew :app:testDebugUnitTest
```
7 tests: 3 use-case tests + 4 repository tests, all green.
