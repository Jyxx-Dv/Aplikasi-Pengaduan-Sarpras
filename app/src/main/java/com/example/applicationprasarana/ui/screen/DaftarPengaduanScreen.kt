package com.example.applicationprasarana.ui.screen

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.ui.viewmodel.SiswaViewModel

// Palet biru langit (senada dengan dashboard)
private val BluePrimary = Color(0xFF0EA5E9)
private val BlueSoft = Color(0xFFE0F2FE)
private val BlueBorder = Color(0xFFBAE6FD)
private val PageBackground = Color(0xFFF0F9FF)
private val TextDark = Color(0xFF0C2A40)
private val TextMuted = Color(0xFF64809A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarPengaduanScreen(
    siswaViewModel: SiswaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val pengaduanList by siswaViewModel.pengaduanList.collectAsState()
    val isLoading by siswaViewModel.isLoading.collectAsState()

    LaunchedEffect(key1 = true) {
        siswaViewModel.loadPengaduanSiswa()
    }

    // Filter status & pencarian
    val filters = listOf("Semua", "Menunggu", "Diproses", "Selesai")
    var selectedFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(pengaduanList, selectedFilter, searchQuery) {
        pengaduanList.filter { item ->
            val matchesFilter = selectedFilter == "Semua" || item.status == selectedFilter
            val matchesSearch = searchQuery.isBlank() ||
                    item.lokasi.contains(searchQuery, ignoreCase = true) ||
                    item.keterangan.contains(searchQuery, ignoreCase = true) ||
                    (item.ket_kategori?.contains(searchQuery, ignoreCase = true) == true)
            matchesFilter && matchesSearch
        }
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
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pengaduan Saya",
                        color = TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${filteredList.size} pengaduan ditemukan",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ===== Kolom cari =====
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari lokasi, kategori, atau deskripsi", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = BluePrimary,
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
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
            )

            // ===== Filter status (chip dengan jumlah) =====
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filters) { filter ->
                    val count = if (filter == "Semua") {
                        pengaduanList.size
                    } else {
                        pengaduanList.count { it.status == filter }
                    }
                    StatusChip(
                        label = filter,
                        count = count,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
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
                } else if (filteredList.isEmpty()) {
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
                            text = if (pengaduanList.isEmpty()) {
                                "Belum ada pengaduan yang dibuat"
                            } else {
                                "Tidak ada pengaduan yang cocok"
                            },
                            color = TextDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (pengaduanList.isEmpty()) {
                                "Pengaduan yang kamu buat akan muncul di sini"
                            } else {
                                "Coba ganti filter status atau kata pencarian"
                            },
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredList) { item ->
                            PengaduanItemCard(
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

@Composable
private fun StatusChip(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val container by animateColorAsState(
        targetValue = if (selected) BluePrimary else Color.White,
        label = "chipContainer"
    )
    val content by animateColorAsState(
        targetValue = if (selected) Color.White else TextMuted,
        label = "chipContent"
    )
    val badge by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.25f) else BlueSoft,
        label = "chipBadge"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = container,
        shadowElevation = if (selected) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = content,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badge)
                    .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    color = if (selected) Color.White else BluePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}