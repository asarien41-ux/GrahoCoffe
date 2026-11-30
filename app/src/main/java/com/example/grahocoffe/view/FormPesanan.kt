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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.grahocoffe.model.gambarUntukProduk
import com.example.grahocoffe.viewmodel.ViewModelPemesanan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComFormPesanan(
    viewModel: ViewModelPemesanan,
    username: String,
    role: String,
    onBackClick: () -> Unit = {}
) {
    val isAdmin = isAdminRole(role)
    val daftarStatus = listOf("Diproses", "Selesai", "Dibatalkan")
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedIdForDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(username, role) {
        viewModel.ambilPesanan(username, role)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAdmin) "Data Pesanan" else "Riwayat Pesanan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.ambilPesanan(username, role) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                viewModel.isLoadingPesanan && viewModel.listPesanan.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                viewModel.pesananError != null && viewModel.listPesanan.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = viewModel.pesananError ?: "Terjadi kesalahan",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.ambilPesanan(username, role) }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                viewModel.listPesanan.isEmpty() -> {
                    Text(
                        text = "Belum ada data pesanan",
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
                        if (viewModel.pesananError != null) {
                            item {
                                Text(
                                    text = viewModel.pesananError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }

                        items(
                            items = viewModel.listPesanan,
                            key = { psn ->
                                psn.id?.takeIf { it.isNotBlank() }
                                    ?: "${psn.kode_pesanan}_${psn.tanggal_pesan}"
                            }
                        ) { pesanan ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GambarProduk(
                                            resId = gambarUntukProduk(pesanan.nama_produk),
                                            contentDescription = pesanan.nama_produk.orEmpty(),
                                            size = 64.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "KODE    : ${pesanan.kode_pesanan}\n" +
                                                "Pemesan : ${pesanan.username_pemesan}\n" +
                                                "Menu    : ${pesanan.nama_produk}\n" +
                                                "Jumlah  : ${pesanan.jumlah} x ${formatRupiah(pesanan.harga_satuan)}\n" +
                                                "Total   : ${formatRupiah(pesanan.total_harga)}\n" +
                                                "Status  : ${pesanan.status}\n" +
                                                "Tanggal : ${pesanan.tanggal_pesan}",
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    if (isAdmin) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            LazyRow(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                items(daftarStatus) { statusOption ->
                                                    FilterChip(
                                                        selected = pesanan.status.equals(statusOption, ignoreCase = true),
                                                        onClick = {
                                                            val id = pesanan.id.orEmpty()
                                                            viewModel.ubahStatusPesanan(id, statusOption, username, role)
                                                        },
                                                        label = { Text(statusOption) }
                                                    )
                                                }
                                            }

                                            IconButton(
                                                enabled = !pesanan.id.isNullOrBlank(),
                                                onClick = {
                                                    selectedIdForDelete = pesanan.id
                                                    showDeleteConfirmDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Hapus Pesanan",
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
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Yakin ingin menghapus data pesanan ini?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showDeleteConfirmDialog = false
                        selectedIdForDelete?.let { id ->
                            viewModel.hapusPesanan(id, username, role)
                        }
                    }
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
