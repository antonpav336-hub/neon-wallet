package com.basalt.vpn

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(11, 15, 18)
    private val panel = Color.rgb(23, 30, 35)
    private val panel2 = Color.rgb(29, 38, 44)
    private val white = Color.rgb(237, 243, 246)
    private val muted = Color.rgb(143, 159, 168)
    private val accent = Color.rgb(166, 196, 211)
    private var selectedServer = "Германия · Frankfurt"
    private var page = "home"
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun shell(title: String, subtitle: String): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(22), dp(26), dp(22), dp(16))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        header.addView(label("◈  BASALT", 25f, white, true))
        header.addView(label("PRIVATE NETWORK  •  ANDROID", 9f, muted, false).apply {
            letterSpacing = .18f
            setPadding(0, dp(5), 0, dp(24))
        })
        if (title.isNotEmpty()) {
            header.addView(label(title, 23f, white, true))
            header.addView(label(subtitle, 12f, muted, false).apply {
                setPadding(0, dp(5), 0, dp(18))
            })
        }
        root.addView(header)
        return root
    }

    private fun showHome() {
        page = "home"
        val layout = shell("", "")
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(label("ТВОЁ СОЕДИНЕНИЕ", 10f, muted, true).apply {
            letterSpacing = .16f
            setPadding(0, dp(10), 0, dp(12))
        })
        val hero = card(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(28), dp(18), dp(26))
            addView(label("◉", 62f, accent, false).apply { gravity = Gravity.CENTER })
            addView(label("НЕ ПОДКЛЮЧЕНО", 14f, white, true).apply {
                gravity = Gravity.CENTER
                letterSpacing = .12f
                setPadding(0, dp(12), 0, dp(7))
            })
            addView(label("Добавь сервер, чтобы включить защиту", 12f, muted, false).apply {
                gravity = Gravity.CENTER
            })
        })
        content.addView(hero)
        val connect = button("ПОДКЛЮЧИТЬСЯ", true)
        connect.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("BASALT ещё не настроен")
                .setMessage("Это тестовая версия интерфейса. VPN-движок и сервер пока не подключены, поэтому реальное соединение не запускается.")
                .setPositiveButton("Понятно", null)
                .show()
        }
        content.addView(connect, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(16) })

        content.addView(label("ТЕКУЩИЙ СЕРВЕР", 10f, muted, true).apply {
            letterSpacing = .15f
            setPadding(0, dp(26), 0, dp(10))
        })
        content.addView(serverTile(selectedServer, "Выбран · VPN пока не активен") {
            showServers()
        })
        content.addView(label("БЫСТРЫЙ ОБЗОР", 10f, muted, true).apply {
            letterSpacing = .15f
            setPadding(0, dp(24), 0, dp(10))
        })
        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        metrics.addView(metric("ЗАДЕРЖКА", "—", "мс"), LinearLayout.LayoutParams(0, dp(92), 1f))
        metrics.addView(space(10), LinearLayout.LayoutParams(dp(10), 1))
        metrics.addView(metric("СКОРОСТЬ", "—", "Мбит/с"), LinearLayout.LayoutParams(0, dp(92), 1f))
        content.addView(metrics)
        scroll.addView(content)
        layout.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(bottomNav("home"))
        setContentView(layout)
    }

    private fun showServers() {
        page = "servers"
        val layout = shell("Серверы", "Выбери расположение для будущего подключения")
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(label("ЕВРОПА", 10f, muted, true).apply {
            letterSpacing = .15f
            setPadding(0, dp(10), 0, dp(12))
        })
        listOf(
            "Германия · Frankfurt" to "DE  ·  Рекомендуемый",
            "Нидерланды · Amsterdam" to "NL  ·  Резервный",
            "Финляндия · Helsinki" to "FI  ·  Резервный",
            "Польша · Warsaw" to "PL  ·  Резервный"
        ).forEach { (name, detail) ->
            content.addView(serverTile(name, detail) {
                selectedServer = name
                Toast.makeText(this, "Выбран сервер: $name", Toast.LENGTH_SHORT).show()
                showServers()
            }, LinearLayout.LayoutParams(-1, dp(74)).apply { bottomMargin = dp(9) })
        }
        content.addView(label("Серверы показаны как демонстрационные варианты. Они пока не подключены к инфраструктуре BASALT.", 11f, muted, false).apply {
            setPadding(2, dp(12), 2, 0)
        })
        layout.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(bottomNav("servers"))
        setContentView(layout)
    }

    private fun showSettings() {
        page = "settings"
        val layout = shell("Настройки", "Управление приложением BASALT")
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(settingRow("Автоподключение", "После запуска приложения"))
        content.addView(settingRow("Автовосстановление", "Переподключение при обрыве"))
        content.addView(settingRow("Защита от утечек", "Kill switch · требует VPN-движок"))
        content.addView(settingRow("Протокол", "Будет доступен после настройки сервера"))
        content.addView(button("ПРОВЕРИТЬ СЕТЬ", false).apply {
            setOnClickListener { showDiagnostics() }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(18) })
        content.addView(label("BASALT 0.1.0 · TEST BUILD", 10f, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        })
        layout.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(bottomNav("settings"))
        setContentView(layout)
    }

    private fun showDiagnostics() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val internet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val type = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Мобильная сеть"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            else -> "Не определено"
        }
        AlertDialog.Builder(this)
            .setTitle("Диагностика сети")
            .setMessage("Тип сети: $type\nДоступ к интернету: ${if (internet) "обнаружен" else "не обнаружен"}\nПроверка Android: ${if (validated) "пройдена" else "не пройдена"}\nVPN BASALT: не настроен")
            .setPositiveButton("Готово", null)
            .show()
    }

    private fun serverTile(name: String, detail: String, action: () -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(panel, 16)
            setOnClickListener { action() }
        }
        val flag = label("◈", 20f, accent, true)
        row.addView(flag, LinearLayout.LayoutParams(dp(34), -2))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(label(name, 13f, white, true))
        texts.addView(label(detail, 10f, muted, false).apply { setPadding(0, dp(4), 0, 0) })
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label(if (name == selectedServer) "✓" else "›", 18f, accent, true))
        return row
    }

    private fun settingRow(title: String, detail: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(panel, 14)
        }
        row.addView(label(title, 13f, white, true))
        row.addView(label(detail, 10f, muted, false).apply { setPadding(0, dp(5), 0, 0) })
        return row.apply {
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = dp(9)
            layoutParams = lp
        }
    }

    private fun metric(title: String, value: String, unit: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(panel, 14)
        }
        box.addView(label(title, 9f, muted, true))
        box.addView(label("$value $unit", 20f, white, true).apply { setPadding(0, dp(7), 0, 0) })
        return box
    }

    private fun bottomNav(active: String): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(4))
        }
        listOf("home" to "Главная", "servers" to "Серверы", "settings" to "Настройки").forEach { (id, title) ->
            val item = TextView(this).apply {
                text = (if (active == id) "●  " else "○  ") + title
                textSize = 10f
                gravity = Gravity.CENTER
                setTextColor(if (active == id) accent else muted)
                setPadding(dp(5), dp(10), dp(5), dp(10))
                setOnClickListener {
                    when (id) {
                        "home" -> showHome()
                        "servers" -> showServers()
                        else -> showSettings()
                    }
                }
            }
            bar.addView(item, LinearLayout.LayoutParams(0, dp(42), 1f))
        }
        return bar
    }

    private fun card(child: View): View = LinearLayout(this).apply {
        background = rounded(panel, 20)
        addView(child)
    }

    private fun button(text: String, primary: Boolean): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 13f
        letterSpacing = .08f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (primary) bg else white)
        background = rounded(if (primary) accent else panel2, 15)
        minHeight = dp(48)
        stateListAnimator = null
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(width: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(width), 1) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
