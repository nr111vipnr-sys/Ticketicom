package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AgencyViewModel(
    private val repository: AgencyRepository,
    private val currentUserId: String,
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error in AgencyViewModel", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val settingsState: StateFlow<UiState<CmsSettings?>> =
        repository.observeCmsSettings(currentUserId).toUiStateFlow()

    val servicesState: StateFlow<UiState<List<AgencyService>>> =
        repository.observeServices(currentUserId).toUiStateFlow()

    val statisticsState: StateFlow<UiState<List<AgencyStatistic>>> =
        repository.observeStatistics(currentUserId).toUiStateFlow()

    val analyticsState: StateFlow<UiState<List<AnalyticsMetric>>> =
        repository.observeAnalyticsMetrics(currentUserId).toUiStateFlow()

    val portfolioState: StateFlow<UiState<List<PortfolioProject>>> =
        repository.observePortfolio(currentUserId).toUiStateFlow()

    val testimonialsState: StateFlow<UiState<List<Testimonial>>> =
        repository.observeTestimonials(currentUserId).toUiStateFlow()

    val inquiriesState: StateFlow<UiState<List<ContactInquiry>>> =
        repository.observeContactInquiries(currentUserId).toUiStateFlow()

    val subscribersState: StateFlow<UiState<List<NewsletterSubscriber>>> =
        repository.observeNewsletterSubscribers(currentUserId).toUiStateFlow()

    private val _actionStatus = MutableStateFlow<ActionFeedback?>(null)
    val actionStatus: StateFlow<ActionFeedback?> = _actionStatus.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearActionStatus() {
        _actionStatus.value = null
    }

    fun seedWorkspaceDefaultsIfEmpty() {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val results = mutableListOf<Result<Unit>>()
                results += repository.saveCmsSettings(DefaultAgencySeedData.defaultSettings)
                DefaultAgencySeedData.defaultServices.forEach { results += repository.upsertService(it) }
                DefaultAgencySeedData.defaultStatistics.forEach { results += repository.upsertStatistic(it) }
                DefaultAgencySeedData.defaultAnalytics.forEach { results += repository.upsertAnalyticsMetric(it) }
                DefaultAgencySeedData.defaultPortfolio.forEach { results += repository.upsertPortfolioProject(it) }
                DefaultAgencySeedData.defaultTestimonials.forEach { results += repository.upsertTestimonial(it) }
                val firstErr = results.firstOrNull { it.isFailure }?.exceptionOrNull()
                _actionStatus.value = if (firstErr == null) {
                    ActionFeedback(true, "Cloud CMS initialized with editable agency sections.")
                } else {
                    ActionFeedback(false, firstErr.localizedMessage ?: "Failed to initialize cloud CMS.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun saveSettings(settings: CmsSettings) {
        launchMutation("Brand & CMS settings saved to Firestore.") {
            repository.saveCmsSettings(settings)
        }
    }

    fun upsertService(service: AgencyService) {
        launchMutation("Service saved.") {
            repository.upsertService(service)
        }
    }

    fun deleteService(serviceId: String) {
        launchMutation("Service removed.") {
            repository.deleteService(serviceId)
        }
    }

    fun upsertStatistic(stat: AgencyStatistic) {
        launchMutation("Statistic updated.") {
            repository.upsertStatistic(stat)
        }
    }

    fun upsertMetric(metric: AnalyticsMetric) {
        launchMutation("Analytics metric updated.") {
            repository.upsertAnalyticsMetric(metric)
        }
    }

    fun upsertProject(project: PortfolioProject) {
        launchMutation("Portfolio project saved.") {
            repository.upsertPortfolioProject(project)
        }
    }

    fun deleteProject(projectId: String) {
        launchMutation("Portfolio project deleted.") {
            repository.deletePortfolioProject(projectId)
        }
    }

    fun upsertTestimonial(testimonial: Testimonial) {
        launchMutation("Testimonial saved.") {
            repository.upsertTestimonial(testimonial)
        }
    }

    fun deleteTestimonial(testimonialId: String) {
        launchMutation("Testimonial deleted.") {
            repository.deleteTestimonial(testimonialId)
        }
    }

    fun submitContactInquiry(
        inquiry: ContactInquiry,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.submitContactInquiry(inquiry)
                if (res.isSuccess) {
                    onSuccess()
                } else {
                    onError(res.exceptionOrNull()?.localizedMessage ?: "Submission failed.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateInquiryStatus(inquiryId: String, status: InquiryStatus) {
        launchMutation("Inquiry marked as ${status.raw}.") {
            repository.updateInquiryStatus(inquiryId, status)
        }
    }

    fun deleteInquiry(inquiryId: String) {
        launchMutation("Inquiry deleted.") {
            repository.deleteContactInquiry(inquiryId)
        }
    }

    fun subscribeNewsletter(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.subscribeNewsletter(email)
                if (res.isSuccess) {
                    onSuccess()
                } else {
                    onError(res.exceptionOrNull()?.localizedMessage ?: "Subscription failed.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun deleteSubscriber(subscriberId: String) {
        launchMutation("Subscriber removed.") {
            repository.deleteNewsletterSubscriber(subscriberId)
        }
    }

    private fun launchMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val result = block()
                _actionStatus.value = if (result.isSuccess) {
                    ActionFeedback(true, successMessage)
                } else {
                    ActionFeedback(
                        false,
                        result.exceptionOrNull()?.localizedMessage ?: "Operation failed."
                    )
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    private companion object {
        const val TAG = "AgencyVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

data class ActionFeedback(
    val isSuccess: Boolean,
    val message: String,
)
