package com.example.applicationprasarana.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.ui.viewmodel.AdminViewModel

// Palet warna biru-putih
private val BluePrimary = Color(0xFF1565C0)
private val BlueDark = Color(0xFF0D47A1)
private val BlueLight = Color(0xFF42A5F5)
private val BlueSoft = Color(0xFFF1F6FF)
private val BlueBorder = Color(0xFFBBD3F2)
private val PageBackground = Color(0xFFF4F8FF)
private val TextDark = Color(0xFF0F2A4A)
private val TextMuted = Color(0xFF6B7C93)

private val ColorMenunggu = Color(0xFFFFB300)
private val ColorDiproses = Color(0xFF2196F3)
private val ColorSelesai = Color(0xFF43A047)

private fun statusColorOf(status: String?): Color = when (status) {
    "Menunggu" -> ColorMenunggu
    "Diproses" -> ColorDiproses
    "Selesai" -> ColorSelesai
    else -> Color.Gray
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDetailScreen(
    idAspirasi: Int,
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val detail by adminViewModel.detailPengaduan.collectAsState()
    val riwayat by adminViewModel.riwayatDetail.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()
    val actionSuccess by adminViewModel.actionSuccess.collectAsState()

    var selectedStatus by remember { mutableStateOf("Menunggu") }
    var catatanStatus by remember { mutableStateOf("") }
    var showStatusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = idAspirasi) {
        adminViewModel.loadDetail(idAspirasi)
    }

    LaunchedEffect(detail) {
        detail?.let {
            selectedStatus = it.status
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BluePrimary,
        unfocusedBorderColor = BlueBorder,
        focusedLabelColor = BluePrimary,
        unfocusedLabelColor = TextMuted,
        cursorColor = BluePrimary,
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = BlueSoft
    )

    Scaffold(containerColor = PageBackground) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .background(PageBackground)
        ) {
            // ===== Header gradasi =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BlueDark, BluePrimary, BlueLight)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 50.dp, y = (-30).dp)
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 20.dp, top = 12.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Detail Pengaduan",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mode Admin",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ===== Isi =====
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading && detail == null) {
                    CircularProgressIndicator(
                        color = BluePrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (detail != null) {
                    val item = detail!!
                    val statusColor = statusColorOf(item.status)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // ----- Kartu detail -----
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.ket_kategori ?: "Kategori",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BluePrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = statusColor.copy(alpha = 0.15f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(statusColor)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = item.status,
                                                color = statusColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                DetailInfoRow(
                                    icon = Icons.Default.Person,
                                    text = "${item.nama_siswa} (${item.kelas}) • NIS: ${item.nis}"
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                DetailInfoRow(icon = Icons.Default.LocationOn, text = item.lokasi)
                                Spacer(modifier = Modifier.height(12.dp))
                                DetailInfoRow(icon = Icons.Default.Schedule, text = item.tanggal)

                                Spacer(modifier = Modifier.height(18.dp))
                                HorizontalDivider(color = BlueSoft)
                                Spacer(modifier = Modifier.height(18.dp))

                                Text(
                                    text = "Deskripsi Kerusakan",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BlueSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = item.keterangan,
                                        fontSize = 15.sp,
                                        color = TextDark,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                if (!item.foto.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Bukti Foto Kerusakan",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                        Text(
                                            text = "(Ketuk untuk memperbesar)",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val imageUrl = com.example.applicationprasarana.data.network.NetworkConfig.getBaseUrl() + item.foto
                                    var showImageDialog by remember { mutableStateOf(false) }

                                    coil.compose.AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Bukti Foto Kerusakan",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showImageDialog = true }
                                    )

                                    if (showImageDialog) {
                                        androidx.compose.ui.window.Dialog(onDismissRequest = { showImageDialog = false }) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.9f))
                                                    .clickable { showImageDialog = false },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.padding(16.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .weight(1f),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        coil.compose.AsyncImage(
                                                            model = imageUrl,
                                                            contentDescription = "Zoomed Bukti Foto",
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(16.dp))
                                                    Button(
                                                        onClick = { showImageDialog = false },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                                                    ) {
                                                        Text("Tutup")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (!item.feedback.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = "Umpan Balik dari Siswa",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BluePrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, BlueBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = item.feedback ?: "",
                                            fontSize = 14.sp,
                                            color = TextDark,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                if (item.status == "Selesai") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Pengaduan telah Selesai. Status dan Feedback dikunci dan tidak dapat diubah.",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { showStatusDialog = true },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BluePrimary,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Ubah Status", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // ----- Timeline progres -----
                        Column {
                            Text(
                                text = "Timeline Progres Perbaikan",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(listOf(BluePrimary, BlueLight))
                                    )
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                if (riwayat.isEmpty()) {
                                    Text("Belum ada riwayat status", color = TextMuted)
                                } else {
                                    riwayat.forEachIndexed { index, r ->
                                        val isLast = index == riwayat.lastIndex
                                        val dotColor = statusColorOf(r.status)

                                        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                            // Titik + garis penghubung
                                            Column(
                                                modifier = Modifier.width(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 4.dp)
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                                if (!isLast) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(2.dp)
                                                            .weight(1f)
                                                            .background(BlueBorder)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(bottom = if (isLast) 0.dp else 18.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = r.status,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = dotColor
                                                    )
                                                    Text(
                                                        text = r.catatan ?: "-",
                                                        fontSize = 13.sp,
                                                        color = TextDark
                                                    )
                                                    if (!r.admin_username.isNullOrBlank()) {
                                                        Text(
                                                            text = "Oleh Admin: ${r.admin_username}",
                                                            fontSize = 11.sp,
                                                            color = TextMuted
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = r.tanggal,
                                                    fontSize = 11.sp,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        // ===== Dialog Ubah Status =====
        if (showStatusDialog) {
            AlertDialog(
                onDismissRequest = { showStatusDialog = false },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text("Ubah Status Pengaduan", fontWeight = FontWeight.Bold, color = TextDark)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Menunggu", "Diproses", "Selesai").forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    label = { Text(status) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = statusColorOf(status),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = catatanStatus,
                            onValueChange = { catatanStatus = it },
                            label = { Text("Catatan Perubahan Status") },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            adminViewModel.updateStatus(
                                idAspirasi,
                                selectedStatus,
                                catatanStatus.ifBlank { "Status diperbarui menjadi $selectedStatus" }
                            )
                            showStatusDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showStatusDialog = false }) {
                        Text("Batal", color = TextMuted)
                    }
                }
            )
        }


    }
}

@Composable
private fun DetailInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BluePrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 14.sp, color = TextDark)
    }
}