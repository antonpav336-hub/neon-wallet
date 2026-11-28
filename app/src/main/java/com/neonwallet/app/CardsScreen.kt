package com.neonwallet.app

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
internal fun Cards(
    frozen: Boolean, cardLimit: Long, cardholderName: String,
    onToggleFreeze: () -> Unit, onLimitChange: (Long) -> Unit,
    onBack: () -> Unit = {}, onPay: () -> Unit
) {
    var showDetails by remember { mutableStateOf(false) }
    var showLimitEditor by remember { mutableStateOf(false) }
    var showCardInfo by remember { mutableStateOf(false) }
    val getCardInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val getCardPressEvent by getCardInteraction.interactions.collectAsState(initial = PressInteraction.Release(PressInteraction.Press(androidx.compose.ui.geometry.Offset.Zero)))
    val getCardPressed = getCardPressEvent is PressInteraction.Press
    val getCardScale by androidx.compose.animation.core.animateFloatAsState(if (getCardPressed) .97f else 1f, androidx.compose.animation.core.tween(110), label = "get_card_press")
    val payInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val payPressEvent by payInteraction.interactions.collectAsState(initial = PressInteraction.Release(PressInteraction.Press(androidx.compose.ui.geometry.Offset.Zero)))
    val payPressed = payPressEvent is PressInteraction.Press
    val payScale by androidx.compose.animation.core.animateFloatAsState(if (payPressed) .97f else 1f, androidx.compose.animation.core.tween(110), label = "pay_card_press")
    var limitInput by remember(cardLimit) { mutableStateOf(cardLimit.toString()) }
    val context = LocalContext.current
    val sensorManager = remember(context) { context.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager }
    val rotationSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    var tiltX by remember { mutableStateOf(0f) }
    var tiltY by remember { mutableStateOf(0f) }
    val animatedTiltX by androidx.compose.animation.core.animateFloatAsState(tiltX, androidx.compose.animation.core.tween(180), label = "card_tilt_x")
    val animatedTiltY by androidx.compose.animation.core.animateFloatAsState(tiltY, androidx.compose.animation.core.tween(180), label = "card_tilt_y")
    DisposableEffect(sensorManager, rotationSensor) {
        if (rotationSensor == null) {
            onDispose { }
        } else {
            val rotation = FloatArray(9)
            val orientation = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rotation, event.values)
                    SensorManager.getOrientation(rotation, orientation)
                    tiltX = (Math.toDegrees(orientation[1].toDouble()).toFloat() * .28f).coerceIn(-7f, 7f)
                    tiltY = (Math.toDegrees(orientation[2].toDouble()).toFloat() * .28f).coerceIn(-7f, 7f)
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }
    val stylePrefs = remember(context) { context.getSharedPreferences("neon_card_style", android.content.Context.MODE_PRIVATE) }
    var selectedColor by remember { mutableIntStateOf(stylePrefs.getInt("selected_color", 0).coerceIn(0, 3)) }
    SideEffect { setWalletAccent(selectedColor) }
    val cardGradients = listOf(
        listOf(Color(0xFFA596FF), Color(0xFF5B3FD9)),
        listOf(Color(0xFF5BD6E7), Color(0xFF2872B8)),
        listOf(Color(0xFF777985), Color(0xFF24232A)),
        listOf(Color(0xFFFFB36B), Color(0xFFCE653D))
    )
    val swatches = listOf(Color(0xFF8D79F5), Color(0xFF42BFD1), Color(0xFF777985), Color(0xFFEF9252))

    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Panel).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowBack, "Назад", tint = White)
            }
            Spacer(Modifier.weight(1f))
            Text("Virtual card", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.MoreHoriz, null, tint = Muted) }
        }

        Box(Modifier.fillMaxWidth().height(278.dp)) {
            Box(Modifier.align(Alignment.Center).offset(x = 28.dp).width(350.dp).height(218.dp)
                .graphicsLayer { rotationZ = -14f + animatedTiltY * .18f; rotationX = animatedTiltX; rotationY = animatedTiltY; cameraDistance = 12f * density }.clip(RoundedCornerShape(27.dp))
                .background(Brush.linearGradient(cardGradients[selectedColor]))) {
                Box(Modifier.align(Alignment.TopEnd).offset(x = 42.dp, y = (-48).dp).size(180.dp)
                    .graphicsLayer { rotationZ = 28f }.clip(RoundedCornerShape(34.dp)).background(Color.White.copy(alpha = .11f)))
                Box(Modifier.align(Alignment.BottomStart).offset(x = 105.dp, y = 52.dp).size(150.dp)
                    .graphicsLayer { rotationZ = -25f }.clip(RoundedCornerShape(30.dp)).background(Color(0xFF21134F).copy(alpha = .22f)))
                Column(Modifier.fillMaxSize().padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Credit", color = White.copy(alpha = .9f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.Contactless, null, tint = White.copy(alpha = .85f), modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(if (showDetails) "4242  4242  4242  2048" else "••••  ••••  ••••  2048",
                        color = White, fontSize = 19.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp, maxLines = 1)
                    Spacer(Modifier.height(9.dp))
                    Text(shortDisplayName(cardholderName).uppercase(), color = White.copy(alpha = .72f), fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                if (frozen) {
                    Box(Modifier.fillMaxSize().background(Color(0x990B0B0E)), contentAlignment = Alignment.Center) {
                        Text("FROZEN", color = White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 23.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                swatches.forEachIndexed { index, color ->
                    Box(Modifier.size(if (selectedColor == index) 30.dp else 25.dp).clip(CircleShape).background(color)
                        .then(if (selectedColor == index) Modifier.border(2.dp, Color.White, CircleShape) else Modifier)
                        .clickable { selectedColor = index; stylePrefs.edit().putInt("selected_color", index).apply(); setWalletAccent(index) })
                }
            }
            Spacer(Modifier.width(22.dp))
            Column(Modifier.weight(1f)) {
                Text("Virtual card", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Твоя цифровая карта NEON. Меняй цвет, управляй лимитом и настройками.",
                    color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 7.dp))
                Spacer(Modifier.height(17.dp))
                Button(onClick = { showCardInfo = true }, interactionSource = getCardInteraction, modifier = Modifier.height(46.dp).graphicsLayer { scaleX = getCardScale; scaleY = getCardScale }, shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White), contentPadding = PaddingValues(horizontal = 25.dp)) {
                    Text("Get Card", color = Color(0xFF111116), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)
            .clip(RoundedCornerShape(22.dp)).background(Panel).padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Статус карты", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (frozen) "Карта временно заморожена" else "Активна · DEMO",
                        color = if (frozen) Color(0xFFFFB86B) else Green, fontSize = 11.sp)
                }
                Switch(checked = frozen, onCheckedChange = { onToggleFreeze() },
                    colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Purple))
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Лимит на одну оплату", color = Muted, fontSize = 11.sp)
                    Text(money(cardLimit), color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { limitInput = cardLimit.toString(); showLimitEditor = true }) { Text("Изменить", color = Purple) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { showDetails = !showDetails }, modifier = Modifier.weight(1f).height(48.dp),
                    shape = CircleShape, border = BorderStroke(1.dp, White.copy(alpha = .12f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = White)) {
                    Icon(if (showDetails) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                    Spacer(Modifier.width(7.dp)); Text(if (showDetails) "Скрыть" else "Реквизиты", fontSize = 12.sp)
                }
                Button(onClick = onPay, enabled = !frozen, interactionSource = payInteraction, modifier = Modifier.weight(1f).height(48.dp).graphicsLayer { scaleX = payScale; scaleY = payScale },
                    shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                    Icon(Icons.Default.ShoppingBag, null); Spacer(Modifier.width(7.dp))
                    Text("Оплатить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Демонстрационный макет. Карта не является банковской картой и не поддерживает реальные платежи.",
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 9.dp),
            color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
    }

    if (showLimitEditor) {
        AlertDialog(onDismissRequest = { showLimitEditor = false }, containerColor = Panel,
            title = { Text("Лимит карты", color = White, fontWeight = FontWeight.Bold) },
            text = { OutlinedTextField(value = limitInput, onValueChange = { limitInput = it.filter(Char::isDigit).take(9) }, label = { Text("Лимит в ₽") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { limitInput.toLongOrNull()?.let(onLimitChange); showLimitEditor = false }) { Text("Сохранить", color = Purple) } },
            dismissButton = { TextButton(onClick = { showLimitEditor = false }) { Text("Отмена", color = Muted) } }
        )
    }
    if (showCardInfo) {
        AlertDialog(onDismissRequest = { showCardInfo = false }, containerColor = Panel,
            title = { Text("NEON Virtual", color = White, fontWeight = FontWeight.Bold) },
            text = { Text("Это демонстрационный макет. Выпуск реальной банковской карты не подключён.", color = Muted) },
            confirmButton = { TextButton(onClick = { showCardInfo = false }) { Text("Понятно", color = Purple) } }
        )
    }
}


@Composable
internal fun SummaryTile(label: String, amount: Long, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp)
    ) {
        Text(label, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(7.dp))
        Text(money(amount), color = tint, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
