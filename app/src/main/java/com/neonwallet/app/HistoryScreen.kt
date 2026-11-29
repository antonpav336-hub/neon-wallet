package com.neonwallet.app

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun History(txs: List<Tx>, onTransactionClick: (Tx) -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf("all") }
    var period by remember { mutableStateOf("7") }
    val now = System.currentTimeMillis()
    val days = if (period == "7") 7 else 30
    val cutoff = now - days * 86400000L
    val periodTxs = txs.filter { it.timestamp <= 0L || it.timestamp >= cutoff }
    val filtered = periodTxs.filter {
        (selectedKind == "all" || (selectedKind == "outgoing" && !it.incoming) || it.kind == selectedKind) &&
            (it.title.contains(query, true) || it.recipient.contains(query, true) || it.status.contains(query, true))
    }
    val income = periodTxs.filter { it.amount > 0 }.sumOf { it.amount }
    val expense = periodTxs.filter { it.amount < 0 }.sumOf { abs(it.amount) }
    val outgoing = periodTxs.filter { it.amount < 0 }
    val categoryLabels = mapOf(
        "transfer" to "Переводы", "card_payment" to "Покупки",
        "topup" to "Пополнения", "signup_bonus" to "Бонусы"
    )
    val categories = outgoing.groupBy { categoryLabels[it.kind] ?: "Другое" }
        .mapValues { entry -> entry.value.sumOf { abs(it.amount) } }
        .entries.sortedByDescending { it.value }.take(4)
    val maxCategory = (categories.maxOfOrNull { it.value } ?: 0L).coerceAtLeast(1L)
    val dayFormat = java.text.SimpleDateFormat("yyyyMMdd", Locale("ru"))
    val today = dayFormat.format(Date())
    val yesterday = dayFormat.format(Date(now - 86400000L))
    val grouped = filtered.groupBy { if (it.timestamp > 0L) dayFormat.format(Date(it.timestamp)) else "older" }
    Column(Modifier.fillMaxSize().background(Bg)) {
        Header()
        Text("История операций", Modifier.padding(horizontal = 22.dp), color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Расходы, поступления и аналитика", Modifier.padding(start = 22.dp, top = 5.dp, bottom = 14.dp), color = Muted, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryTile("Поступления", income, Green, Modifier.weight(1f))
            SummaryTile("Расходы", expense, Color(0xFFFF9A9A), Modifier.weight(1f))
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(24.dp)).background(Panel).padding(17.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Аналитика расходов", color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("По завершённым операциям", color = Muted, fontSize = 11.sp)
                }
                Row(Modifier.clip(RoundedCornerShape(13.dp)).background(Bg).padding(3.dp)) {
                    listOf("7" to "7 дн.", "30" to "30 дн.").forEach { (key, label) ->
                        val active = period == key
                        Text(label, Modifier.clip(RoundedCornerShape(10.dp))
                            .background(if (active) Purple.copy(alpha = .22f) else Color.Transparent)
                            .clickable { period = key }.padding(horizontal = 10.dp, vertical = 7.dp),
                            color = if (active) White else Muted, fontSize = 11.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Green))
                    Text("Поступления", color = Muted, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Purple))
                    Text("Расходы", color = Muted, fontSize = 10.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                val daily = (0 until 7).map { offset ->
                    val start = now - (6 - offset) * 86400000L
                    val end = start + 86400000L
                    val day = periodTxs.filter { it.timestamp in start until end }
                    val incoming = day.filter { it.amount > 0 }.sumOf { it.amount }
                    val outgoing = day.filter { it.amount < 0 }.sumOf { abs(it.amount) }
                    incoming to outgoing
                }
                val maxValue = (daily.flatMap { listOf(it.first, it.second) }.maxOrNull() ?: 0L).coerceAtLeast(1L)
                daily.forEachIndexed { index, values ->
                    val incomeFraction by animateFloatAsState((values.first.toFloat() / maxValue).coerceIn(0f, 1f), label = "income_bar_$index")
                    val expenseFraction by animateFloatAsState((values.second.toFloat() / maxValue).coerceIn(0f, 1f), label = "expense_bar_$index")
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Box(Modifier.fillMaxWidth().height(78.dp), contentAlignment = Alignment.BottomCenter) {
                            Row(Modifier.fillMaxWidth(.82f).fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                                Box(Modifier.weight(1f).fillMaxHeight(incomeFraction.coerceAtLeast(if (values.first > 0) .06f else 0f))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Green.copy(alpha = .82f)))
                                Box(Modifier.weight(1f).fillMaxHeight(expenseFraction.coerceAtLeast(if (values.second > 0) .06f else 0f))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Purple.copy(alpha = if (index == 6) 1f else .62f)))
                            }
                        }
                        Text(listOf("Пн","Вт","Ср","Чт","Пт","Сб","Вс")[(Calendar.getInstance().apply { timeInMillis = now - (6-index)*86400000L }.get(Calendar.DAY_OF_WEEK) + 5) % 7],
                            color = Muted, fontSize = 9.sp)
                    }
                }
            }

            HorizontalDivider(color = White.copy(alpha = .07f))
            Text("Категории", color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            if (categories.isEmpty()) {
                Text("Пока нет расходов за этот период", color = Muted, fontSize = 12.sp)
            } else categories.forEach { (label, amount) ->
                val fraction by animateFloatAsState((amount.toFloat() / maxCategory).coerceIn(0f,1f), label = "category_$label")
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), color = White, fontSize = 12.sp)
                        Text(money(amount), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(8.dp)).background(Bg)) {
                        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(Purple))
                    }
                }
            }
            Text("Статистика рассчитывается по истории операций кошелька.", color = Muted, fontSize = 10.sp)
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
            singleLine = true, placeholder = { Text("Поиск по операции или получателю", color = Muted) },
            leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Search, null, tint = Muted) },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Purple, unfocusedBorderColor = Muted)
        )
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "Все", "topup" to "Поступления", "outgoing" to "Списания", "transfer" to "Переводы", "card_payment" to "Оплаты").forEach { (key, label) ->
                FilterChip(selected = selectedKind == key, onClick = { selectedKind = key }, label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Purple.copy(alpha = .25f), selectedLabelColor = White, labelColor = Muted))
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
            grouped.forEach { (day, dayTxs) ->
                item {
                    val label = when (day) { today -> "Сегодня"; yesterday -> "Вчера"; "older" -> "Ранее"; else -> day }
                    Text(label, Modifier.padding(start = 22.dp, top = 15.dp, bottom = 5.dp), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                items(dayTxs) { tx -> TransactionRow(tx) { onTransactionClick(tx) } }
            }
            if (filtered.isEmpty()) item { Text("Операций не найдено", Modifier.fillMaxWidth().padding(28.dp), color = Muted) }
        }
    }
}
