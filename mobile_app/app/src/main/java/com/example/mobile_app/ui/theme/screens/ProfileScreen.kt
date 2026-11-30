package com.example.mobile_app.ui.theme.screens

import com.example.mobile_app.data.UserProfile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.ui.theme.components.HubBottomBar
import com.example.mobile_app.ui.theme.components.Tabs
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Divider
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TabContainer
import com.example.mobile_app.ui.theme.TagBg
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun ProfileScreen(nav: NavHostController, vm: TenderViewModel, user: UserProfile, modifier: Modifier = Modifier) {
    val darkMode by vm.darkMode.collectAsState()
    var pushEnabled by remember { mutableStateOf(true) } // визуал, логика на след. этапе

    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        bottomBar = { HubBottomBar(nav, Tabs.PROFILE) }
    ) { inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text("Профиль", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = TextPrimary, modifier = Modifier.padding(top = 8.dp, bottom = 20.dp))

            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Surface).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(50)).background(Primary),
                    contentAlignment = Alignment.Center
                ) { Text(initials(user.fio), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                Spacer(Modifier.size(14.dp))
                Column {
                    Text(user.fio, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(user.email, fontSize = 13.sp, color = TextSecondary)
                }
            }

            Spacer(Modifier.height(16.dp))
            InfoRow("Организация", user.organization)
            InfoRow("Сфера деятельности", user.sphere)

            // ---- Приложение (входы в новые экраны) ----
            Spacer(Modifier.height(24.dp))
            SectionLabel("Приложение")
            MenuRow(Icons.Outlined.BarChart, "Статистика и отчёты", onClick = { nav.navigate("stats") })
            HorizontalDivider(color = Divider)
            MenuRow(Icons.Outlined.Subscriptions, "Подписки", onClick = { nav.navigate("subscriptions") })
            HorizontalDivider(color = Divider)
            MenuRow(Icons.Outlined.Work, "Мои тендеры", onClick = { nav.navigate("mytenders") })
            HorizontalDivider(color = Divider)
            MenuRow(Icons.Outlined.Notifications, "Лента уведомлений", onClick = { nav.navigate("notifications") })

            // ---- Оформление и уведомления ----
            Spacer(Modifier.height(24.dp))
            SectionLabel("Оформление")
            ThemeSegment(darkMode = darkMode, onSelect = { vm.setDarkMode(it) })
            Spacer(Modifier.height(16.dp))
            SectionLabel("Уведомления")
            ToggleRow(
                icon = Icons.Outlined.Notifications, label = "Push-уведомления",
                checked = pushEnabled, onChange = { pushEnabled = it }
            )
            HorizontalDivider(color = Divider)
            MenuRow(Icons.Outlined.Security, "Безопасность", onClick = {})
            HorizontalDivider(color = Divider)
            MenuRow(Icons.AutoMirrored.Outlined.Logout, "Выйти", danger = true, onClick = vm::signOut)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium,
        color = TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).padding(16.dp)) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = TextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, danger: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface)
            .clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (danger) Color(0xFFDC2626) else TextSecondary,
            modifier = Modifier.size(22.dp).padding(8.dp))
        Text(label, fontSize = 15.sp, color = if (danger) Color(0xFFDC2626) else TextPrimary,
            fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f).padding(start = 4.dp))
        if (!danger) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary)
    }
    Spacer(Modifier.height(2.dp))
}

@Composable
private fun ToggleRow(icon: ImageVector, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(22.dp).padding(8.dp))
        Text(label, fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(start = 4.dp))
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White, checkedTrackColor = Primary, uncheckedTrackColor = TagBg
            )
        )
    }
    Spacer(Modifier.height(2.dp))
}

/** Сегмент Авто / Светлая / Тёмная. darkMode: null=авто, false=светлая, true=тёмная. */
@Composable
private fun ThemeSegment(darkMode: Boolean?, onSelect: (Boolean?) -> Unit) {
    val options = listOf("Авто" to null, "Светлая" to false, "Тёмная" to true)
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(TabContainer).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (label, value) ->
            val active = darkMode == value
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(11.dp))
                    .background(if (active) Surface else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) Primary else TextSecondary)
            }
        }
    }
}

private fun initials(fio: String): String =
    fio.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
