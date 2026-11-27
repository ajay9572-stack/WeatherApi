package com.example.weatherapi.uis

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Small, resolution-independent weather illustrations; no downloaded image assets. */
class WeatherGlyph(context: Context, private val code: Int, private val day: Boolean = true,
    private val backdrop: Int = Color.TRANSPARENT) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        val scale = minOf(width, height) / 100f
        canvas.translate((width - 100 * scale) / 2, (height - 100 * scale) / 2)
        canvas.scale(scale, scale)
        if (code in 0..2) {
            paint.color = Color.rgb(242, 185, 90)
            if (day) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                paint.strokeCap = Paint.Cap.ROUND
                for (i in 0..7) {
                    val a = i * Math.PI / 4
                    canvas.drawLine(46 + cos(a).toFloat() * 29, 42 + sin(a).toFloat() * 29,
                        46 + cos(a).toFloat() * 35, 42 + sin(a).toFloat() * 35, paint)
                }
                paint.style = Paint.Style.FILL
                canvas.drawCircle(46f, 42f, 21f, paint)
            } else {
                val moon = Path().apply {
                    moveTo(57f, 13f)
                    cubicTo(17f, 5f, 10f, 68f, 51f, 72f)
                    cubicTo(70f, 75f, 81f, 63f, 83f, 51f)
                    cubicTo(49f, 64f, 34f, 35f, 57f, 13f)
                    close()
                }
                canvas.drawPath(moon, paint)
                canvas.drawCircle(77f, 21f, 2f, paint)
                canvas.drawCircle(17f, 17f, 1.5f, paint)
            }
        }
        if (code >= 2) {
            paint.color = if (backdrop == Color.TRANSPARENT) Color.rgb(121, 158, 163) else Color.rgb(205, 224, 218)
            canvas.drawRoundRect(17f, 46f, 89f, 70f, 12f, 12f, paint)
            canvas.drawCircle(41f, 46f, 19f, paint)
            canvas.drawCircle(66f, 46f, 14f, paint)
        }
        if (code >= 51) {
            paint.color = Color.rgb(101, 170, 194)
            paint.strokeWidth = 3f
            paint.strokeCap = Paint.Cap.ROUND
            for (i in 0..2) {
                val x = 30f + i * 20
                if (code in 71..77 || code == 85 || code == 86) {
                    canvas.drawCircle(x, 83f, 2.5f, paint)
                } else canvas.drawLine(x, 78f, x - 4, 87f, paint)
            }
        }
        if (code == 45 || code == 48) {
            paint.color = Color.rgb(121, 158, 163)
            paint.strokeWidth = 3f
            canvas.drawLine(21f, 79f, 79f, 79f, paint)
            canvas.drawLine(31f, 87f, 69f, 87f, paint)
        }
        if (code < 0) {
            paint.color = Color.rgb(121, 158, 163)
            paint.strokeWidth = 4f
            canvas.drawLine(35f, 50f, 65f, 50f, paint)
        }
        canvas.restore()
    }
}
