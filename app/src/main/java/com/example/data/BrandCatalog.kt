package com.example.data

object BrandCatalog {
    const val BRAND_NAME = "Viki’s Media House"
    const val SLOGAN = "Inform. Educate. Entertain."
    const val LOGO_URL = "https://vikis-media-house-2cf.pages.dev/brand/vikis-emblem-clean.png"
    const val PUBLIC_SITE_URL = "https://vikis-media-house-2cf.pages.dev"
    const val WHATSAPP_BASE = "https://wa.me/2349017134610"
    const val MEMBERSHIP_PRICE_NGN = 2000

    val tvChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem(
            id = "tv_flagship",
            type = MediaType.TV,
            title = "Viki’s TV Flagship",
            subtitle = "Prime news bulletins, civic dialogues, and southeastern Nigeria culture.",
            scheduleOrTag = "Flagship Desk",
            category = "General",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "tv_abia_newsdesk",
            type = MediaType.TV,
            title = "Abia State Newsdesk",
            subtitle = "Regional briefings from Umuahia, Aba, Ohafia, and across all 17 LGAs.",
            scheduleOrTag = "Newsroom Live Slot",
            category = "News",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "tv_heritage_arts",
            type = MediaType.TV,
            title = "Heritage & Culture TV",
            subtitle = "Igbo storytelling, craft showcases, documentaries, and community festivals.",
            scheduleOrTag = "Culture",
            category = "Culture",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "tv_youth_forum",
            type = MediaType.TV,
            title = "Civic & Youth Forum",
            subtitle = "Entrepreneurship roundtables, campus spotlights, and technology talks.",
            scheduleOrTag = "Education",
            category = "Education",
            streamUrl = null
        )
    )

    val musicChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem(
            id = "music_afrobeats",
            type = MediaType.MUSIC,
            title = "Afrobeats Heritage Lounge",
            subtitle = "Contemporary Nigerian rhythms curated for uninterrupted focus and leisure.",
            scheduleOrTag = "Afrobeats",
            category = "Afrobeats",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "music_highlife",
            type = MediaType.MUSIC,
            title = "Highlife Classics",
            subtitle = "Timeless brass, palm-wine grooves, and golden Eastern Nigerian evergreens.",
            scheduleOrTag = "Highlife",
            category = "Highlife",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "music_gospel",
            type = MediaType.MUSIC,
            title = "Sunday Gospel & Praise",
            subtitle = "Uplifting choral worship, acoustic praise, and reflective morning hymns.",
            scheduleOrTag = "Gospel",
            category = "Gospel",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "music_acoustic",
            type = MediaType.MUSIC,
            title = "Midnight Acoustic & Jazz",
            subtitle = "Warm studio sessions, soul instrumentals, and quiet evening listening.",
            scheduleOrTag = "Acoustic",
            category = "Jazz",
            streamUrl = null
        )
    )

    val radioStations: List<MediaChannelItem> = listOf(
        MediaChannelItem(
            id = "radio_flagship",
            type = MediaType.RADIO,
            title = "Viki’s Radio Flagship",
            subtitle = "Morning briefing, live commentary, listener shout-outs, and curated sound.",
            scheduleOrTag = "Live Format",
            category = "Talk & News",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "radio_abia_voice",
            type = MediaType.RADIO,
            title = "Abia Business & Market Pulse",
            subtitle = "Trade news from Ariaria, commerce interviews, and SME spotlights.",
            scheduleOrTag = "Business",
            category = "Business",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "radio_evening_talk",
            type = MediaType.RADIO,
            title = "Evening Stories & Civic Talk",
            subtitle = "Long-form interviews, literature readings, and diaspora conversations.",
            scheduleOrTag = "Evening",
            category = "Culture",
            streamUrl = null
        )
    )

    val moviesAndVideos: List<MediaChannelItem> = listOf(
        MediaChannelItem(
            id = "movie_made_in_aba",
            type = MediaType.MOVIE,
            title = "Made in Aba: Craft & Vision",
            subtitle = "Feature documentary slot highlighting artisans, leatherworkers, and designers.",
            scheduleOrTag = "Documentary",
            category = "Documentary",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "movie_civic_voices",
            type = MediaType.MOVIE,
            title = "Voices of the Hills",
            subtitle = "Editorial portrait series on educators, farmers, and community leaders.",
            scheduleOrTag = "Series",
            category = "Documentary",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "movie_cinema_shorts",
            type = MediaType.MOVIE,
            title = "Eastern Short Film Showcase",
            subtitle = "Licensed independent shorts celebrating emerging regional filmmakers.",
            scheduleOrTag = "Short Film",
            category = "Drama",
            streamUrl = null
        ),
        MediaChannelItem(
            id = "movie_studio_sessions",
            type = MediaType.MOVIE,
            title = "Viki’s Studio Live Sessions",
            subtitle = "Recorded live acoustic performances and director Q&A panels.",
            scheduleOrTag = "Performance",
            category = "Music Video",
            streamUrl = null
        )
    )

    val marketplaceOfferings: List<MarketplaceOffering> = listOf(
        MarketplaceOffering(
            id = "svc_advertising",
            category = EnquiryCategory.ADVERTISING,
            title = "Broadcast & Digital Sponsorships",
            description = "Feature your brand across Viki’s TV segments, Radio slots, and Abia State News banners.",
            priceNote = "Custom campaign quote via WhatsApp",
            turnaround = "24–48 hr onboarding"
        ),
        MarketplaceOffering(
            id = "svc_event_coverage",
            category = EnquiryCategory.EVENT_COVERAGE,
            title = "Event Coverage & Video Production",
            description = "Multi-camera filming, highlights editing, and press distribution for summits and celebrations.",
            priceNote = "Request package rate",
            turnaround = "Booking required"
        ),
        MarketplaceOffering(
            id = "svc_jingles",
            category = EnquiryCategory.JINGLES_AUDIO,
            title = "Radio & TV Jingle Production",
            description = "Scriptwriting, voice-over recording, and mastered commercial jingles tailored for regional audiences.",
            priceNote = "Quote by duration",
            turnaround = "3–5 business days"
        ),
        MarketplaceOffering(
            id = "svc_digital_pr",
            category = EnquiryCategory.DIGITAL_PR,
            title = "Editorial PR & Press Releases",
            description = "Structured public announcements, founder profiles, and verified press desk publication.",
            priceNote = "Per-release pricing",
            turnaround = "48 hr editorial review"
        ),
        MarketplaceOffering(
            id = "svc_marketplace",
            category = EnquiryCategory.MARKETPLACE_LISTING,
            title = "Local Marketplace Listing",
            description = "Promote verified Abia State businesses, artisan workshops, and community services to members.",
            priceNote = "Listing enquiry open",
            turnaround = "Reviewed by desk"
        )
    )

    val newsCategories: List<String> = listOf("All", "Governance", "Business", "Umuahia", "Aba", "Culture")

    val setupChecklist: List<ConfigCheckItem> = listOf(
        ConfigCheckItem(
            title = "Firebase Auth (Google Sign-In)",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Connected via Jetpack Credential Manager using your provisioned Firebase project."
        ),
        ConfigCheckItem(
            title = "Cloud Firestore Database & Rules",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Private user profiles, bookmarks, enquiries, and notifications isolated per user UID."
        ),
        ConfigCheckItem(
            title = "Verified TV, Music & Radio Streams",
            statusLabel = "Pending",
            isConfigured = false,
            detail = "Provide licensed HLS (.m3u8) or DASH broadcast URLs before enabling Media3 playback."
        ),
        ConfigCheckItem(
            title = "Automated Payment Provider (₦2,000/mo)",
            statusLabel = "Pending",
            isConfigured = false,
            detail = "Connect Paystack or Flutterwave webhook verification to confirm paid subscriptions server-side. WhatsApp enquiries stay unconfirmed."
        ),
        ConfigCheckItem(
            title = "Public Newsroom JSON API Feed",
            statusLabel = "Pending",
            isConfigured = false,
            detail = "Currently checks reachability of vikis-media-house-2cf.pages.dev and opens the public website directly. Provide a structured JSON/RSS feed endpoint for native article sync."
        ),
        ConfigCheckItem(
            title = "Remote Push Notifications (FCM)",
            statusLabel = "Pending",
            isConfigured = false,
            detail = "In-app inbox and alert preferences are active in Firestore. Configure Firebase Cloud Messaging in the Firebase Console for background push alerts."
        ),
        ConfigCheckItem(
            title = "Email / Password Authentication",
            statusLabel = "Optional",
            isConfigured = false,
            detail = "Google Sign-In is active. Enable Email/Password manually in the Firebase Console if you want password-based sign-up."
        ),
        ConfigCheckItem(
            title = "Separate Web PWA / Cloudflare Pages",
            statusLabel = "Separate",
            isConfigured = false,
            detail = "This workspace builds a native Android app. Your existing site vikis-media-house-2cf.pages.dev is untouched."
        )
    )

    fun buildWhatsAppUrl(message: String): String {
        val encoded = android.net.Uri.encode(message)
        return "$WHATSAPP_BASE?text=$encoded"
    }
}
