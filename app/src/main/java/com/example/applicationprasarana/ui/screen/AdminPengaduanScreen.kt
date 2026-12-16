package com.example.applicationprasarana.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.ui.viewmodel.AdminViewModel

// Palet warna biru-putih
private val BluePrimary = Color(0xFF1565C0)
private val BlueDark = Color(0xFF0D47A1)
private val BlueLight = Color(0xFF42A5F5)
private val BlueSoft = Color(0xFFEAF2FF)
private val PageBackground = Color(0xFFF4F8FF)
private val TextDark = Color(0xFF0F2A4A)
private val TextMuted = Color(0xFF6B7C93)

private val ColorMenunggu = Color(0xFFFFB300)
private val ColorDiproses = Color(0xFF2196F3)
private val ColorSelesai = Color(0xFF43A047)

private fun filterColor(status: String?): Color = when (status) {
    "Menunggu" -> ColorMenunggu
    "Diproses" -> ColorDiproses
    "Selesai" -> ColorSelesai
    else -> BluePrimary
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPengaduanScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    var searchNis by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }

    val pengaduanList by adminViewModel.pengaduanList.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    LaunchedEffect(selectedStatus, searchNis) {
        adminViewModel.loadPengaduan(
            status = selectedStatus,
            nis = searchNis.ifBlank { null }
        )
    }

    // Label chip -> nilai status (null = semua)
    val filters: List<Pair<String, String?>> = listOf(
        "Semua" to null,
        "Menunggu" to "Menunggu",
        "Diproses" to "Diproses",
        "Selesai" to "Selesai"
    )

    Scaffold(containerColor = PageBackground) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .background(PageBackground)
        ) {
            // ===== Header gradasi + kolom pencarian =====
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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                                text = "Kelola Pengaduan Siswa",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pengaduanList.size} pengaduan ditemukan",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Kolom pencarian (putih, di dalam header)
                    OutlinedTextField(
                        value = searchNis,
                        onValueChange = { searchNis = it },
                        placeholder = { Text("Cari berdasarkan NIS / Nama Siswa") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchNis.isNotEmpty()) {
                                IconButton(onClick = { searchNis = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = BluePrimary,
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark,
                            focusedLeadingIconColor = BluePrimary,
                            unfocusedLeadingIconColor = TextMuted,
                            focusedTrailingIconColor = BluePrimary,
                            unfocusedTrailingIconColor = TextMuted,
                            focusedPlaceholderColor = TextMuted,
                            unfocusedPlaceholderColor = TextMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp)
                    )
                }
            }

            // ===== Filter status =====
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (label, value) ->
                    val selected = selectedStatus == value
                    FilterChip(
                        selected = selected,
                        onClick = { selectedStatus = value },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = TextMuted,
                            selectedContainerColor = filterColor(value),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // ===== Isi =====
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading && pengaduanList.isEmpty()) {
                    CircularProgressIndicator(
                        color = BluePrimary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (pengaduanList.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(BlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Inbox,
                                contentDescription = null,
                                tint = BluePrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tidak ada pengaduan ditemukan",
                            color = TextMuted,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(pengaduanList) { item ->
                            AdminPengaduanItemCard(
                                item = item,
                                onClick = { onNavigateToDetail(item.id_aspirasi) }
                            )
                        }
                    }
                }
            }
        }
    }
}