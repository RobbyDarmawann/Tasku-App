package com.example.tasku.api

import com.example.tasku.response.AuthResponse
import com.example.tasku.response.SingleTodoResponse
import com.example.tasku.response.TodoResponse
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("register")
    fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("password_confirmation") passwordConfirmation: String
    ): Call<AuthResponse>

    @FormUrlEncoded
    @POST("login")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<AuthResponse>

    @GET("todos")
    fun getTodos(
        @Header("Authorization") token: String
    ): Call<TodoResponse>

    @FormUrlEncoded
    @POST("todos")
    fun addTodo(
        @Header("Authorization") token: String,
        @Field("tanggal") tanggal: String,
        @Field("judul_kegiatan") judulKegiatan: String,
        @Field("waktu_mulai") waktuMulai: String,
        @Field("waktu_selesai") waktuSelesai: String,
        @Field("pengingat") pengingat: Int
    ): Call<SingleTodoResponse>

    @FormUrlEncoded
    @PUT("todos/{id}")
    fun updateTodo(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Field("tanggal") tanggal: String,
        @Field("judul_kegiatan") judulKegiatan: String,
        @Field("waktu_mulai") waktuMulai: String,
        @Field("waktu_selesai") waktuSelesai: String,
        @Field("pengingat") pengingat: Int
    ): Call<SingleTodoResponse>

    @FormUrlEncoded
    @PUT("todos/{id}")
    fun updateStatusTodo(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Field("tanggal") tanggal: String,
        @Field("judul_kegiatan") judulKegiatan: String,
        @Field("waktu_mulai") waktuMulai: String,
        @Field("waktu_selesai") waktuSelesai: String,
        @Field("pengingat") pengingat: Int,
        @Field("status") status: String
    ): Call<SingleTodoResponse>

    @DELETE("todos/{id}")
    fun deleteTodo(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<SingleTodoResponse>
}