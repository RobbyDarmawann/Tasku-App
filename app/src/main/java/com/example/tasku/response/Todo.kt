package com.example.tasku.response

data class Todo(
    val id: Int,
    val user_id: Int,
    val tanggal: String,
    val judul_kegiatan: String,
    val waktu_mulai: String,
    val waktu_selesai: String,
    val status: String,
    val pengingat: Int
)