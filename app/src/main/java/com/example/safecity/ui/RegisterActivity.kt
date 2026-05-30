package com.example.safecity.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.safecity.data.SafeCityDatabase
import com.example.safecity.data.User
import com.example.safecity.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirm  = binding.etConfirm.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password != confirm) {
                binding.etConfirm.error = "Les mots de passe ne correspondent pas"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.etPassword.error = "Minimum 6 caractères"
                return@setOnClickListener
            }

            val db = SafeCityDatabase.getDatabase(this)
            lifecycleScope.launch {
                val existing = db.userDao().findByUsername(username)
                runOnUiThread {
                    if (existing != null) {
                        binding.etUsername.error = "Ce nom existe déjà"
                    } else {
                        lifecycleScope.launch {
                            db.userDao().insert(User(
                                username = username,
                                password = password,
                                role = "USER"
                            ))
                            runOnUiThread {
                                Toast.makeText(this@RegisterActivity,
                                    "Compte créé ! Connectez-vous", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}