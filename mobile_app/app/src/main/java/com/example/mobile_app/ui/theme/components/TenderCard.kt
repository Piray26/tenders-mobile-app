package com.example.mobile_app.ui.theme.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_app.data.Tender
import com.example.mobile_app.data.TenderKind
import com.example.mobile_app.data.formatMoney
import com.example.mobile_app.ui.theme.Divider
import com.example.mobile_app.ui.theme.Primary
import com.example.mobile_app.ui.theme.Surface
import com.example.mobile_app.ui.theme.TextHint
import com.example.mobile_app.ui.theme.TextPrimary
import com.example.mobile_app.ui.theme.TextSecondary

@Composable
fun TenderCard(
    tender: Tender,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fixedWidth: Boolean = false
) {
    Card(
        modifier = modifier
            .then(if (fixedWidth) Modifier.width(280.dp) else Modifier.fillMaxWidth())
            .clickable(onClick = onClick),                 // вся карточка → деталь
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(tender.status)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (tender.kind == TenderKind.COMMERCIAL_PURCHASE) {
                        "Коммерческая закупка"
                    } else {
                        tender.partnerLogo.ifBlank { "Тендер" }
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
                        tint = if (isFavorite) Primary else TextHint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(tender.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 2)
            Spacer(Modifier.height(4.dp))
            Text(tender.organization, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tender.amountRub.formatMoney(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Primary)
                Spacer(Modifier.width(10.dp))
                Text(tender.deadlineText, fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.width(8.dp))
                Text(tender.city, fontSize = 12.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(12.dp))
            CategoryTag(tender.category)
        }
    }
}
