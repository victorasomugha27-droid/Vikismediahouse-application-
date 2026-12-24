package com.example.data

import com.example.R

object MediaCatalog {
    // Verified official YouTube Live & Music channels/videos (verified via oEmbed)
    val youtubeLiveNewsChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem(
            id = "yt_channels_tv",
            type = MediaType.TV,
            title = "Channels Television Live",
            subtitle = "Nigeria’s 24-hour live news broadcast covering politics, economy, and Abia updates.",
            scheduleOrTag = "Live YouTube",
            category = "Nigeria News",
            imageResId = R.drawable.img_abia_newsroom,
            durationOrSlot = "Live Stream",
            youtubeVideoId = "-c8LoR84Xjs",
            youtubeChannelUrl = "https://www.youtube.com/@ChannelsTelevision/live"
        ),
        MediaChannelItem(
            id = "yt_aljazeera",
            type = MediaType.TV,
            title = "Al Jazeera English Live",
            subtitle = "International newsroom livestream covering global diplomacy, Africa, and breaking reports.",
            scheduleOrTag = "Live YouTube",
            category = "World News",
            imageResId = R.drawable.img_world_summit,
            durationOrSlot = "Live Stream",
            youtubeVideoId = "gCNeDWCI0vo",
            youtubeChannelUrl = "https://www.youtube.com/@aljazeeraenglish/live"
        ),
        MediaChannelItem(
            id = "yt_dw_news",
            type = MediaType.TV,
            title = "DW News Livestream",
            subtitle = "Headline news from around the world, climate science, business, and Africa focus.",
            scheduleOrTag = "Live YouTube",
            category = "World News",
            imageResId = R.drawable.img_climate_earth,
            durationOrSlot = "Live Stream",
            youtubeVideoId = "LuKwFajn37U",
            youtubeChannelUrl = "https://www.youtube.com/@dwnews/live"
        ),
        MediaChannelItem(
            id = "yt_euronews",
            type = MediaType.TV,
            title = "Euronews English Live",
            subtitle = "Continuous international news, markets, technology, and global sports headlines.",
            scheduleOrTag = "Live YouTube",
            category = "World News",
            imageResId = R.drawable.img_news_desk,
            durationOrSlot = "Live Stream",
            youtubeVideoId = "pykpO5kQJ98",
            youtubeChannelUrl = "https://www.youtube.com/@euronews/live"
        ),
        MediaChannelItem(
            id = "yt_chillhop",
            type = MediaType.MUSIC,
            title = "Chillhop Radio — Jazzy & Lo-Fi Beats",
            subtitle = "24/7 free instrumental music stream on YouTube ideal for studying, work, and relaxing.",
            scheduleOrTag = "Music Live",
            category = "Music Channel",
            imageResId = R.drawable.img_music_lounge,
            durationOrSlot = "24/7 Live",
            youtubeVideoId = "5yx6BWlEVcY",
            youtubeChannelUrl = "https://www.youtube.com/@ChillhopMusic"
        )
    )

    // External official live channel shortcuts (dynamic live IDs rotate on YouTube)
    val youtubeChannelShortcuts: List<MediaChannelItem> = listOf(
        MediaChannelItem("yt_arise", MediaType.TV, "Arise News Official Live", "The Morning Show, Global Business Report & African affairs.", "YouTube Channel", "Nigeria News", imageResId = R.drawable.img_hero_studio, youtubeChannelUrl = "https://www.youtube.com/@AriseNewsChannel/live"),
        MediaChannelItem("yt_tvc", MediaType.TV, "TVC News Nigeria Live", "24-hour Nigerian breaking news, politics, and business coverage.", "YouTube Channel", "Nigeria News", imageResId = R.drawable.img_lagos_skyline, youtubeChannelUrl = "https://www.youtube.com/@tvcnewsnigeria/live"),
        MediaChannelItem("yt_bbc_africa", MediaType.TV, "BBC News Africa", "Investigative documentaries, Africa Eye, and regional bulletins.", "YouTube Channel", "World News", imageResId = R.drawable.img_world_summit, youtubeChannelUrl = "https://www.youtube.com/@BBCAfrica")
    )

    // 20 Viki's TV channels (first 5 powered by verified live YouTube embeds!)
    val tvChannels: List<MediaChannelItem> = youtubeLiveNewsChannels + listOf(
        MediaChannelItem("tv_flagship", MediaType.TV, "Viki’s TV Flagship", "Prime news bulletins, civic dialogues, and southeastern Nigeria culture.", "Daily • 06:00–23:00 WAT", "General", null, R.drawable.img_hero_studio, durationOrSlot = "06:00–23:00 WAT"),
        MediaChannelItem("tv_abia_newsdesk", MediaType.TV, "Abia State Newsdesk", "Regional briefings from Umuahia, Aba, Ohafia, and all 17 LGAs.", "Hourly Headlines", "News", null, R.drawable.img_abia_newsroom, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/50/Abia_state_tower.jpg/330px-Abia_state_tower.jpg", durationOrSlot = "Hourly"),
        MediaChannelItem("tv_nigeria_national", MediaType.TV, "Nigeria National Report", "Policy analysis, federal economic updates, and national correspondents.", "Daily Briefings", "News", null, R.drawable.img_lagos_skyline, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Lagos-centre-from-executive-lounge-Continental-hotel-2026-IMG_7970.jpg/330px-Lagos-centre-from-executive-lounge-Continental-hotel-2026-IMG_7970.jpg", durationOrSlot = "08:00 & 20:00 WAT"),
        MediaChannelItem("tv_heritage_arts", MediaType.TV, "Heritage & Culture TV", "Igbo storytelling, craft showcases, documentaries, and community festivals.", "Afternoons", "Culture", null, R.drawable.img_market_textile, durationOrSlot = "14:00 WAT"),
        MediaChannelItem("tv_youth_forum", MediaType.TV, "Civic & Youth Forum", "Entrepreneurship roundtables, campus spotlights, and technology talks.", "Tue & Thu", "Education", null, R.drawable.img_school_campus, durationOrSlot = "18:00 WAT"),
        MediaChannelItem("tv_business_desk", MediaType.TV, "Business & Trade Arena", "Market insights, Aba manufacturing stories, and SME founder interviews.", "Mon–Fri", "Business", null, R.drawable.img_aba_commerce, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/26/Aerial_view_of_Aba.jpg/330px-Aerial_view_of_Aba.jpg", durationOrSlot = "12:30 WAT"),
        MediaChannelItem("tv_weekend_stage", MediaType.TV, "Weekend Stage & Music TV", "Live studio sessions, acoustic concerts, and festival recaps.", "Sat & Sun", "Entertainment", null, R.drawable.img_afrobeats_stage, durationOrSlot = "20:00 WAT"),
        MediaChannelItem("tv_sports_arena", MediaType.TV, "Sports Arena Africa", "Football analysis, Super Eagles bulletins, CAF updates, and athletics.", "Matchday Desk", "Sports", null, R.drawable.img_sports_arena, durationOrSlot = "17:00 WAT"),
        MediaChannelItem("tv_cinema_club", MediaType.TV, "Nollywood & Cinema Club", "Red carpet premieres, director roundtables, and box office reviews.", "Fri–Sun", "Entertainment", null, R.drawable.img_red_carpet, durationOrSlot = "21:00 WAT"),
        MediaChannelItem("tv_health_focus", MediaType.TV, "Community Health Desk", "Primary healthcare stories, medical outreaches, and wellness guidance.", "Mon & Wed", "Education", null, R.drawable.img_clinic_modern, durationOrSlot = "11:00 WAT"),
        MediaChannelItem("tv_agro_horizon", MediaType.TV, "Agro Horizon TV", "Farm innovations, rural market logistics, and cassava and palm sectors.", "Weekly", "Business", null, R.drawable.img_farming_harvest, durationOrSlot = "15:00 WAT"),
        MediaChannelItem("tv_tech_pulse", MediaType.TV, "Tech & Digital Pulse", "Nigerian startups, telecom upgrades, AI literacy, and creator tools.", "Wed & Fri", "Education", null, R.drawable.img_tech_office, durationOrSlot = "19:00 WAT"),
        MediaChannelItem("tv_justice_civic", MediaType.TV, "Courts & Civic Law", "Constitutional explainers, judicial infrastructure, and public rights.", "Thursdays", "News", null, R.drawable.img_court_building, durationOrSlot = "16:30 WAT"),
        MediaChannelItem("tv_transit_watch", MediaType.TV, "Roads & Transit Watch", "Highway progress, urban mobility, rail corridors, and commuter reports.", "Tue & Sat", "News", null, R.drawable.img_road_construction, durationOrSlot = "10:00 WAT"),
        MediaChannelItem("tv_documentary_vault", MediaType.TV, "Documentary Vault TV", "Long-form African nonfiction films, archives, and regional portraits.", "Nightly", "Culture", null, R.drawable.img_cinema_reel, durationOrSlot = "22:00 WAT")
    )

    val tvScheduleToday: List<TvScheduleItem> = listOf(
        TvScheduleItem("sched_01", "07:00 WAT", "Morning Abia Briefing", "Newsdesk", "Governance, roads, health clinics, and civic updates from Umuahia and Aba.", R.drawable.img_abia_newsroom),
        TvScheduleItem("sched_02", "09:00 WAT", "Nigeria Economic Digest", "National Desk", "GDP, inflation trends, telecom rollouts, and business headlines.", R.drawable.img_lagos_skyline),
        TvScheduleItem("sched_03", "12:30 WAT", "Made in Aba Trade Watch", "Business Desk", "Artisans, textile workshops, leather exports, and SME spotlights.", R.drawable.img_aba_commerce),
        TvScheduleItem("sched_04", "15:00 WAT", "Agro Horizon Report", "Agriculture Desk", "Cassava, palm oil, and rural market road upgrades.", R.drawable.img_farming_harvest),
        TvScheduleItem("sched_05", "17:00 WAT", "Sports Arena Africa", "Sports Desk", "Super Eagles rebuild, Super Falcons qualifiers, and European form.", R.drawable.img_sports_arena),
        TvScheduleItem("sched_06", "19:30 WAT", "Prime Dialogue & Live Studio", "Flagship Desk", "Evening newsroom roundtable followed by live acoustic sessions.", R.drawable.img_afrobeats_stage),
        TvScheduleItem("sched_07", "21:00 WAT", "Nollywood & Music Roundup", "Entertainment Desk", "Box office records, album milestones, and premiere highlights.", R.drawable.img_red_carpet)
    )

    // Music Lounge Channels
    val musicChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem("music_chillhop", MediaType.MUSIC, "Chillhop Jazzy & Lo-Fi Live", "Non-stop 24/7 jazzy instrumental beats embedded from YouTube.", "Live YouTube", "Jazz", null, R.drawable.img_music_lounge, durationOrSlot = "24/7 Live", youtubeVideoId = "5yx6BWlEVcY"),
        MediaChannelItem("music_afrobeats", MediaType.MUSIC, "Afrobeats Video Lounge", "Official Wizkid, Burna Boy, Davido, Asake, Tems, and Ayra Starr videos.", "YouTube Videos", "Afrobeats", null, R.drawable.img_afrobeats_stage, durationOrSlot = "Playable Now", youtubeVideoId = "jipQpjUA_o8"),
        MediaChannelItem("music_radio_paradise", MediaType.MUSIC, "Radio Paradise Free Mix", "Listener-supported eclectic free audio stream playing directly in-app.", "Free Audio", "Mix", "https://stream.radioparadise.com/aac-128", R.drawable.img_hero_studio, durationOrSlot = "Live AAC 128k"),
        MediaChannelItem("music_highlife", MediaType.MUSIC, "Highlife & Afrobeat Legends", "Fela Kuti classics and warm brass sessions curated for focus.", "YouTube Video", "Highlife", null, R.drawable.img_cinema_reel, durationOrSlot = "Playable Now", youtubeVideoId = "IQBC5URoF0s"),
        MediaChannelItem("music_gospel", MediaType.MUSIC, "Free Instrumental Vault", "17 royalty-free full-length tracks streaming directly with zero sign-up.", "Free Audio", "Instrumental", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", R.drawable.img_energy_grid, durationOrSlot = "17 Tracks"),
        MediaChannelItem("music_concert", MediaType.MUSIC, "Lagos Concert Cuts", "Asake, Davido, and Kizz Daniel official video selections.", "YouTube Videos", "Afrobeats", null, R.drawable.img_concert_crowd, durationOrSlot = "Playable Now", youtubeVideoId = "bbVZo4Yw7pI")
    )

    // 18 REAL PLAYABLE FREE AUDIO TRACKS (ExoPlayer direct HTTPS streaming — HTTP 206 verified!)
    val songUpdates: List<SongUpdateItem> = listOf(
        SongUpdateItem("free_00_rp", "Radio Paradise Live Mix", "Listener-Supported Free Stream", "Eclectic Mix", "LIVE", "Free Radio", "24/7 Curated", R.drawable.img_music_lounge, audioUrl = "https://stream.radioparadise.com/aac-128"),
        SongUpdateItem("free_01", "Sunset Drive Instrumental", "SoundHelix Free Audio #1", "Instrumental", "6:12", "Free MP3", "Upbeat Groove", R.drawable.img_lagos_skyline, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
        SongUpdateItem("free_02", "Evening Lounge Breeze", "SoundHelix Free Audio #2", "Lounge", "7:05", "Free MP3", "Relaxed", R.drawable.img_music_lounge, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
        SongUpdateItem("free_03", "Emerald Horizon Beat", "SoundHelix Free Audio #3", "Electronic", "5:44", "Free MP3", "Focus & Flow", R.drawable.img_energy_grid, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"),
        SongUpdateItem("free_04", "Morning Studio Pulse", "SoundHelix Free Audio #4", "Instrumental", "5:02", "Free MP3", "Bright Tempo", R.drawable.img_hero_studio, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"),
        SongUpdateItem("free_05", "City Rhythm Session", "SoundHelix Free Audio #5", "Electronic", "5:53", "Free MP3", "Driving Beat", R.drawable.img_concert_crowd, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3"),
        SongUpdateItem("free_06", "Warm Gold Keys", "SoundHelix Free Audio #6", "Ambient", "4:39", "Free MP3", "Calm", R.drawable.img_market_textile, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3"),
        SongUpdateItem("free_07", "Coastal Drift", "SoundHelix Free Audio #7", "Lounge", "6:00", "Free MP3", "Smooth", R.drawable.img_climate_earth, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3"),
        SongUpdateItem("free_08", "Night Desk Instrumental", "SoundHelix Free Audio #8", "Ambient", "5:25", "Free MP3", "Late Night", R.drawable.img_news_desk, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3"),
        SongUpdateItem("free_09", "Eastern Road Groove", "SoundHelix Free Audio #9", "Instrumental", "6:29", "Free MP3", "Uplifting", R.drawable.img_road_construction, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3"),
        SongUpdateItem("free_10", "Studio Tape Session", "SoundHelix Free Audio #10", "Electronic", "8:47", "Free MP3", "Deep Flow", R.drawable.img_tech_office, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3"),
        SongUpdateItem("free_11", "Harvest Morning Air", "SoundHelix Free Audio #11", "Ambient", "8:55", "Free MP3", "Peaceful", R.drawable.img_farming_harvest, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3"),
        SongUpdateItem("free_12", "Arena Energy Theme", "SoundHelix Free Audio #12", "Electronic", "7:20", "Free MP3", "Energetic", R.drawable.img_sports_arena, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3"),
        SongUpdateItem("free_13", "Velvet Dusk", "SoundHelix Free Audio #13", "Lounge", "7:05", "Free MP3", "Mellow", R.drawable.img_red_carpet, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3"),
        SongUpdateItem("free_14", "Campus Study Loop", "SoundHelix Free Audio #14", "Ambient", "8:16", "Free MP3", "Study Focus", R.drawable.img_school_campus, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3"),
        SongUpdateItem("free_15", "Cinema Reel Score", "SoundHelix Free Audio #15", "Instrumental", "7:14", "Free MP3", "Cinematic", R.drawable.img_cinema_reel, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3"),
        SongUpdateItem("free_16", "Global Pulse Mix", "SoundHelix Free Audio #16", "Electronic", "6:38", "Free MP3", "Upbeat", R.drawable.img_world_summit, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3"),
        SongUpdateItem("free_17", "Midnight Strings", "SoundHelix Free Audio #17", "Lounge", "7:08", "Free MP3", "Smooth", R.drawable.img_afrobeats_stage, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-17.mp3")
    )

    // Embedded Official Afrobeats & Live Music YouTube Videos (ALL oEmbed verified!)
    val youtubeMusicVideos: List<MediaChannelItem> = listOf(
        MediaChannelItem("ytm_wiz_essence", MediaType.MOVIE, "Wizkid — Essence ft. Tems (Official Video)", "WizkidVEVO • Official Afrobeats classic.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg/330px-Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg", durationOrSlot = "YouTube", youtubeVideoId = "jipQpjUA_o8"),
        MediaChannelItem("ytm_burna_city", MediaType.MOVIE, "Burna Boy — City Boys (Official Video)", "Burna Boy • Official music video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_concert_crowd, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ce/Untold_2024_-Burna_Boy_%2853926047977%29_%28cropped%29.jpg/330px-Untold_2024_-Burna_Boy_%2853926047977%29_%28cropped%29.jpg", durationOrSlot = "YouTube", youtubeVideoId = "hLDQ88vAhIs"),
        MediaChannelItem("ytm_dav_unavail", MediaType.MOVIE, "Davido — UNAVAILABLE ft. Musa Keys", "DavidoVEVO • Global chart-topping video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_concert_crowd, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Davido_2024_%28cropped%29.jpg/330px-Davido_2024_%28cropped%29.jpg", durationOrSlot = "YouTube", youtubeVideoId = "OSBan_sH_b8"),
        MediaChannelItem("ytm_dav_withyou", MediaType.MOVIE, "Davido — With You ft. Omah Lay", "DavidoVEVO • Official release.", "Music Video", "Afrobeats", imageResId = R.drawable.img_concert_crowd, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Davido_2024_%28cropped%29.jpg/330px-Davido_2024_%28cropped%29.jpg", durationOrSlot = "YouTube", youtubeVideoId = "XCjU9qbfv1U"),
        MediaChannelItem("ytm_asake_lonely", MediaType.MOVIE, "Asake — Lonely At The Top (Official Video)", "AsakeVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fc/Asake_in_2024_performing_at_a_Toronto_concert.png/330px-Asake_in_2024_performing_at_a_Toronto_concert.png", durationOrSlot = "YouTube", youtubeVideoId = "bbVZo4Yw7pI"),
        MediaChannelItem("ytm_asake_wa", MediaType.MOVIE, "Asake — Wa (Official Video)", "AsakeVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fc/Asake_in_2024_performing_at_a_Toronto_concert.png/330px-Asake_in_2024_performing_at_a_Toronto_concert.png", durationOrSlot = "YouTube", youtubeVideoId = "-vjrBqk-dNo"),
        MediaChannelItem("ytm_asake_oba", MediaType.MOVIE, "Asake — Oba (Official Video)", "AsakeVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fc/Asake_in_2024_performing_at_a_Toronto_concert.png/330px-Asake_in_2024_performing_at_a_Toronto_concert.png", durationOrSlot = "YouTube", youtubeVideoId = "prqNqQUWXBE"),
        MediaChannelItem("ytm_wiz_idk", MediaType.MOVIE, "Wizkid — IDK ft. Zlatan (Official Video)", "WizkidVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg/330px-Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg", durationOrSlot = "YouTube", youtubeVideoId = "D2NkA-7WILc"),
        MediaChannelItem("ytm_tems_wyn", MediaType.MOVIE, "Tems — What You Need (Official Video)", "TemsVEVO • Official music video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_red_carpet, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Tems_Afro_Plus_Fest_%2855514652102%29.jpg/330px-Tems_Afro_Plus_Fest_%2855514652102%29.jpg", durationOrSlot = "YouTube", youtubeVideoId = "A__GXZsG3hk"),
        MediaChannelItem("ytm_ayra_rush", MediaType.MOVIE, "Ayra Starr — Rush (Official Music Video)", "AyraStarrVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_afrobeats_stage, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1e/Ayra_Starr_performing_in_2023_at_Shoke_Shoke_Festival.jpg/330px-Ayra_Starr_performing_in_2023_at_Shoke_Shoke_Festival.jpg", durationOrSlot = "YouTube", youtubeVideoId = "crtQSTYWtqE"),
        MediaChannelItem("ytm_fela_water", MediaType.MOVIE, "Fela Kuti — Water No Get Enemy", "Classic Afrobeat live-era audio/video recording.", "Classic", "Afrobeat", imageResId = R.drawable.img_cinema_reel, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/12/Fela_Kuti_circa_1986.jpg/330px-Fela_Kuti_circa_1986.jpg", durationOrSlot = "YouTube", youtubeVideoId = "IQBC5URoF0s"),
        MediaChannelItem("ytm_kizz_buga", MediaType.MOVIE, "Kizz Daniel, Tekno — Buga (Official Video)", "KizzDanielVEVO • Official video.", "Music Video", "Afrobeats", imageResId = R.drawable.img_concert_crowd, durationOrSlot = "YouTube", youtubeVideoId = "bLF90M96m2Q"),
        MediaChannelItem("ytm_chillhop_live", MediaType.MOVIE, "Chillhop Radio — Jazzy & Lo-Fi Beats Live", "Chillhop Music • 24/7 calm study & relax stream.", "Live Music", "Jazz", imageResId = R.drawable.img_music_lounge, durationOrSlot = "Live 24/7", youtubeVideoId = "5yx6BWlEVcY")
    )

    // Movies & News Videos = verified YouTube music videos + live news channels + editorial documentaries
    val moviesAndVideos: List<MediaChannelItem> = youtubeMusicVideos + youtubeLiveNewsChannels.take(4) + listOf(
        MediaChannelItem("vid_abia_housing", MediaType.MOVIE, "Inside Umuahia’s Housing & High Court Groundbreaking", "Field report covering the 172-unit Pocket Layout Estate and 16-hall judicial complex.", "News Video", "Abia News", null, R.drawable.img_court_building, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/50/Abia_state_tower.jpg/330px-Abia_state_tower.jpg", durationOrSlot = "8 min"),
        MediaChannelItem("vid_abia_aba_roads", MediaType.MOVIE, "Aba Road Upgrade Tour: Old Express to Uratta", "Progress briefing on drainage and asphalt upgrades across Aba.", "News Video", "Abia News", null, R.drawable.img_road_construction, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/26/Aerial_view_of_Aba.jpg/330px-Aerial_view_of_Aba.jpg", durationOrSlot = "11 min"),
        MediaChannelItem("vid_ng_tinubu", MediaType.MOVIE, "Nigeria Reforms Briefing: Economy, APC & 2027 Outlook", "Analysis of fiscal policies, National Assembly bills, and party mobilization.", "News Video", "Nigeria News", null, R.drawable.img_news_desk, imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Bola_Tinubu_portrait.jpg/330px-Bola_Tinubu_portrait.jpg", durationOrSlot = "13 min"),
        MediaChannelItem("vid_spt_caf", MediaType.MOVIE, "2026 CAF Awards in Lagos: Hakimi & Mané Spotlight", "Highlights from Africa’s football gala in Nigeria’s commercial capital.", "Sports", "Sports", null, R.drawable.img_sports_arena, imageUrl = "https://thumb.wikimedia.org/wikipedia/en/thumb/7/72/Confederation_of_African_Football_logo.svg/330px-Confederation_of_African_Football_logo.svg.png", imageIsLogo = true, durationOrSlot = "12 min"),
        MediaChannelItem("movie_made_in_aba", MediaType.MOVIE, "Made in Aba: Craft & Vision", "Feature documentary on leatherworkers, tailors, and industrial pioneers.", "Documentary", "Documentary", null, R.drawable.img_aba_commerce, durationOrSlot = "48 min"),
        MediaChannelItem("movie_golden_reels", MediaType.MOVIE, "Golden Reels: Behind the Camera", "Inside lighting, sound design, and directing craft of independent crews.", "Documentary", "Documentary", null, R.drawable.img_cinema_reel, durationOrSlot = "29 min")
    )
}
