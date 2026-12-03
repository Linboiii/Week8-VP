package com.example.akademik

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun JadwalScreen(mataKuliah: MataKuliah, modifier: Modifier, onKembali: () -> Unit) {
    val context = LocalContext.current
    var listJadwal by remember { mutableStateOf(listOf<Jadwal>()) }

    LaunchedEffect(mataKuliah.id) {
        try {
            listJadwal = RetrofitClient.api.getJadwalKelas(mataKuliah.id)
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onKembali) {
            Text("Kembali")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Jadwal Kelas " + mataKuliah.nama, fontSize = 22.sp)
        Text("Kode: " + mataKuliah.kode)
        Spacer(modifier = Modifier.height(8.dp))

        if (listJadwal.isEmpty()) {
            Text("Belum ada jadwal")
        }

        LazyColumn {
            items(listJadwal) { jadwal ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Tanggal: " + jadwal.tanggalKelas)
                        Text("Jam: " + jadwal.jamKelas)
                        Text("Mahasiswa: " + jadwal.nama + " (" + jadwal.nim + ")")
                    }
                }
            }
        }
    }
}
