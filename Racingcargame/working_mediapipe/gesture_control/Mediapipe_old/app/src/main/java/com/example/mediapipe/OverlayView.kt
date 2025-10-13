package com.example.mediapipe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.View

class OverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var hands: List<List<PointF>> = emptyList()
    private val paint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
        strokeWidth = 6f
    }

    fun setHands(hands: List<List<PointF>>?) {
        this.hands = hands ?: emptyList()
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // draw each hand with different color per hand index
        val colors = arrayOf(0xffffcc00.toInt(), 0xff00ccff.toInt(), 0xffcc00ff.toInt())
        for ((hi, hand) in hands.withIndex()) {
            paint.color = colors[hi % colors.size]
            for (pt in hand) {
                // landmarks are normalized [0..1]
                val cx = pt.x * w
                val cy = pt.y * h
                canvas.drawCircle(cx, cy, 8f, paint)
            }
        }
    }
}
