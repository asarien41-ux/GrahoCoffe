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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.grahocoffe.model.gambarUntukProduk
import com.example.grahocoffe.viewmodel.ViewModelProduk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComFormProduk(
    viewModel: ViewModelProduk,
    onBackClick: () -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }
    var showSaveConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedIdForDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.ambilProduk()
        viewModel.ambilKategoriPilihan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Produk") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.ambilProduk()
                        viewModel.ambilKategoriPilihan()
                    }) {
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                viewModel.isLoading && viewModel.listProduk.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                viewModel.errorMessage != null && viewModel.listProduk.isEmpty() -> {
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
                        Button(onClick = { viewModel.ambilProduk() }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                viewModel.listProduk.isEmpty() -> {
                    Text(
                        text = "Belum ada data produk",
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
                            items = viewModel.listProduk,
                            key = { produk ->
                                produk.id?.takeIf { it.isNotBlank() }
                                    ?: "${produk.kode}_${produk.nama}"
                            }
                        ) { produk ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GambarProduk(
                                            resId = gambarUntukProduk(produk.nama),
                                            contentDescription = produk.nama.orEmpty(),
                                            size = 72.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "KODE     : ${produk.kode}\n" +
                                                "Nama     : ${produk.nama}\n" +
                                                "Kategori : ${produk.kategori}\n" +
                                                "Harga    : ${formatRupiah(produk.harga)}",
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = {
                                            viewModel.editProduk(produk)
                                            showDialog = true
                                        }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            enabled = !produk.id.isNullOrBlank(),
                                            onClick = {
                                                selectedIdForDelete = produk.id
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

    // Dialog Form Tambah / Edit
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearForm()
                showDialog = false
            },
            title = { Text(if (viewModel.idProduk.isEmpty()) "Tambah Produk Baru" else "Edit Data Produk") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = viewModel.kodeProduk,
                        onValueChange = { viewModel.kodeProduk = it },
                        label = { Text("Kode") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.namaProduk,
                        onValueChange = { viewModel.namaProduk = it },
                        label = { Text("Nama") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.kategoriProduk,
                        onValueChange = { viewModel.kategoriProduk = it },
                        label = { Text("Kategori") },
                        singleLine = true
                    )
                    if (viewModel.listKategori.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(viewModel.listKategori) { kat ->
                                val namaKat = kat.nama_kategori.orEmpty()
                                FilterChip(
                                    selected = viewModel.kategoriProduk.equals(namaKat, ignoreCase = true),
                                    onClick = { viewModel.kategoriProduk = namaKat },
                                    label = { Text(namaKat) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = viewModel.hargaProduk,
                        onValueChange = { viewModel.hargaProduk = it },
                        label = { Text("Harga") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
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

    // Dialog Konfirmasi Simpan
    if (showSaveConfirmDialog) {
        val isEdit = viewModel.idProduk.isNotEmpty()
        val pesanKonfirmasi = if (isEdit) "Yakin ingin menyimpan perubahan?" else "Yakin ingin menyimpan data?"

        AlertDialog(
            onDismissRequest = { showSaveConfirmDialog = false },
            title = { Text("Konfirmasi") },
            text = { Text(pesanKonfirmasi) },
            confirmButton = {
                Button(onClick = {
                    showSaveConfirmDialog = false
                    viewModel.simpanProduk { }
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

    // Dialog Konfirmasi Hapus
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus data?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirmDialog = false
                        selectedIdForDelete?.let { id ->
                            viewModel.bersihProduk(id)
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
