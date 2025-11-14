package com.aaralink.ui.dashboard.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.aaralink.R

class RentDonutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var progress = 0f // 0–100
    private var ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 28f
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.aaralink_blue)
    }

    private var backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 28f
        color = Color.parseColor("#E5E7EB") // Light gray
    }

    private var textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.aaralink_text_primary)
        textSize = 48f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
    }

    fun setProgress(percent: Float) {
        progress = percent.coerceIn(0f, 100f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val radius = width.coerceAtMost(height) / 2.5f
        val cx = width / 2f
        val cy = height / 2f

        val rect = RectF(
            cx - radius,
            cy - radius,
            cx + radius,
            cy + radius
        )

        // Background ring
        canvas.drawArc(rect, -90f, 360f, false, backgroundPaint)

        // Progress arc
        canvas.drawArc(rect, -90f, (progress / 100f) * 360f, false, ringPaint)

        // Percentage text
        canvas.drawText("${progress.toInt()}%", cx, cy + 18f, textPaint)
    }
}
