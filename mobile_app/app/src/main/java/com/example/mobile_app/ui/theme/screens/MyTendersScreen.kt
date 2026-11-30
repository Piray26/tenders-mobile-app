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
import androidx.compose.material.icons.outlined.Work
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.data.WorkStatus
import com.example.mobile_app.ui.theme.components.TenderCard
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun MyTendersScreen(nav: NavHostController, vm: TenderViewModel, modifier: Modifier = Modifier) {
    val favs by vm.favorites.collectAsState()
    val tenders by vm.tenders.collectAsState()
    val list = tenders.filter { it.myStatus != WorkStatus.NONE }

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
                Text("Мои тендеры", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    ) { inner ->
        if (list.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(inner), Arrangement.Center, Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Work, null, tint = TextSecondary, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Пока не ведёте работу ни по одному тендеру", fontSize = 14.sp,
                    color = TextSecondary, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list) { t ->
                    Column {
                        WorkStatusBadge(t.myStatus)
                        Spacer(Modifier.height(8.dp))
                        TenderCard(
                            tender = t,
                            isFavorite = t.id in favs,
                            onToggleFavorite = { vm.toggleFavorite(t.id) },
                            onClick = { nav.navigate("detail/${t.id}") }
                        )
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun WorkStatusBadge(status: WorkStatus) {
    val (bg, fg, label) = when (status) {
        WorkStatus.DRAFT  -> Triple(Color(0xFFEEF1F6), Color(0xFF4B5563), "Черновик")
        WorkStatus.SENT   -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), "Отправлено")
        WorkStatus.REVIEW -> Triple(Color(0xFFFFF3E0), Color(0xFFEA580C), "На рассмотрении")
        WorkStatus.WON    -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), "Победа")
        WorkStatus.LOST   -> Triple(Color(0xFFFEE2E2), Color(0xFFDC2626), "Проигрыш")
        WorkStatus.NONE   -> Triple(Color(0xFFEEF1F6), Color(0xFF9CA3AF), "—")
    }
    Row(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(fg))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = fg)
    }
}
