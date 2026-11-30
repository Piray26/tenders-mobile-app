package com.example.mobile_app.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.data.WorkStatus
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TagBg
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun StatsScreen(nav: NavHostController, vm: TenderViewModel, modifier: Modifier = Modifier) {
    val tenders by vm.tenders.collectAsState()
    val activeNow = tenders.count { it.status == com.example.mobile_app.data.TenderStatus.ACTIVE }
    val inWork = tenders.count { it.myStatus in listOf(WorkStatus.DRAFT, WorkStatus.SENT, WorkStatus.REVIEW) }
    val won = tenders.count { it.myStatus == WorkStatus.WON }
    val published = vm.monthlyVolume.sumOf { it.value }

    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        topBar = { ScreenTopBar(nav, "Статистика и отчёты") }
    ) { inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // KPI-плитки 2x2
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiTile(Modifier.weight(1f), "Опубликовано", "$published", "за 4 месяца")
                KpiTile(Modifier.weight(1f), "Активных сейчас", "$activeNow", "в ленте")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiTile(Modifier.weight(1f), "В работе", "$inWork", "мои тендеры")
                KpiTile(Modifier.weight(1f), "Побед", "$won", "выиграно", accent = Color(0xFF16A34A))
            }

            BarChartCard(vm)
            CategoryShareCard(vm)

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Suppress("SameParameterValue")
@Composable
private fun ScreenTopBar(nav: NavHostController, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { nav.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = TextPrimary)
        }
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}

@Composable
private fun KpiTile(
    modifier: Modifier, label: String, value: String, sub: String,
    accent: Color = Primary
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Surface).padding(16.dp)
    ) {
        Text(label, fontSize = 12.sp, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(2.dp))
        Text(sub, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
private fun BarChartCard(vm: TenderViewModel) {
    val points = vm.monthlyVolume
    val max = points.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Surface).padding(16.dp)
    ) {
        Text("Объём закупок по месяцам", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(140.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { p ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text("${p.value}", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((p.value.toFloat() / max * 100).dp + 8.dp)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(Primary)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(p.label, fontSize = 11.sp, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun CategoryShareCard(vm: TenderViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Surface).padding(16.dp)
    ) {
        Text("Доля по категориям", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(14.dp))
        vm.categoryShare.forEach { slice ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(slice.name, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(96.dp))
                Box(
                    modifier = Modifier.weight(1f).height(10.dp)
                        .clip(RoundedCornerShape(50)).background(TagBg)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(slice.percent / 100f).fillMaxHeight()
                            .clip(RoundedCornerShape(50)).background(Primary)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text("${slice.percent}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    color = TextPrimary, modifier = Modifier.width(36.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
