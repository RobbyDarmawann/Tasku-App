package com.example.tasku

import android.content.Context
import android.os.Bundle
import android.widget.NumberPicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tasku.api.ApiConfig
import com.example.tasku.databinding.ActivityEditlistBinding
import com.example.tasku.response.SingleTodoResponse
import com.example.tasku.response.TodoResponse // Tambahan Import
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class editlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditlistBinding
    private var todoId: Int = 0
    private var tanggalTerpilih: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNumberPickers()

        todoId = intent.getIntExtra("ID_TODO", 0)
        tanggalTerpilih = intent.getStringExtra("TANGGAL") ?: ""
        val judul = intent.getStringExtra("JUDUL") ?: ""
        val waktuMulai = intent.getStringExtra("WAKTU_MULAI") ?: "08:00"
        val waktuSelesai = intent.getStringExtra("WAKTU_SELESAI") ?: "09:00"
        val pengingat = intent.getIntExtra("PENGINGAT", 0)

        binding.editTextPassword2.setText(judul)
        binding.switch1.isChecked = (pengingat == 1)

        val mulaiSplit = waktuMulai.split(":")
        if (mulaiSplit.size >= 2) {
            binding.pickerMulaiJam.value = mulaiSplit[0].toIntOrNull() ?: 8
            binding.pickerMulaiMenit.value = mulaiSplit[1].toIntOrNull() ?: 0
        }

        val selesaiSplit = waktuSelesai.split(":")
        if (selesaiSplit.size >= 2) {
            binding.pickerSelesaiJam.value = selesaiSplit[0].toIntOrNull() ?: 9
            binding.pickerSelesaiMenit.value = selesaiSplit[1].toIntOrNull() ?: 0
        }

        binding.button2.setOnClickListener { finish() }
        binding.button.setOnClickListener { updateKegiatan() }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupNumberPickers() {
        val formatter = NumberPicker.Formatter { i -> String.format("%02d", i) }
        binding.pickerMulaiJam.apply { minValue = 0; maxValue = 23; setFormatter(formatter) }
        binding.pickerMulaiMenit.apply { minValue = 0; maxValue = 59; setFormatter(formatter) }
        binding.pickerSelesaiJam.apply { minValue = 0; maxValue = 23; setFormatter(formatter) }
        binding.pickerSelesaiMenit.apply { minValue = 0; maxValue = 59; setFormatter(formatter) }
    }

    private fun updateKegiatan() {
        val judul = binding.editTextPassword2.text.toString().trim()
        val jamMulai = binding.pickerMulaiJam.value
        val menitMulai = binding.pickerMulaiMenit.value
        val jamSelesai = binding.pickerSelesaiJam.value
        val menitSelesai = binding.pickerSelesaiMenit.value

        val totalMenitMulai = (jamMulai * 60) + menitMulai
        val totalMenitSelesai = (jamSelesai * 60) + menitSelesai

        if (judul.isEmpty()) {
            binding.editTextPassword2.error = "Kegiatan tidak boleh kosong"
            return
        }
        if (totalMenitSelesai <= totalMenitMulai) {
            Toast.makeText(this, "Waktu selesai harus setelah waktu mulai!", Toast.LENGTH_LONG).show()
            return
        }

        val waktuMulaiFormatted = String.format("%02d:%02d", jamMulai, menitMulai)
        val waktuSelesaiFormatted = String.format("%02d:%02d", jamSelesai, menitSelesai)
        val pengingatVal = if (binding.switch1.isChecked) 1 else 0

        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""

        // --- CEK TABRAKAN ---
        ApiConfig.getApiService().getTodos("Bearer $token").enqueue(object : Callback<TodoResponse> {
            override fun onResponse(call: Call<TodoResponse>, response: Response<TodoResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val semuaJadwal = response.body()!!.data

                    // PERHATIKAN: Kita memfilter ID agar tidak bertabrakan dengan dirinya sendiri
                    val jadwalHariIni = semuaJadwal.filter { it.tanggal == tanggalTerpilih && it.id != todoId }

                    var isTabrakan = false
                    var kegiatanTabrakan = ""

                    for (jadwal in jadwalHariIni) {
                        val mulaiLamaStr = jadwal.waktu_mulai.take(5).split(":")
                        val selesaiLamaStr = jadwal.waktu_selesai.take(5).split(":")

                        if (mulaiLamaStr.size == 2 && selesaiLamaStr.size == 2) {
                            val startLama = (mulaiLamaStr[0].toInt() * 60) + mulaiLamaStr[1].toInt()
                            val endLama = (selesaiLamaStr[0].toInt() * 60) + selesaiLamaStr[1].toInt()

                            if (totalMenitMulai < endLama && totalMenitSelesai > startLama) {
                                isTabrakan = true
                                kegiatanTabrakan = jadwal.judul_kegiatan
                                break
                            }
                        }
                    }

                    if (isTabrakan) {
                        Toast.makeText(this@editlistActivity, "Waktu tabrakan dengan kegiatan: $kegiatanTabrakan", Toast.LENGTH_LONG).show()
                    } else {
                        prosesUpdateKeDatabase(token, judul, waktuMulaiFormatted, waktuSelesaiFormatted, pengingatVal)
                    }
                } else {
                    Toast.makeText(this@editlistActivity, "Gagal memverifikasi jadwal", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<TodoResponse>, t: Throwable) {
                Toast.makeText(this@editlistActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun prosesUpdateKeDatabase(token: String, judul: String, waktuMulai: String, waktuSelesai: String, pengingat: Int) {
        ApiConfig.getApiService().updateTodo(
            token = "Bearer $token",
            id = todoId,
            tanggal = tanggalTerpilih,
            judulKegiatan = judul,
            waktuMulai = waktuMulai,
            waktuSelesai = waktuSelesai,
            pengingat = pengingat
        ).enqueue(object : Callback<SingleTodoResponse> {
            override fun onResponse(call: Call<SingleTodoResponse>, response: Response<SingleTodoResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@editlistActivity, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@editlistActivity, "Gagal mengupdate kegiatan", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<SingleTodoResponse>, t: Throwable) {
                Toast.makeText(this@editlistActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}