package com.example.applicationprasarana.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.data.model.Aspirasi
import com.example.applicationprasarana.ui.viewmodel.AuthViewModel
import com.example.applicationprasarana.ui.viewmodel.SiswaViewModel

// Palet warna biru-putih
private val BluePrimary = Color(0xFF0EA5E9)
private val BlueDark = Color(0xFF0284C7)
private val BlueLight = Color(0xFF38BDF8)
private val BlueSoft = Color(0xFFE0F2FE)
private val PageBackground = Color(0xFFF0F9FF)
private val TextDark = Color(0xFF0C2A40)
private val TextMuted = Color(0xFF64809A)

private val ColorMenunggu = Color(0xFFFFA000)
private val ColorDiproses = Color(0xFF6C63D9)
private val ColorSelesai = Color(0xFF2E9E5B)

private data class NavEntry(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

@Composable
fun SiswaDashboardScreen(
    siswaViewModel: SiswaViewModel,
    authViewModel: AuthViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToList: () -> Unit,
    onNavigateToHistori: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardState by siswaViewModel.dashboardState.collectAsState()
    val isLoading by siswaViewModel.isLoading.collectAsState()

    LaunchedEffect(key1 = true) {
        siswaViewModel.loadDashboard()
    }

    val navItems = listOf(
        NavEntry(Icons.Default.Home, "Home") {},
        NavEntry(Icons.Default.AddCircle, "Buat", onNavigateToForm),
        NavEntry(Icons.Default.List, "Pengaduan", onNavigateToList),
        NavEntry(Icons.Default.History, "Histori", onNavigateToHistori),
        NavEntry(Icons.Default.Person, "Profil", onNavigateToProfile)
    )

    Scaffold(
        containerColor = PageBackground,
        bottomBar = { FloatingNavBar(selectedIndex = 0, items = navItems) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .background(PageBackground)
        ) {
            if (isLoading && dashboardState == null) {
                CircularProgressIndicator(
                    color = BluePrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val stats = dashboardState?.statistik
                val recent = dashboardState?.pengaduan_terbaru ?: emptyList()
                val namaSiswa = dashboardState?.siswa?.nama_siswa ?: "Siswa"
                val kelas = dashboardState?.siswa?.kelas ?: "-"

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // ===== Header sapaan =====
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 20.dp, end = 20.dp, top = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(BlueLight, BluePrimary))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = namaSiswa.firstOrNull()?.uppercase() ?: "S",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Halo, $namaSiswa",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Apa kabar hari ini?",
                                    color = TextDark,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                shadowElevation = 3.dp,
                                onClick = {
                                    authViewModel.logout()
                                    onLogout()
                                }
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Logout,
                                        contentDescription = "Logout",
                                        tint = BluePrimary
                                    )
                                }
                            }
                        }
                    }

                    // ===== Kolom cari =====
                    item {
                        Surface(
                            onClick = onNavigateToList,
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Cari pengaduan, lokasi, kategori",
                                    color = TextMuted,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BluePrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Tune,
                                        contentDescription = "Filter",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ===== Kartu biru utama (pengaduan terakhir) =====
                    item {
                        FeaturedCard(
                            latest = recent.firstOrNull(),
                            kelas = kelas,
                            onOpenDetail = onNavigateToDetail,
                            onCreate = onNavigateToForm
                        )
                    }

                    // ===== Status pengaduan (gaya "Specialities") =====
                    item {
                        SectionTitle(title = "Status Pengaduan", actionText = null, onAction = {})
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusTile("Total", stats?.total ?: 0, BluePrimary, Icons.Default.Description, Modifier.weight(1f))
                            StatusTile("Menunggu", stats?.menunggu ?: 0, ColorMenunggu, Icons.Default.HourglassEmpty, Modifier.weight(1f))
                            StatusTile("Diproses", stats?.diproses ?: 0, ColorDiproses, Icons.Default.Sync, Modifier.weight(1f))
                            StatusTile("Selesai", stats?.selesai ?: 0, ColorSelesai, Icons.Default.CheckCircle, Modifier.weight(1f))
                        }
                    }

                    // ===== Pengaduan terbaru (gaya "Clinics near you") =====
                    item {
                        SectionTitle(
                            title = "Pengaduan Terbaru",
                            actionText = "Lihat semua",
                            onAction = onNavigateToList
                        )
                    }

                    if (recent.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(BlueSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Inbox,
                                            contentDescription = null,
                                            tint = BluePrimary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Belum ada pengaduan yang dibuat",
                                        color = TextMuted,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(recent) { aspirasi ->
                                    RecentCard(
                                        item = aspirasi,
                                        onClick = { onNavigateToDetail(aspirasi.id_aspirasi) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= Komponen =================

@Composable
private fun SectionTitle(title: String, actionText: String?, onAction: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextDark
        )
        if (actionText != null) {
            Text(
                text = actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BluePrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun FeaturedCard(
    latest: Aspirasi?,
    kelas: String,
    onOpenDetail: (Int) -> Unit,
    onCreate: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(BlueDark, BluePrimary, BlueLight)))
            .clickable {
                if (latest != null) onOpenDetail(latest.id_aspirasi) else onCreate()
            }
    ) {
        // Lingkaran dekorasi
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .size(170.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )

        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (latest != null) Icons.Default.Description else Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (latest != null) (latest.ket_kategori ?: "Pengaduan terakhir") else "Buat pengaduan",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (latest != null) "Pengaduan terakhir · Kelas $kelas" else "Ketuk untuk membuat pengaduan pertamamu",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (latest != null) Icons.Default.ArrowForward else Icons.Default.Add,
                        contentDescription = null,
                        tint = BluePrimary
                    )
                }
            }

            if (latest != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconText(Icons.Default.LocationOn, latest.lokasi, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    IconText(Icons.Default.Schedule, latest.tanggal, Modifier)
                    Spacer(modifier = Modifier.width(8.dp))
                    IconText(Icons.Default.CheckCircle, latest.status, Modifier)
                }
            }
        }
    }
}

@Composable
private fun IconText(icon: ImageVector, text: String, modifier: Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatusTile(
    title: String,
    count: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(durationMillis = 900),
        label = "statCount"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(color.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = animatedCount.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextDark
        )
        Text(text = title, fontSize = 12.sp, color = TextMuted)
    }
}

@Composable
private fun RecentCard(item: Aspirasi, onClick: () -> Unit) {
    val statusColor = statusColorOf(item.status)

    Card(
        onClick = onClick,
        modifier = Modifier.width(270.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Tag status di atas kartu
            Box(modifier = Modifier.padding(start = 6.dp, top = 6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.status,
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                Text(
                    text = item.ket_kategori ?: "Kategori",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = BluePrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.lokasi,
                        fontSize = 12.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.keterangan,
                    fontSize = 13.sp,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = BlueSoft) {
                    Text(
                        text = item.tanggal,
                        color = BluePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun statusColorOf(status: String): Color = when (status) {
    "Menunggu" -> ColorMenunggu
    "Diproses" -> ColorDiproses
    "Selesai" -> ColorSelesai
    else -> Color.Gray
}

// ================= Bottom bar melayang =================

@Composable
private fun FloatingNavBar(selectedIndex: Int, items: List<NavEntry>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color.White,
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, entry ->
                    FloatingNavItem(
                        selected = index == selectedIndex,
                        entry = entry
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(selected: Boolean, entry: NavEntry) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "navScale"
    )
    val background by animateColorAsState(
        targetValue = if (selected) BluePrimary else Color.Transparent,
        label = "navBg"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else TextMuted,
        label = "navTint"
    )

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .animateContentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = entry.onClick
            )
            .padding(horizontal = if (selected) 16.dp else 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = entry.icon,
            contentDescription = entry.label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        AnimatedVisibility(visible = selected) {
            Row {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.label,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
        }
    }
}

// ================= Dipakai layar lain (tetap dipertahankan) =================

@Composable
fun StatCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(durationMillis = 900),
        label = "statCount"
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = animatedCount.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Text(text = title, fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
fun PengaduanItemCard(item: Aspirasi, onClick: () -> Unit) {
    val statusColor = statusColorOf(item.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.ket_kategori ?: "Kategori",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = BluePrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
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
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.lokasi, fontSize = 13.sp, color = TextMuted)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.keterangan,
                    fontSize = 14.sp,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.tanggal, fontSize = 11.sp, color = TextMuted)
                }
            }
        }
    }
}