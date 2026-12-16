package com.example.applicationprasarana.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applicationprasarana.R
import com.example.applicationprasarana.ui.viewmodel.AuthViewModel
import com.example.applicationprasarana.ui.viewmodel.LoginState
import kotlinx.coroutines.delay

// Palet biru langit (senada dengan dashboard)
private val BluePrimary = Color(0xFF0EA5E9)
private val BlueDark = Color(0xFF0284C7)
private val BlueLight = Color(0xFF38BDF8)
private val BlueSoft = Color(0xFFF0F9FF)
private val BlueBorder = Color(0xFFBAE6FD)
private val PageBackground = Color(0xFFF0F9FF)
private val TextDark = Color(0xFF0C2A40)
private val TextMuted = Color(0xFF64809A)

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccessSiswa: () -> Unit,
    onLoginSuccessAdmin: () -> Unit,
    onNavigateToRegister: () -> Unit = {}
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val loginState by authViewModel.loginState.collectAsState()
    val isLoading = loginState is LoginState.Loading

    val submitLogin: () -> Unit = {
        if (!isLoading) {
            authViewModel.login(identifier, password)
        }
    }

    // ===== Logika login (tidak berubah) =====
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is LoginState.Success -> {
                if (state.role == "admin") {
                    onLoginSuccessAdmin()
                } else {
                    onLoginSuccessSiswa()
                }
                authViewModel.resetState()
            }
            else -> {}
        }
    }

    // ===== Animasi masuk bertahap =====
    var showLogo by remember { mutableStateOf(false) }
    var showCard by remember { mutableStateOf(false) }
    var showField1 by remember { mutableStateOf(false) }
    var showField2 by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }
    var showFooter by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showLogo = true
        delay(120)
        showCard = true
        delay(90)
        showField1 = true
        delay(60)
        showField2 = true
        delay(60)
        showButton = true
        delay(60)
        showFooter = true
    }

    // Logo melayang naik-turun + halo berdenyut
    val infinite = rememberInfiniteTransition(label = "logoAnim")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ===== Header gradasi berisi logo =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(BlueDark, BluePrimary, BlueLight)
                    )
                )
        ) {
            // Gelembung melayang di latar header
            FloatingBubble(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 60.dp, y = (-20).dp),
                size = 190.dp, durationMs = 4200, travel = 30f, alpha = 0.08f
            )
            FloatingBubble(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-60).dp, y = 30.dp),
                size = 150.dp, durationMs = 3500, travel = -25f, alpha = 0.07f
            )
            FloatingBubble(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 28.dp, y = 90.dp),
                size = 50.dp, durationMs = 2600, travel = -18f, alpha = 0.1f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 28.dp, bottom = 80.dp),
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.graphicsLayer { translationY = floatY }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_smk3),
                                contentDescription = "Logo SMK Negeri 3 Manado",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(120.dp)
                                    .shadow(12.dp, RoundedCornerShape(32.dp))
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(Color.White)
                                    .padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Pengaduan Sarpras",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "SMK Negeri 3 Manado",
                            fontSize = 14.sp,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // ===== Kartu form menumpuk di atas header =====
        FadeSlideIn(visible = showCard) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .pullUp(44.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Selamat Datang",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Silakan login untuk melanjutkan",
                        fontSize = 14.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    FadeSlideIn(visible = showField1) {
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = {
                                identifier = it
                                authViewModel.clearError()
                            },
                            label = { Text("Username atau NIS") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(18.dp),
                            colors = fieldColors
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FadeSlideIn(visible = showField2) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                authViewModel.clearError()
                            },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                val image =
                                    if (passwordVisible) Icons.Default.Visibility
                                    else Icons.Default.VisibilityOff
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = image,
                                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                            shape = RoundedCornerShape(18.dp),
                            colors = fieldColors
                        )
                    }

                    if (loginState is LoginState.Error) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (loginState as LoginState.Error).message,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    FadeSlideIn(visible = showButton) {
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()
                        val pressScale by animateFloatAsState(
                            targetValue = if (pressed) 0.96f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "btnScale"
                        )
                        val buttonBrush = if (isLoading) {
                            Brush.horizontalGradient(listOf(BlueBorder, BlueBorder))
                        } else {
                            Brush.horizontalGradient(listOf(BlueDark, BluePrimary, BlueLight))
                        }

                        Button(
                            onClick = submitLogin,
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
                                    Text(
                                        text = "LOGIN",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Belum punya akun? Daftar di sini", color = BluePrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // ===== Footer =====
        // (kartu ditarik 44.dp ke atas, jadi spacer ini tetap memberi jarak yang cukup)
        Spacer(modifier = Modifier.height(20.dp))
        AnimatedVisibility(visible = showFooter, enter = fadeIn(tween(600))) {
            Text(
                text = "© SMK Negeri 3 Manado",
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.navigationBarsPadding().height(24.dp))
    }
}

// Menarik elemen ke atas sehingga menumpuk di atas elemen sebelumnya
// (tinggi layout ikut berkurang, jadi tidak ada ruang kosong di bawah)
private fun Modifier.pullUp(amount: Dp): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = amount.roundToPx()
    layout(placeable.width, placeable.height - pull) {
        placeable.place(0, -pull)
    }
}

// Elemen yang muncul dengan fade + geser naik
@Composable
private fun FadeSlideIn(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(
            animationSpec = tween(500),
            initialOffsetY = { it / 3 }
        )
    ) {
        content()
    }
}

// Lingkaran transparan yang melayang pelan di latar
@Composable
private fun FloatingBubble(
    modifier: Modifier,
    size: Dp,
    durationMs: Int,
    travel: Float,
    alpha: Float
) {
    val transition = rememberInfiniteTransition(label = "bubble")
    val dy by transition.animateFloat(
        initialValue = 0f,
        targetValue = travel,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubbleDy"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = dy }
            .clip(CircleShape)
            .background(Color.White.copy(alpha = alpha))
    )
}