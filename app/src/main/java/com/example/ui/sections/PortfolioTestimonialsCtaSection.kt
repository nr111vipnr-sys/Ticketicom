package com.example.ui.sections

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CmsSettings
import com.example.data.DefaultAgencySeedData
import com.example.data.PortfolioProject
import com.example.data.Testimonial
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.SectionHeader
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
import kotlinx.coroutines.launch

@Composable
fun PortfolioSection(
    projects: List<PortfolioProject>,
    onProjectSelected: (PortfolioProject) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(projects, selectedCategory) {
        if (selectedCategory == "All") projects
        else projects.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                eyebrow = "Portfolio & Featured Work",
                title = "Selected Digital Transformations",
                subtitle = "Filter by industry vertical to explore our campaign architecture.",
                badgeText = if (projects.any { it.sampleData }) "SAMPLE CASE STUDIES" else null,
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DefaultAgencySeedData.portfolioCategories) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = GlassSurface,
                            labelColor = LavenderMist,
                            selectedContainerColor = DeepRoyalPurple,
                            selectedLabelColor = PureStarlight,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = CardStrokePurple.copy(alpha = 0.5f),
                            selectedBorderColor = ElectricViolet,
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
            }

            if (filtered.isEmpty()) {
                GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No projects in \"$selectedCategory\" yet. Add one in the Admin Panel or choose another category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = LavenderMist,
                    )
                }
            } else {
                filtered.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowItems.forEach { project ->
                            PortfolioCard(
                                project = project,
                                onViewProject = { onProjectSelected(project) },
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
}

@Composable
private fun PortfolioCard(
    project: PortfolioProject,
    onViewProject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassmorphicCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        onClick = onViewProject,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
            ) {
                if (project.imageUri.isNotBlank()) {
                    AsyncImage(
                        model = project.imageUri,
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_portfolio_showcase_1796664357223),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBlack.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = project.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = PlasmaMagenta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureStarlight,
                )
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                    maxLines = 3,
                )
                if (project.clientResult.isNotBlank()) {
                    Text(
                        text = project.clientResult,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricViolet,
                    )
                }
                NeonOutlinedButton(
                    text = "View Project",
                    onClick = onViewProject,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun TestimonialsSection(
    testimonials: List<Testimonial>,
) {
    val hasDemo = testimonials.any { it.demoReview }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                eyebrow = "Customer Testimonials",
                title = "Partner Voices",
                subtitle = "Feedback from ambitious marketing leaders scaling with AZ Digital.",
                badgeText = if (hasDemo) "DEMO CONTENT" else null,
            )

            if (testimonials.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { testimonials.size })
                val scope = rememberCoroutineScope()

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 14.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    TestimonialCard(testimonial = testimonials[page])
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(testimonials.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(if (active) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (active) ElectricViolet else CardStrokePurple)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                scope.launch { pagerState.animateScrollToPage(prev) }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(GlassSurface)
                                .border(1.dp, CardStrokePurple, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous testimonial",
                                tint = PureStarlight,
                            )
                        }
                        IconButton(
                            onClick = {
                                val next = (pagerState.currentPage + 1).coerceAtMost(testimonials.lastIndex)
                                scope.launch { pagerState.animateScrollToPage(next) }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(GlassSurface)
                                .border(1.dp, CardStrokePurple, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next testimonial",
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
private fun TestimonialCard(
    testimonial: Testimonial,
) {
    GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(DeepRoyalPurple, NeonPurple)))
                            .border(1.dp, PlasmaMagenta, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (testimonial.avatarUri.isNotBlank()) {
                            AsyncImage(
                                model = testimonial.avatarUri,
                                contentDescription = testimonial.customerName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            val initials = testimonial.customerName
                                .split(" ")
                                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                .take(2)
                                .joinToString("")
                            Text(
                                text = initials.ifBlank { "AZ" },
                                style = MaterialTheme.typography.titleMedium,
                                color = PureStarlight,
                            )
                        }
                    }

                    Column {
                        Text(
                            text = testimonial.customerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureStarlight,
                        )
                        Text(
                            text = testimonial.companyName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricViolet,
                        )
                    }
                }

                if (testimonial.demoReview) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CosmicIndigo.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, CardStrokePurple),
                    ) {
                        Text(
                            text = "DEMO",
                            style = MaterialTheme.typography.labelSmall,
                            color = PlasmaMagenta,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(testimonial.rating.toInt().coerceIn(1, 5)) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = PlasmaMagenta,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = testimonial.feedback,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LavenderMist,
                )
            }
        }
    }
}

@Composable
fun CallToActionBanner(
    settings: CmsSettings,
    onConsultationClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(listOf(NeonPurple, PlasmaMagenta, NeonPurple)),
                    shape = RoundedCornerShape(26.dp),
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_cta_galaxy_banner_1796664357668),
                contentDescription = "Futuristic purple spiral galaxy banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(ObsidianBlack.copy(alpha = 0.56f)),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 38.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = settings.ctaHeading,
                    style = MaterialTheme.typography.displayMedium,
                    color = PureStarlight,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = settings.ctaSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LavenderMist,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                NeonGradientButton(
                    text = "Get Free Consultation",
                    onClick = onConsultationClick,
                    leadingIcon = Icons.Rounded.RocketLaunch,
                    modifier = Modifier.testTag("cta_consultation_button"),
                )
            }
        }
    }
}
