package com.example.pokewander

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

/** Background of the Wander tab: clouds and grass scroll sideways while the player walks. */
class FieldView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xE6FFFFFF.toInt() }
    private val grassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF4E9632.toInt() }
    private val grassLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF7CC354.toInt() }
    private val tuft = Path()

    private var offset = 0f

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1_000
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        var last = 0L
        addUpdateListener {
            val now = it.currentPlayTime
            offset += (now - last).coerceIn(0, 100) * 0.06f * density
            last = now
            invalidate()
        }
    }

    var walking: Boolean = false
        set(value) {
            field = value
            if (value && isAttachedToWindow) animator.start() else animator.pause()
        }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (walking) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        drawClouds(canvas, offset * 0.25f)
        drawGrass(canvas, height * 0.80f, offset * 0.7f, grassLightPaint, 34f)
        drawGrass(canvas, height * 0.93f, offset, grassPaint, 26f)
    }

    private fun drawClouds(canvas: Canvas, shift: Float) {
        val spacing = 190 * density
        val count = (width / spacing).toInt() + 2
        val start = -(shift % spacing)
        for (i in 0 until count) {
            val x = start + i * spacing
            val y = (40 + (i * 37 % 3) * 28) * density
            canvas.drawOval(x, y, x + 90 * density, y + 30 * density, cloudPaint)
            canvas.drawOval(x + 22 * density, y - 14 * density, x + 70 * density, y + 20 * density, cloudPaint)
        }
    }

    private fun drawGrass(canvas: Canvas, baseY: Float, shift: Float, paint: Paint, spacingDp: Float) {
        val spacing = spacingDp * density
        val count = (width / spacing).toInt() + 2
        val start = -(shift % spacing)
        val h = 14 * density
        val w = 5 * density
        for (i in 0 until count) {
            val x = start + i * spacing
            tuft.reset()
            tuft.moveTo(x - w * 1.6f, baseY)
            tuft.lineTo(x - w, baseY - h * 0.7f)
            tuft.lineTo(x - w * 0.3f, baseY)
            tuft.lineTo(x, baseY - h)
            tuft.lineTo(x + w * 0.3f, baseY)
            tuft.lineTo(x + w, baseY - h * 0.7f)
            tuft.lineTo(x + w * 1.6f, baseY)
            tuft.close()
            canvas.drawPath(tuft, paint)
        }
    }
}
