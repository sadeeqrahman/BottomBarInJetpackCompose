package com.oma.bb.bottombarinjetpackcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ContentView()
            }
        }
    }
}

@Composable
fun ContentView() {
    var selectedIndex by remember { mutableStateOf(0) }

    val pages: List<@Composable () -> Unit> = listOf(
        { ScreenContent("🏠 Home Screen") },
        { ScreenContent("🛒 Cart Screen") },
        { ScreenContent("🔍 Search Screen") },
        { ScreenContent("👤 Profile Screen") }
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO */ },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,       // Ensures circular shape
                modifier = Modifier.size(56.dp) // Adjust the size if you want
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        bottomBar = {
            BottomAppBarWithCutout(
                selectedIndex = selectedIndex,
                onItemSelected = { selectedIndex = it },
                badgeCounts = listOf(0, 3, 0, 1)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            pages[selectedIndex]()
        }
    }

}

@Composable
fun ScreenContent(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.headlineMedium)
    }
}
@Composable
fun BottomAppBarWithCutout(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    badgeCounts: List<Int>
) {
    val fabRadius = 35.dp        // keep the same FAB size
    val fabMargin = 10.dp         // reduce margin to bring FAB closer

    val density = LocalDensity.current

    val bottomBarShape = GenericShape { size, _ ->
        val centerX = size.width / 2
        val fabRadiusPx = with(density) { fabRadius.toPx() }
        val marginPx = with(density) { fabMargin.toPx() }

        moveTo(0f, 0f)
        lineTo(centerX - fabRadiusPx - marginPx, 0f)

        // Curve for FAB cutout
        quadraticBezierTo(
            centerX - fabRadiusPx, 0f,
            centerX - fabRadiusPx + marginPx, marginPx
        )
        quadraticBezierTo(
            centerX, fabRadiusPx + marginPx,
            centerX + fabRadiusPx - marginPx, marginPx
        )
        quadraticBezierTo(
            centerX + fabRadiusPx, 0f,
            centerX + fabRadiusPx + marginPx, 0f
        )

        lineTo(size.width, 0f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }

    Surface(
        shape = bottomBarShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),  // keep bottom bar height same
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem(Icons.Default.Home, "Home", 0, selectedIndex, badgeCounts[0], onItemSelected)
            BottomBarItem(Icons.Default.ShoppingCart, "Cart", 1, selectedIndex, badgeCounts[1], onItemSelected)
            Spacer(modifier = Modifier.width(fabRadius * 2 + fabMargin)) // space for FAB
            BottomBarItem(Icons.Default.Search, "Search", 2, selectedIndex, badgeCounts[2], onItemSelected)
            BottomBarItem(Icons.Default.Person, "Profile", 3, selectedIndex, badgeCounts[3], onItemSelected)
        }
    }
}


@Composable
fun BottomBarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    index: Int,
    selectedIndex: Int,
    badgeCount: Int,
    onItemSelected: (Int) -> Unit
) {
    IconButton(onClick = { onItemSelected(index) }) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge {
                        Text(
                            badgeCount.toString(),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        ) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = if (selectedIndex == index) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
