package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.AgencyRepository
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
import com.example.data.UiState
import com.example.ui.AboutAgencyModalDialog
import com.example.ui.LegalDocumentDialog
import com.example.ui.MobileNavDrawerSheet
import com.example.ui.PortfolioProjectModalDialog
import com.example.ui.ServiceDetailModalDialog
import com.example.ui.ShowreelModalDialog
import com.example.ui.admin.AdminAuthGateScreen
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.CosmicParticleBackground
import com.example.ui.sections.AboutUsSection
import com.example.ui.sections.AgencyFooterSection
import com.example.ui.sections.AgencyNavTarget
import com.example.ui.sections.CallToActionBanner
import com.example.ui.sections.ContactSection
import com.example.ui.sections.HeroSection
import com.example.ui.sections.NewsletterSection
import com.example.ui.sections.PortfolioSection
import com.example.ui.sections.ResultsAndAnalyticsSection
import com.example.ui.sections.ServicesSection
import com.example.ui.sections.StatisticsSection
import com.example.ui.sections.StickyAgencyHeader
import com.example.ui.sections.TestimonialsSection
import com.example.ui.theme.AzDigitalTheme
import com.example.viewmodel.ActionFeedback
import com.example.viewmodel.AgencyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AzDigitalTheme {
                AgencyAppRoot()
            }
        }
    }
}

@Composable
fun AgencyAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope,
        )
    }

    var showAdminScreen by remember { mutableStateOf(false) }

    val triggerInteractiveSignIn = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onAuthError = {},
            scope = scope,
        )
    }

    val user = currentUser
    if (user == null) {
        if (showAdminScreen) {
            AdminAuthGateScreen(
                onBack = { showAdminScreen = false },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        } else {
            AgencyShowcaseScreen(
                isSignedIn = false,
                settings = DefaultAgencySeedData.defaultSettings,
                services = DefaultAgencySeedData.defaultServices,
                statistics = DefaultAgencySeedData.defaultStatistics,
                analyticsMetrics = DefaultAgencySeedData.defaultAnalytics,
                projects = DefaultAgencySeedData.defaultPortfolio,
                testimonials = DefaultAgencySeedData.defaultTestimonials,
                isBusy = false,
                onRequestGoogleSignIn = triggerInteractiveSignIn,
                onSubmitInquiry = { _, _, onError ->
                    onError("Please sign in with Google first to submit your inquiry.")
                },
                onSubscribeNewsletter = { _, _, onError ->
                    onError("Please sign in with Google first to subscribe.")
                },
                onOpenAdmin = { showAdminScreen = true },
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: AgencyViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        AgencyViewModel(
                            repository = AgencyRepository(db = db, auth = Firebase.auth),
                            currentUserId = uid,
                        )
                    }
                },
            )

            AuthenticatedAgencyHost(
                userEmail = user.email.orEmpty(),
                viewModel = viewModel,
                showAdminScreen = showAdminScreen,
                onToggleAdmin = { showAdminScreen = it },
                onSignOut = {
                    signOutGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = { showAdminScreen = false },
                        onSignOutComplete = { currentUser = null },
                    )
                },
                onRequestGoogleSignIn = triggerInteractiveSignIn,
            )
        }
    }
}

@Composable
private fun AuthenticatedAgencyHost(
    userEmail: String,
    viewModel: AgencyViewModel,
    showAdminScreen: Boolean,
    onToggleAdmin: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onRequestGoogleSignIn: () -> Unit,
) {
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
    val statsState by viewModel.statisticsState.collectAsStateWithLifecycle()
    val analyticsState by viewModel.analyticsState.collectAsStateWithLifecycle()
    val portfolioState by viewModel.portfolioState.collectAsStateWithLifecycle()
    val testimonialsState by viewModel.testimonialsState.collectAsStateWithLifecycle()
    val inquiriesState by viewModel.inquiriesState.collectAsStateWithLifecycle()
    val subscribersState by viewModel.subscribersState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val actionStatus by viewModel.actionStatus.collectAsStateWithLifecycle()

    val settings = (settingsState as? UiState.Success)?.data ?: DefaultAgencySeedData.defaultSettings
    val services = (servicesState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
        ?: DefaultAgencySeedData.defaultServices
    val statistics = (statsState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
        ?: DefaultAgencySeedData.defaultStatistics
    val metrics = (analyticsState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
        ?: DefaultAgencySeedData.defaultAnalytics
    val projects = (portfolioState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
        ?: DefaultAgencySeedData.defaultPortfolio
    val testimonials = (testimonialsState as? UiState.Success)?.data?.takeIf { it.isNotEmpty() }
        ?: DefaultAgencySeedData.defaultTestimonials
    val inquiries = (inquiriesState as? UiState.Success)?.data ?: emptyList()
    val subscribers = (subscribersState as? UiState.Success)?.data ?: emptyList()

    if (showAdminScreen) {
        AdminDashboardScreen(
            userEmail = userEmail,
            settings = settings,
            services = services,
            statistics = statistics,
            analyticsMetrics = metrics,
            projects = projects,
            testimonials = testimonials,
            inquiries = inquiries,
            subscribers = subscribers,
            isBusy = isBusy,
            actionStatus = actionStatus,
            onClearStatus = viewModel::clearActionStatus,
            onSeedDefaults = viewModel::seedWorkspaceDefaultsIfEmpty,
            onSaveSettings = viewModel::saveSettings,
            onUpsertService = viewModel::upsertService,
            onDeleteService = viewModel::deleteService,
            onUpsertStatistic = viewModel::upsertStatistic,
            onUpsertMetric = viewModel::upsertMetric,
            onUpsertProject = viewModel::upsertProject,
            onDeleteProject = viewModel::deleteProject,
            onUpsertTestimonial = viewModel::upsertTestimonial,
            onDeleteTestimonial = viewModel::deleteTestimonial,
            onUpdateInquiryStatus = viewModel::updateInquiryStatus,
            onDeleteInquiry = viewModel::deleteInquiry,
            onDeleteSubscriber = viewModel::deleteSubscriber,
            onSignOut = onSignOut,
            onBack = { onToggleAdmin(false) },
        )
    } else {
        AgencyShowcaseScreen(
            isSignedIn = true,
            settings = settings,
            services = services,
            statistics = statistics,
            analyticsMetrics = metrics,
            projects = projects,
            testimonials = testimonials,
            isBusy = isBusy,
            onRequestGoogleSignIn = onRequestGoogleSignIn,
            onSubmitInquiry = viewModel::submitContactInquiry,
            onSubscribeNewsletter = viewModel::subscribeNewsletter,
            onOpenAdmin = { onToggleAdmin(true) },
        )
    }
}

@Composable
private fun AgencyShowcaseScreen(
    isSignedIn: Boolean,
    settings: CmsSettings,
    services: List<AgencyService>,
    statistics: List<AgencyStatistic>,
    analyticsMetrics: List<AnalyticsMetric>,
    projects: List<PortfolioProject>,
    testimonials: List<Testimonial>,
    isBusy: Boolean,
    onRequestGoogleSignIn: () -> Unit,
    onSubmitInquiry: (ContactInquiry, () -> Unit, (String) -> Unit) -> Unit,
    onSubscribeNewsletter: (String, () -> Unit, (String) -> Unit) -> Unit,
    onOpenAdmin: () -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showMobileMenu by remember { mutableStateOf(false) }
    var showShowreel by remember { mutableStateOf(false) }
    var showAboutModal by remember { mutableStateOf(false) }
    var selectedService by remember { mutableStateOf<AgencyService?>(null) }
    var selectedProject by remember { mutableStateOf<PortfolioProject?>(null) }
    var legalDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    val scrollToIndex: (Int) -> Unit = { idx ->
        scope.launch { listState.animateScrollToItem(idx) }
    }

    val handleNavTarget: (AgencyNavTarget) -> Unit = { target ->
        when (target) {
            AgencyNavTarget.HOME -> scrollToIndex(0)
            AgencyNavTarget.ABOUT -> scrollToIndex(2)
            AgencyNavTarget.SERVICES -> scrollToIndex(3)
            AgencyNavTarget.CASE_STUDIES -> scrollToIndex(4)
            AgencyNavTarget.PORTFOLIO -> scrollToIndex(5)
            AgencyNavTarget.BLOG -> scrollToIndex(9)
            AgencyNavTarget.CONTACT -> scrollToIndex(8)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        CosmicParticleBackground()

        Column(modifier = Modifier.fillMaxSize()) {
            StickyAgencyHeader(
                settings = settings,
                isSignedIn = isSignedIn,
                onNavClick = handleNavTarget,
                onLetsTalkClick = { scrollToIndex(8) },
                onOpenMenu = { showMobileMenu = true },
                onOpenAdmin = onOpenAdmin,
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "hero") {
                    HeroSection(
                        settings = settings,
                        onGetStartedClick = { scrollToIndex(8) },
                        onWatchShowreelClick = { showShowreel = true },
                    )
                }
                item(key = "stats") {
                    StatisticsSection(statistics = statistics)
                }
                item(key = "about") {
                    AboutUsSection(
                        settings = settings,
                        onLearnMoreClick = { showAboutModal = true },
                    )
                }
                item(key = "services") {
                    ServicesSection(
                        services = services,
                        onServiceSelected = { selectedService = it },
                    )
                }
                item(key = "results") {
                    ResultsAndAnalyticsSection(metrics = analyticsMetrics)
                }
                item(key = "portfolio") {
                    PortfolioSection(
                        projects = projects,
                        onProjectSelected = { selectedProject = it },
                    )
                }
                item(key = "testimonials") {
                    TestimonialsSection(testimonials = testimonials)
                }
                item(key = "cta") {
                    CallToActionBanner(
                        settings = settings,
                        onConsultationClick = { scrollToIndex(8) },
                    )
                }
                item(key = "contact") {
                    ContactSection(
                        services = services,
                        isSignedIn = isSignedIn,
                        isBusy = isBusy,
                        onRequestGoogleSignIn = onRequestGoogleSignIn,
                        onSubmitInquiry = onSubmitInquiry,
                    )
                }
                item(key = "newsletter") {
                    NewsletterSection(
                        isSignedIn = isSignedIn,
                        isBusy = isBusy,
                        onRequestGoogleSignIn = onRequestGoogleSignIn,
                        onSubscribe = onSubscribeNewsletter,
                    )
                }
                item(key = "footer") {
                    Spacer(Modifier.height(12.dp))
                    AgencyFooterSection(
                        settings = settings,
                        services = services,
                        onNavClick = handleNavTarget,
                        onServiceClick = { selectedService = it },
                        onOpenPrivacyPolicy = {
                            legalDialog = Pair(
                                "Privacy Policy",
                                "${settings.companyName} respects your privacy. Contact inquiries and newsletter subscriptions submitted while signed in are stored securely in your scoped Firebase Firestore workspace and used strictly to respond to your marketing inquiry.",
                            )
                        },
                        onOpenTerms = {
                            legalDialog = Pair(
                                "Terms & Conditions",
                                "Sample benchmarks, demo metrics, and sample case studies displayed in ${settings.companyName} are illustrative placeholders until live verified client performance data is entered via the Admin CMS.",
                            )
                        },
                    )
                }
            }
        }
    }

    if (showMobileMenu) {
        MobileNavDrawerSheet(
            settings = settings,
            onDismiss = { showMobileMenu = false },
            onNavSelected = handleNavTarget,
            onLetsTalk = { scrollToIndex(8) },
            onOpenAdmin = onOpenAdmin,
        )
    }

    if (showShowreel) {
        ShowreelModalDialog(
            settings = settings,
            onDismiss = { showShowreel = false },
            onStartProject = { scrollToIndex(8) },
        )
    }

    if (showAboutModal) {
        AboutAgencyModalDialog(
            settings = settings,
            onDismiss = { showAboutModal = false },
            onContactClick = { scrollToIndex(8) },
        )
    }

    selectedService?.let { svc ->
        ServiceDetailModalDialog(
            service = svc,
            onDismiss = { selectedService = null },
            onRequestService = { scrollToIndex(8) },
        )
    }

    selectedProject?.let { proj ->
        PortfolioProjectModalDialog(
            project = proj,
            onDismiss = { selectedProject = null },
            onStartSimilar = { scrollToIndex(8) },
        )
    }

    legalDialog?.let { (title, body) ->
        LegalDocumentDialog(
            title = title,
            body = body,
            onDismiss = { legalDialog = null },
        )
    }
}
