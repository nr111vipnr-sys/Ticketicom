package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdsClick
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AnalyticsMetric
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CosmicParticleBackground(
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cosmic_particles")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particle_phase",
    )

    val particles = remember {
        listOf(
            Triple(0.12f, 0.08f, 2.2f),
            Triple(0.84f, 0.06f, 3.0f),
            Triple(0.28f, 0.19f, 1.8f),
            Triple(0.71f, 0.24f, 2.5f),
            Triple(0.91f, 0.35f, 1.7f),
            Triple(0.08f, 0.44f, 2.8f),
            Triple(0.49f, 0.31f, 1.5f),
            Triple(0.64f, 0.56f, 2.4f),
            Triple(0.19f, 0.67f, 2.0f),
            Triple(0.86f, 0.72f, 3.1f),
            Triple(0.38f, 0.84f, 1.9f),
            Triple(0.74f, 0.91f, 2.6f),
            Triple(0.14f, 0.93f, 2.1f),
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(ObsidianBlack, DeepSpace, ObsidianBlack),
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonPurple.copy(alpha = 0.22f),
                    CosmicIndigo.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.14f),
                radius = size.maxDimension * 0.52f,
            ),
            center = Offset(size.width * 0.78f, size.height * 0.14f),
            radius = size.maxDimension * 0.52f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    DeepRoyalPurple.copy(alpha = 0.18f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.18f, size.height * 0.55f),
                radius = size.maxDimension * 0.45f,
            ),
            center = Offset(size.width * 0.18f, size.height * 0.55f),
            radius = size.maxDimension * 0.45f,
        )

        particles.forEachIndexed { idx, (rx, ry, baseRadius) ->
            val driftY = sin(phase + idx * 0.8f) * 14f
            val alpha = 0.35f + 0.45f * ((sin(phase * 1.4f + idx) + 1f) * 0.5f)
            val center = Offset(size.width * rx, size.height * ry + driftY)
            drawCircle(
                color = if (idx % 2 == 0) PlasmaMagenta.copy(alpha = alpha) else ElectricViolet.copy(alpha = alpha),
                radius = baseRadius.dp.toPx(),
                center = center,
            )
        }
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    glowing: Boolean = true,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (glowing) {
        Brush.linearGradient(
            colors = listOf(
                ElectricViolet.copy(alpha = 0.65f),
                CardStrokePurple.copy(alpha = 0.45f),
                NeonPurple.copy(alpha = 0.55f),
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                CardStrokePurple.copy(alpha = 0.35f),
                CardStrokePurple.copy(alpha = 0.20f),
            )
        )
    }

    val surfaceModifier = modifier
        .then(
            if (glowing) {
                Modifier.shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = NeonPurple.copy(alpha = 0.4f),
                    spotColor = ElectricViolet.copy(alpha = 0.45f),
                )
            } else Modifier
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    GlassSurfaceElevated.copy(alpha = 0.88f),
                    GlassSurface.copy(alpha = 0.92f),
                )
            )
        )
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .then(
            if (onClick != null) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onClick)
            } else Modifier
        )
        .padding(contentPadding)

    Box(modifier = surfaceModifier) {
        content()
    }
}

@Composable
fun NeonGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = GlassSurface,
            contentColor = PureStarlight,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = NeonPurple,
                spotColor = ElectricViolet,
            ),
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (enabled) {
                        Brush.horizontalGradient(
                            colors = listOf(DeepRoyalPurple, NeonPurple, ElectricViolet)
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(GlassSurfaceElevated, GlassSurface)
                        )
                    },
                    shape = shape,
                )
                .padding(horizontal = 22.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = PureStarlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureStarlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun NeonOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(NeonPurple, ElectricViolet)
            ),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GlassSurface.copy(alpha = 0.55f),
            contentColor = PureStarlight,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = ElectricViolet,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = PureStarlight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AzBrandLogo(
    logoMark: String,
    companyName: String,
    logoImageUri: String,
    showFullTitle: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                } else Modifier
            ),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(10.dp, CircleShape, ambientColor = NeonPurple, spotColor = ElectricViolet)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(listOf(CosmicIndigo, NeonPurple))
                )
                .border(1.dp, PlasmaMagenta.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (logoImageUri.isNotBlank()) {
                AsyncImage(
                    model = logoImageUri,
                    contentDescription = "$companyName logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = logoMark.ifBlank { "AZ" }.take(3),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureStarlight,
                )
            }
        }
        if (showFullTitle) {
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = companyName.substringBefore(" ").ifBlank { "AZ" } + " DIGITAL",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureStarlight,
                    maxLines = 1,
                )
                Text(
                    text = "MARKETING SOLUTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricViolet,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String,
    modifier: Modifier = Modifier,
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(targetValue) {
        started = true
    }
    val animatedVal by animateIntAsState(
        targetValue = if (started) targetValue else 0,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "counter_anim",
    )
    Text(
        text = "$animatedVal$suffix",
        style = MaterialTheme.typography.displayMedium.copy(
            brush = Brush.horizontalGradient(listOf(PureStarlight, PlasmaMagenta))
        ),
        modifier = modifier,
    )
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ElectricViolet)
            )
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = ElectricViolet,
            )
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CosmicIndigo.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = PlasmaMagenta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = PureStarlight,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = LavenderMist,
            )
        }
    }
}

@Composable
fun AnalyticsGrowthChart(
    metrics: List<AnalyticsMetric>,
    modifier: Modifier = Modifier,
) {
    var playAnim by remember { mutableStateOf(false) }
    LaunchedEffect(metrics) { playAnim = true }

    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (playAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "chart_progress",
    )

    val seriesPoints = remember(metrics) {
        val base = metrics.take(4).map { it.percentValue.toFloat().coerceAtLeast(10f) }
        if (base.isEmpty()) listOf(98f, 150f, 200f, 320f) else base.reversed()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Campaign Trajectory Curve",
                style = MaterialTheme.typography.titleMedium,
                color = PureStarlight,
            )
            Text(
                text = "Q1 → Q4 Velocity",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricViolet,
            )
        }
        Spacer(Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 16.dp.toPx()
            val padY = 18.dp.toPx()
            val usableW = (w - padX * 2).coerceAtLeast(1f)
            val usableH = (h - padY * 2).coerceAtLeast(1f)
            val maxVal = (seriesPoints.maxOrNull() ?: 320f).coerceAtLeast(100f)

            // Subtle horizontal grid lines
            for (step in 0..3) {
                val y = padY + (usableH * step / 3f)
                drawLine(
                    color = CardStrokePurple.copy(alpha = 0.25f),
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            val coords = seriesPoints.mapIndexed { index, value ->
                val xRatio = if (seriesPoints.size <= 1) 0.5f else index.toFloat() / (seriesPoints.size - 1)
                val x = padX + usableW * xRatio
                val y = h - padY - (usableH * (value / maxVal) * progress)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val ctrlX = (prev.x + curr.x) / 2f
                        cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h - padY)
                    lineTo(coords.first().x, h - padY)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = 0.42f),
                            Color.Transparent,
                        ),
                        startY = padY,
                        endY = h - padY,
                    ),
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(NeonPurple, PlasmaMagenta)),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            coords.forEach { pt ->
                drawCircle(
                    color = NeonPurple.copy(alpha = 0.35f),
                    radius = 9.dp.toPx(),
                    center = pt,
                )
                drawCircle(
                    color = PlasmaMagenta,
                    radius = 4.5.dp.toPx(),
                    center = pt,
                )
            }
        }
    }
}

fun serviceIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "seo" -> Icons.Rounded.Search
    "social" -> Icons.Rounded.Share
    "ads" -> Icons.Rounded.AdsClick
    "content" -> Icons.Rounded.AutoAwesome
    "email" -> Icons.Rounded.Email
    else -> Icons.Rounded.Campaign
}

fun statIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "projects" -> Icons.Rounded.RocketLaunch
    "satisfaction" -> Icons.Rounded.Verified
    "experience" -> Icons.Rounded.Star
    "leads" -> Icons.Rounded.Groups
    else -> Icons.Rounded.TrendingUp
}
