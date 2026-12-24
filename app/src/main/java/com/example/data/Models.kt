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
    val streamUrl: String? = null,
    val imageResId: Int? = null,
    val imageUrl: String? = null,
    val imageIsLogo: Boolean = false,
    val durationOrSlot: String? = null,
    val badge: String? = null,
    val youtubeVideoId: String? = null,
    val youtubeChannelUrl: String? = null
)

data class TvScheduleItem(
    val id: String,
    val timeSlot: String,
    val title: String,
    val desk: String,
    val summary: String,
    val imageResId: Int
)

data class SongUpdateItem(
    val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val duration: String,
    val releaseLabel: String,
    val mood: String,
    val imageResId: Int,
    val imageUrl: String? = null,
    val audioUrl: String? = null,
    val youtubeVideoId: String? = null
)

data class MarketplaceOffering(
    val id: String,
    val category: EnquiryCategory,
    val title: String,
    val description: String,
    val priceNote: String,
    val turnaround: String,
    val imageResId: Int? = null,
    val badge: String? = null
)

data class MarketplaceSpotlight(
    val id: String,
    val title: String,
    val location: String,
    val categoryLabel: String,
    val summary: String,
    val imageResId: Int,
    val enquiryCategory: EnquiryCategory
)

data class HomeUpdateItem(
    val id: String,
    val sectionLabel: String,
    val title: String,
    val summary: String,
    val imageResId: Int,
    val imageUrl: String? = null,
    val imageIsLogo: Boolean = false,
    val dateLabel: String,
    val targetSection: String
)

data class NewsroomArticle(
    val id: String,
    val title: String,
    val summary: String,
    val fullBody: String = "",
    val category: String,
    val sourceName: String = "",
    val sourceUrl: String,
    val imageResId: Int? = null,
    val imageUrl: String? = null,
    val imageIsLogo: Boolean = false,
    val publishedLabel: String = "",
    val publishedEpochMs: Long = 0L,
    val readTime: String = "",
    val isEditorialPreview: Boolean = false,
    val isLiveFetched: Boolean = false
)

sealed interface NewsroomFeedState {
    data object Loading : NewsroomFeedState
    data class Loaded(
        val siteReachable: Boolean,
        val endpointNote: String,
        val articles: List<NewsroomArticle>,
        val lastUpdatedMs: Long = 0L,
        val isRefreshing: Boolean = false
    ) : NewsroomFeedState
    data class Error(
        val message: String,
        val cachedArticles: List<NewsroomArticle> = emptyList(),
        val lastUpdatedMs: Long = 0L
    ) : NewsroomFeedState
}

enum class AudioSource(val label: String) {
    PRIMARY("Primary Player"),
    SPOTIFY_FALLBACK("Spotify Fallback")
}

enum class MatchStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    FINISHED("Finished")
}

data class SportyMatchItem(
    val id: String,
    val leagueCode: String,
    val leagueName: String,
    val homeTeam: String,
    val homeAbbr: String,
    val homeScore: String,
    val homeLogoUrl: String? = null,
    val awayTeam: String,
    val awayAbbr: String,
    val awayScore: String,
    val awayLogoUrl: String? = null,
    val kickoffUtcMs: Long,
    val status: MatchStatus,
    val statusDetail: String,
    val displayClock: String = "",
    val venue: String = "",
    val isSportyTvLeague: Boolean = false,
    val streamUrl: String? = null,
    val youtubeVideoId: String? = null
)

sealed interface SportyScheduleState {
    data object Loading : SportyScheduleState
    data class Loaded(
        val matches: List<SportyMatchItem>,
        val lastUpdatedMs: Long = 0L,
        val isRefreshing: Boolean = false,
        val note: String = ""
    ) : SportyScheduleState
    data class Error(
        val message: String,
        val cachedMatches: List<SportyMatchItem> = emptyList(),
        val lastUpdatedMs: Long = 0L
    ) : SportyScheduleState
}

sealed interface VideoSource {
    data class DirectStream(
        val url: String,
        val title: String,
        val subtitle: String = "",
        val isLive: Boolean = false
    ) : VideoSource

    data class YouTube(
        val videoId: String,
        val title: String,
        val subtitle: String = "",
        val isLive: Boolean = false
    ) : VideoSource

    data class WebEmbed(
        val embedUrl: String,
        val title: String,
        val subtitle: String = "",
        val isLive: Boolean = false
    ) : VideoSource
}

enum class PartnerStore(
    val displayName: String,
    val baseUrl: String,
    val whatsappDigits: String,
    val tagline: String
) {
    UGOJULI(
        displayName = "UgoJuli Shoe Hub",
        baseUrl = "https://ugojuli-shoe-hub.pages.dev",
        whatsappDigits = "2347016187476",
        tagline = "Sneakers, heels, flats, boots, kids & formal footwear"
    ),
    JANEY_ROYAL(
        displayName = "Janey Royal Collections",
        baseUrl = "https://janey-royal-collections.pages.dev",
        whatsappDigits = "2348031699718",
        tagline = "Phones, laptops, gadgets, bags, watches, clothing & jewelry"
    )
}

data class MarketplaceProduct(
    val id: String,
    val store: PartnerStore,
    val name: String,
    val category: String,
    val priceNgn: Long,
    val imageUrl: String,
    val sizes: List<Int> = emptyList(),
    val storeUrl: String = store.baseUrl
)

sealed interface PartnerMarketplaceState {
    data object Loading : PartnerMarketplaceState
    data class Loaded(
        val products: List<MarketplaceProduct>,
        val lastUpdatedMs: Long = 0L,
        val isRefreshing: Boolean = false,
        val note: String = ""
    ) : PartnerMarketplaceState
    data class Error(
        val message: String,
        val cachedProducts: List<MarketplaceProduct> = emptyList(),
        val lastUpdatedMs: Long = 0L
    ) : PartnerMarketplaceState
}

data class ConfigCheckItem(
    val title: String,
    val statusLabel: String,
    val isConfigured: Boolean,
    val detail: String
)
