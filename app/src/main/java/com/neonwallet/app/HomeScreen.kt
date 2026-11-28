package com.neonwallet.app

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
internal fun Header() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Purple, Purple.copy(alpha = .68f)))), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Bolt, null, tint = White, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text("NEON", color = White, fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 17.sp)
            Text("WALLET", color = Purple, fontWeight = FontWeight.Bold, letterSpacing = 3.sp, fontSize = 9.sp)
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(42.dp).clip(CircleShape).background(Panel), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.NotificationsNone, null, tint = White, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
internal fun Home(
    balance: Long, visible: Boolean, toggle: () -> Unit, topup: () -> Unit,
    transfer: () -> Unit, withdraw: () -> Unit, txs: List<Tx>,
    openCards: () -> Unit, openHistory: () -> Unit,
    openPayments: () -> Unit = openCards, onTransactionClick: (Tx) -> Unit = {}
) {
    val context = LocalContext.current
    val authPrefs = remember(context) { context.getSharedPreferences("neon_auth_demo", android.content.Context.MODE_PRIVATE) }
    val email = authPrefs.getString("current_email", "").orEmpty()
    val fullName = authPrefs.getString("name_$email", email.substringBefore("@")).orEmpty()
    var showRequestInfo by remember { mutableStateOf(false) }
    val animatedBalance by androidx.compose.animation.core.animateFloatAsState(
        targetValue = balance.toFloat(), animationSpec = androidx.compose.animation.core.tween(850), label = "balance_count_up"
    )

    LazyColumn(Modifier.fillMaxSize().background(Bg), contentPadding = PaddingValues(bottom = 26.dp)) {
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                    .background(Brush.linearGradient(
                        colors = listOf(Purple, Purple.copy(alpha = .82f), Purple.copy(alpha = .62f)),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(900f, 900f)
                    ))
            ) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = 75.dp, y = (-85).dp).size(220.dp).background(Color.White.copy(alpha = .09f), CircleShape))
                Box(Modifier.align(Alignment.BottomStart).offset(x = 155.dp, y = 55.dp).size(160.dp).background(Color(0xFF302078).copy(alpha = .16f), CircleShape))
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(43.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) {
                            Text(displayInitials(fullName), color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text("Good morning", color = White.copy(alpha = .78f), fontSize = 11.sp)
                            Text("${shortDisplayName(fullName)} 👋", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.weight(1f))
                        GlassIconButton(Icons.Default.AccountBalanceWallet, openCards)
                        Spacer(Modifier.width(8.dp))
                        GlassIconButton(Icons.Default.NotificationsNone) { showRequestInfo = true }
                    }
                    Spacer(Modifier.height(27.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Wallet Balance", color = White.copy(alpha = .78f), fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = toggle, modifier = Modifier.size(28.dp)) {
                            Icon(if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff, "Скрыть баланс", tint = White.copy(alpha = .9f), modifier = Modifier.size(17.dp))
                        }
                    }
                    AnimatedContent(
                        targetState = if (visible) money(animatedBalance.toLong()) else "•••••• ₽",
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "wallet_balance"
                    ) { value ->
                        Text(value, color = White, fontSize = 37.sp, fontWeight = FontWeight.ExtraBold,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum", letterSpacing = (-1.2).sp))
                    }
                    Text("Основной счёт · RUB", color = White.copy(alpha = .72f), fontSize = 11.sp)
                    Spacer(Modifier.height(25.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        HeroAction("Send", Icons.Default.NorthEast, transfer, Modifier.weight(1f))
                        HeroAction("Request", Icons.Default.SouthWest, { showRequestInfo = true }, Modifier.weight(1f))
                        HeroAction("Add funds", Icons.Default.Add, topup, Modifier.weight(1f))
                        HeroAction("More", Icons.Default.GridView, openPayments, Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(18.dp))
            InviteBanner {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Присоединяйся ко мне в NEON WALLET!")
                }
                context.startActivity(Intent.createChooser(share, "Пригласить друга"))
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 25.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Последние операции", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("View all", Modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = openHistory).padding(7.dp), color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(23.dp)).background(Panel).padding(vertical = 8.dp)) {
                if (txs.isEmpty()) {
                    Text("Здесь появятся ваши операции", Modifier.fillMaxWidth().padding(18.dp), color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                } else {
                    txs.take(5).forEach { tx -> TransactionRow(tx) { onTransactionClick(tx) } }
                }
            }
        }
        item {
            Text("Демонстрационный кошелёк · реальные деньги не перемещаются",
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 17.dp),
                color = Muted.copy(alpha = .7f), fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }

    if (showRequestInfo) {
        AlertDialog(
            onDismissRequest = { showRequestInfo = false }, containerColor = Panel,
            title = { Text("Request money", color = White, fontWeight = FontWeight.Bold) },
            text = { Text("Запрос денег пока доступен только как элемент интерфейса. Отправка запроса не подключена.", color = Muted) },
            confirmButton = { TextButton(onClick = { showRequestInfo = false }) { Text("Понятно", color = Purple, fontWeight = FontWeight.Bold) } }
        )
    }
}

@Composable
private fun GlassIconButton(icon: ImageVector, onClick: () -> Unit) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressEvent by interaction.interactions.collectAsState(initial = PressInteraction.Release(PressInteraction.Press(androidx.compose.ui.geometry.Offset.Zero)))
    val pressed = pressEvent is PressInteraction.Press
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) .93f else 1f, androidx.compose.animation.core.tween(110), label = "glass_button_press")
    Box(Modifier.size(42.dp).graphicsLayer { scaleX = scale; scaleY = scale }.clip(CircleShape).background(Color.White.copy(alpha = .15f)).clickable(interactionSource = interaction, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun HeroAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressEvent by interaction.interactions.collectAsState(initial = PressInteraction.Release(PressInteraction.Press(androidx.compose.ui.geometry.Offset.Zero)))
    val pressed = pressEvent is PressInteraction.Press
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) .96f else 1f, androidx.compose.animation.core.tween(110), label = "hero_action_press")
    Column(
        modifier.graphicsLayer { scaleX = scale; scaleY = scale }.height(76.dp).clip(RoundedCornerShape(17.dp)).background(Purple.copy(alpha = .22f))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun InviteBanner(onInvite: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(142.dp).clip(RoundedCornerShape(23.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF7867F4), Color(0xFF4E45C4), Color(0xFF287A9B))))) {
        Box(Modifier.align(Alignment.CenterEnd).offset(x = 22.dp, y = 20.dp).size(126.dp).graphicsLayer { rotationZ = -25f }
            .clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color.White.copy(alpha = .38f), Color.White.copy(alpha = .04f)))))
        Box(Modifier.align(Alignment.CenterEnd).offset(x = (-28).dp, y = (-18).dp).size(78.dp).graphicsLayer { rotationZ = 28f }
            .clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFFD8D3FF).copy(alpha = .52f), Color(0xFF8F80F7).copy(alpha = .12f)))))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 18.dp, end = 105.dp)) {
            Text("Invite a friend", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Поделись NEON и приглашай друзей", color = White.copy(alpha = .82f), fontSize = 10.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onInvite, modifier = Modifier.height(34.dp), shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                contentPadding = PaddingValues(horizontal = 17.dp, vertical = 0.dp)) {
                Text("Invite", color = Color(0xFF17131F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun ActionButton(label: String, icon: ImageVector, action: () -> Unit, filled: Boolean, modifier: Modifier = Modifier) {
    Button(onClick = action, modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (filled) Purple else Color(0xFF33244C)),
        shape = RoundedCornerShape(15.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
        Icon(icon, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(7.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
internal fun QuickAction(label: String, icon: ImageVector, color: Color, action: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressEvent by interaction.interactions.collectAsState(initial = PressInteraction.Release(PressInteraction.Press(androidx.compose.ui.geometry.Offset.Zero)))
    val pressed = pressEvent is PressInteraction.Press
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) .96f else 1f, androidx.compose.animation.core.tween(110), label = "quick_action_press")
    Column(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(18.dp)).background(Panel).clickable(interactionSource = interaction, indication = null, onClick = action).padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color)
        }
        Spacer(Modifier.height(9.dp))
        Text(label, color = White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun TransactionRow(tx: Tx, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 5.dp).clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF101015)), contentAlignment = Alignment.Center) {
            Icon(if (tx.incoming) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null,
                tint = if (tx.incoming) Green else Color(0xFFFF858D), modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(tx.title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(if (tx.operationId.isNotBlank()) "ID ${tx.operationId}" else "NEON WALLET", color = Muted, fontSize = 9.sp, maxLines = 1)
            Text(tx.date, color = Muted.copy(alpha = .85f), fontSize = 10.sp)
        }
        val signedAmount = when {
            tx.amount > 0 -> "+" + money(tx.amount)
            tx.amount < 0 -> "−" + money(tx.amount)
            else -> money(0)
        }
        Text(signedAmount, color = if (tx.incoming) Green else Color(0xFFFF858D), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
