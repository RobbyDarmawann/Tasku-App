package com.example.tasku

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.tasku.databinding.ItemTodoBinding
import com.example.tasku.response.Todo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TodoAdapter(
    private var listTodo: List<Todo>,
    private val onEditClick: (Todo) -> Unit,
    private val onDeleteClick: (Todo) -> Unit,
    private val onStatusChange: (Todo, Boolean) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    fun setData(newList: List<Todo>) {
        listTodo = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = listTodo[position]
        holder.bind(todo)
    }

    override fun getItemCount(): Int = listTodo.size

    inner class TodoViewHolder(private val binding: ItemTodoBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("ClickableViewAccessibility")
        fun bind(todo: Todo) {
            binding.checkBox.setOnCheckedChangeListener(null)

            val jamMulai = todo.waktu_mulai.take(5)
            val jamSelesai = todo.waktu_selesai.take(5)

            binding.textView17.text = todo.judul_kegiatan
            binding.checkBox.isChecked = (todo.status == "selesai")

            val formatDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val dateSekarang = Calendar.getInstance().time

            val datetimeSelesaiStr = "${todo.tanggal} ${todo.waktu_selesai}"
            val isTerlewat = try {
                val dateSelesai = formatDateTime.parse(datetimeSelesaiStr)
                dateSelesai != null && dateSekarang.after(dateSelesai)
            } catch (e: Exception) {
                false
            }

            if (todo.status == "selesai") {
                binding.cardForeground.setCardBackgroundColor(Color.parseColor("#1565C0"))
                binding.textView17.setTextColor(Color.WHITE)
                binding.textView18.setTextColor(Color.WHITE)
                binding.textView18.text = "$jamMulai - $jamSelesai"
                binding.textView17.paintFlags = binding.textView17.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                binding.checkBox.visibility = View.VISIBLE

            } else if (isTerlewat) {
                binding.cardForeground.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
                binding.textView17.setTextColor(Color.parseColor("#D32F2F"))
                binding.textView18.setTextColor(Color.parseColor("#D32F2F"))
                binding.textView18.text = "$jamMulai - $jamSelesai (Terlewat)"
                binding.textView17.paintFlags = binding.textView17.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                binding.checkBox.visibility = View.INVISIBLE

            } else {
                binding.cardForeground.setCardBackgroundColor(Color.WHITE)
                binding.textView17.setTextColor(Color.parseColor("#333333"))
                binding.textView18.setTextColor(Color.parseColor("#A0A0A0"))
                binding.textView18.text = "$jamMulai - $jamSelesai"
                binding.textView17.paintFlags = binding.textView17.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                binding.checkBox.visibility = View.VISIBLE
            }

            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                onStatusChange(todo, isChecked)
            }

            val density = itemView.resources.displayMetrics.density
            val maxSwipeDistance = -140f * density
            var startX = 0f
            var startTranslationX = 0f

            binding.cardForeground.setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        startTranslationX = view.translationX
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = event.rawX - startX
                        var newTranslationX = startTranslationX + deltaX
                        if (newTranslationX > 0f) newTranslationX = 0f
                        else if (newTranslationX < maxSwipeDistance) newTranslationX = maxSwipeDistance
                        view.translationX = newTranslationX
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        val targetTranslationX = if (view.translationX < maxSwipeDistance / 2) maxSwipeDistance else 0f
                        view.animate().translationX(targetTranslationX).setDuration(200).start()
                        if (view.translationX == 0f && startTranslationX == 0f) view.performClick()
                        true
                    }
                    else -> false
                }
            }

            binding.btnEdit.setOnClickListener {
                binding.cardForeground.animate().translationX(0f).setDuration(200).start()
                onEditClick(todo)
            }

            binding.btnHapus.setOnClickListener {
                binding.cardForeground.animate().translationX(0f).setDuration(200).start()
                onDeleteClick(todo)
            }
        }
    }
}