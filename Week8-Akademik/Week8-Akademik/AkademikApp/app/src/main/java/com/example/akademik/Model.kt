package com.example.akademik

data class Mahasiswa(
    val id: Int,
    val nama: String,
    val nim: String
)

data class MataKuliah(
    val id: Int,
    val nama: String,
    val kode: String,
    val nama_dosen: String,
    val image_url: String,
    val mahasiswa: List<Mahasiswa>
)

data class Jadwal(
    val id: Int,
    val tanggalKelas: String,
    val jamKelas: String,
    val nama: String,
    val nim: String
)

data class MahasiswaRequest(
    val nama: String,
    val nim: String
)

data class MataKuliahRequest(
    val nama: String,
    val kode: String,
    val nama_dosen: String,
    val image_url: String
)

data class KelasRequest(
    val matakuliah_id: Int,
    val tanggalKelas: String,
    val jamKelas: String
)

data class Pesan(
    val message: String
)
