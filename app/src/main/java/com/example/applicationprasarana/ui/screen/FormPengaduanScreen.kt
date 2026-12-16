package com.example.applicationprasarana.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.applicationprasarana.ui.viewmodel.SiswaViewModel
import kotlinx.coroutines.delay
import java.io.File

// Palet biru langit (senada dengan dashboard)
private val BluePrimary = Color(0xFF0EA5E9)
private val BlueDark = Color(0xFF0284C7)
private val BlueLight = Color(0xFF38BDF8)
private val BlueSoft = Color(0xFFF0F9FF)
private val BlueTint = Color(0xFFE0F2FE)
private val BlueBorder = Color(0xFFBAE6FD)
private val PageBackground = Color(0xFFF0F9FF)
private val TextDark = Color(0xFF0C2A40)
private val TextMuted = Color(0xFF64809A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPengaduanScreen(
    siswaViewModel: SiswaViewModel,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    var selectedKategoriId by remember { mutableStateOf("") }
    var selectedKategoriName by remember { mutableStateOf("Pilih Kategori") }
    var expanded by remember { mutableStateOf(false) }
    var lokasi by remember { mutableStateOf("") }
    var unitBarang by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageFile by remember { mutableStateOf<File?>(null) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var cameraImageFile by remember { mutableStateOf<File?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
                inputStream?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                imageFile = tempFile
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Launcher untuk mengambil foto langsung dari kamera (tanpa keluar aplikasi)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { selectedImageUri = it }
            cameraImageFile?.let { imageFile = it }
        } else {
            cameraImageFile?.delete()
        }
    }

    val launchCamera = {
        try {
            val tempFile = File.createTempFile("kamera_", ".jpg", context.cacheDir)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
            cameraImageFile = tempFile
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val kategoriList by siswaViewModel.kategoriList.collectAsState()
    val isLoading by siswaViewModel.isLoading.collectAsState()
    val errorMessage by siswaViewModel.errorMessage.collectAsState()
    val submitSuccess by siswaViewModel.submitSuccess.collectAsState()

    LaunchedEffect(key1 = true) {
        siswaViewModel.loadKategori()
        siswaViewModel.resetSubmitState()
    }

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            onSubmitSuccess()
        }
    }

    // Animasi konten muncul
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(120)
        showContent = true
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BluePrimary,
        unfocusedBorderColor = BlueBorder,
        focusedLabelColor = BluePrimary,
        unfocusedLabelColor = TextMuted,
        cursorColor = BluePrimary,
        focusedLeadingIconColor = BluePrimary,
        unfocusedLeadingIconColor = TextMuted,
        focusedTrailingIconColor = BluePrimary,
        unfocusedTrailingIconColor = TextMuted,
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = BlueSoft
    )

    Scaffold(containerColor = PageBackground) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "Buat Pengaduan",
                        color = TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Sarana & prasarana sekolah",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }

            // ===== Isi form =====
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(450)) + slideInVertically(
                        animationSpec = tween(450),
                        initialOffsetY = { it / 6 }
                    )
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                        // Banner info biru
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.linearGradient(listOf(BlueDark, BluePrimary, BlueLight))
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 40.dp, y = (-40).dp)
                                    .size(130.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f))
                            )
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Report,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "Ada fasilitas yang rusak?",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Isi data berikut selengkap mungkin agar cepat ditangani.",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Kartu: detail kerusakan
                        FormCard {
                            SectionLabel(number = "1", title = "Detail Kerusakan")

                            // Kategori Dropdown
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedKategoriName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Kategori Sarpras") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Category, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = fieldColors
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(Color.White)
                                ) {
                                    kategoriList.forEach { kategori ->
                                        DropdownMenuItem(
                                            text = { Text(kategori.ket_kategori, color = TextDark) },
                                            onClick = {
                                                selectedKategoriId = kategori.id_kategori.toString()
                                                selectedKategoriName = kategori.ket_kategori
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Lokasi
                            OutlinedTextField(
                                value = lokasi,
                                onValueChange = { lokasi = it },
                                label = { Text("Lokasi / Ruangan") },
                                placeholder = { Text("cth: Lab Komputer 1 / Ruang Kelas XII PPLG 1", color = TextMuted) },
                                leadingIcon = {
                                    Icon(Icons.Default.LocationOn, contentDescription = null)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                singleLine = true,
                                colors = fieldColors
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Unit / Nama Barang Spesifik
                            OutlinedTextField(
                                value = unitBarang,
                                onValueChange = { unitBarang = it },
                                label = { Text("Nama / Unit Barang Spesifik (Opsional)") },
                                placeholder = { Text("cth: PC Unit #05 / Papan Tulis / Proyektor", color = TextMuted, fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Computer, contentDescription = null)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                singleLine = true,
                                colors = fieldColors
                            )

                            // Keterangan / Deskripsi Spesifik
                            val dynamicHint = remember(selectedKategoriName) {
                                when {
                                    selectedKategoriName.contains("Kantin", ignoreCase = true) ->
                                        "Spesifikasi cth: Wastafel kantin bocor / Meja kantin patah / Keran air mati"
                                    selectedKategoriName.contains("Kelas", ignoreCase = true) ->
                                        "Spesifikasi cth: Meja/kursi patah, papan tulis rusak, proyektor mati, Kipas AC"
                                    selectedKategoriName.contains("Toilet", ignoreCase = true) ->
                                        "Spesifikasi cth: Pintu toilet tidak bisa dikunci, keran air patah, air mati"
                                    selectedKategoriName.contains("Lab", ignoreCase = true) ->
                                        "Spesifikasi cth: Komputer No. 5 tidak nyala, stopkontak kendor, AC mati"
                                    selectedKategoriName.contains("Olahraga", ignoreCase = true) ->
                                        "Spesifikasi cth: Net voli robek, ring basket lepas, gawang kendor"
                                    selectedKategoriName.contains("Perpus", ignoreCase = true) ->
                                        "Spesifikasi cth: Lampu ruang baca mati, rak buku goyang, AC bocor"
                                    else -> "Jelaskan barang/bagian apa yang rusak secara spesifik..."
                                }
                            }

                            OutlinedTextField(
                                value = keterangan,
                                onValueChange = { keterangan = it },
                                label = { Text("Deskripsi Kerusakan Spesifik") },
                                placeholder = {
                                    Text(dynamicHint, color = TextMuted, fontSize = 12.sp)
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Description, contentDescription = null)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp),
                                shape = RoundedCornerShape(18.dp),
                                maxLines = 5,
                                colors = fieldColors
                            )
                        }

                        // Kartu: bukti foto
                        FormCard {
                            SectionLabel(number = "2", title = "Bukti Foto", optional = true)

                            if (selectedImageUri != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(BlueTint)
                                ) {
                                    AsyncImage(
                                        model = selectedImageUri,
                                        contentDescription = "Preview Foto",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        onClick = {
                                            selectedImageUri = null
                                            imageFile = null
                                        },
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.95f),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(34.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Hapus Foto",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PhotoActionButton(
                                        text = "Foto Ulang",
                                        icon = Icons.Default.PhotoCamera,
                                        modifier = Modifier.weight(1f),
                                        onClick = launchCamera
                                    )
                                    PhotoActionButton(
                                        text = "Galeri",
                                        icon = Icons.Default.PhotoLibrary,
                                        modifier = Modifier.weight(1f),
                                        onClick = { launcher.launch("image/*") }
                                    )
                                }
                            } else {
                                // Area unggah dengan garis putus-putus
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(BlueSoft)
                                        .drawBehind {
                                            drawRoundRect(
                                                color = BlueBorder,
                                                cornerRadius = CornerRadius(20.dp.toPx()),
                                                style = Stroke(
                                                    width = 2.dp.toPx(),
                                                    pathEffect = PathEffect.dashPathEffect(
                                                        floatArrayOf(18f, 14f)
                                                    )
                                                )
                                            )
                                        }
                                        .padding(vertical = 22.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(BlueTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.AddAPhoto,
                                            contentDescription = null,
                                            tint = BluePrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Tambahkan foto bukti",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = "Membantu petugas menilai tingkat kerusakan",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PhotoActionButton(
                                            text = "Ambil Foto",
                                            icon = Icons.Default.PhotoCamera,
                                            modifier = Modifier.weight(1f),
                                            onClick = launchCamera
                                        )
                                        PhotoActionButton(
                                            text = "Galeri",
                                            icon = Icons.Default.PhotoLibrary,
                                            modifier = Modifier.weight(1f),
                                            onClick = { launcher.launch("image/*") }
                                        )
                                    }
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage ?: "",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        // Tombol kirim (gradasi + efek menekan)
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = if (pressed) 0.96f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "submitScale"
                        )
                        val buttonBrush = if (isLoading) {
                            Brush.horizontalGradient(listOf(BlueBorder, BlueBorder))
                        } else {
                            Brush.horizontalGradient(listOf(BlueDark, BluePrimary, BlueLight))
                        }

                        Button(
                            onClick = {
                                val finalLokasi = if (unitBarang.isNotBlank()) {
                                    "$lokasi (Unit: ${unitBarang.trim()})"
                                } else {
                                    lokasi
                                }
                                siswaViewModel.createPengaduan(
                                    selectedKategoriId,
                                    finalLokasi,
                                    keterangan,
                                    imageFile
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            interactionSource = interaction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                }
                                .clip(RoundedCornerShape(28.dp))
                                .background(buttonBrush)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Kirim Pengaduan",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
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
private fun FormCard(content: @Composable ColumnScope.() -> Unit) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun SectionLabel(number: String, title: String, optional: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(BluePrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextDark
        )
        if (optional) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(50), color = BlueTint) {
                Text(
                    text = "Opsional",
                    color = BluePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun PhotoActionButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = BluePrimary
        ),
        border = BorderStroke(1.dp, BlueBorder)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}