package com.example.akademik

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("mahasiswa")
    suspend fun tambahMahasiswa(@Body body: MahasiswaRequest): Response<Mahasiswa>

    @GET("mahasiswa")
    suspend fun getSemuaMahasiswa(): List<Mahasiswa>

    @PUT("mahasiswa/{id}")
    suspend fun updateMahasiswa(@Path("id") id: Int, @Body body: MahasiswaRequest): Response<Mahasiswa>

    @DELETE("mahasiswa/{id}")
    suspend fun hapusMahasiswa(@Path("id") id: Int): Response<Pesan>

    @POST("mahasiswa/{id}/matakuliah")
    suspend fun tambahMahasiswaKeMataKuliah(@Path("id") id: Int, @Body body: KelasRequest): Response<Pesan>

    @POST("matakuliah")
    suspend fun tambahMataKuliah(@Body body: MataKuliahRequest): Response<MataKuliah>

    @GET("matakuliah")
    suspend fun getSemuaMataKuliah(): List<MataKuliah>

    @GET("matakuliah/{id}/jadwal")
    suspend fun getJadwalKelas(@Path("id") id: Int): List<Jadwal>

    @PUT("matakuliah/{id}")
    suspend fun updateMataKuliah(@Path("id") id: Int, @Body body: MataKuliahRequest): Response<MataKuliah>

    @DELETE("matakuliah/{id}")
    suspend fun hapusMataKuliah(@Path("id") id: Int): Response<Pesan>
}

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
