package com.example.edureg.view

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.edureg.R
import com.example.edureg.ui.theme.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduRegTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigateUp: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1
            )
        },
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        },
        actions = actions
    )
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status) {
        "draft" -> Triple(SlateVariant, TextSecondary, "Draft")
        "menunggu_verifikasi" -> Triple(AmberContainer, AmberTertiary, "Menunggu Verifikasi")
        "terverifikasi" -> Triple(BlueContainer, BluePrimaryDark, "Terverifikasi")
        "perlu_perbaikan" -> Triple(AmberContainer, AmberTertiary, "Perlu Perbaikan")
        "ditolak" -> Triple(RedContainer, RedError, "Ditolak")
        "diterima" -> Triple(GreenContainer, GreenSuccess, "Diterima")
        "tidak_diterima" -> Triple(RedContainer, RedError, "Tidak Diterima")
        "cadangan" -> Triple(TealContainer, TealSecondary, "Cadangan")
        "daftar_ulang" -> Triple(GreenContainer, GreenSuccess, "Daftar Ulang")
        else -> Triple(SlateVariant, TextSecondary, status.replace('_', ' '))
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MessageBanner(
    text: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isError) RedContainer else GreenContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            color = if (isError) RedError else GreenSuccess,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = RedError
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

/**
 * Menghasilkan bitmap QR Code menggunakan library ZXing (SRS 4.3, REQ-PRT-1/3).
 */
@Composable
fun QrCodeImage(
    content: String,
    size: Dp = 140.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(content) {
        runCatching {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 320, 320)
            val bmp = Bitmap.createBitmap(320, 320, Bitmap.Config.RGB_565)
            for (x in 0 until 320) {
                for (y in 0 until 320) {
                    bmp.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "QR Code Bukti Pendaftaran",
            modifier = modifier.size(size)
        )
    }
}

/**
 * Format tanggal ISO ke DD-MM-YYYY sesuai SRS Section 6 (Internasionalisasi).
 */
fun formatIsoDateShort(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val datePart = iso.take(10)
    val parts = datePart.split("-")
    return if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else datePart
}

/**
 * Helper sanitasi input form agar field angka/desimal/nama tidak bisa diisi karakter invalid.
 */
fun filterDigits(input: String, maxLen: Int = 30): String =
    input.filter { it.isDigit() }.take(maxLen)

fun filterDecimal(input: String, maxLen: Int = 6): String {
    val normalized = input.replace(',', '.')
    val sb = StringBuilder()
    var hasDot = false
    for (ch in normalized) {
        when {
            ch.isDigit() -> sb.append(ch)
            ch == '.' && !hasDot && sb.isNotEmpty() -> {
                hasDot = true
                sb.append(ch)
            }
        }
        if (sb.length >= maxLen) break
    }
    return sb.toString()
}

fun filterName(input: String): String =
    input.filter { it.isLetter() || it == ' ' || it == '.' || it == '\'' || it == '-' }

fun filterLettersSpace(input: String): String =
    input.filter { it.isLetter() || it == ' ' }

fun filterCode(input: String): String =
    input.uppercase().filter { it.isLetterOrDigit() || it == '_' }.take(30)

fun filterCoordinates(input: String): String =
    input.filter { it.isDigit() || it == '.' || it == '-' || it == ',' || it == ' ' }

fun filterNoSpaces(input: String): String =
    input.filter { !it.isWhitespace() }

fun filterPhoneDisplay(input: String): String =
    input.filter { it.isDigit() || it == '-' || it == '(' || it == ')' || it == '+' || it == ' ' }.take(20)

fun isValidEmailFormat(email: String): Boolean =
    email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

fun openDownloadedFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = when {
            file.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            file.name.endsWith(".xlsx", ignoreCase = true) ->
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            file.name.endsWith(".png", ignoreCase = true) -> "image/png"
            file.name.endsWith(".jpg", ignoreCase = true) || file.name.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
            else -> "*/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Buka ${file.name}"))
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "File tersimpan di: ${file.absolutePath}",
            Toast.LENGTH_LONG
        ).show()
    }
}
