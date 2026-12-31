package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SystemTelemetry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Win11BootScreen(
    modifier: Modifier = Modifier
) {
    val swallowInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = swallowInteraction,
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("win11_boot_screen")
            .semantics { contentDescription = "Windows 11 boot loading screen" },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1.1f))
            Win11StartLogo(size = 88.dp)
            Spacer(modifier = Modifier.weight(0.7f))
            Win11RingSpinner(
                size = 36.dp,
                strokeWidth = 3.2.dp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun Win11SignInScreen(
    currentTimeMillis: Long,
    use24HourClock: Boolean,
    telemetry: SystemTelemetry,
    userName: String,
    userAvatarUri: String? = null,
    isSigningIn: Boolean,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundContent: @Composable () -> Unit = {}
) {
    val swallowInteraction = remember { MutableInteractionSource() }
    val timeText = remember(currentTimeMillis / 1000L, use24HourClock) {
        SimpleDateFormat(
            if (use24HourClock) "HH:mm" else "hh:mm",
            Locale.getDefault()
        ).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis / 60000L) {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val blurModifier = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(radius = 28.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
        } else {
            Modifier
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07111F))
            .clickable(
                interactionSource = swallowInteraction,
                indication = null,
                onClick = {}
            )
            .testTag("win11_login_screen")
    ) {
        // 1. Opaque full-bleed active wallpaper copy (blurred on Android 12+)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            backgroundContent()
        }

        // 2. Dark Windows 11 vertical scrim over the opaque wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x7A050B16),
                            Color(0x9E081224),
                            Color(0xBA050A14)
                        )
                    )
                )
        )

        // 3. Safe-inset foreground login content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            // Subtle top time & date header
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-1).sp
                    ),
                    color = Color.White.copy(alpha = 0.96f)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.82f)
                )
            }

            // Centered Windows 11 account card + solid Sign in button / Welcome spinner
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .shadow(18.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFF18273B))
                        .border(2.dp, Color(0x7AFFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Win11UserAvatar(avatarUri = userAvatarUri, size = 96.dp)
                }

                Text(
                    text = userName,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("win11_login_username")
                )

                AnimatedContent(
                    targetState = isSigningIn,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                    label = "signInTransition"
                ) { signingIn ->
                    if (signingIn) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 16.dp)
                                .testTag("win11_signing_in_indicator"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Win11RingSpinner(
                                size = 20.dp,
                                strokeWidth = 2.4.dp,
                                color = Color.White
                            )
                            Text(
                                text = "Welcome",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color.White.copy(alpha = 0.96f)
                            )
                        }
                    } else {
                        Surface(
                            onClick = onSignInClick,
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1E2C42),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .widthIn(min = 148.dp)
                                .heightIn(min = 48.dp)
                                .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(6.dp))
                                .testTag("win11_sign_in_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign in",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Bottom-right system status cluster
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = telemetry.networkLabel,
                    tint = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.size(20.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        contentDescription = "Battery ${telemetry.batteryPercent}%",
                        tint = Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Win11RingSpinner(
    size: Dp,
    strokeWidth: Dp,
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "win11RingSpinner")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinnerRotation"
    )
    val sweep by infiniteTransition.animateFloat(
        initialValue = 32f,
        targetValue = 230f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spinnerSweep"
    )

    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        drawCircle(
            color = color.copy(alpha = 0.14f),
            style = Stroke(width = strokeWidth.toPx())
        )
        drawArc(
            color = color,
            startAngle = rotation,
            sweepAngle = sweep,
            useCenter = false,
            style = stroke
        )
    }
}
