package com.example.akademik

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun MataKuliahScreen(modifier: Modifier, onLihatJadwal: (MataKuliah) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val api = RetrofitClient.api

    var listMataKuliah by remember { mutableStateOf(listOf<MataKuliah>()) }

    var showForm by remember { mutableStateOf(false) }
    var mataKuliahEdit by remember { mutableStateOf<MataKuliah?>(null) }
    var nama by remember { mutableStateOf("") }
    var kode by remember { mutableStateOf("") }
    var dosen by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    var mataKuliahHapus by remember { mutableStateOf<MataKuliah?>(null) }

    fun muatData() {
        scope.launch {
            try {
                listMataKuliah = api.getSemuaMataKuliah()
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        muatData()
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Data Mata Kuliah", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            mataKuliahEdit = null
            nama = ""
            kode = ""
            dosen = ""
            imageUrl = ""
            showForm = true
        }) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("Tambah Mata Kuliah")
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(listMataKuliah) { mk ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    AsyncImage(
                        model = mk.image_url,
                        contentDescription = mk.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mk.nama, fontSize = 20.sp)
                                Text("Kode: " + mk.kode)
                                Text("Dosen: " + mk.nama_dosen)
                            }
                            IconButton(onClick = {
                                mataKuliahEdit = mk
                                nama = mk.nama
                                kode = mk.kode
                                dosen = mk.nama_dosen
                                imageUrl = mk.image_url
                                showForm = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { mataKuliahHapus = mk }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Mahasiswa yang ikut:")
                        if (mk.mahasiswa.isEmpty()) {
                            Text("- belum ada")
                        }
                        for (mhs in mk.mahasiswa) {
                            Text("- " + mhs.nama + " (" + mhs.nim + ")")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { onLihatJadwal(mk) }) {
                            Text("Lihat Jadwal Kelas")
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (mataKuliahEdit == null) "Tambah Mata Kuliah" else "Edit Mata Kuliah") },
            text = {
                Column {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama") })
                    OutlinedTextField(value = kode, onValueChange = { kode = it }, label = { Text("Kode") })
                    OutlinedTextField(value = dosen, onValueChange = { dosen = it }, label = { Text("Nama Dosen") })
                    OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Link Gambar") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nama.isEmpty() || kode.isEmpty() || dosen.isEmpty()) {
                        Toast.makeText(context, "Nama, kode dan dosen harus diisi", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            try {
                                val body = MataKuliahRequest(nama, kode, dosen, imageUrl)
                                val response = if (mataKuliahEdit == null) {
                                    api.tambahMataKuliah(body)
                                } else {
                                    api.updateMataKuliah(mataKuliahEdit!!.id, body)
                                }
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Data disimpan", Toast.LENGTH_SHORT).show()
                                    showForm = false
                                    muatData()
                                } else {
                                    Toast.makeText(context, "Gagal, kode sudah dipakai", Toast.LENGTH_SHORT).show()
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

    if (mataKuliahHapus != null) {
        AlertDialog(
            onDismissRequest = { mataKuliahHapus = null },
            title = { Text("Hapus Mata Kuliah") },
            text = { Text("Yakin mau hapus " + mataKuliahHapus!!.nama + "?") },
            confirmButton = {
                Button(onClick = {
                    val id = mataKuliahHapus!!.id
                    mataKuliahHapus = null
                    scope.launch {
                        try {
                            api.hapusMataKuliah(id)
                            Toast.makeText(context, "Mata kuliah dihapus", Toast.LENGTH_SHORT).show()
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
                TextButton(onClick = { mataKuliahHapus = null }) { Text("Batal") }
            }
        )
    }
}
