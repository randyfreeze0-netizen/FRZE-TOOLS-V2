package com.frze.tools

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 9, 11)
    private val panel = Color.rgb(24, 24, 27)
    private val red = Color.rgb(225, 29, 72)
    private val white = Color.WHITE
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun base(title: String): LinearLayout {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 28)
            setBackgroundColor(bg)
        }
        scroll.addView(content)
        setContentView(scroll)
        addText("FRZE TOOLS!", 27, red, true)
        addText(title, 15, Color.LTGRAY, false)
        return content
    }

    private fun addText(value: String, size: Int, color: Int, bold: Boolean) {
        content.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 8, 0, 8)
        })
    }

    private fun card(title: String, detail: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(panel)
        }
        box.addView(TextView(this).apply {
            text = title; textSize = 17f; setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        })
        box.addView(TextView(this).apply {
            text = detail; textSize = 13f; setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 0)
        })
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 10, 0, 4)
        content.addView(box, lp)
    }

    private fun action(label: String, onClick: () -> Unit) {
        content.addView(Button(this).apply {
            text = label
            setTextColor(white)
            setBackgroundColor(red)
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 8, 0, 4) })
    }

    private fun showHome() {
        base("GAME SPACE  •  PERFORMANCE TOOLS")
        card("Selamat datang", "Pusat alat gaming Android dengan tampilan hitam dan crimson.")
        action("GAME SPACE") { showGames() }
        action("DEVICE MONITOR") { showMonitor() }
        action("PERFORMANCE PROFILES") { showProfiles() }
        action("ABOUT") { showAbout() }
        addText("FRZE TOOLS!  •  VERSION 1.0.0", 11, Color.GRAY, false)
    }

    private fun showGames() {
        base("GAME SPACE")
        card("Aplikasi terpasang", "Pilih game dari daftar untuk membukanya.")
        val pm = packageManager
        val apps = if (Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }
        var count = 0
        for (app in apps.sortedBy { pm.getApplicationLabel(it).toString().lowercase() }) {
            val launch = pm.getLaunchIntentForPackage(app.packageName) ?: continue
            val name = pm.getApplicationLabel(app).toString()
            if (app.packageName == packageName) continue
            action("▶  $name") { startActivity(launch) }
            count++
            if (count >= 60) break
        }
        action("KEMBALI") { showHome() }
    }

    private fun showMonitor() {
        base("DEVICE MONITOR")
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val stat = StatFs(Environment.getDataDirectory().path)
        val free = stat.availableBytes / (1024L * 1024L * 1024L)
        val total = stat.totalBytes / (1024L * 1024L * 1024L)
        val runtime = Runtime.getRuntime()
        val usedRam = (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)
        card("Baterai", if (level >= 0) "$level%" else "Tidak tersedia")
        card("Penyimpanan internal", "$free GB tersedia dari $total GB")
        card("Memori aplikasi", "$usedRam MB digunakan oleh proses FRZE TOOLS!")
        card("Perangkat", "${Build.MANUFACTURER} ${Build.MODEL}")
        card("Android", "Versi ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        card("Catatan", "FPS dan suhu real-time game lain memerlukan dukungan/perizinan tambahan.")
        action("REFRESH") { showMonitor() }
        action("KEMBALI") { showHome() }
    }

    private fun showProfiles() {
        base("PERFORMANCE PROFILES")
        card("Balanced", "Profil aman untuk penggunaan harian. Pilihan ini hanya menyimpan preferensi di aplikasi.")
        card("Gaming", "Tutup aplikasi yang tidak diperlukan secara manual dan aktifkan mode game perangkat.")
        card("Battery Saver", "Gunakan pengaturan hemat daya bawaan Android.")
        action("BALANCED  ✓") { card("Dipilih", "Profil Balanced dipilih.") }
        action("GAMING") { card("Dipilih", "Profil Gaming dipilih. Tidak mengubah pengaturan sistem.") }
        action("BATTERY SAVER") { card("Dipilih", "Profil Battery Saver dipilih.") }
        action("KEMBALI") { showHome() }
    }

    private fun showAbout() {
        base("ABOUT")
        card("FRZE TOOLS!", "Android Studio starter project. Tanpa layar lisensi.")
        card("Keterangan", "Fitur sistem seperti overlay di atas game, pengubahan FPS global, touch mapping, dan resolusi global belum diimplementasikan.")
        action("KEMBALI") { showHome() }
    }
}
