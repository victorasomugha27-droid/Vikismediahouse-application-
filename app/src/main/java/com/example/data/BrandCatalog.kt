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
            id = "upd_abia_otti",
            sectionLabel = "Abia State",
            title = "Gov. Alex Otti Signs ₦1.2T Budget & Flags Off High Court",
            summary = "Residential housing, judicial expansion, and civil service pay updates from Umuahia.",
            imageResId = R.drawable.img_abia_newsroom,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/9/9a/Alex_otti.jpg",
            dateLabel = "Umuahia",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_wizkid_10b",
            sectionLabel = "Entertainment",
            title = "Wizkid Passes 10B Spotify Streams & Official Videos",
            summary = "Watch Essence, City Boys, UNAVAILABLE, Lonely At The Top & Rush right in-app.",
            imageResId = R.drawable.img_afrobeats_stage,
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg/330px-Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg",
            dateLabel = "Music",
            targetSection = "movies"
        ),
        HomeUpdateItem(
            id = "upd_apc_tinubu",
            sectionLabel = "Nigeria Politics",
            title = "APC, PDP & Labour Party 2027 Alignments",
            summary = "Read full coverage on Tinubu, Atiku, Peter Obi, and Abia coalition debates.",
            imageResId = R.drawable.img_news_desk,
            imageUrl = "https://upload.wikimedia.org/wikipedia/en/2/23/All_Progressives_Congress_logo.png",
            imageIsLogo = true,
            dateLabel = "Politics",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_free_audio",
            sectionLabel = "Free Audio Player",
            title = "18 Free Audio Streams Ready to Play Now",
            summary = "Listen to Radio Paradise live or 17 full-length free instrumental tracks in the app.",
            imageResId = R.drawable.img_music_lounge,
            dateLabel = "Audio",
            targetSection = "music"
        ),
        HomeUpdateItem(
            id = "upd_hakimi_caf",
            sectionLabel = "Sports",
            title = "CAF Awards in Lagos: Hakimi & Sadio Mané",
            summary = "Super Eagles, Osimhen, Super Falcons Adidas era, and Lazio Supercoppa highlights.",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/36/Achraf_Hakimi_Morocco_v_Norway_7_June_2026-32.jpg/330px-Achraf_Hakimi_Morocco_v_Norway_7_June_2026-32.jpg",
            dateLabel = "Football",
            targetSection = "news"
        ),
        HomeUpdateItem(
            id = "upd_channels_live",
            sectionLabel = "Live YouTube TV",
            title = "Watch Channels TV, Al Jazeera & DW News Live",
            summary = "Real embedded live news broadcasts and Chillhop music stream inside Viki’s TV.",
            imageResId = R.drawable.img_hero_studio,
            dateLabel = "TV",
            targetSection = "tv"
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

    val newsCategories: List<String> = EditorialArticlesCatalog.newsroomFilterTabs

    val memberPerks: List<String> = listOf(
        "1-month free trial before ₦2,000/month renewal",
        "Synced bookmarks & followed sports teams across devices",
        "Portable JSON backup export & Photo Picker avatar",
        "Priority desk review on Marketplace & Service enquiries"
    )

    val setupChecklist: List<ConfigCheckItem> = listOf(
        ConfigCheckItem(
            title = "Firebase Auth (Google Sign-In)",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Connected via Jetpack Credential Manager. New users register automatically on first sign-in. Standalone Email/Password auth requires enabling it in the Firebase Console."
        ),
        ConfigCheckItem(
            title = "Cloud Firestore Database & Rules",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Private user profiles, bookmarks, follows, enquiries, and notifications isolated per user UID. Schema & backup guide documented in docs/DATABASE_AND_STORAGE.md."
        ),
        ConfigCheckItem(
            title = "Live Newsroom & Editorials",
            statusLabel = "Active",
            isConfigured = true,
            detail = "18 public RSS feeds across Current Affairs, Business, Technology, Entertainment, Lifestyle & Sports plus clearly labeled original Editorials & Opinions. Optional NEWS_API_KEY supported."
        ),
        ConfigCheckItem(
            title = "Football & Basketball Sports Hub",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Live scores, fixtures, results & standings for Europe, Saudi Pro League, J1, MLS, Africa/NPFL & NBA in local time. Add SPORTY_TV_SCHEDULE_URL for licensed NPFL tables & highlights."
        ),
        ConfigCheckItem(
            title = "In-App Fullscreen Video Player",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Plays MP4, HLS (.m3u8), and supported embeds inside the app. Unavailable highlights show an honest status message instead of a broken player."
        ),
        ConfigCheckItem(
            title = "File Storage & Profile Photo Upload",
            statusLabel = "Local Ready",
            isConfigured = false,
            detail = "Zero-permission Photo Picker saves your avatar locally. Enable Firebase Storage in Console and deploy storage.rules for cross-device cloud media uploads."
        ),
        ConfigCheckItem(
            title = "Spotify Audio Fallback (PKCE OAuth)",
            statusLabel = "Optional",
            isConfigured = false,
            detail = "Embedded Spotify fallback playlist is active. Add SPOTIFY_CLIENT_ID in Secrets (redirect: vikismedia://spotify-callback) for full PKCE OAuth token refresh."
        ),
        ConfigCheckItem(
            title = "Automated Payment Provider (₦2,000/mo)",
            statusLabel = "Pending",
            isConfigured = false,
            detail = "Connect Paystack or Flutterwave webhook verification to confirm paid subscriptions server-side. WhatsApp enquiries stay unconfirmed."
        ),
        ConfigCheckItem(
            title = "Partner Marketplaces (Live Goods)",
            statusLabel = "Active",
            isConfigured = true,
            detail = "Syncs live products from UgoJuli Shoe Hub (ugojuli-shoe-hub.pages.dev) and Janey Royal Collections (janey-royal-collections.pages.dev) with direct WhatsApp enquiry."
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
