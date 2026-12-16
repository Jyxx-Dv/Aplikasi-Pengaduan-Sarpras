package com.example.applicationprasarana.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.applicationprasarana.R
import com.example.applicationprasarana.data.local.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

// Warna lengkungan (diambil dari desain)
private val SwooshBlue = Color(0xFF4785D8)
private val SwooshWhite = Color.White
// Lapisan biru di atas foto sekolah
private val PhotoTint = Color(0xFF3B72B9).copy(alpha = 0.70f)

// ===== Titik-titik lengkungan (koordinat 0..1, hasil ukur dari desain) =====
// Catatan: lengkungan kiri atas sudah ditipiskan (~28%) dan kurvanya dihaluskan.
private val PTS_TOP_BLUE = floatArrayOf(
    0.7208f, -0.0019f, 0.7039f, -0.001f, 0.6871f, -0.0f, 0.6702f, 0.0011f,
    0.6534f, 0.0023f, 0.6365f, 0.0036f, 0.6197f, 0.005f, 0.6029f, 0.0065f,
    0.586f, 0.0081f, 0.5692f, 0.0098f, 0.5523f, 0.0116f, 0.5355f, 0.0136f,
    0.5187f, 0.0156f, 0.5018f, 0.0178f, 0.485f, 0.0201f, 0.4681f, 0.0227f,
    0.4513f, 0.0261f, 0.4345f, 0.0296f, 0.4176f, 0.0333f, 0.4008f, 0.0371f,
    0.3839f, 0.0412f, 0.3671f, 0.0454f, 0.3503f, 0.0498f, 0.3334f, 0.0543f,
    0.3166f, 0.0591f, 0.2997f, 0.0641f, 0.2829f, 0.0692f, 0.2661f, 0.0746f,
    0.2492f, 0.0802f, 0.2324f, 0.086f, 0.2155f, 0.092f, 0.1987f, 0.0983f,
    0.1818f, 0.1048f, 0.165f, 0.1115f, 0.1482f, 0.1185f, 0.1313f, 0.1258f,
    0.1145f, 0.1334f, 0.0976f, 0.1412f, 0.0808f, 0.1494f, 0.064f, 0.1578f,
    0.0471f, 0.1667f, 0.0303f, 0.1759f, 0.0134f, 0.1854f, -0.0034f, 0.1954f,
    -0.0034f, 0.1541f, -0.0034f, 0.1541f, 0.0102f, 0.1467f, 0.0238f, 0.1395f,
    0.0374f, 0.1326f, 0.051f, 0.1259f, 0.0646f, 0.1194f, 0.0782f, 0.113f,
    0.0918f, 0.1069f, 0.1055f, 0.101f, 0.1191f, 0.0952f, 0.1327f, 0.0896f,
    0.1463f, 0.0842f, 0.1599f, 0.079f, 0.1735f, 0.0739f, 0.1871f, 0.0689f,
    0.2007f, 0.0641f, 0.2143f, 0.0595f, 0.2279f, 0.055f, 0.2415f, 0.0506f,
    0.2551f, 0.0464f, 0.2687f, 0.0423f, 0.2823f, 0.0383f, 0.296f, 0.0345f,
    0.3096f, 0.0307f, 0.3232f, 0.0271f, 0.3368f, 0.0237f, 0.3504f, 0.0203f,
    0.364f, 0.0171f, 0.3776f, 0.0139f, 0.3912f, 0.0109f, 0.4048f, 0.008f,
    0.4184f, 0.0052f, 0.432f, 0.0025f, 0.4456f, -0.0f, 0.4592f, -0.0025f,
    0.4728f, -0.0049f, 0.4728f, -0.0019f
)

private val PTS_TOP_WHITE = floatArrayOf(
    -0.0034f, -0.0019f, -0.0034f, 0.1571f, -0.0034f, 0.1571f, 0.0102f, 0.1497f,
    0.0238f, 0.1425f, 0.0374f, 0.1356f, 0.051f, 0.1289f, 0.0646f, 0.1224f,
    0.0782f, 0.116f, 0.0918f, 0.1099f, 0.1055f, 0.104f, 0.1191f, 0.0982f,
    0.1327f, 0.0926f, 0.1463f, 0.0872f, 0.1599f, 0.082f, 0.1735f, 0.0769f,
    0.1871f, 0.0719f, 0.2007f, 0.0671f, 0.2143f, 0.0625f, 0.2279f, 0.058f,
    0.2415f, 0.0536f, 0.2551f, 0.0494f, 0.2687f, 0.0453f, 0.2823f, 0.0413f,
    0.296f, 0.0375f, 0.3096f, 0.0337f, 0.3232f, 0.0301f, 0.3368f, 0.0267f,
    0.3504f, 0.0233f, 0.364f, 0.0201f, 0.3776f, 0.0169f, 0.3912f, 0.0139f,
    0.4048f, 0.011f, 0.4184f, 0.0082f, 0.432f, 0.0055f, 0.4456f, 0.003f,
    0.4592f, 0.0005f, 0.4728f, -0.0019f, 0.4728f, -0.0019f
)

private val PTS_BOT_WHITE_RIGHT = floatArrayOf(
    1.0034f, 0.8602f, 0.9345f, 0.8902f, 0.8849f, 0.9101f, 0.7856f, 0.9431f,
    0.7359f, 0.957f, 0.6637f, 0.9741f, 0.5801f, 0.9902f, 0.5193f, 0.9992f,
    0.5169f, 1.0019f, 0.5102f, 1.0019f, 1.0034f, 1.0019f
)

private val PTS_BOT_BLUE_STRIP = floatArrayOf(
    1.0034f, 0.8551f, 0.912f, 0.8881f, 0.8713f, 0.9011f, 0.8104f, 0.9183f,
    0.7585f, 0.9308f, 0.7043f, 0.9424f, 0.6388f, 0.9537f, 0.5553f, 0.9652f,
    0.5034f, 0.9705f, 0.395f, 0.9771f, 0.3296f, 0.9784f, 0.2619f, 0.9771f,
    0.1874f, 0.9732f, 0.1264f, 0.9679f, -0.0034f, 0.9517f, -0.0034f, 1.0019f,
    0.5102f, 1.0019f, 0.5111f, 0.9987f, 0.5824f, 0.9873f, 0.6772f, 0.9685f,
    0.7427f, 0.9526f, 0.7833f, 0.9412f, 0.8397f, 0.9232f, 0.8939f, 0.9038f,
    0.9526f, 0.8797f, 0.9967f, 0.8595f, 1.0034f, 0.859f
)

private val PTS_BOT_WHITE_LINE = floatArrayOf(
    -0.0034f, 0.8145f, -0.0034f, 0.831f, 0.0033f, 0.8306f, 0.0926f, 0.8481f,
    0.1761f, 0.8676f, 0.237f, 0.8835f, 0.307f, 0.9045f, 0.3815f, 0.9294f,
    0.4402f, 0.951f, 0.4603f, 0.9592f, 0.4652f, 0.963f, 0.4622f, 0.9651f,
    0.447f, 0.9667f, 0.4108f, 0.9669f, 0.3228f, 0.9643f, 0.2641f, 0.9603f,
    0.2077f, 0.955f, 0.1332f, 0.9452f, 0.0858f, 0.9377f, 0.0091f, 0.9226f,
    -0.0034f, 0.9212f, -0.0034f, 0.9492f, 0.0033f, 0.9488f, 0.0587f, 0.9575f,
    0.1648f, 0.9692f, 0.2235f, 0.9732f, 0.307f, 0.9758f, 0.3521f, 0.9758f,
    0.4289f, 0.9732f, 0.4921f, 0.9692f, 0.5627f, 0.9619f, 0.526f, 0.9644f,
    0.5102f, 0.9634f, 0.4424f, 0.9361f, 0.377f, 0.9116f, 0.2935f, 0.8842f,
    0.2415f, 0.8688f, 0.1648f, 0.8486f, 0.0926f, 0.832f, 0.0135f, 0.8162f
)

private val PTS_BOT_BLUE_BIG = floatArrayOf(
    -0.0034f, 0.8323f, -0.0034f, 0.9187f, 0.0033f, 0.9184f, 0.0497f, 0.9284f,
    0.1219f, 0.941f, 0.2099f, 0.9527f, 0.2641f, 0.9578f, 0.3499f, 0.963f,
    0.4018f, 0.9644f, 0.4514f, 0.9644f, 0.4585f, 0.9634f, 0.4573f, 0.9611f,
    0.4424f, 0.9548f, 0.3725f, 0.9289f, 0.307f, 0.907f, 0.2664f, 0.8949f,
    0.158f, 0.8658f, 0.0835f, 0.8488f
)

// Jarak (0..1 dari tinggi layar) di atas tepi bawah tempat gelombang dinaikkan penuh.
// Di bawah batas ini kenaikan mengecil bertahap sampai 0 di tepi bawah layar,
// sehingga gelombang tetap menempel di bawah dan bentuknya tidak patah.
private const val WAVE_LIFT_RAMP = 0.05f

// Menggambar satu bentuk dari daftar titik (x0, y0, x1, y1, ...)
// lift = seberapa tinggi bentuk dinaikkan (pecahan tinggi layar)
private fun DrawScope.drawShape(
    pts: FloatArray,
    color: Color,
    lift: Float = 0f,
    verticalScale: Float = 1f
) {
    fun liftedY(y: Float): Float {
        val scaledY = y * verticalScale
        val weight = ((1f - scaledY) / WAVE_LIFT_RAMP).coerceIn(0f, 1f)
        return (scaledY - lift * weight) * size.height
    }

    val path = Path()
    path.moveTo(pts[0] * size.width, liftedY(pts[1]))
    var i = 2
    while (i < pts.size) {
        path.lineTo(pts[i] * size.width, liftedY(pts[i + 1]))
        i += 2
    }
    path.close()
    drawPath(path, color)
}

// Loading horizontal: garis biru-putih bergerak halus dari kiri ke kanan (berulang),
// dengan tulisan "Memuat..." di bawahnya. Tidak ada animasi rotasi.
@Composable
private fun HorizontalLoading(
    barWidth: Dp,
    textSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "loading")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loadingProgress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .width(barWidth)
                .height(4.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)

            // Jalur (putih transparan)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.35f),
                cornerRadius = radius
            )

            // Indikator bergerak kiri -> kanan (ekor biru, ujung putih)
            val indicatorW = size.width * 0.4f
            val startX = -indicatorW + (size.width + indicatorW) * progress
            clipRect(left = 0f, top = 0f, right = size.width, bottom = size.height) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            SwooshBlue.copy(alpha = 0f),
                            SwooshBlue,
                            Color.White
                        ),
                        startX = startX,
                        endX = startX + indicatorW
                    ),
                    topLeft = Offset(startX, 0f),
                    size = Size(indicatorW, size.height),
                    cornerRadius = radius
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Memuat...",
            color = Color.White,
            fontSize = textSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SplashScreen(
    userPreferences: UserPreferences,
    onNavigateToLogin: () -> Unit,
    onNavigateToSiswa: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    // ===== Logika navigasi (tidak berubah) =====
    LaunchedEffect(key1 = true) {
        delay(3000)
        val token = userPreferences.tokenFlow.first()
        val role = userPreferences.roleFlow.first()

        if (token.isNullOrBlank()) {
            onNavigateToLogin()
        } else {
            if (role == "admin") {
                onNavigateToAdmin()
            } else {
                onNavigateToSiswa()
            }
        }
    }

    // ===== Animasi muncul bertahap =====
    var showLogo by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        showLogo = true
        delay(450)
        showTitle = true
        delay(350)
        showLoading = true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val boxW = maxWidth
        val boxH = maxHeight
        val density = LocalDensity.current

        // Loading tetap di bawah tengah, tepat di atas navigation bar.
        val loadingBottomMargin = 14.dp

        // Gelombang hanya dinaikkan sedikit.
        val waveLift = 0.015f

        // ===== Foto sekolah + lapisan biru =====
        Image(
            painter = painterResource(id = R.drawable.bg_sekolah),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PhotoTint)
        )

        // ===== Lengkungan kiri atas (layer belakang) =====
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Lengkungan atas dibuat lebih tipis dengan mengurangi kedalaman vertikalnya.
            drawShape(PTS_TOP_BLUE, SwooshBlue, verticalScale = 0.78f)
            drawShape(PTS_TOP_WHITE, SwooshWhite, verticalScale = 0.78f)
        }

        // ===== Logo + judul (posisi mengikuti desain) =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = boxH * 0.3515f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = showLogo,
                enter = scaleIn(
                    initialScale = 0.3f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) + fadeIn(tween(500))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_smk3),
                    contentDescription = "Logo SMK Negeri 3 Manado",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(boxW * 0.293f)
                        .clip(RoundedCornerShape(boxW * 0.065f))
                        .background(Color.White)
                        .padding(boxW * 0.02f)
                )
            }

            Spacer(modifier = Modifier.height(boxH * 0.0125f))

            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(700)) + slideInVertically(
                    animationSpec = tween(700),
                    initialOffsetY = { it }
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PENGADUAN SARPRAS",
                        color = Color.White,
                        fontSize = with(density) { (boxW * 0.044f).toSp() },
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.25f),
                                offset = Offset(0f, 3f),
                                blurRadius = 6f
                            )
                        )
                    )
                    Text(
                        text = "SMK NEGERI 3 MANADO",
                        color = Color.White,
                        fontSize = with(density) { (boxW * 0.0255f).toSp() },
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.25f),
                                offset = Offset(0f, 2f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }
        }



        // ===== Gelombang bawah (layer depan: menutupi bagian bawah aset siswi) =====
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawShape(PTS_BOT_WHITE_RIGHT, SwooshWhite, waveLift)
            drawShape(PTS_BOT_BLUE_STRIP, SwooshBlue, waveLift)
            drawShape(PTS_BOT_WHITE_LINE, SwooshWhite, waveLift)
            drawShape(PTS_BOT_BLUE_BIG, SwooshBlue, waveLift)
        }

        // ===== Loading horizontal: bawah tengah, di atas navigation bar =====
        AnimatedVisibility(
            visible = showLoading,
            enter = fadeIn(tween(600)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = loadingBottomMargin)
        ) {
            HorizontalLoading(
                barWidth = boxW * 0.42f,
                textSize = with(density) { (boxW * 0.026f).toSp() }
            )
        }
    }
}