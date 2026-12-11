package uz.ttpu.composemodifiers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.ttpu.composemodifiers.parta.PartADemos
import uz.ttpu.composemodifiers.partb.PartBDemos
import uz.ttpu.composemodifiers.partc.CounterScreen
import uz.ttpu.composemodifiers.partc.ActionButtonsRow
import uz.ttpu.composemodifiers.ui.theme.AppTheme

// AppTheme wraps the whole setContent, so every screen gets the same Material 3 theme (Q35).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("Part A", style = MaterialTheme.typography.headlineSmall)
                    PartADemos()
                    HorizontalDivider()
                    Text("Part B", style = MaterialTheme.typography.headlineSmall)
                    PartBDemos()
                    HorizontalDivider()
                    Text("Part C", style = MaterialTheme.typography.headlineSmall)
                    ActionButtonsRow()
                    CounterScreen()
                }
            }
        }
    }
}
