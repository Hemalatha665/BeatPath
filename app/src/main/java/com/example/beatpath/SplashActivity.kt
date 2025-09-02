package com.example.beatpath

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash) // Ensure this layout exits!

        val pulseLogo = findViewById<ImageView>(R.id.pulse_logo)

        // Load pulse animation
        val heartbeatAnim = AnimationUtils.loadAnimation(this, R.anim.pulse_anim)

        // Start animation
        pulseLogo.startAnimation(heartbeatAnim)

        // Delay before moving to the Welcome screen
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@SplashActivity, WelcomeActivity::class.java)
            startActivity(intent)
            finish()
        }, 3000) // 3-second splash screen
    }
}