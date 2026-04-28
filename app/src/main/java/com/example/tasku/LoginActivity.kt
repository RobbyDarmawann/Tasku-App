package com.example.tasku

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tasku.api.ApiConfig
import com.example.tasku.databinding.ActivityLoginBinding
import com.example.tasku.response.AuthResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val savedToken = sharedPref.getString("TOKEN", null)

        if (!savedToken.isNullOrEmpty()) {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }

        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textDaftar.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()

            if (email.isEmpty()) {
                binding.editTextEmail.error = "Email tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.editTextPassword.error = "Kata sandi tidak boleh kosong"
                return@setOnClickListener
            }

            loginUser(email, password)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun loginUser(email: String, pass: String) {
        Toast.makeText(this, "Sedang memproses...", Toast.LENGTH_SHORT).show()

        ApiConfig.getApiService().login(email, pass).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                if (response.isSuccessful && response.body() != null) {

                    val token = response.body()?.token
                    val namaUser = response.body()?.user?.name ?: "Pengguna"
                    val emailUser = response.body()?.user?.email ?: "email@gmail.com"

                    if (token != null) {
                        simpanSesi(token, namaUser, emailUser)

                        Toast.makeText(this@LoginActivity, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Email atau Kata Sandi salah!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun simpanSesi(token: String, nama: String, email: String) {
        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("TOKEN", token)
        editor.putString("NAMA_USER", nama)
        editor.putString("EMAIL_USER", email)
        editor.apply()
    }
}