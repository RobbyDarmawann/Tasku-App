package com.example.tasku

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.NumberPicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tasku.api.ApiConfig
import com.example.tasku.databinding.ActivityAddlistBinding
import com.example.tasku.response.SingleTodoResponse
import com.example.tasku.response.TodoResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class addlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddlistBinding
    private var tanggalTerpilih: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tanggalTerpilih = intent.getStringExtra("TANGGAL_TERPILIH") ?: getTodayDate()

        setupNumberPickers()

        binding.button2.setOnClickListener {
            finish()
        }

        binding.button.setOnClickListener {
            simpanKegiatan()
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupNumberPickers() {
        val formatter = NumberPicker.Formatter { i -> String.format("%02d", i) }

        binding.pickerMulaiJam.apply { minValue = 0; maxValue = 23; setFormatter(formatter); value = 8 }
        binding.pickerMulaiMenit.apply { minValue = 0; maxValue = 59; setFormatter(formatter); value = 0 }

        binding.pickerSelesaiJam.apply { minValue = 0; maxValue = 23; setFormatter(formatter); value = 8 }
        binding.pickerSelesaiMenit.apply { minValue = 0; maxValue = 59; setFormatter(formatter); value = 30 }
    }

    private fun simpanKegiatan() {
        val calendarSekarang = Calendar.getInstance()
        val formatApi = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val hariIni = formatApi.format(calendarSekarang.time)

        if (tanggalTerpilih < hariIni) {
            Toast.makeText(this, "Maaf, tidak bisa menambah kegiatan sebelum hari ini!", Toast.LENGTH_LONG).show()
            return
        }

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

        if (tanggalTerpilih == hariIni) {
            val jamSekarang = calendarSekarang.get(Calendar.HOUR_OF_DAY)
            val menitSekarang = calendarSekarang.get(Calendar.MINUTE)
            val totalMenitSekarang = (jamSekarang * 60) + menitSekarang

            if (totalMenitMulai < totalMenitSekarang) {
                Toast.makeText(this, "Waktu mulai tidak boleh sudah lewat dari jam sekarang!", Toast.LENGTH_LONG).show()
                return
            }
        }

        val waktuMulaiFormatted = String.format("%02d:%02d", jamMulai, menitMulai)
        val waktuSelesaiFormatted = String.format("%02d:%02d", jamSelesai, menitSelesai)
        val pengingatVal = if (binding.switch1.isChecked) 1 else 0

        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""

        ApiConfig.getApiService().getTodos("Bearer $token").enqueue(object : Callback<TodoResponse> {
            override fun onResponse(call: Call<TodoResponse>, response: Response<TodoResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val semuaJadwal = response.body()!!.data
                    val jadwalHariIni = semuaJadwal.filter { it.tanggal == tanggalTerpilih }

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
                        Toast.makeText(this@addlistActivity, "Waktu tabrakan dengan kegiatan: $kegiatanTabrakan", Toast.LENGTH_LONG).show()
                    } else {
                        // Tambahkan parameter jamMulai dan menitMulai ke fungsi ini
                        prosesSimpanKeDatabase(token, judul, waktuMulaiFormatted, waktuSelesaiFormatted, pengingatVal, jamMulai, menitMulai)
                    }
                } else {
                    Toast.makeText(this@addlistActivity, "Gagal memverifikasi jadwal", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<TodoResponse>, t: Throwable) {
                Toast.makeText(this@addlistActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Fungsi dimodifikasi untuk menerima jamMulai dan menitMulai
    private fun prosesSimpanKeDatabase(token: String, judul: String, waktuMulai: String, waktuSelesai: String, pengingat: Int, jamMulai: Int, menitMulai: Int) {
        ApiConfig.getApiService().addTodo(
            token = "Bearer $token",
            tanggal = tanggalTerpilih,
            judulKegiatan = judul,
            waktuMulai = waktuMulai,
            waktuSelesai = waktuSelesai,
            pengingat = pengingat
        ).enqueue(object : Callback<SingleTodoResponse> {
            override fun onResponse(call: Call<SingleTodoResponse>, response: Response<SingleTodoResponse>) {
                if (response.isSuccessful) {

                    // --- PANGGIL FUNGSI ALARM DI SINI ---
                    setAlarm(judul, tanggalTerpilih, jamMulai, menitMulai)

                    Toast.makeText(this@addlistActivity, "Kegiatan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            override fun onFailure(call: Call<SingleTodoResponse>, t: Throwable) {
                Toast.makeText(this@addlistActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // --- FUNGSI BARU: MENGATUR ALARM NOTIFIKASI ---
    @android.annotation.SuppressLint("ScheduleExactAlarm") // <-- Ini menghilangkan garis merah
    private fun setAlarm(judul: String, tanggal: String, jam: Int, menit: Int) {
        if (!binding.switch1.isChecked) return // Jangan pasang alarm jika switch mati

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificationReceiver::class.java).apply {
            putExtra("JUDUL_KEGIATAN", judul)
        }

        // Gunakan FLAG_IMMUTABLE (wajib untuk Android 12 ke atas)
        val pendingIntent = PendingIntent.getBroadcast(
            this, System.currentTimeMillis().toInt(), intent, PendingIntent.FLAG_IMMUTABLE
        )

        // Set Waktu sesuai inputan user
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        calendar.time = sdf.parse(tanggal)!!
        calendar.set(Calendar.HOUR_OF_DAY, jam)
        calendar.set(Calendar.MINUTE, menit)
        calendar.set(Calendar.SECOND, 0)

        calendar.add(Calendar.MINUTE, -5)

        // --- BACKUP ANTI CRASH UNTUK ANDROID 14+ ---
        try {
            // Coba pasang alarm presisi tinggi
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            // Jika ditolak oleh sistem Android yang ketat, gunakan alarm standar
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun getTodayDate(): String {
        val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return apiDateFormat.format(Calendar.getInstance().time)
    }
}