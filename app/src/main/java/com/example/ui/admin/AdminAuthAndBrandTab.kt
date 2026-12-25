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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.data.CmsSettings
import com.example.ui.components.CosmicParticleBackground
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.sections.FeedbackBanner
import com.example.ui.sections.agencyTextFieldColors
import com.example.ui.theme.CardStrokePurple
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.PureStarlight

@Composable
fun AdminAuthGateScreen(
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        CosmicParticleBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                Text(
                    text = "Back to Showcase",
                    style = MaterialTheme.typography.titleMedium,
                    color = LavenderMist,
                )
            }

            Spacer(Modifier.weight(1f))

            GlassmorphicCard(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NeonPurple.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, ElectricViolet),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = PlasmaMagenta,
                            modifier = Modifier
                                .padding(14.dp)
                                .size(34.dp),
                        )
                    }

                    Text(
                        text = "Admin Command Center",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureStarlight,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Sign in with Google to manage branding, services, portfolio projects, testimonials, analytics, SEO metadata, and client inquiries.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderMist,
                        textAlign = TextAlign.Center,
                    )

                    errorMsg?.let { msg ->
                        FeedbackBanner(isSuccess = false, message = msg)
                    }

                    Button(
                        onClick = {
                            errorMsg = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { err ->
                                    isLoading = false
                                    errorMsg = err
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = PureStarlight,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = PureStarlight,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Sign in with Google",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1.2f))
        }
    }
}

@Composable
fun BrandContactSeoEditorTab(
    settings: CmsSettings,
    isBusy: Boolean,
    onSave: (CmsSettings) -> Unit,
) {
    var companyName by remember(settings) { mutableStateOf(settings.companyName) }
    var logoMark by remember(settings) { mutableStateOf(settings.logoMark) }
    var logoImageUri by remember(settings) { mutableStateOf(settings.logoImageUri) }
    var heroTagline by remember(settings) { mutableStateOf(settings.heroTagline) }
    var heroDescription by remember(settings) { mutableStateOf(settings.heroDescription) }
    var aboutHeading by remember(settings) { mutableStateOf(settings.aboutHeading) }
    var aboutDescription by remember(settings) { mutableStateOf(settings.aboutDescription) }
    var aboutImageUri by remember(settings) { mutableStateOf(settings.aboutImageUri) }
    var ctaHeading by remember(settings) { mutableStateOf(settings.ctaHeading) }
    var ctaSubtitle by remember(settings) { mutableStateOf(settings.ctaSubtitle) }

    var contactEmail by remember(settings) { mutableStateOf(settings.contactEmail) }
    var contactPhone by remember(settings) { mutableStateOf(settings.contactPhone) }
    var contactAddress by remember(settings) { mutableStateOf(settings.contactAddress) }
    var socialInstagram by remember(settings) { mutableStateOf(settings.socialInstagram) }
    var socialLinkedIn by remember(settings) { mutableStateOf(settings.socialLinkedIn) }
    var socialX by remember(settings) { mutableStateOf(settings.socialX) }
    var socialYoutube by remember(settings) { mutableStateOf(settings.socialYoutube) }

    var seoTitle by remember(settings) { mutableStateOf(settings.seoTitle) }
    var seoDescription by remember(settings) { mutableStateOf(settings.seoDescription) }
    var seoKeywords by remember(settings) { mutableStateOf(settings.seoKeywords) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { logoImageUri = it.toString() } },
    )
    val aboutPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { aboutImageUri = it.toString() } },
    )

    val colors = agencyTextFieldColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Brand Identity & Logo", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Company Name") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = logoMark,
                    onValueChange = { logoMark = it },
                    label = { Text("Logo Monogram (e.g. AZ)") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    NeonOutlinedButton(
                        text = if (logoImageUri.isBlank()) "Pick Logo Image" else "Replace Logo Image",
                        leadingIcon = Icons.Rounded.Image,
                        onClick = {
                            logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    if (logoImageUri.isNotBlank()) {
                        NeonOutlinedButton(text = "Reset", onClick = { logoImageUri = "" })
                    }
                }
            }
        }

        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Headings & Copy", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
                OutlinedTextField(
                    value = heroTagline,
                    onValueChange = { heroTagline = it },
                    label = { Text("Hero Subtitle") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = heroDescription,
                    onValueChange = { heroDescription = it },
                    label = { Text("Hero Description") },
                    minLines = 2,
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = aboutHeading,
                    onValueChange = { aboutHeading = it },
                    label = { Text("About Heading") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = aboutDescription,
                    onValueChange = { aboutDescription = it },
                    label = { Text("About Description") },
                    minLines = 3,
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    NeonOutlinedButton(
                        text = if (aboutImageUri.isBlank()) "Pick About Image" else "Replace About Image",
                        leadingIcon = Icons.Rounded.Image,
                        onClick = {
                            aboutPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    if (aboutImageUri.isNotBlank()) {
                        NeonOutlinedButton(text = "Reset", onClick = { aboutImageUri = "" })
                    }
                }
                OutlinedTextField(
                    value = ctaHeading,
                    onValueChange = { ctaHeading = it },
                    label = { Text("CTA Banner Heading") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ctaSubtitle,
                    onValueChange = { ctaSubtitle = it },
                    label = { Text("CTA Banner Subtitle") },
                    colors = colors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Contact & Social Links", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
                OutlinedTextField(value = contactEmail, onValueChange = { contactEmail = it }, label = { Text("Contact Email") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it }, label = { Text("Contact Phone") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contactAddress, onValueChange = { contactAddress = it }, label = { Text("Office Address") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = socialInstagram, onValueChange = { socialInstagram = it }, label = { Text("Instagram URL") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = socialLinkedIn, onValueChange = { socialLinkedIn = it }, label = { Text("LinkedIn URL") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = socialX, onValueChange = { socialX = it }, label = { Text("X (Twitter) URL") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = socialYoutube, onValueChange = { socialYoutube = it }, label = { Text("YouTube URL") }, colors = colors, modifier = Modifier.fillMaxWidth())
            }
        }

        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("SEO Metadata", style = MaterialTheme.typography.titleLarge, color = PureStarlight)
                OutlinedTextField(value = seoTitle, onValueChange = { seoTitle = it }, label = { Text("SEO Meta Title") }, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = seoDescription, onValueChange = { seoDescription = it }, label = { Text("SEO Meta Description") }, minLines = 2, colors = colors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = seoKeywords, onValueChange = { seoKeywords = it }, label = { Text("SEO Keywords") }, colors = colors, modifier = Modifier.fillMaxWidth())
            }
        }

        NeonGradientButton(
            text = if (isBusy) "Saving..." else "Save Brand, Contact & SEO",
            enabled = !isBusy,
            leadingIcon = Icons.Rounded.Save,
            onClick = {
                onSave(
                    settings.copy(
                        companyName = companyName,
                        logoMark = logoMark,
                        logoImageUri = logoImageUri,
                        heroTagline = heroTagline,
                        heroDescription = heroDescription,
                        aboutHeading = aboutHeading,
                        aboutDescription = aboutDescription,
                        aboutImageUri = aboutImageUri,
                        ctaHeading = ctaHeading,
                        ctaSubtitle = ctaSubtitle,
                        contactEmail = contactEmail,
                        contactPhone = contactPhone,
                        contactAddress = contactAddress,
                        socialInstagram = socialInstagram,
                        socialLinkedIn = socialLinkedIn,
                        socialX = socialX,
                        socialYoutube = socialYoutube,
                        seoTitle = seoTitle,
                        seoDescription = seoDescription,
                        seoKeywords = seoKeywords,
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_save_brand_button"),
        )
        Spacer(Modifier.height(24.dp))
    }
}
