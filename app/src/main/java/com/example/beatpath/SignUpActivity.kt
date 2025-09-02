package com.example.beatpath

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()

        val nameInput = findViewById<TextInputLayout>(R.id.signup_name).editText?.text
        val emailInput = findViewById<TextInputLayout>(R.id.signup_email).editText?.text
        val passwordInput = findViewById<TextInputLayout>(R.id.signup_password).editText?.text
        val signupButton = findViewById<Button>(R.id.signup_btn)
        val loginText = findViewById<TextView>(R.id.textView7)

        signupButton.setOnClickListener {
            val name = nameInput.toString().trim()
            val email = emailInput.toString().trim()
            val password = passwordInput.toString().trim()

            if (validateInput(name, email, password)) {
                registerUser(email, password)
            }
        }

        loginText.setOnClickListener {
            startActivity(Intent(this, LogInActivity::class.java))
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btn_get_started)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun validateInput(name: String, email: String, password: String): Boolean {
        if (name.isEmpty()) {
            showToast("Please enter your name")
            return false
        }
        if (email.isEmpty()) {
            showToast("Please enter your email")
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email")
            return false
        }
        if (password.isEmpty()) {
            showToast("Please enter a password")
            return false
        }
        if (password.length < 6) {
            showToast("Password must be at least 6 characters")
            return false
        }
        return true
    }

    private fun registerUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    showToast("Sign up successful!")
                    startActivity(Intent(this, LogInActivity::class.java))
                    finish()
                } else {
                    showToast("Sign up failed: ${task.exception?.message}")
                }
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
