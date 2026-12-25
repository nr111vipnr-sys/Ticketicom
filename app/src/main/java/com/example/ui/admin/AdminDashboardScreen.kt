package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgencyService
import com.example.data.AgencyStatistic
import com.example.data.AnalyticsMetric
import com.example.data.CmsSettings
import com.example.data.ContactInquiry
import com.example.data.DefaultAgencySeedData
import com.example.data.InquiryStatus
import com.example.data.NewsletterSubscriber
import com.example.data.PortfolioProject
import com.example.data.Testimonial
import com.example.ui.components.CosmicParticleBackground
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.sections.FeedbackBanner
import com.example.ui.sections.agencyTextFieldColors
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight
import com.example.viewmodel.ActionFeedback

@Composable
fun AdminDashboardScreen(
    userEmail: String,
    settings: CmsSettings,
    services: List<AgencyService>,
    statistics: List<AgencyStatistic>,
    analyticsMetrics: List<AnalyticsMetric>,
    projects: List<PortfolioProject>,
    testimonials: List<Testimonial>,
    inquiries: List<ContactInquiry>,
    subscribers: List<NewsletterSubscriber>,
    isBusy: Boolean,
    actionStatus: ActionFeedback?,
    onClearStatus: () -> Unit,
    onSeedDefaults: () -> Unit,
    onSaveSettings: (CmsSettings) -> Unit,
    onUpsertService: (AgencyService) -> Unit,
    onDeleteService: (String) -> Unit,
    onUpsertStatistic: (AgencyStatistic) -> Unit,
    onUpsertMetric: (AnalyticsMetric) -> Unit,
    onUpsertProject: (PortfolioProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onUpsertTestimonial: (Testimonial) -> Unit,
    onDeleteTestimonial: (String) -> Unit,
    onUpdateInquiryStatus: (String, InquiryStatus) -> Unit,
    onDeleteInquiry: (String) -> Unit,
    onDeleteSubscriber: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Brand & SEO", "Services & Stats", "Portfolio & Reviews", "Leads & Newsletter")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        CosmicParticleBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1160.dp)
                .align(Alignment.TopCenter),
        ) {
            Surface(
                color = ObsidianBlack.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, CardStrokePurple.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Agency",
                                    tint = PureStarlight,
                                )
                            }
                            Column {
                                Text("Admin CMS Dashboard", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
                                Text(userEmail.ifBlank { "Authenticated Admin" }, style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onSeedDefaults,
                                enabled = !isBusy,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_seed_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudSync,
                                    contentDescription = "Initialize editable CMS defaults in Firestore",
                                    tint = PlasmaMagenta,
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_signout_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sign Out",
                                    tint = CrimsonError,
                                )
                            }
                        }
                    }

                    actionStatus?.let { status ->
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.weight(1f)) {
                                FeedbackBanner(isSuccess = status.isSuccess, message = status.message)
                            }
                            TextButton(onClick = onClearStatus) {
                                Text("Dismiss", color = ElectricViolet)
                            }
                        }
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = DeepSpace,
                contentColor = PureStarlight,
                edgePadding = 12.dp,
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == idx) PlasmaMagenta else LavenderMist,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                    )
                }
            }

            when (selectedTab) {
                0 -> BrandContactSeoEditorTab(
                    settings = settings,
                    isBusy = isBusy,
                    onSave = onSaveSettings,
                )
                1 -> ServicesAndStatsAdminTab(
                    services = services,
                    statistics = statistics,
                    metrics = analyticsMetrics,
                    onUpsertService = onUpsertService,
                    onDeleteService = onDeleteService,
                    onUpsertStatistic = onUpsertStatistic,
                    onUpsertMetric = onUpsertMetric,
                )
                2 -> PortfolioAndReviewsAdminTab(
                    projects = projects,
                    testimonials = testimonials,
                    onUpsertProject = onUpsertProject,
                    onDeleteProject = onDeleteProject,
                    onUpsertTestimonial = onUpsertTestimonial,
                    onDeleteTestimonial = onDeleteTestimonial,
                )
                3 -> LeadsAndSubscribersAdminTab(
                    inquiries = inquiries,
                    subscribers = subscribers,
                    onUpdateInquiryStatus = onUpdateInquiryStatus,
                    onDeleteInquiry = onDeleteInquiry,
                    onDeleteSubscriber = onDeleteSubscriber,
                )
            }
        }
    }
}

@Composable
private fun ServicesAndStatsAdminTab(
    services: List<AgencyService>,
    statistics: List<AgencyStatistic>,
    metrics: List<AnalyticsMetric>,
    onUpsertService: (AgencyService) -> Unit,
    onDeleteService: (String) -> Unit,
    onUpsertStatistic: (AgencyStatistic) -> Unit,
    onUpsertMetric: (AnalyticsMetric) -> Unit,
) {
    var editingService by remember { mutableStateOf<AgencyService?>(null) }
    var editingStat by remember { mutableStateOf<AgencyStatistic?>(null) }
    var editingMetric by remember { mutableStateOf<AnalyticsMetric?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Services (${services.size})", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
            NeonGradientButton(
                text = "Add Service",
                leadingIcon = Icons.Rounded.Add,
                onClick = {
                    editingService = AgencyService(
                        sortOrder = (services.size + 1).toLong(),
                        iconKey = "seo",
                    )
                },
            )
        }

        services.forEach { svc ->
            GlassmorphicCard(glowing = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(svc.title, style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Text(svc.description, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                    }
                    Row {
                        IconButton(onClick = { editingService = svc }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit service", tint = ElectricViolet)
                        }
                        if (svc.id.isNotBlank() && svc.userId.isNotBlank()) {
                            IconButton(onClick = { onDeleteService(svc.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete service", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }

        Text("Statistics Cards", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
        statistics.forEach { stat ->
            GlassmorphicCard(glowing = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${stat.valueNumber}${stat.suffix} — ${stat.label}", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Text(
                            if (stat.sampleData) "Marked as Sample Data" else "Verified Live Stat",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricViolet,
                        )
                    }
                    IconButton(onClick = { editingStat = stat }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit statistic", tint = ElectricViolet)
                    }
                }
            }
        }

        Text("Results & Analytics Metrics", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
        metrics.forEach { metric ->
            GlassmorphicCard(glowing = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${metric.percentValue}% — ${metric.label}", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Text(
                            if (metric.sampleData) "Sample Benchmark" else "Verified Client Metric",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricViolet,
                        )
                    }
                    IconButton(onClick = { editingMetric = metric }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit metric", tint = ElectricViolet)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    editingService?.let { svc ->
        ServiceEditDialog(
            initial = svc,
            onDismiss = { editingService = null },
            onSave = {
                onUpsertService(it)
                editingService = null
            },
        )
    }

    editingStat?.let { st ->
        StatisticEditDialog(
            initial = st,
            onDismiss = { editingStat = null },
            onSave = {
                onUpsertStatistic(it)
                editingStat = null
            },
        )
    }

    editingMetric?.let { m ->
        MetricEditDialog(
            initial = m,
            onDismiss = { editingMetric = null },
            onSave = {
                onUpsertMetric(it)
                editingMetric = null
            },
        )
    }
}

@Composable
private fun PortfolioAndReviewsAdminTab(
    projects: List<PortfolioProject>,
    testimonials: List<Testimonial>,
    onUpsertProject: (PortfolioProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onUpsertTestimonial: (Testimonial) -> Unit,
    onDeleteTestimonial: (String) -> Unit,
) {
    var editingProject by remember { mutableStateOf<PortfolioProject?>(null) }
    var editingTestimonial by remember { mutableStateOf<Testimonial?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Portfolio (${projects.size})", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
            NeonGradientButton(
                text = "Add Project",
                leadingIcon = Icons.Rounded.Add,
                onClick = {
                    editingProject = PortfolioProject(
                        category = "Technology Innovation",
                        sampleData = false,
                    )
                },
            )
        }

        projects.forEach { proj ->
            GlassmorphicCard(glowing = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(proj.title, style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Text("${proj.category} • ${proj.clientResult}", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                    }
                    Row {
                        IconButton(onClick = { editingProject = proj }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit project", tint = ElectricViolet)
                        }
                        if (proj.id.isNotBlank() && proj.userId.isNotBlank()) {
                            IconButton(onClick = { onDeleteProject(proj.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete project", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Testimonials (${testimonials.size})", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
            NeonGradientButton(
                text = "Add Review",
                leadingIcon = Icons.Rounded.Add,
                onClick = { editingTestimonial = Testimonial(rating = 5L, demoReview = false) },
            )
        }

        testimonials.forEach { t ->
            GlassmorphicCard(glowing = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${t.customerName} (${t.companyName})", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Text("${t.rating}/5 ★ • ${if (t.demoReview) "Demo Content" else "Verified Review"}", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                    }
                    Row {
                        IconButton(onClick = { editingTestimonial = t }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit testimonial", tint = ElectricViolet)
                        }
                        if (t.id.isNotBlank() && t.userId.isNotBlank()) {
                            IconButton(onClick = { onDeleteTestimonial(t.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete testimonial", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    editingProject?.let { proj ->
        ProjectEditDialog(
            initial = proj,
            onDismiss = { editingProject = null },
            onSave = {
                onUpsertProject(it)
                editingProject = null
            },
        )
    }

    editingTestimonial?.let { item ->
        TestimonialEditDialog(
            initial = item,
            onDismiss = { editingTestimonial = null },
            onSave = {
                onUpsertTestimonial(it)
                editingTestimonial = null
            },
        )
    }
}

@Composable
private fun LeadsAndSubscribersAdminTab(
    inquiries: List<ContactInquiry>,
    subscribers: List<NewsletterSubscriber>,
    onUpdateInquiryStatus: (String, InquiryStatus) -> Unit,
    onDeleteInquiry: (String) -> Unit,
    onDeleteSubscriber: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Contact Form Submissions (${inquiries.size})", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
        if (inquiries.isEmpty()) {
            GlassmorphicCard(glowing = false) {
                Text("No contact form inquiries submitted yet.", style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
            }
        } else {
            inquiries.forEach { inq ->
                val status = InquiryStatus.fromRaw(inq.status)
                GlassmorphicCard(glowing = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${inq.fullName} • ${inq.companyName}", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CosmicIndigo,
                                border = BorderStroke(1.dp, ElectricViolet),
                            ) {
                                Text(
                                    text = status.raw.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PlasmaMagenta,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text("${inq.email} • ${inq.phone}", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                        Text("Service: ${inq.requiredService} | Budget: ${inq.projectBudget}", style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                        Text(inq.message, style = MaterialTheme.typography.bodyMedium, color = PureStarlight)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (status == InquiryStatus.NEW) {
                                NeonOutlinedButton(text = "Mark Reviewed", onClick = { onUpdateInquiryStatus(inq.id, InquiryStatus.REVIEWED) })
                            }
                            if (status != InquiryStatus.ARCHIVED) {
                                NeonOutlinedButton(text = "Archive", onClick = { onUpdateInquiryStatus(inq.id, InquiryStatus.ARCHIVED) })
                            }
                            IconButton(onClick = { onDeleteInquiry(inq.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete inquiry", tint = CrimsonError)
                            }
                        }
                    }
                }
            }
        }

        Text("Newsletter Subscribers (${subscribers.size})", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
        if (subscribers.isEmpty()) {
            GlassmorphicCard(glowing = false) {
                Text("No newsletter subscribers saved yet.", style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
            }
        } else {
            subscribers.forEach { sub ->
                GlassmorphicCard(glowing = false) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.email, style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                            Text("Subscribed", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                        }
                        IconButton(onClick = { onDeleteSubscriber(sub.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove subscriber", tint = CrimsonError)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ServiceEditDialog(
    initial: AgencyService,
    onDismiss: () -> Unit,
    onSave: (AgencyService) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var desc by remember { mutableStateOf(initial.description) }
    var overview by remember { mutableStateOf(initial.detailedOverview) }
    var iconKey by remember { mutableStateOf(initial.iconKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text("Edit Service", color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = agencyTextFieldColors())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, colors = agencyTextFieldColors())
                OutlinedTextField(value = overview, onValueChange = { overview = it }, label = { Text("Detailed Overview") }, minLines = 2, colors = agencyTextFieldColors())
                OutlinedTextField(value = iconKey, onValueChange = { iconKey = it }, label = { Text("Icon Key (seo, social, ads, content, email)") }, colors = agencyTextFieldColors())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(initial.copy(title = title, description = desc, detailedOverview = overview, iconKey = iconKey))
            }) { Text("Save", color = PlasmaMagenta) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LavenderMist) }
        },
    )
}

@Composable
private fun StatisticEditDialog(
    initial: AgencyStatistic,
    onDismiss: () -> Unit,
    onSave: (AgencyStatistic) -> Unit,
) {
    var valueStr by remember { mutableStateOf(initial.valueNumber.toString()) }
    var suffix by remember { mutableStateOf(initial.suffix) }
    var label by remember { mutableStateOf(initial.label) }
    var sampleData by remember { mutableStateOf(initial.sampleData) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text("Edit Statistic", color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = valueStr,
                    onValueChange = { valueStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Value Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = agencyTextFieldColors(),
                )
                OutlinedTextField(value = suffix, onValueChange = { suffix = it }, label = { Text("Suffix (+, %, M+)") }, colors = agencyTextFieldColors())
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") }, colors = agencyTextFieldColors())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sampleData,
                        onCheckedChange = { sampleData = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonPurple),
                    )
                    Text("Mark as Sample Data", color = LavenderMist)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val num = valueStr.toLongOrNull() ?: initial.valueNumber
                onSave(initial.copy(valueNumber = num, suffix = suffix, label = label, sampleData = sampleData))
            }) { Text("Save", color = PlasmaMagenta) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LavenderMist) }
        },
    )
}

@Composable
private fun MetricEditDialog(
    initial: AnalyticsMetric,
    onDismiss: () -> Unit,
    onSave: (AnalyticsMetric) -> Unit,
) {
    var label by remember { mutableStateOf(initial.label) }
    var pctStr by remember { mutableStateOf(initial.percentValue.toString()) }
    var caption by remember { mutableStateOf(initial.caption) }
    var sampleData by remember { mutableStateOf(initial.sampleData) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text("Edit Analytics Metric", color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Metric Label") }, colors = agencyTextFieldColors())
                OutlinedTextField(
                    value = pctStr,
                    onValueChange = { pctStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Percent Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = agencyTextFieldColors(),
                )
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Caption") }, colors = agencyTextFieldColors())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sampleData,
                        onCheckedChange = { sampleData = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonPurple),
                    )
                    Text("Mark as Sample Data", color = LavenderMist)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        label = label,
                        percentValue = pctStr.toLongOrNull() ?: initial.percentValue,
                        caption = caption,
                        sampleData = sampleData,
                    )
                )
            }) { Text("Save", color = PlasmaMagenta) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LavenderMist) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectEditDialog(
    initial: PortfolioProject,
    onDismiss: () -> Unit,
    onSave: (PortfolioProject) -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var category by remember { mutableStateOf(initial.category) }
    var desc by remember { mutableStateOf(initial.description) }
    var result by remember { mutableStateOf(initial.clientResult) }
    var imageUri by remember { mutableStateOf(initial.imageUri) }
    var sampleData by remember { mutableStateOf(initial.sampleData) }
    var catExpanded by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { imageUri = it.toString() } },
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text("Edit Portfolio Project", color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, colors = agencyTextFieldColors())
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        colors = agencyTextFieldColors(),
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        DefaultAgencySeedData.portfolioCategories.drop(1).forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    catExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, colors = agencyTextFieldColors())
                OutlinedTextField(value = result, onValueChange = { result = it }, label = { Text("Outcome / Benchmark") }, colors = agencyTextFieldColors())
                NeonOutlinedButton(
                    text = if (imageUri.isBlank()) "Pick Project Image" else "Replace Image",
                    leadingIcon = Icons.Rounded.Image,
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sampleData,
                        onCheckedChange = { sampleData = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonPurple),
                    )
                    Text("Mark as Sample Case Study", color = LavenderMist)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        title = title,
                        category = category,
                        description = desc,
                        clientResult = result,
                        imageUri = imageUri,
                        sampleData = sampleData,
                    )
                )
            }) { Text("Save", color = PlasmaMagenta) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LavenderMist) }
        },
    )
}

@Composable
private fun TestimonialEditDialog(
    initial: Testimonial,
    onDismiss: () -> Unit,
    onSave: (Testimonial) -> Unit,
) {
    var name by remember { mutableStateOf(initial.customerName) }
    var company by remember { mutableStateOf(initial.companyName) }
    var ratingStr by remember { mutableStateOf(initial.rating.toString()) }
    var feedback by remember { mutableStateOf(initial.feedback) }
    var demoReview by remember { mutableStateOf(initial.demoReview) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSpace,
        title = { Text("Edit Testimonial", color = PureStarlight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, colors = agencyTextFieldColors())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company Name") }, colors = agencyTextFieldColors())
                OutlinedTextField(
                    value = ratingStr,
                    onValueChange = { ratingStr = it.filter { ch -> ch in '1'..'5' }.take(1) },
                    label = { Text("Rating (1-5)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = agencyTextFieldColors(),
                )
                OutlinedTextField(value = feedback, onValueChange = { feedback = it }, label = { Text("Feedback") }, minLines = 3, colors = agencyTextFieldColors())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = demoReview,
                        onCheckedChange = { demoReview = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonPurple),
                    )
                    Text("Mark as Demo Review", color = LavenderMist)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val r = (ratingStr.toLongOrNull() ?: 5L).coerceIn(1L, 5L)
                onSave(initial.copy(customerName = name, companyName = company, rating = r, feedback = feedback, demoReview = demoReview))
            }) { Text("Save", color = PlasmaMagenta) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LavenderMist) }
        },
    )
}
