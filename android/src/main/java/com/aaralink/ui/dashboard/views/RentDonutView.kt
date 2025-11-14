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

    private data class Segment(val sweep: Float, val paint: Paint)

    private val ringWidth = 28f * resources.displayMetrics.density
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringWidth
        color = Color.parseColor("#E5E7EB")
    }

    private val paidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringWidth
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.aaralink_blue)
    }

    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringWidth
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.aaralink_warning)
    }

    private val overduePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringWidth
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.aaralink_negative)
    }

    private var segments: List<Segment> = emptyList()

    fun setMetrics(collected: Double, pending: Double, overdue: Double) {
        val total = (collected + pending + overdue).coerceAtLeast(0.0)
        if (total == 0.0) {
            segments = emptyList()
        } else {
            val sweepMultiplier = 360f / total.toFloat()
            segments = listOf(
                Segment((collected * sweepMultiplier).toFloat(), paidPaint),
                Segment((pending * sweepMultiplier).toFloat(), pendingPaint),
                Segment((overdue * sweepMultiplier).toFloat(), overduePaint)
            ).filter { it.sweep > 0f }
        }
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

        canvas.drawArc(rect, -90f, 360f, false, backgroundPaint)

        var startAngle = -90f
        segments.forEach { segment ->
            canvas.drawArc(rect, startAngle, segment.sweep, false, segment.paint)
            startAngle += segment.sweep
        }
    }
}
