package uz.ttpu.composemodifiers.partc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// Q36 — one filled (primary) action, medium emphasis for the secondary, low for Cancel
@Composable
fun ActionButtonsRow(onSave: () -> Unit = {}, onPreview: () -> Unit = {}, onCancel: () -> Unit = {}) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onCancel) { Text("Cancel") }        // low emphasis
        FilledTonalButton(onClick = onPreview) { Text("Preview") }  // medium emphasis
        Button(onClick = onSave) { Text("Save") }                   // high emphasis, the ONE filled button
    }
}

// Q38 — one screen, three navigation UIs, chosen by width size class
private data class Dest(val label: String, val icon: ImageVector)
private val destinations = listOf(
    Dest("Home", Icons.Default.Home),
    Dest("Profile", Icons.Default.Person),
    Dest("Settings", Icons.Default.Settings),
)

@Composable
fun AdaptiveNavigation(windowSizeClass: WindowSizeClass, content: @Composable () -> Unit) {
    var selected by remember { mutableIntStateOf(0) }
    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> Scaffold(
            bottomBar = {
                NavigationBar {
                    destinations.forEachIndexed { i, d ->
                        NavigationBarItem(
                            selected = selected == i, onClick = { selected = i },
                            icon = { Icon(d.icon, contentDescription = d.label) }, label = { Text(d.label) },
                        )
                    }
                }
            }
        ) { innerPadding -> Box(Modifier.padding(innerPadding)) { content() } }

        WindowWidthSizeClass.Medium -> Row(Modifier.fillMaxSize()) {
            NavigationRail {
                destinations.forEachIndexed { i, d ->
                    NavigationRailItem(
                        selected = selected == i, onClick = { selected = i },
                        icon = { Icon(d.icon, contentDescription = d.label) }, label = { Text(d.label) },
                    )
                }
            }
            content()
        }

        else /* Expanded */ -> PermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet {
                    destinations.forEachIndexed { i, d ->
                        NavigationDrawerItem(
                            selected = selected == i, onClick = { selected = i },
                            icon = { Icon(d.icon, contentDescription = null) }, label = { Text(d.label) },
                        )
                    }
                }
            }
        ) { content() }
    }
}

// Q40 — declarative: describe the UI for the current state, don't mutate a view
@Composable
fun ClickCounter() {
    var count by remember { mutableIntStateOf(0) }
    Column {
        Text("$count")                                  // UI = f(state)
        Button(onClick = { count++ }) { Text("Click") } // change the state, Compose redraws
    }
}

// Q42 — state hoisting
@Composable
fun CounterScreen() {
    var count by remember { mutableIntStateOf(0) }   // state lives in the caller
    Column {
        Text("Total clicks shown elsewhere: $count")   // another composable can read the same value
        Counter(count = count, onIncrement = { count++ })
    }
}

@Composable
fun Counter(count: Int, onIncrement: () -> Unit) {   // stateless: count down, event up
    Button(onClick = onIncrement) { Text("Clicked $count times") }
}
