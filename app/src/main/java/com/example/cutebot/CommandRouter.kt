package com.example.cutebot

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent

/** Turns a recognized sentence (Persian or English) into a phone action. */
object CommandRouter {

    fun run(ctx: Context, raw: String): String {
        val t = raw.trim().lowercase()
        fun has(vararg words: String) = words.any { t.contains(it) }
        val control = PhoneControlService.instance

        fun global(action: Int, ok: String): String = when {
            control == null -> "اول «کنترل گوشی» رو فعال کن 🙏"
            control.global(action) -> ok
            else -> "الان نشد، دوباره بگو"
        }

        return when {
            has("باز کن", "بازکن", "اجرا کن", "open") -> openByName(ctx, t)
            has("خانه", "home") -> global(AccessibilityService.GLOBAL_ACTION_HOME, "رفتم خانه 🏠")
            has("برگرد", "برگشت", "back") -> global(AccessibilityService.GLOBAL_ACTION_BACK, "برگشتم 🔙")
            has("اخیر", "recent") -> global(AccessibilityService.GLOBAL_ACTION_RECENTS, "برنامه‌های اخیر 📋")
            has("اعلان", "notif") -> global(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS, "اعلان‌ها 🔔")
            has("تنظیمات سریع", "quick") -> global(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS, "تنظیمات سریع ⚙️")
            has("اسکرول", "پایین", "scroll") -> if (control?.scrollDown() == true) "اسکرول کردم 📜" else "الان نشد، دوباره بگو"
            has("چراغ", "flash", "torch") -> BotActions.toggleFlashlight(ctx)
            has("صدا بیشتر", "بلندتر", "louder") -> BotActions.volume(ctx, up = true)
            has("صدا کمتر", "آرام‌تر", "quieter") -> BotActions.volume(ctx, up = false)
            has("باتری", "battery") -> BotActions.batteryLevel(ctx)
            has("دوربین", "camera") -> BotActions.camera(ctx)
            has("تایمر", "timer") -> BotActions.setTimer(ctx, 5)
            else -> "دستور رو نفهمیدم: $raw"
        }
    }

    private fun openByName(ctx: Context, t: String): String {
        val query = t.replace("باز کن", "").replace("بازکن", "")
            .replace("اجرا کن", "").replace("open", "").trim()
        if (query.isEmpty()) return "اسم برنامه رو بگو"
        val pm = ctx.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val app = pm.queryIntentActivities(launcher, 0).firstOrNull {
            it.loadLabel(pm).toString().lowercase().contains(query)
        } ?: return "برنامه «$query» رو پیدا نکردم"
        val intent = pm.getLaunchIntentForPackage(app.activityInfo.packageName)
            ?: return "نتونستم بازش کنم"
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val label = app.loadLabel(pm)
        return "باز کردم: $label 🚀"
    }
}
