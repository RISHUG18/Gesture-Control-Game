package com.example.mediapipe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.View

/**
 * Handles drawing MediaPipe hand landmarks and connections.
 */
class OverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var hands: List<List<PointF>> = emptyList()

    // Yellow paint for points
    private val pointPaint = Paint().apply {
        color = 0xFFFFFF00.toInt() // Yellow
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Red paint for lines
    private val linePaint = Paint().apply {
        color = 0xFFFF0000.toInt() // Red
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }

    fun setHands(hands: List<List<PointF>>?) {
        this.hands = hands ?: emptyList()
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Standard MediaPipe hand landmark connections
        val connections = listOf(
            // Thumb
            0 to 1, 1 to 2, 2 to 3, 3 to 4,
            // Index
            0 to 5, 5 to 6, 6 to 7, 7 to 8,
            // Middle
            9 to 10, 10 to 11, 11 to 12,
            // Ring
            13 to 14, 14 to 15, 15 to 16,
            // Pinky
            17 to 18, 18 to 19, 19 to 20,
            // Palm connections (Metacarpals)
            5 to 9, 9 to 13, 13 to 17,
            17 to 0, 5 to 0 // Connecting finger bases to the wrist (0)
        )

        for (hand in hands) {
            // Draw connections (red lines)
            for ((start, end) in connections) {
                if (start < hand.size && end < hand.size) {
                    val (sx, sy) = transform(hand[start], w, h)
                    val (ex, ey) = transform(hand[end], w, h)
                    canvas.drawLine(sx, sy, ex, ey, linePaint)
                }
            }

            // Draw landmarks (yellow points)
            for (pt in hand) {
                val (cx, cy) = transform(pt, w, h)
                canvas.drawCircle(cx, cy, 8f, pointPaint)
            }
        }
    }

    /**
     * Converts normalized MediaPipe coordinates (0-1) to screen coordinates.
     * CRITICAL FIX: Removed the complex rotation. We only need to flip the X-coordinate
     * to match the horizontal flip done in MainActivity.kt on the bitmap.
     */
    private fun transform(pt: PointF, w: Float, h: Float): Pair<Float, Float> {
        // Flip X to match the mirrored view (1f - pt.x)
        // Y remains pt.y
        return Pair((1f - pt.x) * w, pt.y * h)
    }
}
