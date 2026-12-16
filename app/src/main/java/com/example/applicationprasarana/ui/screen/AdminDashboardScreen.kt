package com.example.applicationprasarana.ui.screen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.applicationprasarana.ui.viewmodel.AdminViewModel
import com.example.applicationprasarana.ui.viewmodel.AuthViewModel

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

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    authViewModel: AuthViewModel,
    onNavigateToPengaduan: () -> Unit,
    onNavigateToKategori: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val dashboardState by adminViewModel.dashboardState.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    LaunchedEffect(key1 = true) {
        adminViewModel.loadDashboard()
    }

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = BluePrimary,
        selectedTextColor = BluePrimary,
        indicatorColor = BlueSoft,
        unselectedIconColor = TextMuted,
        unselectedTextColor = TextMuted
    )

    Scaffold(
        containerColor = PageBackground,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                AdminNavItem(
                    selected = true,
                    onClick = {},
                    icon = Icons.Default.Dashboard,
                    label = "Dashboard",
                    colors = navColors
                )
                AdminNavItem(
                    selected = false,
                    onClick = onNavigateToPengaduan,
                    icon = Icons.Default.ListAlt,
                    label = "Pengaduan",
                    colors = navColors
                )
                AdminNavItem(
                    selected = false,
                    onClick = onNavigateToKategori,
                    icon = Icons.Default.Category,
                    label = "Kategori",
                    colors = navColors
                )
                AdminNavItem(
                    selected = false,
                    onClick = onNavigateToProfile,
                    icon = Icons.Default.Person,
                    label = "Profil",
                    colors = navColors
                )
            }
        }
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
                val adminName = dashboardState?.admin?.username ?: "Admin"

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // ===== Header gradasi + statistik menumpuk =====
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(BlueDark, BluePrimary, BlueLight)
                                        )
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 60.dp, y = (-40).dp)
                                        .size(180.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .offset(x = (-50).dp, y = 40.dp)
                                        .size(140.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.06f))
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(horizontal = 20.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Admin Dashboard",
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Halo, $adminName",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "Administrator",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            authViewModel.logout()
                                            onLogout()
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f))
                                    ) {
                                        Icon(
                                            Icons.Default.Logout,
                                            contentDescription = "Logout",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 160.dp)
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StatCard(
                                        title = "Total Pengaduan",
                                        count = stats?.total_aspirasi ?: 0,
                                        color = BluePrimary,
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Description
                                    )
                                    StatCard(
                                        title = "Menunggu",
                                        count = stats?.menunggu ?: 0,
                                        color = ColorMenunggu,
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.HourglassEmpty
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StatCard(
                                        title = "Diproses",
                                        count = stats?.diproses ?: 0,
                                        color = ColorDiproses,
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Sync
                                    )
                                    StatCard(
                                        title = "Selesai",
                                        count = stats?.selesai ?: 0,
                                        color = ColorSelesai,
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.CheckCircle
                                    )
                                }
                            }
                        }
                    }

                    // ===== Judul section =====
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Semua Pengaduan Terbaru",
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
                            TextButton(onClick = onNavigateToPengaduan) {
                                Text(
                                    "Kelola Semua",
                                    color = BluePrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (recent.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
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
                                        text = "Belum ada pengaduan masuk",
                                        color = TextMuted,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(recent) { item ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
}

@Composable
fun AdminPengaduanItemCard(item: Aspirasi, onClick: () -> Unit) {
    val statusColor = when (item.status) {
        "Menunggu" -> ColorMenunggu
        "Diproses" -> ColorDiproses
        "Selesai" -> ColorSelesai
        else -> Color.Gray
    }
    val initial = item.nama_siswa.toString().firstOrNull()?.uppercase() ?: "?"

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
            // Garis warna status di sisi kiri
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(statusColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar inisial siswa
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            color = BluePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.nama_siswa}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Kelas ${item.kelas}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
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

                // Kategori
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Category,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = BluePrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.ket_kategori}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BluePrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Lokasi
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = TextMuted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.lokasi, fontSize = 13.sp, color = TextMuted)
                }

                Spacer(modifier = Modifier.height(8.dp))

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

// Item navigasi bawah yang membesar saat ditekan / diarahkan (hover)
@Composable
private fun RowScope.AdminNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    colors: NavigationBarItemColors
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 1.25f
            hovered -> 1.15f
            selected -> 1.08f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "adminNavScale"
    )

    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) },
        colors = colors,
        interactionSource = interaction,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    )
}