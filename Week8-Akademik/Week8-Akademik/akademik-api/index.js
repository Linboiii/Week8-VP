import express from "express";
import cors from "cors";
import db from "./database.js";

const app = express();
const PORT = 3000;

app.use(cors());
app.use(express.json());

app.get("/", (req, res) => {
  res.json({ message: "Akademik API jalan" });
});

app.post("/mahasiswa", (req, res) => {
  const { nama, nim } = req.body;
  if (!nama || !nim) {
    return res.status(400).json({ message: "nama dan nim wajib diisi" });
  }
  try {
    const hasil = db.prepare("INSERT INTO mahasiswa (nama, nim) VALUES (?, ?)").run(nama, nim);
    res.status(201).json({ id: Number(hasil.lastInsertRowid), nama, nim });
  } catch (err) {
    res.status(400).json({ message: "NIM sudah dipakai" });
  }
});

app.get("/mahasiswa", (req, res) => {
  const data = db.prepare("SELECT * FROM mahasiswa").all();
  res.json(data);
});

app.put("/mahasiswa/:id", (req, res) => {
  const { nama, nim } = req.body;
  if (!nama || !nim) {
    return res.status(400).json({ message: "nama dan nim wajib diisi" });
  }
  try {
    const hasil = db.prepare("UPDATE mahasiswa SET nama = ?, nim = ? WHERE id = ?").run(nama, nim, req.params.id);
    if (hasil.changes === 0) {
      return res.status(404).json({ message: "Mahasiswa tidak ditemukan" });
    }
    res.json({ id: Number(req.params.id), nama, nim });
  } catch (err) {
    res.status(400).json({ message: "NIM sudah dipakai" });
  }
});

app.delete("/mahasiswa/:id", (req, res) => {
  const hasil = db.prepare("DELETE FROM mahasiswa WHERE id = ?").run(req.params.id);
  if (hasil.changes === 0) {
    return res.status(404).json({ message: "Mahasiswa tidak ditemukan" });
  }
  res.json({ message: "Mahasiswa berhasil dihapus" });
});

app.post("/mahasiswa/:id/matakuliah", (req, res) => {
  const { matakuliah_id, tanggalKelas, jamKelas } = req.body;
  if (!matakuliah_id || !tanggalKelas || !jamKelas) {
    return res.status(400).json({ message: "matakuliah_id, tanggalKelas dan jamKelas wajib diisi" });
  }
  try {
    const hasil = db
      .prepare("INSERT INTO kelas (matakuliah_id, mahasiswa_id, tanggalKelas, jamKelas) VALUES (?, ?, ?, ?)")
      .run(matakuliah_id, req.params.id, tanggalKelas, jamKelas);
    res.status(201).json({
      id: Number(hasil.lastInsertRowid),
      matakuliah_id: Number(matakuliah_id),
      mahasiswa_id: Number(req.params.id),
      tanggalKelas,
      jamKelas,
    });
  } catch (err) {
    res.status(404).json({ message: "Mahasiswa atau mata kuliah tidak ditemukan" });
  }
});

app.post("/matakuliah", (req, res) => {
  const { nama, kode, nama_dosen, image_url } = req.body;
  if (!nama || !kode || !nama_dosen) {
    return res.status(400).json({ message: "nama, kode dan nama_dosen wajib diisi" });
  }
  try {
    const hasil = db
      .prepare("INSERT INTO matakuliah (nama, kode, nama_dosen, image_url) VALUES (?, ?, ?, ?)")
      .run(nama, kode, nama_dosen, image_url || "");
    res.status(201).json({ id: Number(hasil.lastInsertRowid), nama, kode, nama_dosen, image_url: image_url || "" });
  } catch (err) {
    res.status(400).json({ message: "Kode mata kuliah sudah dipakai" });
  }
});

app.get("/matakuliah", (req, res) => {
  const listMk = db.prepare("SELECT * FROM matakuliah").all();
  const ambilMahasiswa = db.prepare(`
    SELECT DISTINCT mahasiswa.id, mahasiswa.nama, mahasiswa.nim
    FROM mahasiswa
    JOIN kelas ON kelas.mahasiswa_id = mahasiswa.id
    WHERE kelas.matakuliah_id = ?
  `);
  const data = listMk.map((mk) => ({
    ...mk,
    mahasiswa: ambilMahasiswa.all(mk.id),
  }));
  res.json(data);
});

app.get("/matakuliah/:id/jadwal", (req, res) => {
  const mk = db.prepare("SELECT * FROM matakuliah WHERE id = ?").get(req.params.id);
  if (!mk) {
    return res.status(404).json({ message: "Mata kuliah tidak ditemukan" });
  }
  const jadwal = db
    .prepare(`
      SELECT kelas.id, kelas.tanggalKelas, kelas.jamKelas, mahasiswa.nama, mahasiswa.nim
      FROM kelas
      JOIN mahasiswa ON mahasiswa.id = kelas.mahasiswa_id
      WHERE kelas.matakuliah_id = ?
      ORDER BY kelas.tanggalKelas, kelas.jamKelas
    `)
    .all(req.params.id);
  res.json(jadwal);
});

app.put("/matakuliah/:id", (req, res) => {
  const { nama, kode, nama_dosen, image_url } = req.body;
  if (!nama || !kode || !nama_dosen) {
    return res.status(400).json({ message: "nama, kode dan nama_dosen wajib diisi" });
  }
  try {
    const hasil = db
      .prepare("UPDATE matakuliah SET nama = ?, kode = ?, nama_dosen = ?, image_url = ? WHERE id = ?")
      .run(nama, kode, nama_dosen, image_url || "", req.params.id);
    if (hasil.changes === 0) {
      return res.status(404).json({ message: "Mata kuliah tidak ditemukan" });
    }
    res.json({ id: Number(req.params.id), nama, kode, nama_dosen, image_url: image_url || "" });
  } catch (err) {
    res.status(400).json({ message: "Kode mata kuliah sudah dipakai" });
  }
});

app.delete("/matakuliah/:id", (req, res) => {
  const hasil = db.prepare("DELETE FROM matakuliah WHERE id = ?").run(req.params.id);
  if (hasil.changes === 0) {
    return res.status(404).json({ message: "Mata kuliah tidak ditemukan" });
  }
  res.json({ message: "Mata kuliah berhasil dihapus" });
});

app.listen(PORT, () => {
  console.log("Server jalan di http://localhost:" + PORT);
});
