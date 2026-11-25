package com.example.cutebot

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.random.Random

class BotFaceView(context: Context) : View(context) {

    private val dp = context.resources.displayMetrics.density

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E2A44") }
    private val cheekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF8FB8") }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E2A44")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 2.5f * dp
    }
    private val antennaPaint = Paint(linePaint).apply { strokeWidth = 2f * dp }
    private val mouthRect = RectF()

    private var blinking = false
    private var bob = 0f

    private val blinkTimer = object : Runnable {
        override fun run() {
            blinking = true
            invalidate()
            postDelayed({ blinking = false; invalidate() }, 150L)
            postDelayed(this, 2500L + Random.nextLong(2500L))
        }
    }

    private val bobAnim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1600L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        interpolator = LinearInterpolator()
        addUpdateListener {
            bob = (it.animatedValue as Float) * 4f * dp
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bodyPaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            Color.parseColor("#B8E6FF"), Color.parseColor("#4DA8FF"),
            Shader.TileMode.CLAMP
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        bobAnim.start()
        postDelayed(blinkTimer, 1000L)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(blinkTimer)
        bobAnim.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val cx = width / 2f
        val r = minOf(width, height) * 0.36f
        val cy = height / 2f + bob - dp * 2

        c.drawLine(cx, cy - r, cx, cy - r - 8 * dp, antennaPaint)
        c.drawCircle(cx, cy - r - 8 * dp, 3 * dp, cheekPaint)

        c.drawCircle(cx, cy, r, bodyPaint)

        val ex = r * 0.4f
        val ey = cy - r * 0.1f
        val er = r * 0.2f
        for (side in listOf(-1f, 1f)) {
            val x = cx + side * ex
            if (blinking) {
                c.drawLine(x - er, ey, x + er, ey, linePaint)
            } else {
                c.drawCircle(x, ey, er, whitePaint)
                c.drawCircle(x, ey + er * 0.1f, er * 0.55f, inkPaint)
                c.drawCircle(x - er * 0.25f, ey - er * 0.25f, er * 0.2f, whitePaint)
            }
            c.drawCircle(x, ey + r * 0.35f, r * 0.13f, cheekPaint)
        }

        mouthRect.set(cx - r * 0.22f, cy + r * 0.12f, cx + r * 0.22f, cy + r * 0.42f)
        c.drawArc(mouthRect, 20f, 140f, false, linePaint)
    }
}
