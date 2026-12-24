package com.example.data

import com.example.R

object BrandCatalog {
    const val BRAND_NAME = "Viki’s Media House"
    const val SLOGAN = "Inform. Educate. Entertain."
    const val LOGO_URL = "https://vikis-media-house-2cf.pages.dev/brand/vikis-emblem-clean.png"
    const val PUBLIC_SITE_URL = "https://vikis-media-house-2cf.pages.dev"
    const val WHATSAPP_BASE = "https://wa.me/2349017134610"
    const val MEMBERSHIP_PRICE_NGN = 2000

    val homeUpdates: List<HomeUpdateItem> = listOf(
        HomeUpdateItem(
            id = "upd_abia_court",
            sectionLabel = "Abia State",
            title = "Umuahia Launches 172-Unit Estate & High Court Complex",
            summary = "New residential apartments and a 16-hall judicial building begin construction on Finbarrs Road.",
            imageResId = R.drawable.img_court_building,
            dateLabel = "Umuahia",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_ent_flytime",
            sectionLabel = "Entertainment",
            title = "Davido & Burna Boy Share Stage at Flytime Fest",
            summary = "Surprise Lagos reunion highlights a landmark year alongside Wizkid’s 10 billion Spotify milestone.",
            imageResId = R.drawable.img_concert_crowd,
            dateLabel = "Lagos",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_spt_eagles",
            sectionLabel = "Sports",
            title = "Super Eagles Prep for 2027 AFCON Qualifiers",
            summary = "Full coverage across Nigerian football, CAF Awards in Lagos, and European club form.",
            imageResId = R.drawable.img_sports_arena,
            dateLabel = "Football",
            targetSection = "movies"
        ),
        HomeUpdateItem(
            id = "upd_music_drop",
            sectionLabel = "Music Lounge",
            title = "24 Curated Tracks Across Six Listening Rooms",
            summary = "Afrobeats, Highlife, Gospel, Jazz, Acoustic, and Indie programming lined up for every hour.",
            imageResId = R.drawable.img_afrobeats_stage,
            dateLabel = "Music",
            targetSection = "music"
        ),
        HomeUpdateItem(
            id = "upd_world_climate",
            sectionLabel = "World",
            title = "High Seas Treaty & COP31 Global Climate Briefing",
            summary = "Science, ocean conservation, and global technology diplomacy reports rewritten in full.",
            imageResId = R.drawable.img_climate_earth,
            dateLabel = "Global",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_aba_market",
            sectionLabel = "Marketplace",
            title = "22 Local Business & Media Service Listings",
            summary = "Direct WhatsApp booking for sponsorships, filming, Aba leather supply, and solar partners.",
            imageResId = R.drawable.img_market_textile,
            dateLabel = "Commerce",
            targetSection = "marketplace"
        )
    )

    val tvChannels: List<MediaChannelItem> = MediaCatalog.tvChannels
    val tvScheduleToday: List<TvScheduleItem> = MediaCatalog.tvScheduleToday
    val musicChannels: List<MediaChannelItem> = MediaCatalog.musicChannels
    val songUpdates: List<SongUpdateItem> = MediaCatalog.songUpdates
    val editorialNewsUpdates: List<NewsroomArticle> = NewsCatalog.articles
    val moviesAndVideos: List<MediaChannelItem> = MediaCatalog.moviesAndVideos
    val marketplaceSpotlights: List<MarketplaceSpotlight> = MarketplaceCatalog.spotlights
    val marketplaceOfferings: List<MarketplaceOffering> = MarketplaceCatalog.offerings

    // Section 5: Radio — KEPT EXACTLY UNCHANGED as requested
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

    val newsCategories: List<String> = listOf(
        "All",
        "Abia State",
        "Nigeria",
        "Entertainment",
        "Sports",
        "World"
    )

    val memberPerks: List<String> = listOf(
        "1-month free trial before ₦2,000/month renewal",
        "Synced bookmarks across TV, Music Lounge, Movies & News",
        "Priority desk review on Marketplace & Service enquiries",
        "Weekly Abia State editorial digest right in your inbox"
    )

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
            statusLabel = "Optional",
            isConfigured = false,
            detail = "Probes vikis-media-house-2cf.pages.dev and serves the curated 30-story newsroom with end-of-article source credits until /api/news.json is published."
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
