package com.example.wellnest4.ui.login

import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnest4.MainActivity
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: WellnessPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = WellnessPrefs(this)
        if (prefs.userName.isNullOrEmpty() || prefs.password.isNullOrEmpty()) {
            startActivity(Intent(this, SignupActivity::class.java))
            finish()
            return
        }
        if (prefs.isLoggedIn) {
            goHome()
            return
        }

        binding.btnLogin.setOnClickListener {
            val name = binding.inputName.text?.toString()?.trim()
            val password = binding.inputPassword.text?.toString()?.trim()
            if (!name.isNullOrEmpty() && !password.isNullOrEmpty()) {
                if (name == prefs.userName && password == prefs.password) {
                    prefs.isLoggedIn = true
                    goHome()
                } else {
                    Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}


