package com.example.grahocoffe.view

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.grahocoffe.ui.theme.GrahoCoffeTheme

@Composable
fun ComBeranda(
    username: String,
    displayName: String = username,
    role: String = "pelanggan",
    navController: NavController
) {
    val sapaan = displayName.ifBlank { username }
    val deskripsiBeranda = if (isAdminRole(role)) {
        "Anda masuk sebagai Admin Graho Coffee. Tekan tombol NEXT untuk mengelola kategori, produk, dan pesanan."
    } else {
        "Nikmati menu kopi pilihan Graho Coffee. Tekan tombol NEXT untuk memesan kopi atau melihat riwayat pesanan."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GrahoLogo(size = 100.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Selamat Datang, $sapaan!",
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = deskripsiBeranda,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                navController.navigate("halaman_menu/${Uri.encode(username)}/${Uri.encode(role)}")
            }
        ) {
            Text("NEXT")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = {
                navController.navigate("login") {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        ) {
            Text("Logout")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HalamanBerandaPreview() {
    GrahoCoffeTheme {
        ComBeranda(
            username = "admin1",
            displayName = "Admin Graho Coffee",
            navController = rememberNavController()
        )
    }
}
