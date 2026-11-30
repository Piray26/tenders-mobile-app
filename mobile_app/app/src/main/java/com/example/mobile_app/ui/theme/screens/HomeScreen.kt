package com.example.mobile_app.ui.theme.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.mobile_app.data.TenderStatus
import com.example.mobile_app.ui.theme.components.HubBottomBar
import com.example.mobile_app.ui.theme.components.Tabs
import com.example.mobile_app.ui.theme.components.TenderCard
import com.example.mobile_app.ui.theme.Background
import com.example.mobile_app.ui.theme.Outline
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TagBg
import com.example.mobile_app.ui.theme.TextHint
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary
import com.example.mobile_app.viewmodel.TenderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavHostController, vm: TenderViewModel, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val favs by vm.favorites.collectAsState()
    val tenders by vm.tenders.collectAsState()
    val refresh by vm.registryRefresh.collectAsState()
    val unreadNotifs = vm.notifications.count { !it.isRead }

    var showFilters by remember { mutableStateOf(false) }
    var selectedCats by remember { mutableStateOf(setOf<String>()) }
    var onlyActive by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val categories = tenders.map { it.category }.distinct()
    val recommended = vm.recommendedIds.mapNotNull { id -> tenders.firstOrNull { it.id == id } }
    val activeFilterCount = selectedCats.size + (if (onlyActive) 1 else 0)
    val filteredActual = tenders.filter { t ->
        (selectedCats.isEmpty() || t.category in selectedCats) &&
                (!onlyActive || t.status == TenderStatus.ACTIVE)
    }

    Scaffold(
        modifier = modifier.background(Background),
        containerColor = Background,
        bottomBar = { HubBottomBar(nav, Tabs.HOME) }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TopBar(
                    filterCount = activeFilterCount,
                    notifCount = unreadNotifs,
                    onProfile = { nav.navigate(Tabs.PROFILE) },
                    onNotifications = { nav.navigate("notifications") },
                    onFilter = { showFilters = true }
                )
            }
            item { SearchBar(query) { query = it } }
            if (recommended.isNotEmpty()) {
                item { RecommendHeader() }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recommended, key = { it.id }) { t ->
                            TenderCard(
                                tender = t,
                                isFavorite = t.id in favs,
                                onToggleFavorite = { vm.toggleFavorite(t.id) },
                                onClick = { nav.navigate("detail/${t.id}") },
                                fixedWidth = true
                            )
                        }
                    }
                }
            }
            item { ActualHeader(count = filteredActual.size) }
            when {
                refresh.loading -> item { Text("Обновляем реестр…", color = TextSecondary) }
                refresh.error != null -> item {
                    Column {
                        Text(refresh.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = vm::refreshRegistry) { Text("Повторить") }
                    }
                }
                filteredActual.isEmpty() -> item { Text("Записей нет", color = TextSecondary) }
            }
            items(filteredActual, key = { it.id }) { t ->
                TenderCard(
                    tender = t,
                    isFavorite = t.id in favs,
                    onToggleFavorite = { vm.toggleFavorite(t.id) },
                    onClick = { nav.navigate("detail/${t.id}") }
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }, sheetState = sheetState) {
            FilterSheet(
                categories = categories,
                selectedCats = selectedCats,
                onlyActive = onlyActive,
                onToggleCat = { c ->
                    selectedCats = if (c in selectedCats) selectedCats - c else selectedCats + c
                },
                onToggleActive = { onlyActive = !onlyActive },
                onReset = { selectedCats = emptySet(); onlyActive = false },
                onClose = { showFilters = false }
            )
        }
    }
}


@Composable
private fun TopBar(
    filterCount: Int,
    notifCount: Int,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onFilter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Тендеры", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.weight(1f))

        Box { // колокольчик → лента уведомлений + бейдж непрочитанных
            IconButton(onClick = onNotifications) {
                Icon(Icons.Outlined.Notifications, "Уведомления", tint = TextSecondary, modifier = Modifier.size(24.dp))
            }
            if (notifCount > 0) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp)
                        .size(15.dp).clip(RoundedCornerShape(50)).background(Primary),
                    contentAlignment = Alignment.Center
                ) { Text("$notifCount", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.width(2.dp))

        IconButton(onClick = onProfile) {
            Icon(Icons.Outlined.Person, "Профиль", tint = TextSecondary, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(4.dp))

        Box { // фильтр + живой бейдж
            IconButton(onClick = onFilter) {
                Icon(Icons.Outlined.Tune, "Фильтры", tint = TextSecondary, modifier = Modifier.size(24.dp))
            }
            if (filterCount > 0) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp)
                        .size(15.dp).clip(RoundedCornerShape(50)).background(Primary),
                    contentAlignment = Alignment.Center
                ) { Text("$filterCount", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}


@Composable
private fun FilterSheet(
    categories: List<String>,
    selectedCats: Set<String>,
    onlyActive: Boolean,
    onToggleCat: (String) -> Unit,
    onToggleActive: () -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text("Фильтры", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.height(16.dp))

        Text("Категория", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        categories.forEach { c ->
            FilterOption(label = c, selected = c in selectedCats, onClick = { onToggleCat(c) })
        }

        Spacer(Modifier.height(14.dp))
        Text("Статус", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        FilterOption(label = "Только активные", selected = onlyActive, onClick = onToggleActive)

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onReset,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TagBg, contentColor = TextSecondary)
            ) { Text("Сбросить", fontWeight = FontWeight.SemiBold) }
            Button(
                onClick = onClose,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) { Text("Показать", fontWeight = FontWeight.SemiBold, color = Color.White) }
        }
    }
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(20.dp).clip(RoundedCornerShape(6.dp))
                .background(if (selected) Primary else TagBg),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = if (selected) TextPrimary else TextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}


@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query, onValueChange = onQueryChange, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Поиск тендеров...", color = TextHint) },
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = TextSecondary) },
        trailingIcon = { Icon(Icons.Outlined.Tune, null, tint = TextSecondary) },
        singleLine = true, shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Outline, focusedBorderColor = Primary,
            unfocusedContainerColor = Surface, focusedContainerColor = Surface
        )
    )
}

@Composable
private fun RecommendHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("RKLES", color = Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.width(12.dp))
        Text("Рекомендуем для вас", fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
            color = TextPrimary, modifier = Modifier.weight(1f))
        Text("На основе профиля", fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
private fun ActualHeader(count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Актуальные записи", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(TagBg)
            .padding(horizontal = 8.dp, vertical = 3.dp)) {
            Text("$count", fontSize = 11.sp, color = Primary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        Text("По сроку подачи", fontSize = 12.sp, color = TextSecondary)
    }
}
