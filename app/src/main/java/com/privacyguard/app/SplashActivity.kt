package com.privacyguard.app

import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val title = findViewById<TextView>(R.id.textTitle)
        title.post {
            val shader = LinearGradient(
                0f, 0f, title.width.toFloat(), 0f,
                intArrayOf(
                    Color.parseColor("#FFD700"),
                    Color.parseColor("#FF4500"),
                    Color.parseColor("#FFD700")
                ),
                null, Shader.TileMode.CLAMP
            )
            title.paint.shader = shader
            title.invalidate()
        }

        title.alpha = 0f
        title.scaleX = 0.7f
        title.scaleY = 0.7f
        title.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 1800)
    }
}
