package com.arflix.tv.ui.screens.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arflix.tv.R
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arflix.tv.data.repository.IptvSourceTestResult
import com.arflix.tv.data.repository.TvListKind
import java.net.URLEncoder
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen first-launch CanCU TV PIN activation gate.
 * Matches the clean dark "Activate your device" layout with the CanCU TV shield logo
 * and a blended Cuban + Canadian flag Activate button.
 */
@Composable
internal fun CancuActivationScreen(
    onActivated: suspend (CancuPinResult.Success) -> String?,
) {
    val scope = rememberCoroutineScope()
    val pinFocus = remember { FocusRequester() }
    var pin by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val cleaned = pin.trim()
        if (cleaned.length < 4) {
            errorMessage = "Please enter your CanCU TV PIN (at least 4 characters)."
            return
        }
        if (isLoading) return
        errorMessage = null
        isLoading = true
        scope.launch {
            try {
                val outcome = withTimeoutOrNull(25_000L) {
                    when (val result = CancuPinClient.lookupPin(cleaned)) {
                        is CancuPinResult.Failure -> result.message
                        is CancuPinResult.Success -> onActivated(result) ?: "__OK__"
                    }
                } ?: "Connection timed out. Please tap Activate again."
                if (outcome != "__OK__") {
                    errorMessage = outcome
                }
                isLoading = false
            } catch (_: kotlinx.coroutines.CancellationException) {
                isLoading = false
            } catch (_: Exception) {
                errorMessage = "Could not finish activation. Please try again."
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { pinFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070709))
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cancutv_logo),
                contentDescription = "CanCU TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp),
            )

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Activate your device",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Enter the PIN supplied with your subscription to continue.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Activation code",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            val pinInteraction = remember { MutableInteractionSource() }
            val pinFocused by pinInteraction.collectIsFocusedAsState()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0E0F14))
                    .border(
                        width = if (pinFocused) 2.5.dp else 1.5.dp,
                        color = if (errorMessage != null) Color(0xFFFF4D4D) else Color.White,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (pin.isEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(6) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.45f)),
                            )
                        }
                    }
                }
                BasicTextField(
                    value = pin,
                    onValueChange = { next ->
                        pin = next.take(12)
                        errorMessage = null
                    },
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFFE50914)),
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 6.sp,
                        textAlign = TextAlign.Center,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() },
                    ),
                    interactionSource = pinInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(pinFocus),
                )
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(22.dp))

            CubaCanadaActivateButton(
                isLoading = isLoading,
                onClick = { submit() },
            )
        }
    }
}

/**
 * Blended Cuban + Canadian flag Activate button drawn natively in Compose Canvas.
 */
@Composable
private fun CubaCanadaActivateButton(
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .border(
                width = if (focused) 2.5.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.30f),
                shape = shape,
            )
            .clickable(
                enabled = !isLoading,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Colors
            val cubaBlue = Color(0xFF002A8F)
            val cubaRed = Color(0xFFCF142B)
            val canadaRed = Color(0xFFD80621)
            val white = Color(0xFFFFFFFF)

            // 1. Base white background
            drawRect(color = white, size = size)

            // 2. Left half: Cuban flag (5 horizontal stripes + red chevron triangle + white star)
            val halfW = w * 0.56f
            val stripeH = h / 5f
            for (i in 0 until 5) {
                if (i % 2 == 0) {
                    drawRect(
                        color = cubaBlue,
                        topLeft = Offset(0f, i * stripeH),
                        size = Size(halfW, stripeH + 0.5f),
                    )
                }
            }
            val triangle = Path().apply {
                moveTo(0f, 0f)
                lineTo(h * 0.92f, h / 2f)
                lineTo(0f, h)
                close()
            }
            drawPath(path = triangle, color = cubaRed)

            // Crisp 5-point star inside the Cuban triangle
            val starCx = h * 0.30f
            val starCy = h / 2f
            val outerR = h * 0.21f
            val innerR = outerR * 0.382f
            val starPath = Path()
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * PI / 5.0
                val r = if (i % 2 == 0) outerR else innerR
                val x = starCx + (cos(angle) * r).toFloat()
                val y = starCy + (sin(angle) * r).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(path = starPath, color = white)

            // 3. Smooth center blend into the white center of the Canadian flag
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, white, white, Color.Transparent),
                    startX = w * 0.42f,
                    endX = w * 0.80f,
                ),
                topLeft = Offset(w * 0.42f, 0f),
                size = Size(w * 0.38f, h),
            )

            // 4. Right side: Canadian flag red vertical bar
            drawRect(
                color = canadaRed,
                topLeft = Offset(w * 0.78f, 0f),
                size = Size(w * 0.22f, h),
            )

            // 5. Simplified crisp red Canadian maple leaf on the right-center white band
            val lx = w * 0.69f
            val ly = h * 0.50f
            val s = h * 0.34f
            val leaf = Path().apply {
                moveTo(lx, ly - s * 1.05f)
                lineTo(lx + s * 0.22f, ly - s * 0.52f)
                lineTo(lx + s * 0.44f, ly - s * 0.66f)
                lineTo(lx + s * 0.36f, ly - s * 0.16f)
                lineTo(lx + s * 0.80f, ly - s * 0.30f)
                lineTo(lx + s * 0.64f, ly - s * 0.02f)
                lineTo(lx + s * 0.90f, ly + s * 0.14f)
                lineTo(lx + s * 0.48f, ly + s * 0.30f)
                lineTo(lx + s * 0.52f, ly + s * 0.50f)
                lineTo(lx + s * 0.12f, ly + s * 0.48f)
                lineTo(lx + s * 0.06f, ly + s * 0.92f)
                lineTo(lx - s * 0.06f, ly + s * 0.92f)
                lineTo(lx - s * 0.12f, ly + s * 0.48f)
                lineTo(lx - s * 0.52f, ly + s * 0.50f)
                lineTo(lx - s * 0.48f, ly + s * 0.30f)
                lineTo(lx - s * 0.90f, ly + s * 0.14f)
                lineTo(lx - s * 0.64f, ly - s * 0.02f)
                lineTo(lx - s * 0.80f, ly - s * 0.30f)
                lineTo(lx - s * 0.36f, ly - s * 0.16f)
                lineTo(lx - s * 0.44f, ly - s * 0.66f)
                lineTo(lx - s * 0.22f, ly - s * 0.52f)
                close()
            }
            drawPath(path = leaf, color = canadaRed)

            // 6. Subtle dark pill-like center scrim so white "Activate" label pops crisply
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.08f),
                        Color.Black.copy(alpha = 0.52f),
                        Color.Black.copy(alpha = 0.52f),
                        Color.Black.copy(alpha = 0.08f),
                    ),
                    startX = w * 0.18f,
                    endX = w * 0.82f,
                ),
                size = size,
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp),
            )
        } else {
            Text(
                text = "Activate",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 6f,
                    ),
                ),
            )
        }
    }
}


/**
 * Full-screen startup gate: shows [CancuActivationScreen] before Who's watching? / Home
 * until this device is activated with a valid CanCU TV PIN (or already has an IPTV list saved).
 */
@Composable
internal fun CancuConfiguringScreen(
    progressPercent: Int,
    progressText: String?,
    hasError: Boolean,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
) {
    val pct = progressPercent.coerceIn(0, 100)
    val barProgress = (pct / 100f).coerceIn(0.05f, 1f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070709)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cancutv_logo),
                contentDescription = "CanCU TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp),
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (hasError) "Almost ready…" else "CanCU TV is configuring…",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = if (hasError) {
                    "Your PIN is saved, but the TV server took too long to load channels. You can retry or enter the app now."
                } else {
                    "First start only — downloading your live TV channels and guide from the server."
                },
                color = Color.White.copy(alpha = 0.74f),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))

            if (!hasError) {
                CircularProgressIndicator(
                    color = Color(0xFFE50914),
                    trackColor = Color.White.copy(alpha = 0.14f),
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp),
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barProgress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE50914)),
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (!progressText.isNullOrBlank()) {
                        "$progressText ($pct%)"
                    } else {
                        "Connecting to server… ($pct%)"
                    },
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE50914))
                            .clickable(onClick = onRetry)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Retry",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onContinue)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Enter App",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CancuActivationGate(
    content: @Composable () -> Unit,
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val hasSavedList = settingsState.iptvPlaylists.isNotEmpty() ||
        settingsState.iptvStalkerPortals.isNotEmpty() ||
        settingsState.iptvM3uUrl.isNotBlank()

    // Give the repository up to 4 seconds to decrypt & emit saved playlists on cold start.
    var settled by remember { mutableStateOf(false) }
    var unlockedForSession by remember { mutableStateOf(false) }
    var configuring by remember { mutableStateOf(false) }
    var configSawLoading by remember { mutableStateOf(false) }
    var configHasError by remember { mutableStateOf(false) }

    LaunchedEffect(hasSavedList) {
        if (hasSavedList) {
            unlockedForSession = true
            settled = true
        } else {
            kotlinx.coroutines.delay(4_000L)
            settled = true
        }
    }

    // Track real IPTV playlist/EPG loading progress instead of a blind timer.
    LaunchedEffect(configuring, settingsState.isIptvLoading, settingsState.iptvError) {
        if (!configuring) return@LaunchedEffect
        if (settingsState.isIptvLoading) {
            configSawLoading = true
            configHasError = false
        } else if (settingsState.iptvError != null) {
            configHasError = true
        } else if (configSawLoading) {
            // Real loading finished cleanly — enter the app immediately!
            configuring = false
        }
    }

    // Fallback: if refreshIptv hasn't started after 3s, kick it off once; cap total wait at 90s.
    LaunchedEffect(configuring) {
        if (!configuring) return@LaunchedEffect
        configSawLoading = false
        configHasError = false
        kotlinx.coroutines.delay(3_000L)
        if (configuring && !settingsViewModel.uiState.value.isIptvLoading && settingsViewModel.uiState.value.iptvProgressPercent < 100) {
            settingsViewModel.refreshIptv(showToast = false, configured = true, force = true)
        }
        kotlinx.coroutines.delay(87_000L)
        if (configuring) {
            if (settingsViewModel.uiState.value.iptvError != null) {
                configHasError = true
            } else {
                configuring = false
            }
        }
    }

    if (configuring) {
        CancuConfiguringScreen(
            progressPercent = settingsState.iptvProgressPercent,
            progressText = settingsState.iptvProgressText,
            hasError = configHasError,
            onRetry = {
                configHasError = false
                configSawLoading = false
                settingsViewModel.refreshIptv(showToast = false, configured = true, force = true)
            },
            onContinue = {
                configuring = false
            },
        )
    } else if (unlockedForSession || hasSavedList) {
        content()
    } else if (!settled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
        }
    } else {
        CancuActivationScreen(
            onActivated = { lookup ->
                val cleanPortal = lookup.portalUrl.trimEnd('/')
                val encUser = URLEncoder.encode(lookup.username, "UTF-8")
                val encPass = URLEncoder.encode(lookup.password, "UTF-8")
                val draft = TvListDraft(
                    kind = TvListKind.LOGIN,
                    address = cleanPortal,
                    user = lookup.username,
                    password = lookup.password,
                    guide = "$cleanPortal/xmltv.php?username=$encUser&password=$encPass",
                    name = "CanCU TV",
                )
                // Credentials come directly from Supabase customer_pins, so skip the slow
                // pre-save testIptvSource() check and save right away.
                val savedId = "list_${UUID.randomUUID()}"
                val entry = draft.toPlaylist(savedId, null)
                val current = settingsViewModel.uiState.value.iptvPlaylists
                settingsViewModel.saveIptvPlaylists(
                    current + entry,
                    draft.streams,
                    limitSourceId = savedId,
                )
                // Wait until SettingsViewModel confirms the playlist is written to storage
                val persisted = withTimeoutOrNull(15_000L) {
                    settingsViewModel.uiState.first { state ->
                        state.iptvPlaylists.any { it.id == savedId }
                    }
                }
                if (persisted != null) {
                    unlockedForSession = true
                    configuring = true
                    null
                } else {
                    "Your PIN worked, but saving your TV list timed out. Please tap Activate again."
                }
            },
        )
    }
}