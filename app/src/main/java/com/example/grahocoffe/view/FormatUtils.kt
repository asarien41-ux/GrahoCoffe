package com.example.grahocoffe.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.grahocoffe.R
import java.text.NumberFormat
import java.util.Locale

private val indonesiaLocale: Locale = Locale.forLanguageTag("id-ID")
private val creamBackdrop = Color(0xFFFAF6EE)
private val logoBackdrop = Color(0xFFF5ECE0)

fun formatRupiah(nominal: Int): String {
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
    return "Rp ${formatter.format(nominal)}"
}

fun formatRupiah(nominalText: String?): String {
    val raw = nominalText?.trim().orEmpty()
    val angka = raw.toLongOrNull() ?: return if (raw.isEmpty()) "Rp 0" else "Rp $raw"
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
    return "Rp ${formatter.format(angka)}"
}

fun isAdminRole(role: String): Boolean =
    role.trim().lowercase() in setOf("admin", "administrator", "superadmin")

@Composable
fun GrahoLogo(size: Dp = 96.dp) {
    Surface(
        shape = CircleShape,
        color = logoBackdrop,
        modifier = Modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_graho),
            contentDescription = "GRAHO COFFE",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.22f)
        )
    }
}

@Composable
fun GambarProduk(
    resId: Int,
    contentDescription: String,
    size: Dp = 68.dp
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = creamBackdrop,
        modifier = Modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (resId == R.drawable.logo_graho) 10.dp else 2.dp)
        )
    }
}
