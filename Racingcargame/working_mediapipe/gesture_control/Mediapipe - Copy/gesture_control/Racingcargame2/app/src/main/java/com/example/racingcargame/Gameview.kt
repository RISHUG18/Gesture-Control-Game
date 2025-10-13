package com.example.racingcargame

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.concurrent.fixedRateTimer

class GameView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var road: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.road)
    private var car: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.car)

    private var carX: Float = 0f
    private var carY: Float = 0f
    private var speed: Int = 0
    private var roadOffset: Int = 0

    private val paint = Paint()

    init {
        post {
            carX = (width / 2 - car.width / 2).toFloat()
            carY = (height - car.height - 50).toFloat()
        }

        // Game loop
        fixedRateTimer("gameLoop", false, 0L, 30L) {
            postInvalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Scroll road background
        roadOffset += speed
        if (roadOffset > height) roadOffset = 0

        canvas.drawBitmap(road, 0f, (roadOffset - height).toFloat(), paint)
        canvas.drawBitmap(road, 0f, roadOffset.toFloat(), paint)

        // Draw car
        canvas.drawBitmap(car, carX, carY, paint)
    }

    fun moveLeft() {
        carX -= 50
        if (carX < 0) carX = 0f
    }

    fun moveRight() {
        carX += 50
        if (carX + car.width > width) carX = (width - car.width).toFloat()
    }

    fun accelerate() {
        if (speed < 50) speed += 2
    }

    fun decelerate() {
        if (speed > 0) speed -= 1
    }

    fun getSpeed(): Int = speed
}
