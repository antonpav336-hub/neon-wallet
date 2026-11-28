package com.neonwallet.app

import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun Profile(email: String, fullName: String, accountId: String, authPrefs: SharedPreferences, walletPrefs: SharedPreferences, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val stylePrefs = remember(context) { context.getSharedPreferences("neon_card_style", android.content.Context.MODE_PRIVATE) }
    var selectedColor by remember { mutableIntStateOf(stylePrefs.getInt("selected_color", 0).coerceIn(0, AccentPalettes.lastIndex)) }
    var name by remember(email) { mutableStateOf(authPrefs.getString("name_$email", fullName).orEmpty()) }
    var nickname by remember(email) { mutableStateOf(authPrefs.getString("nickname_$email", "").orEmpty()) }
    var avatarUri by remember(email) { mutableStateOf(walletPrefs.getString("profile_avatar_uri", null)) }
    var section by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf(false) }
    var signOutConfirm by remember { mutableStateOf(false) }
    var pinEditor by remember { mutableStateOf(false) }
    var oldPin by remember { mutableStateOf("") }; var newPin by remember { mutableStateOf("") }; var repeatPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }
    var biometric by remember { mutableStateOf(authPrefs.getBoolean("biometric_enabled", false)) }
    var incoming by remember { mutableStateOf(walletPrefs.getBoolean("notify_incoming", true)) }
    var outgoing by remember { mutableStateOf(walletPrefs.getBoolean("notify_outgoing", true)) }
    var securityAlerts by remember { mutableStateOf(walletPrefs.getBoolean("notify_security", true)) }
    val neonId = remember(email, accountId) {
        if (accountId.isNotBlank()) accountId else {
            val key = "neon_local_id_$email"
            authPrefs.getString(key, null) ?: ("NW-" + java.util.UUID.randomUUID().toString().replace("-", "").take(10).uppercase()).also { authPrefs.edit().putString(key, it).apply() }
        }
    }
    val version = remember { runCatching { @Suppress("DEPRECATION") context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "—" }.getOrDefault("—") }
    val bitmap = remember(avatarUri) { runCatching { avatarUri?.let { context.contentResolver.openInputStream(Uri.parse(it))?.use { stream -> BitmapFactory.decodeStream(stream) } } }.getOrNull() }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            avatarUri = uri.toString(); walletPrefs.edit().putString("profile_avatar_uri", avatarUri).apply()
        }
    }
    LaunchedEffect(email) {
        val now = System.currentTimeMillis()
        if (now - authPrefs.getLong("profile_last_seen", 0L) > 60_000L) {
            val old = runCatching { JSONArray(authPrefs.getString("local_login_history", "[]")) }.getOrDefault(JSONArray())
            old.put(JSONObject().put("time", now).put("device", "${Build.MANUFACTURER} ${Build.MODEL}"))
            val trimmed = JSONArray()
            for (i in (old.length() - 20).coerceAtLeast(0) until old.length()) trimmed.put(old.getJSONObject(i))
            authPrefs.edit().putString("local_login_history", trimmed.toString()).putLong("profile_last_seen", now).apply()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header()
        Text("Профиль", Modifier.padding(horizontal = 22.dp), color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF30283E), Panel)))
            .border(1.dp, Purple.copy(alpha = .24f), RoundedCornerShape(25.dp)).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(68.dp).clip(CircleShape).background(Purple), contentAlignment = Alignment.Center) {
                    if (bitmap != null) Image(bitmap.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else Text(displayInitials(name), color = White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(name.ifBlank { "Имя не указано" }, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (nickname.isBlank()) email else "@$nickname", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("NEON WALLET", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, modifier = Modifier.padding(top = 6.dp))
                }
                IconButton(onClick = { editing = true }) { Icon(Icons.Default.Edit, "Редактировать", tint = White) }
            }
            Spacer(Modifier.height(17.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.Black.copy(alpha = .2f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NEON ID", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Text(neonId, color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = {
                    val clip = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clip.setPrimaryClip(android.content.ClipData.newPlainText("NEON ID", neonId))
                }) { Icon(Icons.Default.ContentCopy, "Скопировать NEON ID", tint = Purple) }
            }
            if (accountId.isBlank()) Text("Локальный ID профиля", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text("АККАУНТ", Modifier.padding(start = 22.dp, bottom = 8.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        ProfileRow(Icons.Default.Person, "Личные данные", "Фото, имя и никнейм") { editing = true }
        ProfileRow(Icons.Default.Shield, "Центр безопасности", "Биометрия, PIN и устройства") { section = "security" }
        ProfileRow(Icons.Default.Palette, "Персонализация", "Цвет интерфейса и карты") { section = "appearance" }
        ProfileRow(Icons.Default.Notifications, "Уведомления", "Поступления, расходы и безопасность") { section = "notifications" }
        Text("ИНФОРМАЦИЯ", Modifier.padding(start = 22.dp, top = 20.dp, bottom = 8.dp), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        ProfileRow(Icons.Default.Info, "О приложении", "Версия, документы и конфиденциальность") { section = "about" }
        OutlinedButton(onClick = { signOutConfirm = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp).height(50.dp),
            shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A8A)),
            border = BorderStroke(1.dp, Color(0xFFFF8A8A).copy(alpha = .45f))) {
            Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Выйти из аккаунта")
        }
        Spacer(Modifier.height(12.dp))
    }

    if (editing) {
        var draftName by remember(name) { mutableStateOf(name) }
        var draftNick by remember(nickname) { mutableStateOf(nickname) }
        AlertDialog(onDismissRequest = { editing = false }, containerColor = Panel,
            title = { Text("Личные данные", color = White, fontWeight = FontWeight.Bold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(78.dp).clip(CircleShape).background(Color(0xFF30283E)).clickable { avatarPicker.launch(arrayOf("image/*")) }, contentAlignment = Alignment.Center) {
                        if (bitmap != null) Image(bitmap.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        else Text(displayInitials(draftName), color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = { avatarPicker.launch(arrayOf("image/*")) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Изменить фото", color = Purple) }
                OutlinedTextField(draftName, { draftName = it.take(48) }, label = { Text("Имя") }, singleLine = true)
                OutlinedTextField(draftNick, { draftNick = it.filter { c -> c.isLetterOrDigit() || c == '_' || c == '.' }.take(24) }, label = { Text("Никнейм") }, prefix = { Text("@") }, singleLine = true)
                Text("Email: $email", color = Muted, fontSize = 11.sp)
            } },
            confirmButton = { TextButton(onClick = { name = draftName.trim(); nickname = draftNick.trim().removePrefix("@"); authPrefs.edit().putString("name_$email", name).putString("nickname_$email", nickname).apply(); editing = false }) { Text("Сохранить", color = Purple) } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Отмена", color = Muted) } })
    }

    section?.let { current ->
        val title = when (current) { "security" -> "Центр безопасности"; "appearance" -> "Персонализация"; "notifications" -> "Уведомления"; "privacy" -> "Политика конфиденциальности"; "terms" -> "Условия использования"; else -> "О приложении" }
        AlertDialog(onDismissRequest = { section = null }, containerColor = Panel,
            title = { Text(title, color = White, fontWeight = FontWeight.Bold) },
            text = { Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (current) {
                    "security" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, null, tint = Purple)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("Биометрический вход", color = White, fontWeight = FontWeight.SemiBold)
                                Text("Системная биометрия Android", color = Muted, fontSize = 10.sp)
                            }
                            Switch(biometric, { enabled ->
                                if (!enabled) { biometric = false; authPrefs.edit().putBoolean("biometric_enabled", false).apply() }
                                else {
                                    val ready = BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                                    val activity = context as? FragmentActivity
                                    if (ready == BiometricManager.BIOMETRIC_SUCCESS && activity != null) {
                                        val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(context), object : BiometricPrompt.AuthenticationCallback() {
                                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                                biometric = true; authPrefs.edit().putBoolean("biometric_enabled", true).apply()
                                            }
                                        })
                                        prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("Вход в NEON WALLET").setSubtitle("Подтверди личность").setNegativeButtonText("Отмена").build())
                                    } else section = "bio_unavailable"
                                }
                            }, colors = SwitchDefaults.colors(checkedTrackColor = Purple))
                        }
                        Divider(color = White.copy(alpha = .08f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, tint = Purple)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("PIN-код", color = White, fontWeight = FontWeight.SemiBold)
                                Text(if (authPrefs.contains("pin_hash")) "PIN настроен" else "PIN не настроен", color = Muted, fontSize = 10.sp)
                            }
                            TextButton(onClick = { oldPin = ""; newPin = ""; repeatPin = ""; pinError = ""; pinEditor = true }) { Text("Изменить", color = Purple) }
                        }
                        Divider(color = White.copy(alpha = .08f))
                        Text("Устройства и история входов", color = White, fontWeight = FontWeight.SemiBold)
                        Text("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} · Это устройство", color = Muted, fontSize = 11.sp)
                        val history = remember(authPrefs.getString("local_login_history", "[]")) { runCatching { JSONArray(authPrefs.getString("local_login_history", "[]")) }.getOrDefault(JSONArray()) }
                        if (history.length() == 0) Text("История пока пуста.", color = Muted, fontSize = 11.sp)
                        else {
                            Text("Последние входы", color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            for (i in (history.length() - 1).coerceAtLeast(0) downTo (history.length() - 5).coerceAtLeast(0)) {
                                val item = history.optJSONObject(i)
                                if (item != null) Text(formatProfileTime(item.optLong("time")) + " · " + item.optString("device"), color = Muted, fontSize = 10.sp)
                            }
                        }
                        Text("Список устройств и журнал пока локальные: другие телефоны не синхронизируются.", color = Muted, fontSize = 10.sp)
                    }
                    "appearance" -> {
                        Text("Цвет одновременно применяется к профилю и карте.", color = Muted, fontSize = 12.sp)
                        AccentPalettes.forEachIndexed { index, color ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(if (selectedColor == index) color.copy(alpha = .15f) else Color.Transparent)
                                .clickable { selectedColor = index; stylePrefs.edit().putInt("selected_color", index).apply(); setWalletAccent(index) }.padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(27.dp).clip(CircleShape).background(color))
                                Text(listOf("Violet", "Ocean", "Graphite", "Amber")[index], color = White, modifier = Modifier.weight(1f).padding(start = 12.dp))
                                if (selectedColor == index) Icon(Icons.Default.CheckCircle, null, tint = color)
                            }
                        }
                    }
                    "notifications" -> {
                        Text("Выбери события, о которых приложение должно сообщать.", color = Muted, fontSize = 12.sp)
                        ProfileSwitch("Поступления", "Входящие переводы и зачисления", incoming) { incoming = it; walletPrefs.edit().putBoolean("notify_incoming", it).apply() }
                        ProfileSwitch("Расходы", "Оплаты и исходящие переводы", outgoing) { outgoing = it; walletPrefs.edit().putBoolean("notify_outgoing", it).apply() }
                        ProfileSwitch("Безопасность", "Входы и важные изменения", securityAlerts) { securityAlerts = it; walletPrefs.edit().putBoolean("notify_security", it).apply() }
                        Text("Переключатели сохраняются локально. Push-уведомления появятся после подключения сервиса уведомлений.", color = Muted, fontSize = 10.sp)
                    }
                    "about" -> {
                        Text("NEON WALLET · Версия $version", color = White, fontWeight = FontWeight.SemiBold)
                        Divider(color = White.copy(alpha = .08f))
                        Text("Условия использования", color = Purple, modifier = Modifier.clickable { section = "terms" })
                        Text("Политика конфиденциальности", color = Purple, modifier = Modifier.clickable { section = "privacy" })
                        Text("Демонстрационное приложение. Реальные банковские услуги не предоставляются.", color = Muted, fontSize = 10.sp)
                    }
                    "privacy" -> Text("Имя, никнейм, фото, настройки оформления, PIN-хэш и параметры уведомлений сохраняются локально. Данные авторизации и запросы функций могут передаваться серверу NEON WALLET. Не добавляй реальные банковские реквизиты: банковская инфраструктура в демо-приложении не подключена. Это встроенная информационная заметка, а не утверждённый юридический документ.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                    "terms" -> Text("NEON WALLET предоставляется как демонстрационный интерфейс. Баланс, карта и отдельные операции могут быть демонстрационными. Приложение не является банком, не выпускает платёжные карты и не гарантирует проведение реальных платежей.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                    else -> Text("Биометрия недоступна. Настрой отпечаток пальца или другое поддерживаемое средство биометрической аутентификации в Android.", color = Muted, fontSize = 12.sp)
                }
            } },
            confirmButton = { TextButton(onClick = { section = null }) { Text("Закрыть", color = Purple) } })
    }

    if (pinEditor) AlertDialog(onDismissRequest = { pinEditor = false }, containerColor = Panel,
        title = { Text("Изменить PIN-код", color = White, fontWeight = FontWeight.Bold) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(oldPin, { oldPin = it.filter(Char::isDigit).take(6) }, label = { Text("Текущий PIN") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation(), singleLine = true)
            OutlinedTextField(newPin, { newPin = it.filter(Char::isDigit).take(6) }, label = { Text("Новый PIN (4–6 цифр)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation(), singleLine = true)
            OutlinedTextField(repeatPin, { repeatPin = it.filter(Char::isDigit).take(6) }, label = { Text("Повтори новый PIN") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation(), singleLine = true)
            if (pinError.isNotBlank()) Text(pinError, color = Color(0xFFFF858D), fontSize = 11.sp)
        } },
        confirmButton = { TextButton(onClick = {
            when {
                !verifyPin(authPrefs, oldPin) -> pinError = "Текущий PIN введён неверно."
                newPin.length < 4 -> pinError = "Нужно минимум 4 цифры."
                newPin != repeatPin -> pinError = "PIN-коды не совпадают."
                else -> { savePin(authPrefs, newPin); pinEditor = false }
            }
        }) { Text("Сохранить", color = Purple) } },
        dismissButton = { TextButton(onClick = { pinEditor = false }) { Text("Отмена", color = Muted) } })

    if (signOutConfirm) AlertDialog(onDismissRequest = { signOutConfirm = false }, containerColor = Panel,
        title = { Text("Выйти из аккаунта?", color = White, fontWeight = FontWeight.Bold) },
        text = { Text("Текущая сессия на этом устройстве будет завершена.", color = Muted) },
        confirmButton = { TextButton(onClick = { signOutConfirm = false; onSignOut() }) { Text("Выйти", color = Color(0xFFFF8A8A)) } },
        dismissButton = { TextButton(onClick = { signOutConfirm = false }) { Text("Отмена", color = Muted) } })
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(Panel)
        .clickable(onClick = onClick).padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(Purple.copy(alpha = .14f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Purple) }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun ProfileSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Text(subtitle, color = Muted, fontSize = 10.sp) }
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Purple))
    }
}

private fun formatProfileTime(time: Long): String = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("ru")).format(Date(time))


@Composable
internal fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val items = listOf(
        Triple(Tab.HOME, "Главная", Icons.Default.Home),
        Triple(Tab.PAYMENTS, "Платежи", Icons.Default.SwapHoriz),
        Triple(Tab.CARDS, "Карты", Icons.Default.CreditCard),
        Triple(Tab.HISTORY, "История", Icons.Default.ReceiptLong),
        Triple(Tab.PROFILE, "Профиль", Icons.Default.Person)
    )
    NavigationBar(containerColor = Panel, contentColor = White) {
        items.forEach { (tab, label, icon) ->
            NavigationBarItem(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 9.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Purple,
                    selectedTextColor = Purple,
                    indicatorColor = Purple.copy(alpha = .14f),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}
