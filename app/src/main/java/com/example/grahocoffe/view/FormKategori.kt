package com.example.grahocoffe.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.grahocoffe.viewmodel.ViewModelKategori

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComFormKategori(
    viewModel: ViewModelKategori,
    onBackClick: () -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }
    var showSaveConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedIdForDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.ambilKategori()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Kategori") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.ambilKategori() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.clearForm()
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                viewModel.isLoading && viewModel.listKategori.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                viewModel.errorMessage != null && viewModel.listKategori.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = viewModel.errorMessage ?: "Terjadi kesalahan",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.ambilKategori() }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                viewModel.listKategori.isEmpty() -> {
                    Text(
                        text = "Belum ada data kategori",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        if (viewModel.errorMessage != null && !showDialog) {
                            item {
                                Text(
                                    text = viewModel.errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }

                        items(
                            items = viewModel.listKategori,
                            key = { kat ->
                                kat.id?.takeIf { it.isNotBlank() }
                                    ?: "${kat.kode_kategori}_${kat.nama_kategori}"
                            }
                        ) { kategori ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "KODE       : ${kategori.kode_kategori}\n" +
                                            "Kategori   : ${kategori.nama_kategori}\n" +
                                            "Keterangan : ${kategori.keterangan}",
                                        fontFamily = FontFamily.Monospace
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = {
                                            viewModel.editKategori(kategori)
                                            showDialog = true
                                        }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            enabled = !kategori.id.isNullOrBlank(),
                                            onClick = {
                                                selectedIdForDelete = kategori.id
                                                showDeleteConfirmDialog = true
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearForm()
                showDialog = false
            },
            title = { Text(if (viewModel.idKategori.isEmpty()) "Tambah Kategori Baru" else "Edit Data Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.kodeKategori,
                        onValueChange = { viewModel.kodeKategori = it },
                        label = { Text("Kode Kategori") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.namaKategori,
                        onValueChange = { viewModel.namaKategori = it },
                        label = { Text("Nama Kategori") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.keteranganKategori,
                        onValueChange = { viewModel.keteranganKategori = it },
                        label = { Text("Keterangan") },
                        singleLine = true
                    )
                    viewModel.errorMessage?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.cekValidasiForm {
                        showDialog = false
                        showSaveConfirmDialog = true
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.clearForm()
                    showDialog = false
                }) { Text("Batal") }
            }
        )
    }

    if (showSaveConfirmDialog) {
        val isEdit = viewModel.idKategori.isNotEmpty()
        val pesanKonfirmasi = if (isEdit) "Yakin ingin menyimpan perubahan?" else "Yakin ingin menyimpan data?"

        AlertDialog(
            onDismissRequest = { showSaveConfirmDialog = false },
            title = { Text("Konfirmasi") },
            text = { Text(pesanKonfirmasi) },
            confirmButton = {
                Button(onClick = {
                    showSaveConfirmDialog = false
                    viewModel.simpanKategori { }
                }) {
                    Text("Ya")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSaveConfirmDialog = false
                    showDialog = true
                }) {
                    Text("Tidak")
                }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus kategori ini?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirmDialog = false
                        selectedIdForDelete?.let { id ->
                            viewModel.bersihKategori(id)
                        }
                    }
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteConfirmDialog = false
                }) {
                    Text("Batal")
                }
            }
        )
    }
}
