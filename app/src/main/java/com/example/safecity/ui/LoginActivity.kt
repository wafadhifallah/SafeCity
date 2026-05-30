package com.example.safecity.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.safecity.data.SafeCityDatabase
import com.example.safecity.databinding.ActivityLoginBinding
import com.example.safecity.utils.PrefsManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsManager(this)

        // Si déjà connecté → aller directement à MainActivity
        if (prefs.isLoggedIn) {
            goToMain()
            return
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsernameInput.text.toString().trim()
            val password = binding.etPasswordInput.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = SafeCityDatabase.getDatabase(this)
            lifecycleScope.launch {
                val user = db.userDao().login(username, password)
                runOnUiThread {
                    if (user != null) {
                        prefs.username = user.username
                        prefs.role = user.role
                        prefs.isLoggedIn = true
                        Toast.makeText(this@LoginActivity,
                            "Bienvenue ${user.username} !", Toast.LENGTH_SHORT).show()
                        goToMain()
                    } else {
                        Toast.makeText(this@LoginActivity,
                            "Identifiants incorrects", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}