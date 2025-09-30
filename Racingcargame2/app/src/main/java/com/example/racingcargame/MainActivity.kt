package com.example.racingcargame

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var speedText: TextView
    private val handler = Handler()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.gameView)
        speedText = findViewById(R.id.speedText)

        val leftBtn: Button = findViewById(R.id.leftBtn)
        val rightBtn: Button = findViewById(R.id.rightBtn)
        val accelerateBtn: Button = findViewById(R.id.accelerateBtn)

        leftBtn.setOnClickListener { gameView.moveLeft() }
        rightBtn.setOnClickListener { gameView.moveRight() }
        accelerateBtn.setOnTouchListener { _, event ->
            gameView.accelerate()
            false
        }

        // Update speed on screen
        handler.post(object : Runnable {
            override fun run() {
                speedText.text = "Speed: ${gameView.getSpeed()}"
                gameView.decelerate()
                handler.postDelayed(this, 100)
            }
        })
    }
}
