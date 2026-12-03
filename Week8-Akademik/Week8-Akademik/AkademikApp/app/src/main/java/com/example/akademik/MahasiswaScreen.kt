package com.example.akademik

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun MahasiswaScreen(modifier: Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val api = RetrofitClient.api

    var listMahasiswa by remember { mutableStateOf(listOf<Mahasiswa>()) }

    var showForm by remember { mutableStateOf(false) }
    var mahasiswaEdit by remember { mutableStateOf<Mahasiswa?>(null) }
    var nama by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }

    var mahasiswaHapus by remember { mutableStateOf<Mahasiswa?>(null) }
    var mahasiswaTambahKelas by remember { mutableStateOf<Mahasiswa?>(null) }

    fun muatData() {
        scope.launch {
            try {
                listMahasiswa = api.getSemuaMahasiswa()
            } catch (e: Exception) {
                Log.e("MahasiswaScreen", "Error: " + e.toString())
                Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        muatData()
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Data Mahasiswa", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            mahasiswaEdit = null
            nama = ""
            nim = ""
            showForm = true
        }) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("Tambah Mahasiswa")
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(listMahasiswa) { mhs ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mhs.nama, fontSize = 18.sp)
                            Text("NIM: " + mhs.nim)
                        }
                        TextButton(onClick = { mahasiswaTambahKelas = mhs }) {
                            Text("+ Kelas")
                        }
                        IconButton(onClick = {
                            mahasiswaEdit = mhs
                            nama = mhs.nama
                            nim = mhs.nim
                            showForm = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { mahasiswaHapus = mhs }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (mahasiswaEdit == null) "Tambah Mahasiswa" else "Edit Mahasiswa") },
            text = {
                Column {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama") })
                    OutlinedTextField(value = nim, onValueChange = { nim = it }, label = { Text("NIM") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nama.isEmpty() || nim.isEmpty()) {
                        Toast.makeText(context, "Nama dan NIM harus diisi", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            try {
                                val body = MahasiswaRequest(nama, nim)
                                val response = if (mahasiswaEdit == null) {
                                    api.tambahMahasiswa(body)
                                } else {
                                    api.updateMahasiswa(mahasiswaEdit!!.id, body)
                                }
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Data disimpan", Toast.LENGTH_SHORT).show()
                                    showForm = false
                                    muatData()
                                } else {
                                    Toast.makeText(context, "Gagal, NIM sudah dipakai", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }

    if (mahasiswaHapus != null) {
        AlertDialog(
            onDismissRequest = { mahasiswaHapus = null },
            title = { Text("Hapus Mahasiswa") },
            text = { Text("Yakin mau hapus " + mahasiswaHapus!!.nama + "?") },
            confirmButton = {
                Button(onClick = {
                    val id = mahasiswaHapus!!.id
                    mahasiswaHapus = null
                    scope.launch {
                        try {
                            api.hapusMahasiswa(id)
                            Toast.makeText(context, "Mahasiswa dihapus", Toast.LENGTH_SHORT).show()
                            muatData()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { mahasiswaHapus = null }) { Text("Batal") }
            }
        )
    }

    if (mahasiswaTambahKelas != null) {
        var listMataKuliah by remember { mutableStateOf(listOf<MataKuliah>()) }
        var mataKuliahId by remember { mutableStateOf(-1) }
        var tanggal by remember { mutableStateOf("") }
        var jam by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            try {
                listMataKuliah = api.getSemuaMataKuliah()
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        }

        AlertDialog(
            onDismissRequest = { mahasiswaTambahKelas = null },
            title = { Text("Tambah " + mahasiswaTambahKelas!!.nama + " ke Mata Kuliah") },
            text = {
                Column {
                    Text("Pilih Mata Kuliah:")
                    for (mk in listMataKuliah) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = mataKuliahId == mk.id,
                                onClick = { mataKuliahId = mk.id }
                            )
                            Text(mk.nama)
                        }
                    }
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal (yyyy-mm-dd)") }
                    )
                    OutlinedTextField(
                        value = jam,
                        onValueChange = { jam = it },
                        label = { Text("Jam (hh:mm)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (mataKuliahId == -1 || tanggal.isEmpty() || jam.isEmpty()) {
                        Toast.makeText(context, "Lengkapi data dulu", Toast.LENGTH_SHORT).show()
                    } else {
                        val id = mahasiswaTambahKelas!!.id
                        scope.launch {
                            try {
                                val response = api.tambahMahasiswaKeMataKuliah(id, KelasRequest(mataKuliahId, tanggal, jam))
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Berhasil ditambahkan ke kelas", Toast.LENGTH_SHORT).show()
                                    mahasiswaTambahKelas = null
                                } else {
                                    Toast.makeText(context, "Gagal menambahkan ke kelas", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { mahasiswaTambahKelas = null }) { Text("Batal") }
            }
        )
    }
}
