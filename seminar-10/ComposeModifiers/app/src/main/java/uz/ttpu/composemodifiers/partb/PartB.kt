package uz.ttpu.composemodifiers.partb

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

// Q16 — vertical scrolling needs a remembered ScrollState
@Composable
fun Q16SettingsList() {
    Column(
        modifier = Modifier
            .height(150.dp)
            .verticalScroll(rememberScrollState())
    ) {
        repeat(20) { Text("Setting row #$it", Modifier.padding(8.dp)) }
    }
}

// Q17 — horizontally scrollable chip row
@Composable
fun Q17ChipRow() {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("All", "Electronics", "Books", "Clothes", "Toys", "Sports", "Garden").forEach {
            AssistChip(onClick = {}, label = { Text(it) })
        }
    }
}

// Q18 — stable id for UI tests; found later with composeTestRule.onNodeWithTag("submit_button")
@Composable
fun Q18SubmitButton(onSubmit: () -> Unit = {}) {
    Button(onClick = onSubmit, modifier = Modifier.testTag("submit_button")) { Text("Submit") }
}

// Q19 — decorative divider is hidden from TalkBack; the meaningful icon gets a description
@Composable
fun Q19Accessibility() {
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.LightGray)
                .clearAndSetSemantics { }   // purely decorative: nothing to announce
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = "Warning")
            Text("Password is too short")
        }
    }
}

// Q20 — alpha is read inside graphicsLayer { } = in the DRAW phase, not in the composable body
@Composable
fun Q20FadingCard(isVisible: Boolean) {
    val animatedAlpha by animateFloatAsState(targetValue = if (isVisible) 1f else 0f, label = "alpha")
    Card(modifier = Modifier.graphicsLayer { alpha = animatedAlpha }) {
        Text("I fade in and out", Modifier.padding(16.dp))
    }
}

// Q21 — rotation + scale in ONE graphicsLayer
@Composable
fun Q21Spinner() {
    val transition = rememberInfiniteTransition(label = "spinner")
    val angle by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "angle",
    )
    val scaleFactor by transition.animateFloat(
        initialValue = 0.9f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "scale",
    )
    Box(
        modifier = Modifier
            .size(32.dp)
            .graphicsLayer {
                rotationZ = angle
                scaleX = scaleFactor
                scaleY = scaleFactor
            }
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
    )
}

// Q22 — zIndex decides which sibling in a Box is drawn on top
@Composable
fun Q22OverlappingCards(isBeingDragged: Boolean) {
    Box(Modifier.height(90.dp)) {
        Card(
            modifier = Modifier
                .zIndex(if (isBeingDragged) 1f else 0f)
                .size(120.dp, 70.dp)
        ) { Text("First", Modifier.padding(8.dp)) }
        Card(
            modifier = Modifier
                .offset(x = 40.dp, y = 20.dp)
                .size(120.dp, 70.dp)
        ) { Text("Second", Modifier.padding(8.dp)) }
    }
}

// Q23 — reusable modifier extension; NOT @Composable (it reads no composition state,
// it only builds a modifier chain, so it can be called anywhere, even outside composition)
fun Modifier.dashedBorder(color: Color, strokeWidth: Dp): Modifier = this.drawBehind {
    val stroke = Stroke(
        width = strokeWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
    )
    drawRect(color = color, style = stroke)
}

// Q24 — one composable, two gestures
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Q24MarkerPin(onSelect: () -> Unit = {}, onShowMenu: () -> Unit = {}) {
    Icon(
        imageVector = Icons.Default.LocationOn,
        contentDescription = "Location marker",
        modifier = Modifier
            .size(40.dp)
            .combinedClickable(
                onClick = onSelect,          // normal tap: select location
                onLongClick = onShowMenu,    // long-press: "Directions" / "Remove" menu
            ),
    )
}

// Q25 — size() respects the parent's 60dp constraint; requiredSize() ignores it
@Composable
fun Q25RequiredSize() {
    Row {
        Box(Modifier.width(60.dp)) {
            Box(Modifier.size(100.dp).background(Color.Cyan))          // ends up 60dp wide
        }
        Box(Modifier.width(60.dp)) {
            Box(Modifier.requiredSize(100.dp).background(Color.Magenta)) // really 100dp, overflows
        }
    }
}

// Q26 — contentPadding instead of Modifier.padding on a LazyColumn
@Composable
fun Q26Chat(messages: List<String> = List(15) { "Message $it" }) {
    LazyColumn(
        modifier = Modifier.heightIn(max = 200.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(messages) { Text(it) }
    }
}

// Q27 — matchParentSize(): the glow matches the avatar but does not affect the Box's size
@Composable
fun Q27GlowAvatar() {
    Box {
        Box(
            Modifier
                .matchParentSize()
                .background(Color(0x556750A4), CircleShape)
        )
        Box(
            Modifier
                .padding(8.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
        )
    }
}

// Q28 — weight() only exists on RowScope, so the helper must be a RowScope extension
@Composable
fun RowScope.myRow() {
    Text("A", Modifier.weight(1f))
    Text("B", Modifier.weight(1f))
}

@Composable
fun Q28Usage() {
    Row(Modifier.fillMaxWidth()) { myRow() }
}

// Q29 — 80% of the width, centered
@Composable
fun Q29SearchBar() {
    var query by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search") },
            modifier = Modifier.fillMaxWidth(0.8f),
        )
    }
}

// Q30 — the shape must be applied before/with the fill
@Composable
fun Q30RoundedCyan() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Option 1: one call
        Box(Modifier.size(80.dp).background(Color.Cyan, RoundedCornerShape(20.dp)))
        // Option 2: clip BEFORE background
        Box(Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(Color.Cyan))
    }
}

@Composable
fun PartBDemos() {
    var visible by remember { mutableStateOf(true) }
    var dragging by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Q16SettingsList(); Q17ChipRow(); Q18SubmitButton(); Q19Accessibility()
        Button(onClick = { visible = !visible }) { Text("Toggle fade (Q20)") }
        Q20FadingCard(visible); Q21Spinner()
        Button(onClick = { dragging = !dragging }) { Text("Toggle drag (Q22)") }
        Q22OverlappingCards(dragging)
        Box(Modifier.size(120.dp, 40.dp).dashedBorder(Color.Red, 2.dp))   // Q23
        Q24MarkerPin(); Q25RequiredSize(); Q26Chat(); Q27GlowAvatar(); Q28Usage(); Q29SearchBar(); Q30RoundedCyan()
    }
}
