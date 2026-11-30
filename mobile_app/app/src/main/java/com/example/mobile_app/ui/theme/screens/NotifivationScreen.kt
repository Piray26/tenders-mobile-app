package com.example.mobile_app.ui.theme.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.data.AppNotification
import com.example.mobile_app.data.NotificationType
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TagBg
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun NotificationsScreen(nav: NavHostController, vm: TenderViewModel, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text("Уведомления", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(vm.notifications) { n -> NotificationRow(n) }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun NotificationRow(n: AppNotification) {
    val (icon, tint) = when (n.type) {
        NotificationType.NEW_TENDER -> Icons.Outlined.Search to Primary
        NotificationType.DEADLINE   -> Icons.Outlined.Alarm to Color(0xFFEA580C)
        NotificationType.WON        -> Icons.Outlined.EmojiEvents to Color(0xFF15803D)
    }
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (n.isRead) Surface else TagBg)   // непрочитанные чуть выделяются
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Surface),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(n.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                if (!n.isRead) {
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(Primary))
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(n.text, fontSize = 12.sp, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(n.time, fontSize = 11.sp, color = TextSecondary)
        }
    }
}