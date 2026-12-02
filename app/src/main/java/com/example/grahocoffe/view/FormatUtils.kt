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
import androidx.compose.ui.draw.clip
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
    Image(
        painter = painterResource(id = R.drawable.logo_graho),
        contentDescription = "GRAHO COFFEE",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
    )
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
        if (resId == R.drawable.logo_graho) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(CircleShape)
            )
        } else {
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
            )
        }
    }
}
