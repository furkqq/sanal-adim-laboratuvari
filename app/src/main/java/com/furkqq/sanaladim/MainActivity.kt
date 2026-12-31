package com.furkqq.sanaladim

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private var steps = 0
    private var running = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var counter: TextView
    private lateinit var status: TextView
    private lateinit var history: TextView
    private val events = mutableListOf<String>()
    private val prefs by lazy { getSharedPreferences("local_simulator", MODE_PRIVATE) }

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            steps += 10
            addEvent("+10 sanal adım (otomatik)")
            render()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        steps = prefs.getInt("steps", 0)
        buildScreen()
        render()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }

        val title = TextView(this).apply {
            text = "Sanal Adım Laboratuvarı"
            textSize = 25f
            setTextColor(0xFF172033.toInt())
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Yerel test paneli • Türkçe"
            textSize = 14f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 6, 0, 18)
        }
        root.addView(subtitle)

        counter = TextView(this).apply {
            textSize = 42f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF2457C5.toInt())
            setPadding(12, 22, 12, 8)
        }
        root.addView(counter)

        status = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFF3D526D.toInt())
            setPadding(0, 0, 0, 18)
        }
        root.addView(status)

        val amounts = listOf(100, 500, 1000, 5000)
        val labels = listOf("+100", "+500", "+1.000", "+5.000")
        for (i in amounts.indices step 2) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(makeButton(labels[i]) { addSteps(amounts[i]) }, weighted())
            row.addView(makeButton(labels[i + 1]) { addSteps(amounts[i + 1]) }, weighted())
            root.addView(row)
        }

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(makeButton(if (running) "Durdur" else "Otomatik başlat") {
            running = !running
            if (running) handler.post(tick) else handler.removeCallbacks(tick)
            render()
            rebuildControls(controls)
        }, weighted())
        controls.addView(makeButton("Sıfırla") {
            running = false
            handler.removeCallbacks(tick)
            steps = 0
            addEvent("Sayaç sıfırlandı")
            save()
            render()
            rebuildControls(controls)
        }, weighted())
        root.addView(controls)

        val note = TextView(this).apply {
            text = "ÖNEMLİ: Bu ekrandaki sayılar yalnızca bu uygulamada saklanan test verileridir. Health Connect'e, Samsung Health'e veya başka bir uygulamaya yazılmaz; gerçek adımları ya da puanları değiştirmez."
            textSize = 13f
            setTextColor(0xFF8A4B12.toInt())
            setPadding(14, 18, 14, 18)
            setBackgroundColor(0xFFFFF0D9.toInt())
        }
        val historyTitle = TextView(this).apply {
            text = "Test geçmişi"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF172033.toInt())
            setPadding(0, 18, 0, 8)
        }
        history = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFF39465A.toInt())
        }
        root.addView(note)
        root.addView(historyTitle)
        root.addView(history)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun rebuildControls(row: LinearLayout) {
        row.removeAllViews()
        row.addView(makeButton(if (running) "Durdur" else "Otomatik başlat") {
            running = !running
            if (running) handler.post(tick) else handler.removeCallbacks(tick)
            render()
            rebuildControls(row)
        }, weighted())
        row.addView(makeButton("Sıfırla") {
            running = false
            handler.removeCallbacks(tick)
            steps = 0
            addEvent("Sayaç sıfırlandı")
            save()
            render()
            rebuildControls(row)
        }, weighted())
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 14f
            setOnClickListener { action() }
        }

    private fun weighted() = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
        setMargins(4, 5, 4, 5)
    }

    private fun addSteps(value: Int) {
        steps += value
        addEvent("+$value sanal adım")
        save()
        render()
    }

    private fun addEvent(message: String) {
        events.add(0, message)
        if (events.size > 8) events.removeAt(events.lastIndex)
    }

    private fun save() {
        prefs.edit().putInt("steps", steps).apply()
    }

    private fun render() {
        counter.text = "%,d".format(steps).replace(',', '.')
        status.text = if (running) "Otomatik simülasyon çalışıyor" else "Otomatik simülasyon duraklatıldı"
        history.text = if (events.isEmpty()) "Henüz test işlemi yok." else events.joinToString("\n") { "• $it" }
        save()
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(tick)
        super.onDestroy()
    }
}
