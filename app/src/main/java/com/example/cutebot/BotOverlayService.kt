package com.example.cutebot

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import kotlin.math.abs

class BotOverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var bot: BotFaceView
    private lateinit var botParams: WindowManager.LayoutParams
    private var menuView: View? = null
    private var menuParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startAsForeground()

        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        bot = BotFaceView(this)
        botParams = WindowManager.LayoutParams(
            dp(72), dp(72),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(12)
            y = dp(220)
        }
        bot.setOnTouchListener(dragOrTap())
        wm.addView(bot, botParams)
    }

    override fun onDestroy() {
        closeMenu()
        runCatching { wm.removeView(bot) }
        super.onDestroy()
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "ربات بامزه", NotificationManager.IMPORTANCE_LOW)
        )
        val notification: Notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("ربات بامزه فعاله 🤖")
            .setContentText("برای کار با من، روی ربات بزن")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(NOTIF_ID, notification)
    }

    private fun dragOrTap(): View.OnTouchListener {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        val slop = dp(6)
        return View.OnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY
                    startX = botParams.x; startY = botParams.y
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX
                    val dy = e.rawY - downY
                    if (abs(dx.toInt()) > slop || abs(dy.toInt()) > slop) moved = true
                    botParams.x = startX + dx.toInt()
                    botParams.y = startY + dy.toInt()
                    wm.updateViewLayout(bot, botParams)
                    placeMenu()
                }
                MotionEvent.ACTION_UP -> if (!moved) toggleMenu()
            }
            true
        }
    }

    private fun toggleMenu() {
        if (menuView != null) closeMenu() else openMenu()
    }

    private fun openMenu() {
        val items: List<Pair<String, () -> Unit>> = listOf(
            "🎤 دستور صوتی" to { startActivity(Intent(applicationContext, VoiceActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
            "🔦 چراغ قوه" to { say(BotActions.toggleFlashlight(applicationContext)) },
            "🔊 صدا بیشتر" to { say(BotActions.volume(applicationContext, up = true)) },
            "🔉 صدا کمتر" to { say(BotActions.volume(applicationContext, up = false)) },
            "🔋 وضعیت باتری" to { say(BotActions.batteryLevel(applicationContext)) },
            "⏱ تایمر ۵ دقیقه" to { say(BotActions.setTimer(applicationContext, 5)) },
            "📷 دوربین" to { say(BotActions.camera(applicationContext)) },
            "🌐 مرورگر" to { say(BotActions.openUrl(applicationContext, "https://www.google.com")) },
            "🏠 خانه" to { control { it.global(AccessibilityService.GLOBAL_ACTION_HOME) } },
            "🔙 برگشت" to { control { it.global(AccessibilityService.GLOBAL_ACTION_BACK) } },
            "📋 برنامه‌های اخیر" to { control { it.global(AccessibilityService.GLOBAL_ACTION_RECENTS) } },
            "🔔 اعلان‌ها" to { control { it.global(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS) } },
            "⚙️ تنظیمات سریع" to { control { it.global(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS) } },
            "📜 اسکرول پایین" to { control { it.scrollDown() } },
            "❌ بستن منو" to { closeMenu() },
            "👋 خداحافظ" to { stopSelf() }
        )

        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#F2FFFFFF"))
            }
        }
        items.forEach { (label, action) ->
            inner.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener {
                    closeMenu()
                    action()
                }
            })
        }

        val scroll = ScrollView(this).apply { addView(inner) }
        menuParams = WindowManager.LayoutParams(
            dp(210), dp(420),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        menuView = scroll
        wm.addView(scroll, menuParams)
        placeMenu()
    }

    private fun placeMenu() {
        val v = menuView ?: return
        val p = menuParams ?: return
        p.x = botParams.x
        p.y = botParams.y + dp(80)
        wm.updateViewLayout(v, p)
    }

    private fun closeMenu() {
        menuView?.let { runCatching { wm.removeView(it) } }
        menuView = null
        menuParams = null
    }

    private fun control(action: (PhoneControlService) -> Boolean) {
        val svc = PhoneControlService.instance
        if (svc == null) {
            say("اول «کنترل گوشی» رو از تنظیمات دسترس‌پذیری فعال کن 🙏")
        } else {
            say(if (action(svc)) "انجام شد ✅" else "الان نشد، دوباره امتحان کن")
        }
    }

    private fun say(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "cutebot"
        private const val NOTIF_ID = 1
    }
}
