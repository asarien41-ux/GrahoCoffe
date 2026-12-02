package com.example.grahocoffe.view

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.grahocoffe.model.Menu
import com.example.grahocoffe.ui.theme.GrahoCoffeTheme

@Composable
fun ComMenu(
    username: String = "",
    role: String = "pelanggan",
    navController: NavController
) {
    val isAdmin = isAdminRole(role)
    val safeUsername = username.ifBlank { "pelanggan" }
    val daftarMenu = if (isAdmin) {
        listOf(
            Menu(Icons.Default.Category, "DATA KATEGORI") {
                navController.navigate("data_kategori/${Uri.encode(role)}")
            },
            Menu(Icons.Default.Inventory2, "DATA PRODUK") {
                navController.navigate("data_produk/${Uri.encode(role)}")
            },
            Menu(Icons.AutoMirrored.Filled.ReceiptLong, "DATA PESANAN") {
                navController.navigate("data_pesanan/${Uri.encode(safeUsername)}/${Uri.encode(role)}")
            }
        )
    } else {
        listOf(
            Menu(Icons.Default.LocalCafe, "PESAN KOPI") {
                navController.navigate("pemesanan/${Uri.encode(safeUsername)}")
            },
            Menu(Icons.Default.History, "RIWAYAT PESANAN") {
                navController.navigate("data_pesanan/${Uri.encode(safeUsername)}/${Uri.encode(role)}")
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = if (isAdmin) "MENU ADMIN" else "MENU PELANGGAN",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Top
        ) {
            daftarMenu.forEach { menu ->
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = 128.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        onClick = menu.onClick,
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = menu.ikon,
                                contentDescription = menu.judul,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = menu.judul,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        TextButton(
            onClick = {
                navController.navigate("login") {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        ) {
            Text(
                text = "Logout",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HalamanMenuPreview() {
    GrahoCoffeTheme {
        ComMenu(
            username = "admin1",
            role = "admin",
            navController = rememberNavController()
        )
    }
}
