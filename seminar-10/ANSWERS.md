# Seminar 10 — Jetpack Compose & Modifiers (Material 3 · Responsive Layout · State)

Task sheet: *Jetpack Compose & Modifiers — Practice Questions* (Lecture 9 — UI & UX), 42 questions.
Project: [`ComposeModifiers/`](ComposeModifiers): every code answer is a composable you can run (`MainActivity` shows them all on one scrolling screen).

| Part | Code |
|---|---|
| A (Q1–15, answers given, typed out) | [`parta/PartA.kt`](ComposeModifiers/app/src/main/java/uz/ttpu/composemodifiers/parta/PartA.kt) |
| B (Q16–30) | [`partb/PartB.kt`](ComposeModifiers/app/src/main/java/uz/ttpu/composemodifiers/partb/PartB.kt) |
| C (Q35, 36, 38, 40–42) | [`partc/PartC.kt`](ComposeModifiers/app/src/main/java/uz/ttpu/composemodifiers/partc/PartC.kt), [`ui/theme/Theme.kt`](ComposeModifiers/app/src/main/java/uz/ttpu/composemodifiers/ui/theme/Theme.kt) |

---

## Part B — Compose Modifier Practice

**Q16.** `Modifier.verticalScroll(rememberScrollState())`. The state object is a **`ScrollState`**, created and kept across recompositions with `rememberScrollState()`. It stores the current scroll position.
```kotlin
Column(modifier = Modifier.verticalScroll(rememberScrollState())) { /* settings rows */ }
```

**Q17.**
```kotlin
Row(modifier = Modifier.horizontalScroll(rememberScrollState())) { /* chips */ }
```

**Q18.** `Modifier.testTag("submit_button")`. In the UI test: `composeTestRule.onNodeWithTag("submit_button").performClick()`. The tag doesn't change when the visible text is translated.

**Q19.** The **decorative divider** should be invisible to screen readers: no `contentDescription` (or `contentDescription = null` for an image/icon), or `Modifier.clearAndSetSemantics { }`, so TalkBack skips it. The **warning icon** carries meaning, so it needs a real description, e.g. `contentDescription = "Warning"`. Otherwise a blind user hears only the error text and misses that it's a warning, or hears noise like "image" for things that mean nothing. Meaningful elements must be announced; decorative ones must stay silent.

**Q20.**
```kotlin
val animatedAlpha by animateFloatAsState(if (isVisible) 1f else 0f, label = "alpha")
Card(modifier = Modifier.graphicsLayer { alpha = animatedAlpha }) { ... }
```
The state is read inside the `graphicsLayer { }` lambda, which runs in the **draw phase**. When `animatedAlpha` changes, Compose only redraws the layer. It skips the composition and layout phases, so the composable body doesn't re-run on every animation frame.

**Q21.**
```kotlin
Modifier.graphicsLayer {
    rotationZ = angle
    scaleX = scaleFactor
    scaleY = scaleFactor
}
```
`rotate()` and `scale()` each add their own graphics layer. One `graphicsLayer` applies all transformations in **one layer**, with one transformation matrix, and reads the animated values in the draw phase. That means fewer layers and less work per frame.

**Q22.** `Modifier.zIndex(...)`. Higher z-index is drawn on top; by default the later sibling wins.
```kotlin
Card(modifier = Modifier.zIndex(if (isBeingDragged) 1f else 0f)) { ... }  // first card
Card { ... }                                                              // second card
```

**Q23.**
```kotlin
fun Modifier.dashedBorder(color: Color, strokeWidth: Dp): Modifier = this.drawBehind {
    drawRect(
        color = color,
        style = Stroke(width = strokeWidth.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)),
    )
}
```
**Not `@Composable`.** It reads no composition state (`remember`, `MaterialTheme`, CompositionLocals); it only builds a modifier chain. Compose's guidelines say a plain modifier factory should be a normal function, so it can be called anywhere, is cheaper and can be skipped. (When a modifier needs state, use `Modifier.composed {}` or, better, `Modifier.Node`.)

**Q24.** `Modifier.combinedClickable(onClick = ..., onLongClick = ...)`:
```kotlin
Icon(Icons.Default.LocationOn, "Location marker",
    modifier = Modifier.combinedClickable(
        onClick = { selectLocation() },
        onLongClick = { showContextMenu() },   // "Directions" / "Remove"
    ))
```

**Q25.** `size(100.dp)` is a **preferred** size: it still respects the parent's constraints, so in a 60dp-wide parent it gets **shrunk to 60dp**. `requiredSize(100.dp)` **ignores** incoming constraints and forces **100dp**; the child is centered on the space it got and overflows the parent.

**Q26.** Use **`contentPadding = PaddingValues(16.dp)`** on the `LazyColumn` instead of `Modifier.padding`. `Modifier.padding` shrinks the viewport itself, so items get clipped at the padded edge. `contentPadding` adds the space **inside** the scrollable content: it's there before the first and after the last item at rest, but while scrolling, items move through that area right up to the real edges of the list.

**Q27.** **`Modifier.matchParentSize()`** (only in `BoxScope`). The Box is first measured from its other children (the avatar). Then the glow is sized to exactly that size, so it never makes the Box bigger. `fillMaxSize()` instead **takes part** in measuring: it asks for all the space the parent of the Box offers, which can make the Box (and the glow) grow far beyond the avatar.

**Q28.** `weight()` is not a general `Modifier` function. It is declared on **`RowScope`** (and `ColumnScope`), and is only visible inside a `Row { }` content lambda. A plain function has no `RowScope` receiver. Minimal fix: make it a `@Composable` extension on `RowScope`:
```kotlin
@Composable
fun RowScope.myRow() { Text("A", Modifier.weight(1f)); Text("B", Modifier.weight(1f)) }
// Row { myRow() }
```

**Q29.**
```kotlin
Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    TextField(value = q, onValueChange = { q = it }, modifier = Modifier.fillMaxWidth(0.8f))
}
// or as one chain: Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).fillMaxWidth(0.8f)
```

**Q30.** Modifiers apply in order. `.background()` has already drawn a **square** cyan rectangle (it got no shape), and `.clip()` after it only clips what comes **later** (the content), not the fill already drawn. Fix:
```kotlin
Modifier.background(Color.Cyan, RoundedCornerShape(20.dp))
// or
Modifier.clip(RoundedCornerShape(20.dp)).background(Color.Cyan)
```

---

## Part C — Material 3, Responsive Layout & Compose Fundamentals

**Q31.** Material Design is a **design system**: a shared set of rules, tokens and components, not a single look. Its shared vocabulary is **color, typography, shape**, plus elevation, motion and components built on them. Following it gives you for free: **accessibility** (contrast, touch-target sizes), **consistency** with other Android apps users already know, ready-made **components**, **theming** in one place (change the theme, everything updates), dark theme and dynamic color.

**Q32.** **Dynamic color** ("Material You") builds the app's color scheme from the **user's wallpaper** (system colors) at runtime, so the app matches the device. It needs **Android 12, API 31 (`Build.VERSION_CODES.S`)** or higher. In `AppTheme`, `dynamicLightColorScheme(context)` / `dynamicDarkColorScheme(context)` are used on API 31+. On older versions it **falls back** to the app's own hand-defined `LightColors` / `DarkColors`.

**Q33.** **Material 2** had a small, hand-picked palette of **12 color roles**: primary, primary variant, secondary, secondary variant, background, surface, error, and on-primary, on-secondary, on-background, on-surface, on-error. **Material 3** starts from a few **key (source) colors**. From each one it **generates a tonal palette** (tones 0–100), and the many roles (`primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, `…Fixed`, surface container levels, etc.) are **picked from those tones automatically**. That's how it gets so many consistent colors, and how dynamic color works.

**Q34.** Material 2 had **3 shape categories** (small, medium, large). Material 3 has **5** (extra-small, small, medium, large, extra-large), plus none/full. Components were **re-mapped** to the new categories, so two components that had the same corner in M2 can differ in M3. For example: **Snackbar** is **extra-small** (4dp) in M3, while **Card** is **medium** (12dp). Also **Dialog** went to extra-large (28dp) and **FAB** to large (16dp).

**Q35.** (`ui/theme/Theme.kt`)
- `if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)`: the device is Android 12+, so it uses **dynamic** colors from the wallpaper (`dynamicLightColorScheme(context)`).
- `else`: it uses the app's own fixed **`LightColors`** scheme.
- The check is **necessary** because the dynamic color APIs don't exist below API 31; calling them would crash.
- `AppTheme { ... }` is placed at the **root**, inside `setContent { }` in `MainActivity`, so every screen below inherits it.

**Q36.** Only one high-emphasis (filled) button per screen:
- **Save** → `Button` (filled, high emphasis): the main action.
- **Preview** → `FilledTonalButton` (medium emphasis): useful but secondary.
- **Cancel** → `OutlinedButton` (lower emphasis): a dismissive action.

Now the eye goes straight to Save, and the row no longer has three equal buttons fighting for attention.

**Q37.**

| Width class | Range | Typical device |
|---|---|---|
| **Compact** | < 600dp | phone in portrait |
| **Medium** | 600dp – 839dp | tablet in portrait, unfolded foldable in portrait |
| **Expanded** | ≥ 840dp | tablet in landscape, desktop / large screen |

**Q38.** (`AdaptiveNavigation` in `PartC.kt`)
```kotlin
when (windowSizeClass.widthSizeClass) {
    WindowWidthSizeClass.Compact  -> Scaffold(bottomBar = { NavigationBar { ... } }) { content() }
    WindowWidthSizeClass.Medium   -> Row { NavigationRail { ... }; content() }
    else /* Expanded */           -> PermanentNavigationDrawer(drawerContent = { PermanentDrawerSheet { ... } }) { content() }
}
```

**Q39.**
1. **Hand-rolled `screenWidthDp > 600` checks** spread magic numbers across the app. They're inconsistent (one screen uses 600, another 640), ignore the **window** size (multi-window, split screen) and don't match the official design breakpoints. `WindowSizeClass` gives standard, tested breakpoints (Compact/Medium/Expanded) in one place.
2. **Checking only once at startup** fails on **foldables** (and with resizing or rotation): the window size changes **while the app is running** (fold/unfold). The size class must be recomputed and observed (`calculateWindowSizeClass(activity)` in composition), so the layout reacts every time the window changes.

**Q40.** `textView.text = "$count"` is the **imperative** mindset: you hold a widget and change it by hand. In Compose (**declarative**) you don't touch widgets. The UI is a **function of state**: you change the *state*, and Compose re-runs the composables that read it and redraws them.
```kotlin
var count by remember { mutableIntStateOf(0) }
Text("$count")
Button(onClick = { count++ }) { Text("Click") }
```

**Q41.** A composable function can run again at any time (**recomposition**). Without `remember`, `mutableStateOf(0)` is called again on every run and creates a **new** state starting at 0. **`remember { }` stores the object in the composition** the first time and gives back the **same** object on later recompositions, so the value survives. **Recomposition** means Compose re-runs only the composables that **read** a state that changed. In `Counter`, only the scope that reads `count` (the `Text`/button content showing it) re-runs; everything that doesn't read `count` is skipped.

**Q42.** (`CounterScreen` / `Counter` in `PartC.kt`)
```kotlin
@Composable
fun CounterScreen() {
    var count by remember { mutableIntStateOf(0) }
    Counter(count = count, onIncrement = { count++ })
}

@Composable
fun Counter(count: Int, onIncrement: () -> Unit) {
    Button(onClick = onIncrement) { Text("Clicked $count times") }
}
```
Benefit: `Counter` is now **stateless** (state goes down, events go up). The same count can be **shared** with other composables and controlled from outside, and `Counter` is easy to **reuse, preview and test**.
