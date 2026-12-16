package com.example.applicationprasarana.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.data.model.Kategori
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminKategoriScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val kategoriList by adminViewModel.kategoriList.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedKategori by remember { mutableStateOf<Kategori?>(null) }
    var kategoriNameInput by remember { mutableStateOf("") }

    LaunchedEffect(key1 = true) {
        adminViewModel.loadKategori()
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

    Scaffold(
        containerColor = PageBackground,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    kategoriNameInput = ""
                    showAddDialog = true
                },
                containerColor = BluePrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Kategori", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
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
                            text = "Kelola Kategori Sarpras",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${kategoriList.size} kategori",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ===== Isi =====
            Box(modifier = Modifier.fillMaxSize()) {
                if (kategoriList.isEmpty()) {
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
                                .background(Color(0xFFEAF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Category,
                                contentDescription = null,
                                tint = BluePrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Belum ada kategori", color = TextMuted, fontSize = 15.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 18.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(kategoriList) { kategori ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFFEAF2FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Category,
                                            contentDescription = null,
                                            tint = BluePrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = kategori.ket_kategori,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    // Tombol edit
                                    IconButton(
                                        onClick = {
                                            selectedKategori = kategori
                                            kategoriNameInput = kategori.ket_kategori
                                            showEditDialog = true
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFEAF2FF))
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = BluePrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Tombol hapus
                                    IconButton(
                                        onClick = {
                                            adminViewModel.deleteKategori(kategori.id_kategori)
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                            )
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== Dialog Tambah =====
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text("Tambah Kategori Baru", fontWeight = FontWeight.Bold, color = TextDark)
                },
                text = {
                    OutlinedTextField(
                        value = kategoriNameInput,
                        onValueChange = { kategoriNameInput = it },
                        label = { Text("Nama Kategori") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (kategoriNameInput.isNotBlank()) {
                                adminViewModel.addKategori(kategoriNameInput)
                                showAddDialog = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Batal", color = TextMuted)
                    }
                }
            )
        }

        // ===== Dialog Edit =====
        if (showEditDialog && selectedKategori != null) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text("Edit Kategori", fontWeight = FontWeight.Bold, color = TextDark)
                },
                text = {
                    OutlinedTextField(
                        value = kategoriNameInput,
                        onValueChange = { kategoriNameInput = it },
                        label = { Text("Nama Kategori") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (kategoriNameInput.isNotBlank()) {
                                adminViewModel.updateKategori(
                                    selectedKategori!!.id_kategori,
                                    kategoriNameInput
                                )
                                showEditDialog = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Perbarui", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Batal", color = TextMuted)
                    }
                }
            )
        }
    }
}