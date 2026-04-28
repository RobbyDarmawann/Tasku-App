package com.example.tasku

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tasku.api.ApiConfig
import com.example.tasku.databinding.ActivityHomeBinding
import com.example.tasku.response.SingleTodoResponse
import com.example.tasku.response.Todo
import com.example.tasku.response.TodoResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var todoAdapter: TodoAdapter
    private var allTodos: List<Todo> = listOf()

    private var date1Api = ""
    private var date2Api = ""
    private var date3Api = ""

    private var activeDateApi = ""

    private var baseCalendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""
        val namaUser = sharedPref.getString("NAMA_USER", "Anonim")

        binding.swipeRefresh.setOnRefreshListener {
            val currentToken = sharedPref.getString("TOKEN", "") ?: ""
            if (currentToken.isNotEmpty()) {
                // Panggil ulang data dari API berdasarkan tanggal yang sedang aktif
                getTodosFromApi(currentToken, activeDateApi)
            } else {
                binding.swipeRefresh.isRefreshing = false // Matikan animasi kalau belum login
            }
        }


        binding.textView4.text = "Halo $namaUser,"

        setupRecyclerView()

        updateDateCards(baseCalendar)
        selectCard(1, date1Api) // Otomatis select kartu 1 saat pertama buka

        if (token.isNotEmpty()) {
            getTodosFromApi(token, date1Api)
        } else {
            Toast.makeText(this, "Sesi habis, silakan login kembali", Toast.LENGTH_SHORT).show()
        }

        binding.linearLayout3.setOnClickListener {
            showDatePickerDialog()
        }

        binding.cardDate1.setOnClickListener { selectCard(1, date1Api) }
        binding.cardDate2.setOnClickListener { selectCard(2, date2Api) }
        binding.cardDate3.setOnClickListener { selectCard(3, date3Api) }

        binding.addToDo.setOnClickListener {
            val calendarSekarang = Calendar.getInstance()
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(calendarSekarang.time)

            if (activeDateApi < todayStr) {
                Toast.makeText(this, "Tidak bisa menambah kegiatan sebelum hari ini!", Toast.LENGTH_SHORT).show()
            } else {
                // Jika valid (hari ini atau ke depannya), bawa tanggal aktif ke halaman tambah
                val intent = Intent(this, addlistActivity::class.java)
                intent.putExtra("TANGGAL_TERPILIH", activeDateApi)
                startActivity(intent)
            }
        }

        binding.nextProfile.setOnClickListener {
            startActivity(Intent(this, profileActivity::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""

        if (token.isNotEmpty() && activeDateApi.isNotEmpty()) {
            getTodosFromApi(token, activeDateApi)
        }
    }

    private fun showDatePickerDialog() {
        val year = baseCalendar.get(Calendar.YEAR)
        val month = baseCalendar.get(Calendar.MONTH)
        val day = baseCalendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                baseCalendar.set(Calendar.YEAR, selectedYear)
                baseCalendar.set(Calendar.MONTH, selectedMonth)
                baseCalendar.set(Calendar.DAY_OF_MONTH, selectedDay)

                updateDateCards(baseCalendar)
                selectCard(1, date1Api) // Reset kembali fokus ke kartu 1
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun updateDateCards(startCalendar: Calendar) {
        val cal = startCalendar.clone() as Calendar
        val localeID = Locale("id", "ID")

        val dateFormat = SimpleDateFormat("dd", localeID)
        val dayFormat = SimpleDateFormat("EEEE", localeID)
        val monthFormat = SimpleDateFormat("MMMM", localeID)
        val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        date1Api = apiDateFormat.format(cal.time)
        binding.tvDate1.text = dateFormat.format(cal.time)
        binding.tvDay1.text = dayFormat.format(cal.time)
        binding.tvMonth1.text = monthFormat.format(cal.time)

        cal.add(Calendar.DAY_OF_YEAR, 1)
        date2Api = apiDateFormat.format(cal.time)
        binding.tvDate2.text = dateFormat.format(cal.time)
        binding.tvDay2.text = dayFormat.format(cal.time)
        binding.tvMonth2.text = monthFormat.format(cal.time)

        cal.add(Calendar.DAY_OF_YEAR, 1)
        date3Api = apiDateFormat.format(cal.time)
        binding.tvDate3.text = dateFormat.format(cal.time)
        binding.tvDay3.text = dayFormat.format(cal.time)
        binding.tvMonth3.text = monthFormat.format(cal.time)
    }

    private fun selectCard(cardNumber: Int, targetDateApi: String) {
        activeDateApi = targetDateApi

        val mainColor = Color.parseColor("#3750CF")
        val whiteColor = Color.WHITE
        val textDark = Color.parseColor("#333333")

        binding.bgCard1.setBackgroundColor(whiteColor)
        binding.bgCard2.setBackgroundColor(whiteColor)
        binding.bgCard3.setBackgroundColor(whiteColor)

        binding.tvDate1.setTextColor(textDark)
        binding.tvDay1.setTextColor(textDark)
        binding.tvMonth1.setTextColor(textDark)

        binding.tvDate2.setTextColor(textDark)
        binding.tvDay2.setTextColor(textDark)
        binding.tvMonth2.setTextColor(textDark)

        binding.tvDate3.setTextColor(textDark)
        binding.tvDay3.setTextColor(textDark)
        binding.tvMonth3.setTextColor(textDark)

        when (cardNumber) {
            1 -> {
                binding.bgCard1.setBackgroundColor(mainColor)
                binding.tvDate1.setTextColor(whiteColor)
                binding.tvDay1.setTextColor(whiteColor)
                binding.tvMonth1.setTextColor(whiteColor)
            }
            2 -> {
                binding.bgCard2.setBackgroundColor(mainColor)
                binding.tvDate2.setTextColor(whiteColor)
                binding.tvDay2.setTextColor(whiteColor)
                binding.tvMonth2.setTextColor(whiteColor)
            }
            3 -> {
                binding.bgCard3.setBackgroundColor(mainColor)
                binding.tvDate3.setTextColor(whiteColor)
                binding.tvDay3.setTextColor(whiteColor)
                binding.tvMonth3.setTextColor(whiteColor)
            }
        }

        filterTodosByDate(targetDateApi)
    }

    private fun setupRecyclerView() {
        todoAdapter = TodoAdapter(
            listTodo = listOf(),
            onEditClick = { todo ->
                val intent = Intent(this, editlistActivity::class.java)
                intent.putExtra("ID_TODO", todo.id)
                intent.putExtra("JUDUL", todo.judul_kegiatan)
                intent.putExtra("TANGGAL", todo.tanggal)
                intent.putExtra("WAKTU_MULAI", todo.waktu_mulai)
                intent.putExtra("WAKTU_SELESAI", todo.waktu_selesai)
                intent.putExtra("PENGINGAT", todo.pengingat)
                startActivity(intent)
            },
            onDeleteClick = { todo ->
                hapusKegiatan(todo.id)
            },
            onStatusChange = { todo, isChecked ->
                val newStatus = if (isChecked) "selesai" else "belum selesai"
                updateStatusKegiatan(todo, newStatus)
            }
        )

        binding.rvTodos.layoutManager = LinearLayoutManager(this)
        binding.rvTodos.adapter = todoAdapter
    }
    private fun hapusKegiatan(id: Int) {
        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""

        Toast.makeText(this, "Sedang menghapus...", Toast.LENGTH_SHORT).show()

        ApiConfig.getApiService().deleteTodo("Bearer $token", id).enqueue(object : Callback<SingleTodoResponse> {
            override fun onResponse(call: Call<SingleTodoResponse>, response: Response<SingleTodoResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@HomeActivity, "Berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    getTodosFromApi(token, activeDateApi)
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<SingleTodoResponse>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getTodosFromApi(token: String, selectedDate: String) {
        binding.swipeRefresh.isRefreshing = true

        ApiConfig.getApiService().getTodos("Bearer $token").enqueue(object : Callback<TodoResponse> {
            override fun onResponse(call: Call<TodoResponse>, response: Response<TodoResponse>) {
                binding.swipeRefresh.isRefreshing = false

                if (response.isSuccessful && response.body() != null) {
                    allTodos = response.body()!!.data
                    filterTodosByDate(selectedDate)
                }
            }

            override fun onFailure(call: Call<TodoResponse>, t: Throwable) {
                binding.swipeRefresh.isRefreshing = false

                Toast.makeText(this@HomeActivity, "Gagal mengambil data: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateStatusKegiatan(todo: Todo, newStatus: String) {
        val sharedPref = getSharedPreferences("TaskuPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("TOKEN", "") ?: ""

        ApiConfig.getApiService().updateStatusTodo(
            token = "Bearer $token",
            id = todo.id,
            tanggal = todo.tanggal,
            judulKegiatan = todo.judul_kegiatan,
            waktuMulai = todo.waktu_mulai,
            waktuSelesai = todo.waktu_selesai,
            pengingat = todo.pengingat,
            status = newStatus
        ).enqueue(object : Callback<SingleTodoResponse> {
            override fun onResponse(call: Call<SingleTodoResponse>, response: Response<SingleTodoResponse>) {
                if (response.isSuccessful) {
                    getTodosFromApi(token, activeDateApi)
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal mengubah status", Toast.LENGTH_SHORT).show()
                    getTodosFromApi(token, activeDateApi)
                }
            }

            override fun onFailure(call: Call<SingleTodoResponse>, t: Throwable) {
                Toast.makeText(this@HomeActivity, "Error koneksi", Toast.LENGTH_SHORT).show()
                getTodosFromApi(token, activeDateApi)
            }
        })
    }
    private fun filterTodosByDate(targetDate: String) {
        val filteredList = allTodos.filter { it.tanggal == targetDate }

        todoAdapter.setData(filteredList)

        if (filteredList.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvTodos.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvTodos.visibility = View.VISIBLE
        }
    }
}