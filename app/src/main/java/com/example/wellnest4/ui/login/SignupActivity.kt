package com.example.wellnest4.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.wellnest4.data.WellnessPrefs
import com.example.wellnest4.databinding.ActivitySignupBinding

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var prefs: WellnessPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = WellnessPrefs(this)

        // Auto-navigation based on state
        if (prefs.isLoggedIn) {
            startActivity(Intent(this, com.example.wellnest4.MainActivity::class.java))
            finish()
            return
        }
        if (!prefs.userName.isNullOrEmpty() && !prefs.password.isNullOrEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignup.setOnClickListener {
            val name = binding.inputName.text?.toString()?.trim()
            val pass = binding.inputPassword.text?.toString()?.trim()
            val confirm = binding.inputConfirm.text?.toString()?.trim()
            if (name.isNullOrEmpty() || pass.isNullOrEmpty() || confirm.isNullOrEmpty()) {
                Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pass != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.userName = name
            prefs.password = pass
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}


