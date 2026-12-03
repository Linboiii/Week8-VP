import { DatabaseSync } from "node:sqlite";

const db = new DatabaseSync("akademik.db");

db.exec("PRAGMA foreign_keys = ON");

db.exec(`
  CREATE TABLE IF NOT EXISTS matakuliah (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama TEXT NOT NULL,
    kode TEXT NOT NULL UNIQUE,
    nama_dosen TEXT NOT NULL,
    image_url TEXT
  )
`);

db.exec(`
  CREATE TABLE IF NOT EXISTS mahasiswa (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama TEXT NOT NULL,
    nim TEXT NOT NULL UNIQUE
  )
`);

db.exec(`
  CREATE TABLE IF NOT EXISTS kelas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    matakuliah_id INTEGER NOT NULL,
    mahasiswa_id INTEGER NOT NULL,
    tanggalKelas TEXT NOT NULL,
    jamKelas TEXT NOT NULL,
    FOREIGN KEY (matakuliah_id) REFERENCES matakuliah(id) ON DELETE CASCADE,
    FOREIGN KEY (mahasiswa_id) REFERENCES mahasiswa(id) ON DELETE CASCADE
  )
`);

const jumlah = db.prepare("SELECT COUNT(*) AS total FROM matakuliah").get();

if (jumlah.total === 0) {
  const tambahMk = db.prepare("INSERT INTO matakuliah (nama, kode, nama_dosen, image_url) VALUES (?, ?, ?, ?)");
  tambahMk.run("Pemrograman Visual", "IF301", "Dr. Andi Wijaya", "https://picsum.photos/seed/visualprog/600/300");
  tambahMk.run("Cloud Computing", "IF302", "Dr. Siti Rahma", "https://picsum.photos/seed/cloudcomp/600/300");

  const tambahMhs = db.prepare("INSERT INTO mahasiswa (nama, nim) VALUES (?, ?)");
  tambahMhs.run("Budi Santoso", "0706012310001");
  tambahMhs.run("Citra Lestari", "0706012310002");
  tambahMhs.run("Dimas Pratama", "0706012310003");
  tambahMhs.run("Eka Putri", "0706012310004");
  tambahMhs.run("Fajar Nugroho", "0706012310005");

  const tambahKelas = db.prepare("INSERT INTO kelas (matakuliah_id, mahasiswa_id, tanggalKelas, jamKelas) VALUES (?, ?, ?, ?)");
  tambahKelas.run(1, 1, "2026-12-07", "08:00");
  tambahKelas.run(1, 2, "2026-12-07", "08:00");
  tambahKelas.run(1, 5, "2026-12-07", "08:00");
  tambahKelas.run(1, 1, "2026-12-14", "08:00");
  tambahKelas.run(1, 2, "2026-12-14", "08:00");
  tambahKelas.run(1, 5, "2026-12-14", "08:00");
  tambahKelas.run(2, 3, "2026-12-08", "13:00");
  tambahKelas.run(2, 4, "2026-12-08", "13:00");
  tambahKelas.run(2, 5, "2026-12-08", "13:00");
  tambahKelas.run(2, 3, "2026-12-15", "13:00");
  tambahKelas.run(2, 4, "2026-12-15", "13:00");
  tambahKelas.run(2, 5, "2026-12-15", "13:00");

  console.log("Dummy data berhasil dibuat");
}

export default db;
