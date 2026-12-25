package com.example.ui.sections

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgencyService
import com.example.data.AnalyticsMetric
import com.example.data.CmsSettings
import com.example.ui.components.AnalyticsGrowthChart
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.serviceIconForKey
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight

@Composable
fun AboutUsSection(
    settings: CmsSettings,
    onLearnMoreClick: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth >= 740.dp
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SectionHeader(
                eyebrow = "About Us",
                title = settings.aboutHeading,
            )

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AboutSpaceImageCard(
                        imageUri = settings.aboutImageUri,
                        modifier = Modifier.weight(1f),
                    )
                    AboutDetailsCard(
                        description = settings.aboutDescription,
                        onLearnMoreClick = onLearnMoreClick,
                        modifier = Modifier.weight(1.1f),
                    )
                }
            } else {
                AboutSpaceImageCard(
                    imageUri = settings.aboutImageUri,
                    modifier = Modifier.fillMaxWidth(),
                )
                AboutDetailsCard(
                    description = settings.aboutDescription,
                    onLearnMoreClick = onLearnMoreClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AboutSpaceImageCard(
    imageUri: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(240.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, ElectricViolet.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
    ) {
        if (imageUri.isNotBlank()) {
            AsyncImage(
                model = imageUri,
                contentDescription = "About AZ Digital futuristic visual",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_about_cosmic_space_1796664357038),
                contentDescription = "Futuristic cosmic command center sphere",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun AboutDetailsCard(
    description: String,
    onLearnMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassmorphicCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = LavenderMist,
            )

            val pillars = listOf(
                Pair(Icons.Rounded.AutoGraph, "Data-Driven Strategies"),
                Pair(Icons.Rounded.Palette, "Creative & Engaging Content"),
                Pair(Icons.Rounded.Bolt, "Performance Focused Marketing"),
                Pair(Icons.Rounded.Forum, "Transparent Communication"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pillars.forEach { (icon, text) ->
                    AboutPillarRow(icon = icon, label = text)
                }
            }

            Spacer(Modifier.height(4.dp))
            NeonOutlinedButton(
                text = "Learn More",
                onClick = onLearnMoreClick,
                modifier = Modifier.testTag("about_learn_more_button"),
            )
        }
    }
}

@Composable
private fun AboutPillarRow(
    icon: ImageVector,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CosmicIndigo)
                .border(1.dp, NeonPurple.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PlasmaMagenta,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = PureStarlight,
        )
    }
}

@Composable
fun ServicesSection(
    services: List<AgencyService>,
    onServiceSelected: (AgencyService) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        val columns = when {
            maxWidth >= 960.dp -> 3
            maxWidth >= 620.dp -> 2
            else -> 1
        }
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SectionHeader(
                eyebrow = "Our Services",
                title = "Full-Funnel Digital Growth Capabilities",
                subtitle = "Precision channels engineered to capture demand, convert buyers, and compound loyalty.",
            )

            services.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowItems.forEach { svc ->
                        ServiceCard(
                            service = svc,
                            onLearnMore = { onServiceSelected(svc) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(
    service: AgencyService,
    onLearnMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassmorphicCard(
        modifier = modifier,
        onClick = onLearnMore,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(DeepRoyalPurple, NeonPurple))
                    )
                    .border(1.dp, PlasmaMagenta.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = serviceIconForKey(service.iconKey),
                    contentDescription = service.title,
                    tint = PureStarlight,
                    modifier = Modifier.size(24.dp),
                )
            }

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleLarge,
                color = PureStarlight,
            )

            Text(
                text = service.description,
                style = MaterialTheme.typography.bodyMedium,
                color = LavenderMist,
            )

            TextButton(
                onClick = onLearnMore,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(
                    text = "Learn More",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricViolet,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = PlasmaMagenta,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun ResultsAndAnalyticsSection(
    metrics: List<AnalyticsMetric>,
) {
    val hasSample = metrics.any { it.sampleData }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth >= 780.dp
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SectionHeader(
                eyebrow = "Results & Analytics",
                title = "Performance Intelligence Dashboard",
                subtitle = "Real-time campaign velocity and channel attribution metrics.",
                badgeText = if (hasSample) "SAMPLE DATA" else "LIVE CLIENT DATA",
            )

            if (hasSample) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CosmicIndigo.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, CardStrokePurple),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ElectricViolet,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Sample agency benchmark metrics shown below until verified client results are entered in Admin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderMist,
                        )
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    GlassmorphicCard(modifier = Modifier.weight(1f)) {
                        AnalyticsGrowthChart(metrics = metrics)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        metrics.forEach { metric ->
                            AnalyticsMetricCard(metric = metric)
                        }
                    }
                }
            } else {
                GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                    AnalyticsGrowthChart(metrics = metrics)
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    metrics.forEach { metric ->
                        AnalyticsMetricCard(metric = metric)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetricCard(
    metric: AnalyticsMetric,
) {
    var play by remember { mutableStateOf(false) }
    LaunchedEffect(metric.percentValue) { play = true }
    val normalizedTarget = (metric.percentValue.toFloat() / 350f).coerceIn(0.15f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = if (play) normalizedTarget else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "metric_bar",
    )

    GlassmorphicCard(
        glowing = false,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = metric.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureStarlight,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${metric.percentValue}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlasmaMagenta,
                )
            }
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = ElectricViolet,
                trackColor = GlassSurface,
                strokeCap = StrokeCap.Round,
            )
            if (metric.caption.isNotBlank()) {
                Text(
                    text = metric.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = LavenderMist,
                )
            }
        }
    }
}
