package uz.ttpu.composemodifiers.parta

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import uz.ttpu.composemodifiers.R

// Part A (Q1–15): the given answers, typed out and run.

@Composable
fun Q1PaddingOutsideBackground() {
    Text(text = "Hi", modifier = Modifier.padding(16.dp).background(Color.Yellow))
}

@Composable
fun Q2BackgroundOutsidePadding() {
    Text(text = "Hi", modifier = Modifier.background(Color.Yellow).padding(16.dp))
}

@Composable
fun Q3TapTargets(onIconClick: () -> Unit = {}) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        // Bigger tap target: clickable is outer, applied to the full (larger) area
        Box(modifier = Modifier.clickable { onIconClick() }.padding(12.dp).size(24.dp).background(Color.Gray))
        // Smaller tap target: padding runs first, clickable only gets the shrunken inner area
        Box(modifier = Modifier.padding(12.dp).clickable { onIconClick() }.size(24.dp).background(Color.Gray))
    }
}

@Composable
fun Q4FullWidthButton(onContinueClick: () -> Unit = {}) {
    Button(onClick = { onContinueClick() }, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
}

@Composable
fun Q5StatusSquare() {
    Box(modifier = Modifier.size(12.dp).background(Color.Green))
}

@Composable
fun Q6Padding() {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { Text("card content") }
}

@Composable
fun Q7RoundedCard() {
    Column(
        modifier = Modifier
            .background(color = Color(0xFFEADDFF), shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) { Text("card content") }
}

@Composable
fun Q8BorderedCard() {
    Column(
        modifier = Modifier
            .border(width = 1.dp, color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp))
            .background(color = Color(0xFFEADDFF), shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) { Text("card content") }
}

@Composable
fun Q9Tooltip() {
    Box(modifier = Modifier.offset(x = 4.dp, y = 2.dp)) { Text("tooltip") }
}

@Composable
fun Q10WeightedRow() {
    var isEnabled by remember { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Enable notifications", modifier = Modifier.weight(2f))
        Switch(checked = isEnabled, onCheckedChange = { isEnabled = it }, modifier = Modifier.weight(1f))
    }
}

@Composable
fun Q11CenteredLogo() {
    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun UserAvatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.LightGray)
    ) {
        Text(text = name.first().toString(), modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
fun Q12AvatarCaller() {
    UserAvatar(name = "Mukhammadamin", modifier = Modifier.padding(8.dp))
}

@Composable
fun Q13WrapContent() {
    Box(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        Text(text = "Loading…", modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center))
    }
}

@Composable
fun Q14WideImage() {
    Image(
        painter = painterResource(R.drawable.product_photo),
        contentDescription = "Product photo",
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
        contentScale = ContentScale.Crop,
    )
}

@Composable
fun Q15RingAvatar() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .background(Color.LightGray),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "M", color = Color.White)
    }
}

@Composable
fun PartADemos() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Q1PaddingOutsideBackground(); Q2BackgroundOutsidePadding(); Q3TapTargets(); Q4FullWidthButton()
        Q5StatusSquare(); Q6Padding(); Q7RoundedCard(); Q8BorderedCard(); Q9Tooltip(); Q10WeightedRow()
        Q11CenteredLogo(); Q12AvatarCaller(); Q13WrapContent(); Q14WideImage(); Q15RingAvatar()
    }
}
