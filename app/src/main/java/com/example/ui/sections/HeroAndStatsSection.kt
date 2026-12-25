package com.example.ui.sections

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgencyStatistic
import com.example.data.CmsSettings
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AzBrandLogo
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.statIconForKey
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight
import kotlin.math.roundToInt

enum class AgencyNavTarget(val label: String) {
    HOME("Home"),
    ABOUT("About Us"),
    SERVICES("Services"),
    CASE_STUDIES("Case Studies"),
    PORTFOLIO("Portfolio"),
    BLOG("Blog"),
    CONTACT("Contact"),
}

@Composable
fun StickyAgencyHeader(
    settings: CmsSettings,
    isSignedIn: Boolean,
    onNavClick: (AgencyNavTarget) -> Unit,
    onLetsTalkClick: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    Surface(
        color = ObsidianBlack.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CardStrokePurple.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            val isWide = maxWidth >= 760.dp
            Row(
                modifier = Modifier
                    .widthIn(max = 1200.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AzBrandLogo(
                    logoMark = settings.logoMark,
                    companyName = settings.companyName,
                    logoImageUri = settings.logoImageUri,
                    showFullTitle = true,
                    onClick = { onNavClick(AgencyNavTarget.HOME) },
                )

                if (isWide) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AgencyNavTarget.entries.forEach { item ->
                            TextButton(
                                onClick = { onNavClick(item) },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavenderMist,
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(GlassSurface)
                            .border(
                                1.dp,
                                if (isSignedIn) ElectricViolet else CardStrokePurple.copy(alpha = 0.6f),
                                CircleShape,
                            )
                            .testTag("admin_panel_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Open Admin Panel",
                            tint = if (isSignedIn) PlasmaMagenta else ElectricViolet,
                        )
                    }

                    if (isWide) {
                        NeonGradientButton(
                            text = "Let's Talk",
                            onClick = onLetsTalkClick,
                            modifier = Modifier.testTag("header_lets_talk_button"),
                        )
                    } else {
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassSurface)
                                .border(1.dp, CardStrokePurple.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .testTag("mobile_nav_menu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open Navigation Menu",
                                tint = PureStarlight,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeroSection(
    settings: CmsSettings,
    onGetStartedClick: () -> Unit,
    onWatchShowreelClick: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth >= 700.dp
        val containerMod = Modifier.widthIn(max = 1160.dp).fillMaxWidth()

        if (isWide) {
            Row(
                modifier = containerMod,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroCopyBlock(
                    settings = settings,
                    onGetStartedClick = onGetStartedClick,
                    onWatchShowreelClick = onWatchShowreelClick,
                    modifier = Modifier.weight(1.15f),
                )
                HeroAiCharacterVisual(
                    modifier = Modifier.weight(0.85f),
                )
            }
        } else {
            Column(
                modifier = containerMod,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                HeroCopyBlock(
                    settings = settings,
                    onGetStartedClick = onGetStartedClick,
                    onWatchShowreelClick = onWatchShowreelClick,
                    modifier = Modifier.fillMaxWidth(),
                )
                HeroAiCharacterVisual(
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCopyBlock(
    settings: CmsSettings,
    onGetStartedClick: () -> Unit,
    onWatchShowreelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = CosmicIndigo.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = PlasmaMagenta,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = settings.companyName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PlasmaMagenta,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PureStarlight)) {
                    append("DIGITAL\n")
                }
                withStyle(
                    SpanStyle(
                        brush = Brush.horizontalGradient(listOf(NeonPurple, ElectricViolet, PlasmaMagenta)),
                        fontWeight = FontWeight.Bold,
                    )
                ) {
                    append("MARKETING\n")
                }
                withStyle(SpanStyle(color = PureStarlight)) {
                    append("SOLUTIONS")
                }
            },
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 42.sp,
                lineHeight = 46.sp,
            ),
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = settings.heroTagline,
            style = MaterialTheme.typography.titleLarge,
            color = ElectricViolet,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = settings.heroDescription,
            style = MaterialTheme.typography.bodyLarge,
            color = LavenderMist,
        )

        Spacer(Modifier.height(22.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeonGradientButton(
                text = "Get Started",
                onClick = onGetStartedClick,
                leadingIcon = Icons.Rounded.RocketLaunch,
                modifier = Modifier.testTag("hero_get_started_button"),
            )
            NeonOutlinedButton(
                text = "Watch Showreel",
                onClick = onWatchShowreelClick,
                leadingIcon = Icons.Rounded.PlayArrow,
                modifier = Modifier.testTag("hero_watch_showreel_button"),
            )
        }
    }
}

@Composable
private fun HeroAiCharacterVisual(
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_ai_parallax")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sphere_glow",
    )

    Box(
        modifier = modifier
            .height(380.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = glowAlpha * 0.55f),
                        DeepRoyalPurple.copy(alpha = 0.25f),
                        ObsidianBlack,
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(ElectricViolet.copy(alpha = 0.75f), CardStrokePurple, NeonPurple)
                ),
                shape = RoundedCornerShape(26.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_ai_character_1796664355815),
            contentDescription = "Futuristic 3D AI Strategist holding a glowing purple energy sphere",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, floatOffset.roundToInt()) },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            ObsidianBlack.copy(alpha = 0.85f),
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianBlack.copy(alpha = 0.76f))
                .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .shadow(8.dp, CircleShape, ambientColor = PlasmaMagenta)
                    .clip(CircleShape)
                    .background(PlasmaMagenta)
            )
            Text(
                text = "Neural Growth Engine • Active",
                style = MaterialTheme.typography.labelMedium,
                color = PureStarlight,
            )
        }
    }
}

@Composable
fun StatisticsSection(
    statistics: List<AgencyStatistic>,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        val columns = if (maxWidth >= 760.dp) 4 else 2
        val hasSample = statistics.any { it.sampleData }
        Column(
            modifier = Modifier.widthIn(max = 1160.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (hasSample) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CosmicIndigo.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, CardStrokePurple),
                    ) {
                        Text(
                            text = "DEMO BENCHMARKS • EDITABLE IN ADMIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = PlasmaMagenta,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            val rows = statistics.chunked(columns)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { stat ->
                        StatCardItem(
                            stat = stat,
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
private fun StatCardItem(
    stat: AgencyStatistic,
    modifier: Modifier = Modifier,
) {
    GlassmorphicCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(DeepRoyalPurple, NeonPurple))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = statIconForKey(stat.iconKey),
                        contentDescription = stat.label,
                        tint = PureStarlight,
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (stat.sampleData) {
                    Text(
                        text = "SAMPLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricViolet,
                    )
                }
            }

            AnimatedCounterText(
                targetValue = stat.valueNumber.toInt(),
                suffix = stat.suffix,
            )

            Text(
                text = stat.label,
                style = MaterialTheme.typography.bodyMedium,
                color = LavenderMist,
            )
        }
    }
}
