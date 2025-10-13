package com.example.mediapipe

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class OverlayView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    // Paint for drawing points (landmarks)
    private val paintPoints = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Paint for drawing lines (connections)
    private val paintLines = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }

    // List of hands; each hand is a list of normalized PointF (0..1)
    var hands: List<List<PointF>> = emptyList()
        set(value) {
            field = value
            invalidate()  // redraw automatically
        }

    // Optional helper function if you prefer calling a method instead of setting property
    fun updateHands(handsPts: List<List<PointF>>) {
        hands = handsPts
    }

    // Hand landmark connections (Mediapipe style)
    private val connections = listOf(
        Pair(0, 1), Pair(1, 2), Pair(2, 3), Pair(3, 4),       // Thumb
        Pair(0, 5), Pair(5, 6), Pair(6, 7), Pair(7, 8),       // Index
        Pair(0, 9), Pair(9, 10), Pair(10, 11), Pair(11, 12),  // Middle
        Pair(0, 13), Pair(13, 14), Pair(14, 15), Pair(15, 16),// Ring
        Pair(0, 17), Pair(17, 18), Pair(18, 19), Pair(19, 20) // Pinky
    )

    // Draw the hands
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val widthF = width.toFloat()
        val heightF = height.toFloat()

        for (hand in hands) {
            // Draw connections (lines)
            for (conn in connections) {
                if (conn.first < hand.size && conn.second < hand.size) {
                    val p1 = hand[conn.first]
                    val p2 = hand[conn.second]
                    canvas.drawLine(
                        p1.x * widthF, p1.y * heightF,
                        p2.x * widthF, p2.y * heightF,
                        paintLines
                    )
                }
            }

            // Draw landmarks (points)
            for (pt in hand) {
                canvas.drawCircle(pt.x * widthF, pt.y * heightF, 8f, paintPoints)
            }
        }
    }
}
