# Seminar 7 — Architectural Design Patterns (MVC, MVP, MVVM, MVI)

Task sheet: *Practice-6 — Architectural Design Patterns* (Lecture 10).
Android Studio project: [`WeatherPatterns/`](WeatherPatterns) — package `uz.ttpu.weatherpatterns`, Kotlin, Jetpack Compose, Material 3, min SDK 24.

- Theory questions: 1, 2, 5, 7, 10, 12, 15
- Hands-on questions: 3, 4, 6, 8, 9, 11, 13, 14 (code in the project, explanations below)

---

# Theory

## Part 1 — Why architecture

### Question 1 — What a proper architecture gives you
Looking at this 600-line MainActivity.kt, it's clear why having no structure hurts the project:

Simplicity (KISS): The code loses simplicity because everything is jammed into one giant class. When one file handles UI logic, form validation, JSON parsing, SharedPreferences, and network calls, it becomes really hard to read and track down simple bugs.

Testability: You can't write simple unit tests for this class. Because parsing and validation are tied directly to an Android Activity, you can't test them on a local JVM without spinning up an Android emulator or complex test framework.

Low-cost maintenance: Making a small change in one place (like switching SharedPreferences to DataStore or updating a network endpoint) can easily break form validation or UI rendering. High coupling means higher risk every time you touch the code.

First piece to move out: I would move out the network calling and JSON parsing logic first. This stuff doesn't depend on the Android UI lifecycle at all. Moving it into a repository/data layer immediately makes it easy to unit test and cleans up a huge chunk of MainActivity.


### Question 2 — Starting from nothing
Here is a simple plan my classmate can follow:

Step 1 (First Step): Extract all data-related stuff (API, local DB, shared prefs) out of Activities and move them into a dedicated Data/Repository layer with clear interfaces.

Step 2: Move business logic (like form validation or data transformations) into separate pure Kotlin classes.

Step 3: Pick one small, simple screen to refactor using a pattern like MVVM to test the waters and get comfortable.

Step 4: Write unit tests for the extracted Repository and ViewModel to make sure everything works without needing an emulator.

Step 5: Refactor other parts of the app slowly, screen by screen.

Why "use MVVM everywhere" isn't good advice: Not every screen needs the overhead of MVVM. A static "About Us" screen doesn't need ViewModels or state management—it would just add useless boilerplate. On the flip side, a complex, real-time screen like chat might be better off with MVI. One pattern doesn't fit every problem.


## Part 3 — MVC

### Question 5 — MVC roles and the missing Controller
Role Assignments:

The Weather data class: Model

WeatherRepository: Model

The composable WeatherScreen: View

An onClick lambda in MainActivity that calls repository and updates a TextView: Controller & View (both at once)

FakeWeatherApi: Model

WeatherController: Controller

Analysis of Piece 4: Piece 4 acts as both the Controller (handling click events and calling data) and the View (directly modifying the UI text). Combining these bloats the Activity and makes it almost impossible to unit test the button logic separately from the Android UI components.

Sentence completion:

The Model has no knowledge of the View.


## Part 4 — MVP

### Question 7 — MVP rules: find the violations
- Line (A) violation: Breaks Rule 1 (The View cannot access the Model). The Activity directly calls repository.getWeather().
- Line (B) violation: Breaks Rule 3 (The View is dumb and passive). The Activity is making decisions about what text to render based on result.isSuccess.
- Lines (C) and (D) issues: Passing WeatherActivity directly into WeatherPresenter couples the presenter to the Android framework. Because WeatherPresenter holds a reference to an Activity and accesses statusLabel directly, you can't run standard JUnit unit tests on it on your computer.
- Rule respected by (C) and (D): Respects Rule 2 (One-to-one relationship between Presenter and View).
Rewritten Presenter constructor: To fix this, the Presenter should depend on an interface instead of the Activity concrete class:


```kotlin
interface WeatherViewContract {
    fun showLoading()
    fun showStatus(text: String)
}

class WeatherPresenter(private val view: WeatherViewContract) {
    // ...
}
```

## Part 5 — MVVM

### Question 10 — MVVM: where does each class live?
Package distribution:

- data/api: WeatherApi, FakeWeatherApi
- data/model: Weather
- data/repository: WeatherRepository
- presentation/viewmodel: WeatherViewModel, WeatherUiState
- presentation/view: WeatherScreen, MvvmActivity
- di: WeatherModule
(a) Why ViewModel must not hold View references: Activities get destroyed and recreated during screen rotations. If a ViewModel holds a reference to an Activity or composable, it leaks memory because the ViewModel stays alive in memory longer than the destroyed Activity. Instead of holding references, the ViewModel exposes state streams (like StateFlow) for the View to observe.

(b) Testing benefit: Because the ViewModel is completely decoupled from UI views, you can write a clean JVM unit test for WeatherViewModel.onCitySelected("Tashkent") and assert that uiState.value changes correctly from Loading to Success, without spinning up any UI or Android framework code.


## Part 6 — MVI

### Question 12 — MVI principles: spot the violations
- Spot (1): Breaks Immutability. State parameters are mutable variables (var) that get modified directly instead of emitting a brand-new immutable state object.
- Spot (2): Breaks Unidirectional Data Flow / Intent usage. The ViewModel exposes separate methods for every user action (onSpinnerChanged, load) rather than receiving standardized Intent objects through a single entry point.
- Spot (3): Breaks Immutability. WeatherState uses var variables inside a data class, allowing direct mutation.
- Spot (4): Breaks Separation of Concerns. The Activity UI layer is reaching in and mutating ViewModel state (viewModel.isLoading = true) directly.
Clean Declarations:

```kotlin
// 1. Immutable State
data class WeatherState(
    val isLoading: Boolean = false,
    val weather: Weather? = null,
    val error: String? = null
)

// 2. Intent Types
sealed interface WeatherIntent {
    data class SelectCity(val city: String) : WeatherIntent
    data object DismissError : WeatherIntent
}

// 3. ViewModel public interface
class WeatherMviViewModel : ViewModel() {
    fun onIntent(intent: WeatherIntent) {
        // body omitted
    }
}
```

## Part 7 — Compare and choose

### Question 15 — Choose a pattern
About screen (two static texts):

- Choice: No pattern, just a direct Composable/View.
- Reasoning: As mentioned in the lecture, simple screens don't need heavy pattern overhead.
- Cost: Slight structural inconsistency with other complex screens in the app.
Chat screen (messages, typing indicator, connection status changing together):

- Choice: MVI pattern.
- Reasoning: Having a single immutable state updated through intents prevents weird state bugs when multiple asynchronous events (typing status, new messages, reconnecting) hit the screen at the same time.
- Cost: More boilerplate code required to set up intents and state copy methods.
5-year-old legacy app (40 Activities, 2 developers, 1 month release deadline):

- Choice: No overall pattern refactoring right now—just isolate the Data Layer first.
- Reasoning:Rewriting presentation logic across 40 Activities under tight deadlines is way too risky. Incremental improvement starting at the data layer is safer.
- Cost: Technical debt remains in the existing Activities for a bit longer.
Can situations (1) and (2) live in the same app with different structures? Yes, absolutely. The lecture explicitly states that "even inside one complex project, each module can have its own structure" depending on what that specific module needs to do.

---

# Hands-on

### Question 3 — Project and the shared data layer
- Project created as **WeatherPatterns**, package `uz.ttpu.weatherpatterns`, Empty Activity (Compose), min SDK 24.
- `data/model/Weather.kt`, `data/api/WeatherApi.kt`, `data/api/FakeWeatherApi.kt` added as given.
- [`WeatherRepository`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/data/repository/WeatherRepository.kt) uses `try/catch (IllegalArgumentException)`, **not** `runCatching {}`, because `runCatching` also catches `CancellationException` and would break coroutine cancellation.
- [`WeatherRepositoryTest`](WeatherPatterns/app/src/test/java/uz/ttpu/weatherpatterns/data/repository/WeatherRepositoryTest.kt): `known_city_returns_success` (Tashkent → success, 24 °C) and `unknown_city_returns_failure` (Atlantis → failure). Both pass as local JVM tests.

### Question 4 — Shared screen, module and launcher
- Packages created as in the package map (`data`, `di`, `ui`, `mvc`, `mvp`, `mvvm`, `mvi`).
- Four Activities (`MvcActivity`, `MvpActivity`, `MvvmActivity`, `MviActivity`) are registered in [`AndroidManifest.xml`](WeatherPatterns/app/src/main/AndroidManifest.xml) as four `<activity>` entries next to `MainActivity`.
- `di/WeatherModule` holds the single shared `WeatherRepository(FakeWeatherApi(latencyMs = 3_000))`. `ui/WeatherScreen` is the shared status line + four city buttons.
- `MainActivity` is a launcher with four buttons (MVC / MVP / MVVM / MVI). Each opens its own screen; Back returns to the launcher.

### Question 6 — MVC with a separate Controller
- [`WeatherController`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/mvc/controller/WeatherController.kt): `model.startLoading()` → `view.render()` → `model.load(city)` → `view.render()`.
- [`MvcActivity.render()`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/mvc/view/MvcActivity.kt) **reads the Model directly** (`isLoading`, `error`, `weather`) and sets the status: `Loading…` → `Tashkent: 24°C, Sunny` / `Samarkand: 21°C, Cloudy` / `Bukhara: 27°C, Windy`; Atlantis → `Error: No forecast for Atlantis`.
- Comment above `render()`: it takes no parameters because in MVC the View may look at the Model itself; the Controller only says "the Model changed". If the Controller passed the `Weather` in, the View would stop reading the Model and the Controller would decide what to show, which is MVP, not MVC.

### Question 8 — MVP with a testable Presenter
- [`WeatherPresenter`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/mvp/presenter/WeatherPresenter.kt): `view.showLoading()`, then `scope.launch { repository.getWeather(city) }` → `showWeather(...)` or `showError(message)`. It knows the View only through `WeatherContract.View`, so it has no Android imports.
- [`WeatherPresenterTest`](WeatherPatterns/app/src/test/java/uz/ttpu/weatherpatterns/mvp/presenter/WeatherPresenterTest.kt) with `FakeView`:
  - `known_city_shows_loading_then_weather` → `[loading, weather:Tashkent]`
  - `unknown_city_shows_loading_then_error` → `[loading, error:No forecast for Atlantis]`
  - `two_requests_in_a_row_show_two_loading_events` → `[loading, weather:Tashkent, loading, weather:Bukhara]`

### Question 9 — The Presenter that outlives its View
**(1)–(2) Before the fix** (tap Bukhara, rotate within 3 s, Logcat `tag:MVP`). Expected log (hash codes differ on every run):
```
onCreate   activity=111111111   <- first Activity
onDestroy  activity=111111111   <- rotation destroys it
onCreate   activity=222222222   <- new Activity + new Presenter
showWeather called on activity=111111111   <- result goes to the OLD, destroyed Activity
```
The old Presenter's coroutine keeps running after the rotation and calls `showWeather` on the destroyed Activity (a memory leak: the destroyed Activity can't be garbage-collected until the coroutine ends).

**(3) Fix:** `WeatherPresenter.destroy()` calls `scope.cancel()`, and `MvpActivity.onDestroy()` calls `presenter.destroy()`. After the fix the log shows `onCreate` (old) → `onDestroy` (old) → `onCreate` (new), and **no** `showWeather` line, because the request was cancelled together with the old Presenter.

**(4) Screen after rotation:** the status line shows **"Pick a city"**. The new Activity has a new Presenter and a fresh `status`, and the old request was lost (before the fix it went to the dead Activity; after the fix it was cancelled). To survive rotation, the state (and the request in flight) must live **outside the Activity**, in an object that survives configuration changes, such as a Jetpack **ViewModel** (Question 11).

### Question 11 — MVVM with a ViewModel and StateFlow
- Dependencies added: `androidx.lifecycle:lifecycle-viewmodel-compose` and `androidx.lifecycle:lifecycle-runtime-compose` (see `gradle/libs.versions.toml`).
- [`WeatherViewModel`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/mvvm/viewmodel/WeatherViewModel.kt): publishes `Loading`, then in `viewModelScope.launch` publishes `Success(weather)` or `Error(message)`.
- `WeatherModule.weatherViewModelFactory` added; `toStatusText()` has one branch per state (`Idle` → "Pick a city", `Loading` → "Loading…", `Success` → "Tashkent: 24°C, Sunny", `Error` → "Error: …").
- **Rotation experiment:** after rotating, the screen still shows "Loading…" and then **"Bukhara: 27°C, Windy"**. The request was **not lost**: the ViewModel survived the rotation and `viewModelScope` kept the coroutine running. The new Activity got the same ViewModel from `by viewModels` and just started collecting its `uiState` again.

### Question 13 — MVI: one state, immutable updates, intents
- [`WeatherMviViewModel`](WeatherPatterns/app/src/main/java/uz/ttpu/weatherpatterns/mvi/viewmodel/WeatherMviViewModel.kt): every change goes through `_state.update { it.copy(...) }`, so each change is a **new** immutable `WeatherState`. `DismissError` → `copy(error = null)`.
- `WeatherModule.weatherMviViewModelFactory` added (same shape as the MVVM factory).
- `WeatherState.toStatusText()` checks **`isLoading` first**: while a new city loads, the state still holds the *old* weather, so checking `weather` first would show the old city instead of "Loading…".
- [`WeatherMviViewModelTest`](WeatherPatterns/app/src/test/java/uz/ttpu/weatherpatterns/mvi/viewmodel/WeatherMviViewModelTest.kt) (`kotlinx-coroutines-test`, `Dispatchers.setMain(UnconfinedTestDispatcher())`):
  - `selecting_a_known_city_ends_with_weather_and_no_loading`
  - `selecting_an_unknown_city_ends_with_error`
  - `dismissing_the_error_clears_it_and_keeps_the_old_weather`

### Question 14 — What does each pattern depend on?
Find in Files on each package for `import android.` and `import androidx.`:

| Pattern | (1) Class holding the logic | (2) `import android.` | (3) `import androidx.` | (4) View holds a reference to | (5) Survives rotation |
|---|---|---|---|---|---|
| MVC | `WeatherController` (+ `WeatherModel`) | Only in `MvcActivity` (view). Controller/Model: **no** | Only in `MvcActivity`. Controller/Model: **no** | Controller | Nothing: Model and Controller are created by the Activity |
| MVP | `WeatherPresenter` | Only in `MvpActivity` (`android.os.Bundle`, `android.util.Log`). Presenter: **no** | Only in `MvpActivity`. Presenter: **no** | Presenter | Nothing: new Presenter; old request is cancelled (after Q9 fix) |
| MVVM | `WeatherViewModel` | Only in `MvvmActivity`. ViewModel: **no** | **Yes**: ViewModel imports `androidx.lifecycle.ViewModel` / `viewModelScope` | ViewModel | ViewModel, its `StateFlow` state and the request in flight |
| MVI | `WeatherMviViewModel` | Only in `MviActivity`. ViewModel: **no** | **Yes**: `androidx.lifecycle.ViewModel` / `viewModelScope` | ViewModel | ViewModel, its single `WeatherState` and the request in flight |

Which tests run on the computer:
- **MVC:** `WeatherController` takes a `CoroutineScope` and a `WeatherView` interface, so it can be tested with a fake View and `Dispatchers.Unconfined`, **no extra test library**.
- **MVP:** `WeatherPresenterTest` runs with only JUnit, `FakeView` and `CoroutineScope(Dispatchers.Unconfined)`, **no extra test library**.
- **MVVM:** `viewModelScope` uses `Dispatchers.Main`, which doesn't exist in a local test, so it **needs `kotlinx-coroutines-test`** (`Dispatchers.setMain`).
- **MVI:** same as MVVM, **needs `kotlinx-coroutines-test`**; the tests then just compare `state.value` objects.

---

## Running the tests
In Android Studio: right-click `app/src/test` → **Run 'Tests in …'**, or from a terminal:
```
./gradlew testDebugUnitTest
```
8 tests: 2 repository, 3 presenter, 3 MVI ViewModel.
