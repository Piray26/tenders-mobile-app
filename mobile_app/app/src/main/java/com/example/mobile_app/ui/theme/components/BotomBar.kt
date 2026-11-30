package com.example.mobile_app.ui.theme.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TextSecondary

object Tabs { const val HOME = "home"; const val FAV = "favorites"; const val PROFILE = "profile" }

@Composable
fun HubBottomBar(nav: NavHostController, current: String, modifier: Modifier = Modifier) {
    val items = listOf(
        TabSpec(Tabs.HOME, "Главная", Icons.Outlined.Home, Icons.Filled.Home),
        TabSpec(Tabs.FAV, "Избранное", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
        TabSpec(Tabs.PROFILE, "Профиль", Icons.Outlined.Person, Icons.Filled.Person)
    )
    Surface(tonalElevation = 0.dp, color = Surface, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            items.forEach { spec ->
                val active = current == spec.route
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { switchTab(nav, spec.route) }
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (active) spec.filled else spec.outline,
                        contentDescription = spec.label,
                        tint = if (active) Primary else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        spec.label, fontSize = 11.sp,
                        color = if (active) Primary else TextSecondary,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

private data class TabSpec(
    val route: String,
    val label: String,
    val outline: ImageVector,
    val filled: ImageVector
)


private fun switchTab(nav: NavHostController, target: String) {
    if (nav.currentDestination?.route == target) return
    nav.navigate(target) { launchSingleTop = true }
}