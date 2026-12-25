package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CmsSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyName: String = "AZ Digital Marketing Solutions",
    val logoMark: String = "AZ",
    val logoImageUri: String = "",
    val heroTagline: String = "Strategies. Creativity. Results.",
    val heroDescription: String = "We help brands grow online with powerful marketing strategies, creative content and data-driven solutions that deliver real results.",
    val aboutHeading: String = "We Build Brands That People Love.",
    val aboutDescription: String = "AZ Digital Marketing Solutions fuses futuristic brand storytelling with precision performance engineering. From organic search dominance to high-velocity paid media ecosystems, our strategists craft campaigns built for measurable expansion.",
    val aboutImageUri: String = "",
    val ctaHeading: String = "Ready to Grow Your Brand?",
    val ctaSubtitle: String = "Let's build your digital success story together.",
    val contactEmail: String = "hello@azdigital-solutions.example",
    val contactPhone: String = "+1 (555) 019-4820",
    val contactAddress: String = "400 Cosmic Plaza, Suite 900, Austin, TX (Editable Placeholder)",
    val socialInstagram: String = "https://instagram.com/azdigitalsolutions",
    val socialLinkedIn: String = "https://linkedin.com/company/az-digital-solutions",
    val socialX: String = "https://x.com/azdigitalmktg",
    val socialYoutube: String = "https://youtube.com/@azdigitalsolutions",
    val seoTitle: String = "AZ Digital Marketing Solutions | Futuristic Growth Agency",
    val seoDescription: String = "Full-service digital marketing agency specializing in SEO, Social Media, Paid Ads, Content Storytelling, and Email Automation.",
    val seoKeywords: String = "digital marketing agency, SEO optimization, paid ads, social media growth, content marketing",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AgencyService(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val detailedOverview: String = "",
    val iconKey: String = "seo",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AgencyStatistic(
    @DocumentId val id: String = "",
    val userId: String = "",
    val valueNumber: Long = 0L,
    val suffix: String = "+",
    val label: String = "",
    val iconKey: String = "projects",
    val sampleData: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AnalyticsMetric(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val percentValue: Long = 0L,
    val caption: String = "",
    val sampleData: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PortfolioProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Business Growth",
    val description: String = "",
    val clientResult: String = "",
    val imageUri: String = "",
    val sampleData: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Testimonial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val companyName: String = "",
    val rating: Long = 5L,
    val feedback: String = "",
    val avatarUri: String = "",
    val demoReview: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class InquiryStatus(val raw: String) {
    NEW("new"),
    REVIEWED("reviewed"),
    ARCHIVED("archived");

    companion object {
        fun fromRaw(raw: String): InquiryStatus =
            entries.firstOrNull { it.raw == raw } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class ContactInquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val companyName: String = "",
    val requiredService: String = "",
    val projectBudget: String = "",
    val message: String = "",
    val status: String = InquiryStatus.NEW.raw,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NewsletterSubscriber(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val subscribed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
