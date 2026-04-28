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
import com.example.tasku.databinding.ActivityRegisterBinding
import com.example.tasku.response.AuthResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textDaftar.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.editTextNama.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()
            val passwordConfirm = binding.editTextPassword2.text.toString().trim()

            if (name.isEmpty()) {
                binding.editTextNama.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                binding.editTextEmail.error = "Email tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.editTextPassword.error = "Kata sandi tidak boleh kosong"
                return@setOnClickListener
            }
            if (password.length < 8) {
                binding.editTextPassword.error = "Kata sandi minimal 8 karakter"
                return@setOnClickListener
            }
            if (passwordConfirm != password) {
                binding.editTextPassword2.error = "Konfirmasi kata sandi tidak cocok"
                return@setOnClickListener
            }

            registerUser(name, email, password, passwordConfirm)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun registerUser(name: String, email: String, pass: String, passConfirm: String) {
        Toast.makeText(this, "Sedang mendaftarkan...", Toast.LENGTH_SHORT).show()

        ApiConfig.getApiService().register(name, email, pass, passConfirm).enqueue(object : Callback<AuthResponse> {

            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                if (response.isSuccessful && response.body() != null) {

                    val token = response.body()?.token
                    val namaUser = response.body()?.user?.name ?: "Pengguna"

                    if (token != null) {

                        simpanSesi(token, namaUser)

                        Toast.makeText(this@RegisterActivity, "Pendaftaran Berhasil!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finishAffinity()
                    }
                } else {
                    Toast.makeText(this@RegisterActivity, "Pendaftaran Gagal. Email mungkin sudah dipakai.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(this@RegisterActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun simpanSesi(token: String, nama: String) {
        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("TOKEN", token)
        editor.putString("NAMA_USER", nama)
        editor.apply()
    }
}