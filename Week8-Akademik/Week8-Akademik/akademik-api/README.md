# Akademik API

API sederhana untuk mengelola data Mata Kuliah dan Mahasiswa (relasi many to many lewat tabel kelas) menggunakan Express.js dan SQLite.

## Cara menjalankan

```
npm install
npm start
```

Server jalan di `http://localhost:3000`. Database `akademik.db` dan dummy data dibuat otomatis waktu server pertama kali jalan.

## Endpoint

| Method | URL | Keterangan |
|---|---|---|
| POST | /mahasiswa | Create mahasiswa |
| GET | /mahasiswa | Semua mahasiswa |
| PUT | /mahasiswa/:id | Update mahasiswa |
| DELETE | /mahasiswa/:id | Hapus mahasiswa |
| POST | /mahasiswa/:id/matakuliah | Tambah mahasiswa ke mata kuliah (tanggal dan jam kelas) |
| POST | /matakuliah | Create mata kuliah |
| GET | /matakuliah | Semua mata kuliah + mahasiswa yang ikut |
| GET | /matakuliah/:id/jadwal | Jadwal kelas berdasarkan ID mata kuliah |
| PUT | /matakuliah/:id | Update mata kuliah |
| DELETE | /matakuliah/:id | Hapus mata kuliah |

## Postman

Import file `akademik-api.postman_collection.json` ke Postman.
