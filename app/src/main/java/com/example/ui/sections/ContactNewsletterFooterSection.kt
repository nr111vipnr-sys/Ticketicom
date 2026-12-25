package com.example.ui.sections

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgencyService
import com.example.data.CmsSettings
import com.example.data.ContactInquiry
import com.example.data.DefaultAgencySeedData
import com.example.ui.components.AzBrandLogo
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MutedNebula
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactSection(
    services: List<AgencyService>,
    isSignedIn: Boolean,
    isBusy: Boolean,
    onRequestGoogleSignIn: () -> Unit,
    onSubmitInquiry: (ContactInquiry, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var selectedService by remember(services) {
        mutableStateOf(services.firstOrNull()?.title ?: "SEO Optimization")
    }
    var selectedBudget by remember { mutableStateOf(DefaultAgencySeedData.budgetOptions[1]) }
    var message by remember { mutableStateOf("") }

    var serviceMenuExpanded by remember { mutableStateOf(false) }
    var budgetMenuExpanded by remember { mutableStateOf(false) }

    var feedbackMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val fieldColors = agencyTextFieldColors()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth >= 700.dp
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(
                eyebrow = "Contact Us",
                title = "Launch Your Next Growth Campaign",
                subtitle = "Tell us about your objectives. Validated inquiries are saved directly to Firebase Cloud Firestore.",
            )

            GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (!isSignedIn) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CosmicIndigo.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Sign in with Google to submit inquiries directly to our cloud backend.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LavenderMist,
                                    modifier = Modifier.weight(1f),
                                )
                                NeonOutlinedButton(
                                    text = "Sign In",
                                    onClick = onRequestGoogleSignIn,
                                    modifier = Modifier.testTag("contact_signin_button"),
                                )
                            }
                        }
                    }

                    if (isWide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_full_name"),
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_email"),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone Number *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_phone"),
                            )
                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Company Name *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("contact_company"),
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_full_name"),
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_email"),
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_phone"),
                        )
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("Company Name *") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_company"),
                        )
                    }

                    ExposedDropdownMenuBox(
                        expanded = serviceMenuExpanded,
                        onExpandedChange = { serviceMenuExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedService,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Required Service *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = serviceMenuExpanded) },
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = serviceMenuExpanded,
                            onDismissRequest = { serviceMenuExpanded = false },
                            modifier = Modifier.background(DeepSpace),
                        ) {
                            services.forEach { svc ->
                                DropdownMenuItem(
                                    text = { Text(svc.title, color = PureStarlight) },
                                    onClick = {
                                        selectedService = svc.title
                                        serviceMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = budgetMenuExpanded,
                        onExpandedChange = { budgetMenuExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedBudget,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Project Budget *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = budgetMenuExpanded) },
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = budgetMenuExpanded,
                            onDismissRequest = { budgetMenuExpanded = false },
                            modifier = Modifier.background(DeepSpace),
                        ) {
                            DefaultAgencySeedData.budgetOptions.forEach { budget ->
                                DropdownMenuItem(
                                    text = { Text(budget, color = PureStarlight) },
                                    onClick = {
                                        selectedBudget = budget
                                        budgetMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Message *") },
                        minLines = 3,
                        maxLines = 6,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_message"),
                    )

                    feedbackMessage?.let { (ok, msg) ->
                        FeedbackBanner(isSuccess = ok, message = msg)
                    }

                    NeonGradientButton(
                        text = if (isBusy) "Sending..." else "Submit Inquiry",
                        enabled = !isBusy,
                        leadingIcon = Icons.Rounded.Send,
                        onClick = {
                            val validationError = validateContactForm(
                                fullName = fullName,
                                email = email,
                                phone = phone,
                                companyName = companyName,
                                message = message,
                            )
                            if (validationError != null) {
                                feedbackMessage = Pair(false, validationError)
                                return@NeonGradientButton
                            }
                            if (!isSignedIn) {
                                feedbackMessage = Pair(false, "Please sign in with Google first to submit your inquiry.")
                                onRequestGoogleSignIn()
                                return@NeonGradientButton
                            }
                            feedbackMessage = null
                            onSubmitInquiry(
                                ContactInquiry(
                                    fullName = fullName.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    companyName = companyName.trim(),
                                    requiredService = selectedService,
                                    projectBudget = selectedBudget,
                                    message = message.trim(),
                                ),
                                {
                                    fullName = ""
                                    email = ""
                                    phone = ""
                                    companyName = ""
                                    message = ""
                                    feedbackMessage = Pair(true, "Thank you! Your inquiry has been saved to our cloud CRM.")
                                },
                                { err ->
                                    feedbackMessage = Pair(false, err)
                                },
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_submit_button"),
                    )
                }
            }
        }
    }
}

private fun validateContactForm(
    fullName: String,
    email: String,
    phone: String,
    companyName: String,
    message: String,
): String? {
    if (fullName.trim().length < 2) return "Please enter your full name (at least 2 characters)."
    val e = email.trim()
    if (!e.contains("@") || !e.contains(".") || e.length < 5) return "Please enter a valid email address."
    if (phone.trim().length < 5) return "Please enter a valid phone number."
    if (companyName.trim().isEmpty()) return "Please enter your company name."
    if (message.trim().length < 5) return "Please enter a project message (at least 5 characters)."
    return null
}

@Composable
fun NewsletterSection(
    isSignedIn: Boolean,
    isBusy: Boolean,
    onRequestGoogleSignIn: () -> Unit,
    onSubscribe: (email: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
) {
    var newsletterEmail by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassmorphicCard(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Let's Connect.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureStarlight,
                )
                Text(
                    text = "Subscribe to get the latest marketing tips and insights.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = LavenderMist,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newsletterEmail,
                        onValueChange = { newsletterEmail = it },
                        label = { Text("Work Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = agencyTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("newsletter_email_input"),
                    )

                    NeonGradientButton(
                        text = "Subscribe",
                        enabled = !isBusy,
                        onClick = {
                            val trimmed = newsletterEmail.trim()
                            if (trimmed.length < 5 || !trimmed.contains("@") || !trimmed.contains(".")) {
                                feedback = Pair(false, "Please enter a valid email address.")
                                return@NeonGradientButton
                            }
                            if (!isSignedIn) {
                                feedback = Pair(false, "Please sign in with Google to save your subscription.")
                                onRequestGoogleSignIn()
                                return@NeonGradientButton
                            }
                            onSubscribe(
                                trimmed,
                                {
                                    newsletterEmail = ""
                                    feedback = Pair(true, "Subscribed! Your email is saved in our subscriber list.")
                                },
                                { err ->
                                    feedback = Pair(false, err)
                                },
                            )
                        },
                        modifier = Modifier.testTag("newsletter_subscribe_button"),
                    )
                }

                feedback?.let { (ok, msg) ->
                    FeedbackBanner(isSuccess = ok, message = msg)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgencyFooterSection(
    settings: CmsSettings,
    services: List<AgencyService>,
    onNavClick: (AgencyNavTarget) -> Unit,
    onServiceClick: (AgencyService) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    val context = LocalContext.current
    Surface(
        color = ObsidianBlack,
        border = BorderStroke(1.dp, CardStrokePurple.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1160.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                AzBrandLogo(
                    logoMark = settings.logoMark,
                    companyName = settings.companyName,
                    logoImageUri = settings.logoImageUri,
                    showFullTitle = true,
                )

                Text(
                    text = settings.heroDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderMist,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Quick Links", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        AgencyNavTarget.entries.forEach { nav ->
                            Text(
                                text = nav.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderMist,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onNavClick(nav) }
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Services", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        services.take(6).forEach { svc ->
                            Text(
                                text = svc.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderMist,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onServiceClick(svc) }
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Contact Info (Editable)", style = MaterialTheme.typography.titleMedium, color = PureStarlight)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            Text(settings.contactEmail, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            Text(settings.contactPhone, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            Text(settings.contactAddress, style = MaterialTheme.typography.bodyMedium, color = LavenderMist)
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val socials = listOf(
                        "Instagram" to settings.socialInstagram,
                        "LinkedIn" to settings.socialLinkedIn,
                        "X" to settings.socialX,
                        "YouTube" to settings.socialYoutube,
                    ).filter { it.second.isNotBlank() }

                    socials.forEach { (name, url) ->
                        NeonOutlinedButton(
                            text = name,
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                        )
                    }
                }

                HorizontalDivider(color = CardStrokePurple.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "© 2026 ${settings.companyName}. All rights reserved.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedNebula,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        TextButton(onClick = onOpenPrivacyPolicy) {
                            Text("Privacy Policy", color = ElectricViolet)
                        }
                        TextButton(onClick = onOpenTerms) {
                            Text("Terms & Conditions", color = ElectricViolet)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    isSuccess: Boolean,
    message: String,
) {
    val accent = if (isSuccess) EmeraldSuccess else CrimsonError
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = accent,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = PureStarlight,
            )
        }
    }
}

@Composable
fun agencyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricViolet,
    unfocusedBorderColor = CardStrokePurple,
    focusedLabelColor = PlasmaMagenta,
    unfocusedLabelColor = LavenderMist,
    focusedTextColor = PureStarlight,
    unfocusedTextColor = PureStarlight,
    cursorColor = PlasmaMagenta,
    focusedContainerColor = GlassSurface.copy(alpha = 0.65f),
    unfocusedContainerColor = GlassSurface.copy(alpha = 0.45f),
)
