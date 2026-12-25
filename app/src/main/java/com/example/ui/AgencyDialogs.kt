package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgencyService
import com.example.data.CmsSettings
import com.example.data.PortfolioProject
import com.example.ui.components.NeonGradientButton
import com.example.ui.sections.AgencyNavTarget
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight

@Composable
fun ShowreelModalDialog(
    settings: CmsSettings,
    onDismiss: () -> Unit,
    onStartProject: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = PlasmaMagenta)
                Text("${settings.companyName} Showreel", color = PureStarlight, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, ElectricViolet, RoundedCornerShape(16.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cta_galaxy_banner_1796664357668),
                        contentDescription = "Agency reel preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ObsidianBlack.copy(alpha = 0.8f),
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        Text(
                            text = "2026 Creative & Performance Reel",
                            style = MaterialTheme.typography.labelLarge,
                            color = PlasmaMagenta,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                Text(
                    text = "Highlights from our omnichannel launch systems: technical SEO clusters, viral creator studios, high-ROAS Meta & Google campaigns, and futuristic brand transformations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                )
            }
        },
        confirmButton = {
            NeonGradientButton(
                text = "Start a Campaign",
                onClick = {
                    onDismiss()
                    onStartProject()
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = LavenderMist)
            }
        },
    )
}

@Composable
fun AboutAgencyModalDialog(
    settings: CmsSettings,
    onDismiss: () -> Unit,
    onContactClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text(settings.aboutHeading, color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(settings.aboutDescription, style = MaterialTheme.typography.bodyLarge, color = LavenderMist)
                Text(
                    text = "• Data-Driven Strategies: Attribution clarity across every impression.\n" +
                        "• Creative & Engaging Content: Futuristic 3D and motion storytelling.\n" +
                        "• Performance Focused Marketing: Disciplined ROAS & CAC governance.\n" +
                        "• Transparent Communication: Live weekly executive reporting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureStarlight,
                )
            }
        },
        confirmButton = {
            NeonGradientButton(
                text = "Work With Us",
                onClick = {
                    onDismiss()
                    onContactClick()
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = LavenderMist) }
        },
    )
}

@Composable
fun ServiceDetailModalDialog(
    service: AgencyService,
    onDismiss: () -> Unit,
    onRequestService: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text(service.title, color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(service.description, style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                Text(
                    text = service.detailedOverview.ifBlank {
                        "Custom growth architecture tailored to your funnel velocity, audience positioning, and conversion benchmarks."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                )
            }
        },
        confirmButton = {
            NeonGradientButton(
                text = "Request Service",
                onClick = {
                    onDismiss()
                    onRequestService()
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = LavenderMist) }
        },
    )
}

@Composable
fun PortfolioProjectModalDialog(
    project: PortfolioProject,
    onDismiss: () -> Unit,
    onStartSimilar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text(project.title, color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp)),
                ) {
                    if (project.imageUri.isNotBlank()) {
                        AsyncImage(
                            model = project.imageUri,
                            contentDescription = project.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_portfolio_showcase_1796664357223),
                            contentDescription = project.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, ElectricViolet),
                ) {
                    Text(
                        text = project.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = PlasmaMagenta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(project.description, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                if (project.clientResult.isNotBlank()) {
                    Text(project.clientResult, style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                }
            }
        },
        confirmButton = {
            NeonGradientButton(
                text = "Build Similar Campaign",
                onClick = {
                    onDismiss()
                    onStartSimilar()
                },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = LavenderMist) }
        },
    )
}

@Composable
fun LegalDocumentDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text(title, color = PureStarlight) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(body, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = PlasmaMagenta) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileNavDrawerSheet(
    settings: CmsSettings,
    onDismiss: () -> Unit,
    onNavSelected: (AgencyNavTarget) -> Unit,
    onLetsTalk: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(settings.companyName, style = MaterialTheme.typography.titleLarge, color = PureStarlight, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Menu", tint = LavenderMist)
                }
            }
            HorizontalDivider(color = CardStrokePurple.copy(alpha = 0.4f))
            AgencyNavTarget.entries.forEach { target ->
                Text(
                    text = target.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureStarlight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable {
                            onDismiss()
                            onNavSelected(target)
                        }
                        .padding(vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            NeonGradientButton(
                text = "Let's Talk",
                onClick = {
                    onDismiss()
                    onLetsTalk()
                },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = {
                    onDismiss()
                    onOpenAdmin()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
            ) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Open Admin CMS", color = ElectricViolet)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
