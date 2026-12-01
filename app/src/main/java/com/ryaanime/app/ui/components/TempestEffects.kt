package com.ryaanime.app.ui.components

import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.ryaanime.app.ui.theme.JuraForestGreen
import com.ryaanime.app.ui.theme.MilimCrimson
import com.ryaanime.app.ui.theme.OctagramGold
import com.ryaanime.app.ui.theme.RimuruSlimeCyan
import com.ryaanime.app.ui.theme.TempestCard
import com.ryaanime.app.ui.theme.VeldoraStormViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberTempestImageLoader(context: Context = LocalContext.current): ImageLoader {
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

fun findDrawableResId(context: Context, name: String): Int {
    if (name.isBlank()) return 0
    return context.resources.getIdentifier(name, "drawable", context.packageName)
}

fun findRawResId(context: Context, name: String): Int {
    if (name.isBlank()) return 0
    return context.resources.getIdentifier(name, "raw", context.packageName)
}

fun borderAccentColors(borderId: String): List<Color> = when {
    borderId.contains("milim") -> listOf(Color(0xFFFF69B4), MilimCrimson, Color(0xFFFFB3D9))
    borderId.contains("rimuru") -> listOf(RimuruSlimeCyan, Color(0xFF38BDF8), Color(0xFFBAE6FD))
    borderId.contains("70") || borderId.contains("6") -> listOf(OctagramGold, RimuruSlimeCyan, Color(0xFFFF69B4))
    borderId.contains("50") || borderId.contains("5") -> listOf(OctagramGold, VeldoraStormViolet, RimuruSlimeCyan)
    borderId.contains("35") || borderId.contains("4") -> listOf(Color(0xFFFF69B4), OctagramGold)
    borderId.contains("25") || borderId.contains("3") -> listOf(MilimCrimson, Color(0xFFFF69B4))
    borderId.contains("15") || borderId.contains("2") -> listOf(RimuruSlimeCyan, VeldoraStormViolet)
    borderId.contains("5") || borderId.contains("1") -> listOf(RimuruSlimeCyan, JuraForestGreen)
    else -> listOf(RimuruSlimeCyan, Color(0xFFFF69B4))
}

private fun DrawScope.drawTempestButterfly(
    center: Offset,
    wingSpanPx: Float,
    flapFactor: Float,
    headingDegrees: Float,
    wingColor: Color,
    accentColor: Color,
    alpha: Float
) {
    rotate(degrees = headingDegrees, pivot = center) {
        val wingWidth = (wingSpanPx * 0.5f * flapFactor).coerceAtLeast(wingSpanPx * 0.14f)
        val wingHeight = wingSpanPx * 0.45f

        val leftWing = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(
                center.x - wingWidth * 1.15f,
                center.y - wingHeight * 1.1f,
                center.x - wingWidth * 1.25f,
                center.y + wingHeight * 0.25f,
                center.x,
                center.y + wingHeight * 0.45f
            )
            close()
        }

        val rightWing = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(
                center.x + wingWidth * 1.15f,
                center.y - wingHeight * 1.1f,
                center.x + wingWidth * 1.25f,
                center.y + wingHeight * 0.25f,
                center.x,
                center.y + wingHeight * 0.45f
            )
            close()
        }

        drawPath(path = leftWing, color = wingColor.copy(alpha = alpha))
        drawPath(path = rightWing, color = accentColor.copy(alpha = (alpha * 0.92f).coerceIn(0f, 1f)))
        drawCircle(
            color = Color.White.copy(alpha = (alpha * 0.85f).coerceIn(0f, 1f)),
            radius = (wingSpanPx * 0.08f).coerceAtLeast(1.2f),
            center = center
        )
    }
}

@Composable
fun TempestVideoBackground(
    rawResName: String,
    rotationDegrees: Float = 0f,
    alpha: Float = 0.35f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rawResId = remember(rawResName) { findRawResId(context, rawResName) }
    if (rawResId == 0) return

    val videoView = remember(rawResId) {
        VideoView(context).apply {
            val uri = Uri.parse("android.resource://${context.packageName}/$rawResId")
            setVideoURI(uri)
            setOnPreparedListener { mp ->
                mp.isLooping = true
                mp.setVolume(0f, 0f)
                start()
            }
        }
    }

    DisposableEffect(videoView) {
        onDispose {
            runCatching { videoView.stopPlayback() }
        }
    }

    val scaleFactor = if (abs(rotationDegrees % 180f) == 90f) 1.55f else 1.05f

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationZ = rotationDegrees
                scaleX = scaleFactor
                scaleY = scaleFactor
                this.alpha = alpha
            }
    ) {
        AndroidView(
            factory = { videoView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TempestAvatarWithBorder(
    avatarUri: String,
    borderId: String,
    size: Dp = 64.dp,
    allowGalleryPick: Boolean = true,
    onPickImage: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = rememberTempestImageLoader(context)
    val transition = rememberInfiniteTransition(label = "tempest_border_glow")

    val breathScale by transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val glowAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    val wingFlap by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wing_flap"
    )

    val borderResId = remember(borderId) { findDrawableResId(context, borderId) }
    val defaultAvatarResId = remember { findDrawableResId(context, "avatar_default") }
    val accentColors = remember(borderId) { borderAccentColors(borderId) }
    val primaryGlow = accentColors.firstOrNull() ?: RimuruSlimeCyan
    val secondaryGlow = accentColors.getOrElse(1) { primaryGlow }

    val canClick = allowGalleryPick && onPickImage != null
    val outerBoxSize = size + 24.dp

    Box(
        modifier = modifier
            .size(outerBoxSize)
            .let { base ->
                if (canClick) {
                    base.clickable(onClick = onPickImage!!)
                } else {
                    base
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size + 10.dp)
                .scale(breathScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primaryGlow.copy(alpha = glowAlpha * 0.45f),
                            secondaryGlow.copy(alpha = glowAlpha * 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        val avatarSize = size - 6.dp
        if (avatarUri.isNotBlank()) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = Uri.parse(avatarUri),
                    imageLoader = imageLoader
                ),
                contentDescription = "Avatar Warga Tempest",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(TempestCard)
            )
        } else if (defaultAvatarResId != 0) {
            Image(
                painter = painterResource(id = defaultAvatarResId),
                contentDescription = "Avatar Default Tempest",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(TempestCard)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RimuruSlimeCyan, VeldoraStormViolet)
                        )
                    )
            )
        }

        if (borderResId != 0) {
            Image(
                painter = painterResource(id = borderResId),
                contentDescription = "Border Efek Tempest",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .size(size + 14.dp)
                    .scale(breathScale)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size + 2.dp)
                    .scale(breathScale)
                    .clip(CircleShape)
                    .border(BorderStroke(2.dp, primaryGlow.copy(alpha = 0.85f)), CircleShape)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseRadius = size.toPx() * 0.56f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            val dotPhases = listOf(0f, 1.57f, 3.14f, 4.71f)
            dotPhases.forEachIndexed { idx, phase ->
                val angle = orbitAngle + phase
                val px = center.x + baseRadius * cos(angle)
                val py = center.y + baseRadius * sin(angle)
                drawCircle(
                    color = (if (idx % 2 == 0) primaryGlow else secondaryGlow)
                        .copy(alpha = glowAlpha.coerceIn(0.35f, 0.85f)),
                    radius = 2.4.dp.toPx(),
                    center = Offset(px, py)
                )
            }

            val butterflyPhases = listOf(0.5f, 2.6f, 4.7f)
            butterflyPhases.forEachIndexed { idx, phase ->
                val angle = orbitAngle * (if (idx % 2 == 0) 1f else -0.85f) + phase
                val waveOffset = sin((orbitAngle * 2f) + phase) * (2.5.dp.toPx())
                val radius = baseRadius + waveOffset
                val bx = center.x + radius * cos(angle)
                val by = center.y + radius * sin(angle)
                val heading = Math.toDegrees(angle.toDouble()).toFloat() + 90f

                drawTempestButterfly(
                    center = Offset(bx, by),
                    wingSpanPx = (9.dp.toPx() + (idx % 2) * 2.dp.toPx()),
                    flapFactor = wingFlap,
                    headingDegrees = heading,
                    wingColor = primaryGlow,
                    accentColor = secondaryGlow,
                    alpha = glowAlpha.coerceIn(0.55f, 0.95f)
                )
            }
        }
    }
}

@Composable
fun TempestCommentCardBackground(
    bgId: String,
    borderId: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val bgResId = remember(bgId) { findDrawableResId(context, bgId) }
    val borderResId = remember(borderId) { findDrawableResId(context, borderId) }
    val accentColors = remember(borderId) { borderAccentColors(borderId) }
    val primaryGlow = accentColors.firstOrNull() ?: RimuruSlimeCyan

    val transition = rememberInfiniteTransition(label = "comment_glow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "comment_glow_alpha"
    )

    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(TempestCard)
            .border(
                width = 1.5.dp,
                color = primaryGlow.copy(alpha = glowAlpha),
                shape = shape
            )
    ) {
        when {
            bgId.contains("milim") -> {
                TempestVideoBackground(
                    rawResName = "bg_video_lontelah12",
                    rotationDegrees = 0f,
                    alpha = 0.35f
                )
            }
            bgId.contains("rimuru") -> {
                TempestVideoBackground(
                    rawResName = "bg_video_hikachi",
                    rotationDegrees = 0f,
                    alpha = 0.35f
                )
            }
            bgResId != 0 -> {
                Image(
                    painter = painterResource(id = bgResId),
                    contentDescription = "Background Komentar",
                    contentScale = ContentScale.Crop,
                    alpha = 0.35f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (borderResId != 0) {
            Image(
                painter = painterResource(id = borderResId),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                alpha = glowAlpha * 0.35f,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
            )
        }

        Box(modifier = Modifier.padding(12.dp)) {
            content()
        }
    }
}
