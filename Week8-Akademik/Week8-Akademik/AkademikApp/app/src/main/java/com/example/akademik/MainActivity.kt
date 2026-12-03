package com.example.akademik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                var halaman by remember { mutableStateOf("mahasiswa") }
                var mataKuliahDipilih by remember { mutableStateOf<MataKuliah?>(null) }

                Scaffold(
                    bottomBar = {
                        if (halaman != "jadwal") {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = halaman == "mahasiswa",
                                    onClick = { halaman = "mahasiswa" },
                                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                                    label = { Text("Mahasiswa") }
                                )
                                NavigationBarItem(
                                    selected = halaman == "matakuliah",
                                    onClick = { halaman = "matakuliah" },
                                    icon = { Icon(Icons.Default.Book, contentDescription = null) },
                                    label = { Text("Mata Kuliah") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    if (halaman == "mahasiswa") {
                        MahasiswaScreen(modifier)
                    } else if (halaman == "matakuliah") {
                        MataKuliahScreen(modifier, onLihatJadwal = { mk ->
                            mataKuliahDipilih = mk
                            halaman = "jadwal"
                        })
                    } else if (halaman == "jadwal" && mataKuliahDipilih != null) {
                        JadwalScreen(mataKuliahDipilih!!, modifier, onKembali = {
                            halaman = "matakuliah"
                        })
                    }
                }
            }
        }
    }
}
