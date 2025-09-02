package com.example.beatpath

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginSignUpActivity : AppCompatActivity() {

    private lateinit var btnSignUp : Button
    private lateinit var btnLogIn : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login_sign_up)

        btnSignUp = findViewById(R.id.btn_sign_up)
        btnLogIn = findViewById(R.id.btn_log_in)

        btnSignUp.setOnClickListener { //functionality signup btn

            val intent = Intent(this@LoginSignUpActivity, SignUpActivity::class.java)
            startActivity(intent)

        }

        btnLogIn.setOnClickListener { //fun2 login btn

            val intent = Intent(this@LoginSignUpActivity, LogInActivity::class.java)
            startActivity(intent)

        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btn_get_started)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}