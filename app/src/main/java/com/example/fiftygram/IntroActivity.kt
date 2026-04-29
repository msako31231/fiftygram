package com.example.fiftygram

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.ScaleAnimation

class IntroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        animateLogo()

        // 🔥 переход в чат через 2 секунды
        Handler(mainLooper).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2000)
    }

    private fun animateLogo() {
        val logo = findViewById<ImageView>(R.id.logo)

        val anim = ScaleAnimation(
            0.5f, 1f,
            0.5f, 1f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        )

        anim.duration = 800
        logo.startAnimation(anim)
    }
}