package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MembershipStatus(val label: String) {
    FREE("Free Account"),
    TRIAL_ACTIVE("1-Month Free Trial Active"),
    PAYMENT_ENQUIRY_SENT("Payment Enquiry Sent (Unverified)");

    companion object {
        fun fromRaw(raw: String?): MembershipStatus =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class MediaType(val label: String) {
    TV("Viki's TV"),
    MUSIC("Music Lounge"),
    RADIO("Radio"),
    MOVIE("Movies & Videos"),
    NEWS("Abia News"),
    SERVICE("Marketplace");

    companion object {
        fun fromRaw(raw: String?): MediaType =
            entries.firstOrNull { it.name == raw } ?: TV
    }
}

enum class EnquiryCategory(val label: String) {
    MEMBERSHIP_PAYMENT("Membership Payment Enquiry"),
    ADVERTISING("Advert & Sponsorship"),
    EVENT_COVERAGE("Event Coverage & Filming"),
    JINGLES_AUDIO("Radio & TV Jingles"),
    DIGITAL_PR("Digital PR & Press Release"),
    MARKETPLACE_LISTING("Marketplace Listing");

    companion object {
        fun fromRaw(raw: String?): EnquiryCategory =
            entries.firstOrNull { it.name == raw } ?: ADVERTISING
    }
}

enum class NotificationCategory(val label: String) {
    NEWS("Newsroom"),
    TV("TV"),
    RADIO("Radio & Music"),
    MEMBERSHIP("Membership"),
    MARKETPLACE("Marketplace"),
    SYSTEM("System");

    companion object {
        fun fromRaw(raw: String?): NotificationCategory =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val membershipStatus: String = MembershipStatus.FREE.name,
    val trialStartedAt: Timestamp? = null,
    val prefTvAlerts: Boolean = true,
    val prefNewsAlerts: Boolean = true,
    val prefRadioAlerts: Boolean = true,
    val prefMembershipAlerts: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val mediaType: String = MediaType.TV.name,
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceEnquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = EnquiryCategory.ADVERTISING.name,
    val title: String = "",
    val details: String = "",
    val contactPhone: String? = null,
    val status: String = "SUBMITTED_PENDING_REVIEW",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.SYSTEM.name,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MediaChannelItem(
    val id: String,
    val type: MediaType,
    val title: String,
    val subtitle: String,
    val scheduleOrTag: String,
    val category: String,
    val streamUrl: String? = null // Always null until verified legal stream is configured
)

data class MarketplaceOffering(
    val id: String,
    val category: EnquiryCategory,
    val title: String,
    val description: String,
    val priceNote: String,
    val turnaround: String
)

data class NewsroomArticle(
    val id: String,
    val title: String,
    val summary: String,
    val category: String,
    val sourceUrl: String
)

sealed interface NewsroomFeedState {
    data object Loading : NewsroomFeedState
    data class Loaded(
        val siteReachable: Boolean,
        val endpointNote: String,
        val articles: List<NewsroomArticle>
    ) : NewsroomFeedState
    data class Error(val message: String) : NewsroomFeedState
}

data class ConfigCheckItem(
    val title: String,
    val statusLabel: String,
    val isConfigured: Boolean,
    val detail: String
)
