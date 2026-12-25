package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AgencyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private inline fun <T> Flow<T>.logAndRethrowFirestore(
        uid: String,
        operationType: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeCmsSettings(uid: String): Flow<CmsSettings?> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val docRef = userDoc(uid).collection("cms_settings").document("main")
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(CmsSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrowFirestore(uid, OperationType.GET, docRef.path)
        )
    }

    fun observeServices(uid: String): Flow<List<AgencyService>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("services")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(AgencyService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observeStatistics(uid: String): Flow<List<AgencyStatistic>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("statistics")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(AgencyStatistic::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observeAnalyticsMetrics(uid: String): Flow<List<AnalyticsMetric>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("analytics_metrics")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(AnalyticsMetric::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observePortfolio(uid: String): Flow<List<PortfolioProject>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("portfolio_projects")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(PortfolioProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observeTestimonials(uid: String): Flow<List<Testimonial>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("testimonials")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(Testimonial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observeContactInquiries(uid: String): Flow<List<ContactInquiry>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("contact_inquiries")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(ContactInquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    fun observeNewsletterSubscribers(uid: String): Flow<List<NewsletterSubscriber>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Session mismatch" }
        val col = userDoc(uid).collection("newsletter_subscribers")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(NewsletterSubscriber::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, col.path)
        )
    }

    suspend fun saveCmsSettings(settings: CmsSettings): Result<Unit> {
        val uidOrNull = auth.currentUser?.uid
        val path = "users/${uidOrNull ?: "unauthenticated"}/cms_settings/main"
        return try {
            val uid = requireUserId()
            require(settings.companyName.trim().length in 1..80) { "Company name must be 1–80 characters." }
            require(settings.logoMark.trim().length in 1..16) { "Logo mark must be 1–16 characters." }
            val docRef = userDoc(uid).collection("cms_settings").document("main")
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "companyName" to settings.companyName.trim().take(80),
                        "logoMark" to settings.logoMark.trim().take(16),
                        "logoImageUri" to settings.logoImageUri.take(500),
                        "heroTagline" to settings.heroTagline.trim().take(120),
                        "heroDescription" to settings.heroDescription.trim().take(500),
                        "aboutHeading" to settings.aboutHeading.trim().take(120),
                        "aboutDescription" to settings.aboutDescription.trim().take(800),
                        "aboutImageUri" to settings.aboutImageUri.take(500),
                        "ctaHeading" to settings.ctaHeading.trim().take(120),
                        "ctaSubtitle" to settings.ctaSubtitle.trim().take(200),
                        "contactEmail" to settings.contactEmail.trim().take(150),
                        "contactPhone" to settings.contactPhone.trim().take(40),
                        "contactAddress" to settings.contactAddress.trim().take(200),
                        "socialInstagram" to settings.socialInstagram.trim().take(200),
                        "socialLinkedIn" to settings.socialLinkedIn.trim().take(200),
                        "socialX" to settings.socialX.trim().take(200),
                        "socialYoutube" to settings.socialYoutube.trim().take(200),
                        "seoTitle" to settings.seoTitle.trim().take(120),
                        "seoDescription" to settings.seoDescription.trim().take(300),
                        "seoKeywords" to settings.seoKeywords.trim().take(300),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "companyName" to settings.companyName.trim().take(80),
                        "logoMark" to settings.logoMark.trim().take(16),
                        "logoImageUri" to settings.logoImageUri.take(500),
                        "heroTagline" to settings.heroTagline.trim().take(120),
                        "heroDescription" to settings.heroDescription.trim().take(500),
                        "aboutHeading" to settings.aboutHeading.trim().take(120),
                        "aboutDescription" to settings.aboutDescription.trim().take(800),
                        "aboutImageUri" to settings.aboutImageUri.take(500),
                        "ctaHeading" to settings.ctaHeading.trim().take(120),
                        "ctaSubtitle" to settings.ctaSubtitle.trim().take(200),
                        "contactEmail" to settings.contactEmail.trim().take(150),
                        "contactPhone" to settings.contactPhone.trim().take(40),
                        "contactAddress" to settings.contactAddress.trim().take(200),
                        "socialInstagram" to settings.socialInstagram.trim().take(200),
                        "socialLinkedIn" to settings.socialLinkedIn.trim().take(200),
                        "socialX" to settings.socialX.trim().take(200),
                        "socialYoutube" to settings.socialYoutube.trim().take(200),
                        "seoTitle" to settings.seoTitle.trim().take(120),
                        "seoDescription" to settings.seoDescription.trim().take(300),
                        "seoKeywords" to settings.seoKeywords.trim().take(300),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertService(service: AgencyService): Result<Unit> {
        val uidOrNull = auth.currentUser?.uid
        val docId = service.id.ifBlank { db.collection("tmp").document().id }
        val path = "users/${uidOrNull ?: "unauthenticated"}/services/$docId"
        return try {
            val uid = requireUserId()
            require(service.title.trim().length in 1..80) { "Service title must be 1–80 characters." }
            require(service.description.trim().length in 1..400) { "Service description must be 1–400 characters." }
            val docRef = userDoc(uid).collection("services").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to service.title.trim().take(80),
                        "description" to service.description.trim().take(400),
                        "detailedOverview" to service.detailedOverview.trim().take(1000),
                        "iconKey" to service.iconKey.ifBlank { "seo" }.take(40),
                        "sortOrder" to service.sortOrder.coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to service.title.trim().take(80),
                        "description" to service.description.trim().take(400),
                        "detailedOverview" to service.detailedOverview.trim().take(1000),
                        "iconKey" to service.iconKey.ifBlank { "seo" }.take(40),
                        "sortOrder" to service.sortOrder.coerceIn(0L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteService(serviceId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/services/$serviceId"
        return try {
            val uid = requireUserId()
            require(serviceId.isNotBlank()) { "Service ID cannot be blank." }
            userDoc(uid).collection("services").document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStatistic(stat: AgencyStatistic): Result<Unit> {
        val docId = stat.id.ifBlank { db.collection("tmp").document().id }
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/statistics/$docId"
        return try {
            val uid = requireUserId()
            require(stat.label.trim().length in 1..80) { "Statistic label must be 1–80 characters." }
            val docRef = userDoc(uid).collection("statistics").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "valueNumber" to stat.valueNumber.coerceIn(0L, 10_000_000L),
                        "suffix" to stat.suffix.trim().take(10),
                        "label" to stat.label.trim().take(80),
                        "iconKey" to stat.iconKey.ifBlank { "projects" }.take(40),
                        "sampleData" to stat.sampleData,
                        "sortOrder" to stat.sortOrder.coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "valueNumber" to stat.valueNumber.coerceIn(0L, 10_000_000L),
                        "suffix" to stat.suffix.trim().take(10),
                        "label" to stat.label.trim().take(80),
                        "iconKey" to stat.iconKey.ifBlank { "projects" }.take(40),
                        "sampleData" to stat.sampleData,
                        "sortOrder" to stat.sortOrder.coerceIn(0L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAnalyticsMetric(metric: AnalyticsMetric): Result<Unit> {
        val docId = metric.id.ifBlank { db.collection("tmp").document().id }
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analytics_metrics/$docId"
        return try {
            val uid = requireUserId()
            require(metric.label.trim().length in 1..80) { "Metric label must be 1–80 characters." }
            val docRef = userDoc(uid).collection("analytics_metrics").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "label" to metric.label.trim().take(80),
                        "percentValue" to metric.percentValue.coerceIn(0L, 10_000L),
                        "caption" to metric.caption.trim().take(160),
                        "sampleData" to metric.sampleData,
                        "sortOrder" to metric.sortOrder.coerceIn(0L, 1000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "label" to metric.label.trim().take(80),
                        "percentValue" to metric.percentValue.coerceIn(0L, 10_000L),
                        "caption" to metric.caption.trim().take(160),
                        "sampleData" to metric.sampleData,
                        "sortOrder" to metric.sortOrder.coerceIn(0L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertPortfolioProject(project: PortfolioProject): Result<Unit> {
        val docId = project.id.ifBlank { db.collection("tmp").document().id }
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/portfolio_projects/$docId"
        return try {
            val uid = requireUserId()
            require(project.title.trim().length in 1..100) { "Project title must be 1–100 characters." }
            require(project.description.trim().length in 1..500) { "Description must be 1–500 characters." }
            val docRef = userDoc(uid).collection("portfolio_projects").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to project.title.trim().take(100),
                        "category" to project.category.trim().ifBlank { "Business Growth" }.take(60),
                        "description" to project.description.trim().take(500),
                        "clientResult" to project.clientResult.trim().take(160),
                        "imageUri" to project.imageUri.take(500),
                        "sampleData" to project.sampleData,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to project.title.trim().take(100),
                        "category" to project.category.trim().ifBlank { "Business Growth" }.take(60),
                        "description" to project.description.trim().take(500),
                        "clientResult" to project.clientResult.trim().take(160),
                        "imageUri" to project.imageUri.take(500),
                        "sampleData" to project.sampleData,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePortfolioProject(projectId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/portfolio_projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID cannot be blank." }
            userDoc(uid).collection("portfolio_projects").document(projectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTestimonial(testimonial: Testimonial): Result<Unit> {
        val docId = testimonial.id.ifBlank { db.collection("tmp").document().id }
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testimonials/$docId"
        return try {
            val uid = requireUserId()
            require(testimonial.customerName.trim().length in 1..80) { "Customer name must be 1–80 characters." }
            require(testimonial.companyName.trim().length in 1..80) { "Company name must be 1–80 characters." }
            require(testimonial.feedback.trim().length in 1..500) { "Feedback must be 1–500 characters." }
            val docRef = userDoc(uid).collection("testimonials").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "customerName" to testimonial.customerName.trim().take(80),
                        "companyName" to testimonial.companyName.trim().take(80),
                        "rating" to testimonial.rating.coerceIn(1L, 5L),
                        "feedback" to testimonial.feedback.trim().take(500),
                        "avatarUri" to testimonial.avatarUri.take(500),
                        "demoReview" to testimonial.demoReview,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "customerName" to testimonial.customerName.trim().take(80),
                        "companyName" to testimonial.companyName.trim().take(80),
                        "rating" to testimonial.rating.coerceIn(1L, 5L),
                        "feedback" to testimonial.feedback.trim().take(500),
                        "avatarUri" to testimonial.avatarUri.take(500),
                        "demoReview" to testimonial.demoReview,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTestimonial(testimonialId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testimonials/$testimonialId"
        return try {
            val uid = requireUserId()
            require(testimonialId.isNotBlank()) { "Testimonial ID cannot be blank." }
            userDoc(uid).collection("testimonials").document(testimonialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitContactInquiry(inquiry: ContactInquiry): Result<Unit> {
        val docRef = auth.currentUser?.uid?.let { userDoc(it).collection("contact_inquiries").document() }
        val path = docRef?.path ?: "users/unauthenticated/contact_inquiries"
        return try {
            val uid = requireUserId()
            require(inquiry.fullName.trim().length in 2..100) { "Full name must be at least 2 characters." }
            require(inquiry.email.trim().length in 5..150) { "Please enter a valid email address." }
            require(inquiry.phone.trim().length in 5..40) { "Please enter a valid phone number." }
            require(inquiry.companyName.trim().length in 1..100) { "Company name is required." }
            require(inquiry.requiredService.trim().length in 1..80) { "Please select a service." }
            require(inquiry.projectBudget.trim().length in 1..60) { "Please select a project budget." }
            require(inquiry.message.trim().length in 5..1500) { "Message must be at least 5 characters." }

            val target = userDoc(uid).collection("contact_inquiries").document()
            target.set(
                mapOf(
                    "userId" to uid,
                    "fullName" to inquiry.fullName.trim().take(100),
                    "email" to inquiry.email.trim().take(150),
                    "phone" to inquiry.phone.trim().take(40),
                    "companyName" to inquiry.companyName.trim().take(100),
                    "requiredService" to inquiry.requiredService.trim().take(80),
                    "projectBudget" to inquiry.projectBudget.trim().take(60),
                    "message" to inquiry.message.trim().take(1500),
                    "status" to InquiryStatus.NEW.raw,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInquiryStatus(inquiryId: String, status: InquiryStatus): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contact_inquiries/$inquiryId"
        return try {
            val uid = requireUserId()
            require(inquiryId.isNotBlank()) { "Inquiry ID cannot be blank." }
            userDoc(uid).collection("contact_inquiries").document(inquiryId).update(
                mapOf(
                    "status" to status.raw,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteContactInquiry(inquiryId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/contact_inquiries/$inquiryId"
        return try {
            val uid = requireUserId()
            require(inquiryId.isNotBlank()) { "Inquiry ID cannot be blank." }
            userDoc(uid).collection("contact_inquiries").document(inquiryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun subscribeNewsletter(email: String): Result<Unit> {
        val trimmed = email.trim().lowercase()
        val safeDocId = trimmed.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/newsletter_subscribers/$safeDocId"
        return try {
            val uid = requireUserId()
            require(trimmed.length in 5..150 && trimmed.contains("@") && trimmed.contains(".")) {
                "Please enter a valid email address."
            }
            require(safeDocId.isNotBlank()) { "Invalid subscriber email." }
            val docRef = userDoc(uid).collection("newsletter_subscribers").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "email" to trimmed,
                        "subscribed" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to trimmed,
                        "subscribed" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNewsletterSubscriber(subscriberId: String): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/newsletter_subscribers/$subscriberId"
        return try {
            val uid = requireUserId()
            require(subscriberId.isNotBlank()) { "Subscriber ID cannot be blank." }
            userDoc(uid).collection("newsletter_subscribers").document(subscriberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
