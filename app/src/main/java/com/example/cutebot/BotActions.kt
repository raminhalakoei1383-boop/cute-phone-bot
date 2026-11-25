package com.example.cutebot

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.MediaStore

object BotActions {

    private var torchOn = false

    fun toggleFlashlight(ctx: Context): String = try {
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        torchOn = !torchOn
        cm.setTorchMode(cm.cameraIdList.first(), torchOn)
        if (torchOn) "چراغ قوه روشن شد 🔦" else "چراغ قوه خاموش شد"
    } catch (e: Exception) {
        "چراغ قوه کار نکرد: ${e.message}"
    }

    fun volume(ctx: Context, up: Boolean): String {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
        return if (up) "صدا بیشتر شد 🔊" else "صدا کمتر شد 🔉"
    }

    fun batteryLevel(ctx: Context): String {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return "باتری: $level٪ 🔋"
    }

    fun setTimer(ctx: Context, minutes: Int): String = launch(
        ctx,
        Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            .putExtra(AlarmClock.EXTRA_MESSAGE, "ربات بامزه"),
        "تایمر $minutes دقیقه‌ای گذاشتم ⏱"
    )

    fun camera(ctx: Context): String = launch(
        ctx, Intent(MediaStore.ACTION_IMAGE_CAPTURE), "دوربین باز شد 📷"
    )

    fun openUrl(ctx: Context, url: String): String = launch(
        ctx, Intent(Intent.ACTION_VIEW, Uri.parse(url)), "باز کردم 🌐"
    )

    fun openApp(ctx: Context, packageName: String): String {
        val intent = ctx.packageManager.getLaunchIntentForPackage(packageName)
            ?: return "این برنامه روی گوشی نصب نیست 🙁"
        return launch(ctx, intent, "باز کردم 🚀")
    }

    private fun launch(ctx: Context, intent: Intent, okMessage: String): String = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        okMessage
    } catch (e: Exception) {
        "این کار رو نتونستم انجام بدم"
    }
}
