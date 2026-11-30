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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.mobile_app.data.TenderDocument
import com.example.mobile_app.data.TenderKind
import com.example.mobile_app.data.formatMoney
import com.example.mobile_app.ui.theme.components.CategoryTag
import com.example.mobile_app.ui.theme.components.StatusBadge
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TagBg
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun TenderDetailScreen(nav: NavHostController, vm: TenderViewModel, tenderId: Int, modifier: Modifier = Modifier) {
    val tenders by vm.tenders.collectAsState()
    val tender = tenders.firstOrNull { it.id == tenderId }
    val favs by vm.favorites.collectAsState()

    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = TextPrimary)
                }
                val title = if (tender?.kind == TenderKind.COMMERCIAL_PURCHASE) {
                    "Коммерческая закупка"
                } else {
                    "Тендер"
                }
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    ) { inner ->
        if (tender == null) {
            Column(Modifier.fillMaxSize().padding(inner), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("Тендер не найден", color = TextSecondary)
            }
            return@Scaffold
        }
        val isFav = tender.id in favs
        Column(
            modifier = Modifier.fillMaxSize().padding(inner)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(tender.status)
                Spacer(Modifier.size(8.dp))
                Text(tender.partnerLogo, color = Primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text(tender.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(tender.organization, fontSize = 13.sp, color = TextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tender.amountRub.formatMoney(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Primary)
                Spacer(Modifier.size(12.dp))
                Text("${tender.deadlineText} · ${tender.city}", fontSize = 13.sp, color = TextSecondary)
            }
            CategoryTag(tender.category)

            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).padding(16.dp)) {
                Text("Описание", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(tender.description, fontSize = 14.sp, color = TextSecondary)
            }

            // ---- Блок документации (Ф.4) ----
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).padding(16.dp)) {
                Text("Документация", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                tender.documents.forEach { doc -> DocumentRow(doc) }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { vm.toggleFavorite(tender.id) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Surface, contentColor = if (isFav) Primary else TextSecondary
                    )
                ) {
                    Icon(if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (isFav) "В избранном" else "В избранное", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { /* след. этап */ },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) { Text("Откликнуться", fontWeight = FontWeight.SemiBold, color = Color.White) }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DocumentRow(doc: TenderDocument) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(TagBg)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Primary),
            contentAlignment = Alignment.Center
        ) { Text(doc.type, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(doc.name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary, maxLines = 1)
            Text(doc.size, fontSize = 11.sp, color = TextSecondary)
        }
    }
    Spacer(Modifier.height(8.dp))
}
