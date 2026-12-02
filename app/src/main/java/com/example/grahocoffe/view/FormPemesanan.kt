package com.example.grahocoffe.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.grahocoffe.ui.theme.GrahoCoffeTheme
import com.example.grahocoffe.viewmodel.ViewModelPemesanan

@Composable
fun ComPemesananUtama(
    navController: NavController,
    usernamePemesan: String = "pelanggan",
    viewModel: ViewModelPemesanan = viewModel()
) {
    ComPemesanan(
        viewModel = viewModel,
        usernamePemesan = usernamePemesan,
        onBackClick = { navController.popBackStack() }
    )
}

@Composable
fun ComPemesanan(
    viewModel: ViewModelPemesanan = viewModel(),
    usernamePemesan: String = "pelanggan",
    onBackClick: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        viewModel.muatMenuDariServer()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Text("PESAN KOPI", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("Pilih Menu", fontWeight = FontWeight.Bold)

        viewModel.daftarKopi.forEach { kopi ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (kopi == viewModel.jnsKopi),
                        onClick = { viewModel.onJenisKopiChanged(kopi) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (kopi == viewModel.jnsKopi),
                    onClick = { viewModel.onJenisKopiChanged(kopi) }
                )
                GambarProduk(
                    resId = kopi.gambar,
                    contentDescription = kopi.jenis,
                    size = 72.dp
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(kopi.jenis, fontWeight = FontWeight.Medium)
                    Text(
                        text = formatRupiah(kopi.harga),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = formatRupiah(viewModel.jnsKopi.harga),
            onValueChange = { },
            label = { Text("Harga / Cup") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            readOnly = true
        )

        OutlinedTextField(
            value = viewModel.jumlahBeli,
            onValueChange = { viewModel.onJumlahBeliChanged(it) },
            label = { Text("Jumlah Beli (Cup)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                viewModel.simpanPesanan(usernamePemesan)
            },
            enabled = !viewModel.isSavingOrder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (viewModel.isSavingOrder) "MEMESAN..." else "PESAN")
        }

        if (viewModel.isSubmitted) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "KWITANSI PESANAN",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Kwitansi(label = "Menu", value = viewModel.jnsKopiHasil)
                    Kwitansi(label = "Harga per Cup", value = formatRupiah(viewModel.hrgKopiHasil))
                    Kwitansi(label = "Jumlah", value = "${viewModel.jumlahBeliHasil} cup")

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("TOTAL BAYAR", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatRupiah(viewModel.totalHasil),
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    viewModel.serverStatusMessage?.let { statusMsg ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Kwitansi(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, modifier = Modifier.weight(0.5f))
        Text(text = " : ", modifier = Modifier.weight(0.05f))
        Text(text = value, modifier = Modifier.weight(0.45f))
    }
}

@Preview(showBackground = true)
@Composable
fun FormPemesananPreview() {
    GrahoCoffeTheme {
        ComPemesananUtama(navController = rememberNavController())
    }
}
