package com.basalt.vpn

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 14, 17)
    private val panel = Color.rgb(20, 27, 32)
    private val panelRaised = Color.rgb(27, 36, 42)
    private val line = Color.rgb(48, 62, 70)
    private val white = Color.rgb(235, 242, 245)
    private val muted = Color.rgb(139, 157, 167)
    private val accent = Color.rgb(164, 196, 211)
    private var selectedServer = "Польша · Warsaw"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun shell(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(22), dp(20), dp(22), dp(10))
        }
        root.addView(label("◈  BASALT", 24f, white, true))
        root.addView(label("Private network  ·  Android", 11f, muted, false).apply {
            setPadding(0, dp(3), 0, dp(15))
        })
        return root
    }

    private fun showHome() {
        val layout = shell()

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(label("Подключение", 20f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
            addView(pill("PREVIEW", accent))
        }
        layout.addView(top)
        layout.addView(label("Твой защищённый маршрут", 12f, muted, false).apply {
            setPadding(0, dp(4), 0, dp(14))
        })

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = bordered(panel, 22, line)
        }

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val ring = TextView(this).apply {
            text = "◉"
            textSize = 39f
            gravity = Gravity.CENTER
            setTextColor(accent)
            background = bordered(panelRaised, 100, Color.rgb(76, 105, 119))
        }
        statusRow.addView(ring, LinearLayout.LayoutParams(dp(72), dp(72)))
        val statusText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
            addView(label("Не подключено", 17f, white, true))
            addView(label("Локация выбрана · туннель не активен", 11f, muted, false).apply {
                setPadding(0, dp(5), 0, 0)
            })
        }
        statusRow.addView(statusText, LinearLayout.LayoutParams(0, -2, 1f))
        hero.addView(statusRow)

        val hairline = View(this).apply { setBackgroundColor(line) }
        hero.addView(hairline, LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(15)
            bottomMargin = dp(13)
        })

        val routeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val routeInfo = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        routeInfo.addView(label("Текущая локация", 10f, muted, false))
        routeInfo.addView(label(selectedServer, 14f, white, true).apply {
            setPadding(0, dp(3), 0, 0)
        })
        routeRow.addView(routeInfo, LinearLayout.LayoutParams(0, -2, 1f))
        routeRow.addView(label("Изменить  ›", 11f, accent, true).apply {
            setOnClickListener { showServers() }
        })
        hero.addView(routeRow)

        layout.addView(hero, LinearLayout.LayoutParams(-1, -2))

        val connect = Button(this).apply {
            text = "Подключить"
            isAllCaps = false
            textSize = 15f
            letterSpacing = .01f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.rgb(10, 17, 21))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(181, 207, 219), Color.rgb(139, 174, 190))
            ).apply { cornerRadius = dp(16).toFloat() }
            elevation = dp(3).toFloat()
            stateListAnimator = null
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("BASALT · Preview")
                    .setMessage("Интерфейс готов к тестированию, но VPN-движок и реальные серверные адреса ещё не подключены. Поэтому соединение пока не запускается.")
                    .setPositiveButton("Понятно", null)
                    .show()
            }
        }
        layout.addView(connect, LinearLayout.LayoutParams(-1, dp(52)).apply {
            topMargin = dp(13)
        })

        layout.addView(label("Состояние сети", 16f, white, true).apply {
            setPadding(0, dp(20), 0, dp(10))
        })

        val metrics = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        metrics.addView(metric("Пинг до сервера", "—", "endpoint не задан"), LinearLayout.LayoutParams(0, dp(82), 1f))
        metrics.addView(View(this), LinearLayout.LayoutParams(dp(9), 1))
        metrics.addView(metric("Режим", "Preview", "VPN ещё не активен"), LinearLayout.LayoutParams(0, dp(82), 1f))
        layout.addView(metrics)

        layout.addView(label("Сервер выбран · подключение ожидает настройки инфраструктуры", 10f, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(4))
        }, LinearLayout.LayoutParams(-1, 0, 1f))

        layout.addView(bottomNav("home"))
        setContentView(layout)
    }

    private fun showServers() {
        val layout = shell()
        layout.addView(label("Серверы", 22f, white, true))
        layout.addView(label("Выбери расположение", 12f, muted, false).apply {
            setPadding(0, dp(4), 0, dp(18))
        })
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(
            "Германия · Frankfurt" to "DE  ·  Региональный узел",
            "Нидерланды · Amsterdam" to "NL  ·  Региональный узел",
            "Финляндия · Helsinki" to "FI  ·  Региональный узел",
            "Польша · Warsaw" to "PL  ·  Выбранная локация"
        ).forEach { (name, detail) ->
            content.addView(serverTile(name, detail) {
                selectedServer = name
                Toast.makeText(this, "Выбрано: $name", Toast.LENGTH_SHORT).show()
                showServers()
            }, LinearLayout.LayoutParams(-1, dp(70)).apply { bottomMargin = dp(9) })
        }
        layout.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(label("Демонстрационные локации · реальные VPN-серверы ещё не подключены", 10f, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        })
        layout.addView(bottomNav("servers"))
        setContentView(layout)
    }

    private fun showSettings() {
        val layout = shell()
        layout.addView(label("Настройки", 22f, white, true))
        layout.addView(label("Управление BASALT", 12f, muted, false).apply {
            setPadding(0, dp(4), 0, dp(18))
        })
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(settingRow("Автоподключение", "Запуск соединения при открытии"))
        content.addView(settingRow("Автовосстановление", "Переподключение после обрыва"))
        content.addView(settingRow("Защита от утечек", "Kill switch · появится с VPN-движком"))
        content.addView(settingRow("Протокол", "Будет доступен после настройки сервера"))
        content.addView(actionButton("Проверить сеть", false).apply {
            setOnClickListener { showDiagnostics() }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12) })
        layout.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(label("BASALT 0.2.0 · TEST BUILD", 10f, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(10))
        })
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
        val internetStatus = if (internet) "обнаружен" else "не обнаружен"
        val androidStatus = if (validated) "пройдена" else "не пройдена"
        AlertDialog.Builder(this)
            .setTitle("Диагностика сети")
            .setMessage("Тип сети: $type\nДоступ к интернету: $internetStatus\nПроверка Android: $androidStatus\nVPN BASALT: не настроен")
            .setPositiveButton("Готово", null)
            .show()
    }

    private fun serverTile(name: String, detail: String, action: () -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = bordered(panel, 15, line)
            setOnClickListener { action() }
        }
        row.addView(label("◈", 19f, accent, true), LinearLayout.LayoutParams(dp(34), -2))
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
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = bordered(panel, 14, line)
        }
        row.addView(label(title, 13f, white, true))
        row.addView(label(detail, 10f, muted, false).apply { setPadding(0, dp(5), 0, 0) })
        return row.apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
        }
    }

    private fun metric(title: String, value: String, detail: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(10), dp(10), dp(10))
            background = bordered(panel, 15, line)
        }
        box.addView(label(title, 10f, muted, false))
        box.addView(label(value, 18f, white, true).apply {
            setPadding(0, dp(3), 0, dp(1))
        })
        box.addView(label(detail, 9f, muted, false))
        return box
    }

    private fun pill(text: String, color: Int): View = TextView(this).apply {
        this.text = text
        textSize = 9f
        letterSpacing = .12f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        setPadding(dp(10), dp(6), dp(10), dp(6))
        background = bordered(panelRaised, 30, line)
    }

    private fun bottomNav(active: String): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, dp(2))
            background = bordered(panel, 18, line)
        }
        listOf(
            Triple("home", "⌂", "Главная"),
            Triple("servers", "◈", "Серверы"),
            Triple("settings", "⚙", "Настройки")
        ).forEach { (id, symbol, title) ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(3), 0, dp(3))
                setOnClickListener {
                    when (id) {
                        "home" -> showHome()
                        "servers" -> showServers()
                        else -> showSettings()
                    }
                }
            }
            item.addView(label(symbol, 17f, if (active == id) accent else muted, true).apply {
                gravity = Gravity.CENTER
            })
            item.addView(label(title, 9f, if (active == id) white else muted, active == id).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(2), 0, 0)
            })
            bar.addView(item, LinearLayout.LayoutParams(0, dp(43), 1f))
        }
        return bar
    }

    private fun actionButton(text: String, primary: Boolean): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setTextColor(if (primary) bg else white)
        background = bordered(if (primary) accent else panelRaised, 15, line)
        stateListAnimator = null
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            fontFeatureSettings = "tnum"
        }

    private fun bordered(color: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
