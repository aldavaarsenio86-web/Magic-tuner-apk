package com.dapa.magictuner

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.DisplayMetrics
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy {
        getSharedPreferences("dapa_tuner", Context.MODE_PRIVATE)
    }

    private val gamePackage = "com.dts.freefiremax"
    private lateinit var selected: TextView

    private val presets = listOf(
        "BURIC BANGET",
        "LOW",
        "BALANCED",
        "HD",
        "ULTRA",
        "CUSTOM"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 9, 20)
        window.navigationBarColor = Color.rgb(9, 9, 20)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 22)
            setBackgroundColor(Color.rgb(9, 9, 20))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)

        content.addView(label("DAPA", 34, "#C084FC", true))
        content.addView(label("MAGIC TUNER PRO", 20, "#FFFFFF", true))
        content.addView(label("GRAPHICS PROFILE • DPI SAFE", 12, "#9CA3AF", true))

        content.addView(space(18))
        content.addView(card("DEVICE STATUS", deviceInfo()))
        content.addView(space(12))

        val installed = isGameInstalled()
        content.addView(
            label(
                if (installed) "Free Fire MAX terdeteksi"
                else "Free Fire MAX belum terdeteksi",
                14,
                if (installed) "#86EFAC" else "#FBBF24",
                true
            )
        )

        content.addView(space(16))
        content.addView(label("PILIH PRESET GRAFIK", 16, "#FFFFFF", true))

        selected = label(
            "Preset aktif: ${prefs.getString("preset", "BALANCED")}",
            14, "#C4B5FD", true
        )
        content.addView(selected)

        presets.forEach { name ->
            val button = Button(this).apply {
                text = name
                isAllCaps = false
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(42, 28, 67))

                setOnClickListener {
                    prefs.edit().putString("preset", name).apply()
                    selected.text = "Preset tersimpan: $name"
                    Toast.makeText(
                        this@MainActivity,
                        "Profil $name disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            content.addView(
                button,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = 8
                }
            )
        }

        content.addView(space(10))

        content.addView(actionButton("BUKA FREE FIRE MAX") {
            val launch = packageManager.getLaunchIntentForPackage(gamePackage)
            if (launch != null) startActivity(launch)
            else Toast.makeText(
                this,
                "Free Fire MAX tidak ditemukan",
                Toast.LENGTH_LONG
            ).show()
        })

        content.addView(actionButton("RESET PRESET DEFAULT") {
            prefs.edit().putString("preset", "BALANCED").apply()
            selected.text = "Preset aktif: BALANCED"
        })

        content.addView(space(14))

        content.addView(
            card(
                "CATATAN",
                "Aplikasi menyimpan profil pilihan dan memeriksa perangkat. " +
                "Pengaturan ini tidak mengubah file internal Free Fire MAX. " +
                "DPI Android tidak diubah."
            )
        )

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun isGameInstalled(): Boolean {
        return try {
            packageManager.getPackageInfo(gamePackage, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun deviceInfo(): String {
        val dm = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(dm)

        val hz = windowManager.defaultDisplay.refreshRate
        val ram = Runtime.getRuntime().maxMemory() / (1024 * 1024)

        return "Model: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                "Android: ${Build.VERSION.RELEASE}\n" +
                "Resolusi: ${dm.widthPixels} x ${dm.heightPixels}\n" +
                "Refresh rate: ${"%.0f".format(hz)} Hz\n" +
                "Heap aplikasi: $ram MB\nDPI: tidak diubah"
    }

    private fun label(
        text: String,
        size: Int,
        color: String,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(Color.parseColor(color))
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 3, 0, 5)
        }
    }

    private fun card(title: String, body: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.rgb(25, 22, 40))
        }

        box.addView(label(title, 13, "#C084FC", true))
        box.addView(label(body, 13, "#E5E7EB", false))
        return box
    }

    private fun actionButton(
        text: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(126, 34, 206))
            setOnClickListener { action() }
        }
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, height)
        }
    }
}
