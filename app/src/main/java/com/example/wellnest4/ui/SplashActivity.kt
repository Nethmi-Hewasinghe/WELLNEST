package com.example.wellnest4.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnest4.MainActivity
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.ui.login.LoginActivity
import com.example.wellnest4.ui.login.SignupActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = WellnessPrefs(this)

        val next = when {
            prefs.isLoggedIn -> Intent(this, MainActivity::class.java)
            !prefs.userName.isNullOrEmpty() && !prefs.password.isNullOrEmpty() -> Intent(this, LoginActivity::class.java)
            else -> Intent(this, SignupActivity::class.java)
        }
        startActivity(next)
        finish()
    }
}


