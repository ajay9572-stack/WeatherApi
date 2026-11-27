package com.example.weatherapi.uis

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class TemperatureRange(context: Context, private val low: Double?, private val high: Double?,
    private val minimum: Double, private val maximum: Double) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    override fun onDraw(canvas: Canvas) {
        val inset = 3 * resources.displayMetrics.density
        val span = (width - 2 * inset).coerceAtLeast(0f)
        paint.strokeWidth = 4 * resources.displayMetrics.density
        paint.color = Color.rgb(233, 237, 230)
        canvas.drawLine(inset, height / 2f, width - inset, height / 2f, paint)
        if (low == null || high == null) return
        val range = (maximum - minimum).coerceAtLeast(1.0)
        paint.color = Color.rgb(195, 139, 62)
        canvas.drawLine(inset + ((low - minimum) / range * span).toFloat(), height / 2f,
            inset + ((high - minimum) / range * span).toFloat(), height / 2f, paint)
    }
}
