package com.example.applicationprasarana.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.applicationprasarana.data.network.NetworkConfig
import com.example.applicationprasarana.ui.viewmodel.SiswaViewModel

// Palet biru langit (senada dengan dashboard)
private val BluePrimary = Color(0xFF0EA5E9)
private val BlueDark = Color(0xFF0284C7)
private val BlueLight = Color(0xFF38BDF8)
private val BlueSoft = Color(0xFFE0F2FE)
private val BlueBorder = Color(0xFFBAE6FD)
private val PageBackground = Color(0xFFF0F9FF)
private val TextDark = Color(0xFF0C2A40)
private val TextMuted = Color(0xFF64809A)

private fun detailStatusColor(status: String): Color = when (status) {
    "Menunggu" -> Color(0xFFFFA000)
    "Diproses" -> Color(0xFF6C63D9)
    "Selesai" -> Color(0xFF2E9E5B)
    else -> Color.Gray
}

@Composable
fun DetailPengaduanScreen(
    idAspirasi: Int,
    siswaViewModel: SiswaViewModel,
    onNavigateBack: () -> Unit
) {
    val detail by siswaViewModel.detailPengaduan.collectAsState()
    val riwayat by siswaViewModel.riwayatDetail.collectAsState()
    val isLoading by siswaViewModel.isLoading.collectAsState()

    LaunchedEffect(key1 = idAspirasi) {
        siswaViewModel.loadDetail(idAspirasi)
    }

    Scaffold(containerColor = PageBackground) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .background(PageBackground)
        ) {
            // ===== Top bar terang =====
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onNavigateBack,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = BluePrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Detail Pengaduan",
                        color = TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Pantau perkembangan laporanmu",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading && detail == null) {
                    CircularProgressIndicator(
                        color = BluePrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (detail != null) {
                    val item = detail!!
                    val statusColor = detailStatusColor(item.status)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // ===== Kartu hero biru =====
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    Brush.linearGradient(listOf(BlueDark, BluePrimary, BlueLight))
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 50.dp, y = (-50).dp)
                                    .size(170.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                            Column(modifier = Modifier.padding(20.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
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
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = item.ket_kategori ?: "Kategori",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    HeroInfo(Icons.Default.LocationOn, item.lokasi, Modifier.weight(1f))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    HeroInfo(Icons.Default.Schedule, item.tanggal, Modifier)
                                }
                            }
                        }

                        // ===== Deskripsi =====
                        DetailCard(icon = Icons.Default.Description, title = "Deskripsi Kerusakan") {
                            Text(
                                text = item.keterangan,
                                fontSize = 15.sp,
                                color = TextDark,
                                lineHeight = 22.sp
                            )
                        }

                        // ===== Bukti foto =====
                        if (!item.foto.isNullOrBlank()) {
                            val imageUrl = NetworkConfig.getBaseUrl() + item.foto
                            var showImageDialog by remember { mutableStateOf(false) }

                            DetailCard(
                                icon = Icons.Default.PhotoCamera,
                                title = "Bukti Foto",
                                trailing = "Ketuk untuk memperbesar"
                            ) {
                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = "Bukti Foto Kerusakan",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(BlueSoft)
                                        .clickable { showImageDialog = true }
                                )
                            }

                            if (showImageDialog) {
                                Dialog(
                                    onDismissRequest = { showImageDialog = false },
                                    properties = DialogProperties(usePlatformDefaultWidth = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.92f))
                                            .clickable { showImageDialog = false },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = imageUrl,
                                            contentDescription = "Zoomed Bukti Foto",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp)
                                        )
                                        Surface(
                                            onClick = { showImageDialog = false },
                                            shape = CircleShape,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .statusBarsPadding()
                                                .padding(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.size(40.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Tutup",
                                                    tint = TextDark
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ===== Umpan Balik Siswa (Aktif jika status Selesai) =====
                        if (item.status == "Selesai") {
                            var feedbackInput by remember { mutableStateOf("") }
                            DetailCard(icon = Icons.Default.SupportAgent, title = "Umpan Balik Siswa") {
                                if (!item.feedback.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = BlueSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = item.feedback ?: "",
                                            fontSize = 14.sp,
                                            color = TextDark,
                                            lineHeight = 21.sp,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                } else {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Pengaduan telah selesai. Berikan umpan balik Anda mengenai penanganan ini:",
                                            fontSize = 13.sp,
                                            color = TextMuted,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        OutlinedTextField(
                                            value = feedbackInput,
                                            onValueChange = { feedbackInput = it },
                                            placeholder = { Text("Tulis umpan balik Anda di sini...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 3,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                siswaViewModel.submitFeedback(idAspirasi, feedbackInput)
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("Kirim Umpan Balik", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // ===== Timeline progres =====
                        DetailCard(icon = Icons.Default.Timeline, title = "Timeline Progres") {
                            if (riwayat.isEmpty()) {
                                Text(
                                    "Belum ada riwayat status",
                                    color = TextMuted,
                                    fontSize = 14.sp
                                )
                            } else {
                                Column {
                                    riwayat.forEachIndexed { index, r ->
                                        val isLast = index == riwayat.lastIndex
                                        val color = detailStatusColor(r.status)
                                        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                            // Titik + garis penghubung
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .width(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 3.dp)
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(color.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(color)
                                                    )
                                                }
                                                if (!isLast) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(2.dp)
                                                            .weight(1f)
                                                            .background(BlueBorder)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(bottom = if (isLast) 0.dp else 18.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = r.status,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 15.sp,
                                                        color = color
                                                    )
                                                    Text(
                                                        text = r.tanggal,
                                                        fontSize = 11.sp,
                                                        color = TextMuted
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = r.catatan ?: "-",
                                                    fontSize = 13.sp,
                                                    color = TextDark
                                                )
                                                if (!r.admin_username.isNullOrBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = BlueSoft
                                                    ) {
                                                        Text(
                                                            text = "Oleh Admin: ${r.admin_username}",
                                                            fontSize = 11.sp,
                                                            color = BluePrimary,
                                                            fontWeight = FontWeight.Medium,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroInfo(icon: ImageVector, text: String, modifier: Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailCard(
    icon: ImageVector,
    title: String,
    trailing: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark,
                    modifier = Modifier.weight(1f)
                )
                if (trailing != null) {
                    Text(text = trailing, fontSize = 11.sp, color = TextMuted)
                }
            }
            content()
        }
    }
}