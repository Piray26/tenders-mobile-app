package com.example.mobile_app.ui.theme.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.ui.theme.components.HubBottomBar
import com.example.mobile_app.ui.theme.components.Tabs
import com.example.mobile_app.ui.theme.components.TenderCard
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@Composable
fun FavoritesScreen(nav: NavHostController, vm: TenderViewModel, modifier: Modifier = Modifier) {
    val favs by vm.favorites.collectAsState()
    val tenders by vm.tenders.collectAsState()
    val list = tenders.filter { it.id in favs }

    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        bottomBar = { HubBottomBar(nav, Tabs.FAV) }
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp)) {
            Text("Избранное", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = TextPrimary, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
            if (list.isEmpty()) {
                EmptyFavorites(onGoHome = { nav.navigate(Tabs.HOME) { launchSingleTop = true } })
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(list) { t ->
                        TenderCard(
                            tender = t,
                            isFavorite = true,
                            onToggleFavorite = { vm.toggleFavorite(t.id) },
                            onClick = { nav.navigate("detail/${t.id}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites(onGoHome: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.FavoriteBorder, null, tint = TextSecondary, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("Пока пусто", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Нажмите на сердечко в карточке тендера,\nчтобы сохранить его здесь",
            fontSize = 13.sp, color = TextSecondary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onGoHome, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
            Text("К тендерам", fontWeight = FontWeight.SemiBold)
        }
    }
}
