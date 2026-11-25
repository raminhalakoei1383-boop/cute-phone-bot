package com.example.cutebot

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "سلام! من ربات بامزه‌ام 🤖\nاول این سه مرحله رو انجام بده:"
            textSize = 18f
        })

        root.addView(Button(this).apply {
            text = "۱) اجازه نمایش روی برنامه‌ها"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
            }
        })

        root.addView(Button(this).apply {
            text = "۲) فعال‌سازی «کنترل گوشی» در دسترس‌پذیری"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })

        root.addView(Button(this).apply {
            text = "۳) بیدار کردن ربات 🤖"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startForegroundService(Intent(this@MainActivity, BotOverlayService::class.java))
                    finish()
                } else {
                    Toast.makeText(this@MainActivity, "اول مرحله ۱ رو انجام بده", Toast.LENGTH_LONG).show()
                }
            }
        })

        root.addView(Button(this).apply {
            text = "خاموش کردن ربات 👋"
            setOnClickListener { stopService(Intent(this@MainActivity, BotOverlayService::class.java)) }
        })

        setContentView(root)
    }
}
