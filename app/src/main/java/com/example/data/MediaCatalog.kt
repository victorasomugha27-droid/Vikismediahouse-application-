package com.example.data

import com.example.R

object MediaCatalog {
    // 20 Viki's TV channels & programme desks (all streamUrl = null until verified legal sources configured)
    val tvChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem("tv_flagship", MediaType.TV, "Viki’s TV Flagship", "Prime news bulletins, civic dialogues, and southeastern Nigeria culture.", "Daily • 06:00–23:00 WAT", "General", null, R.drawable.img_hero_studio, "06:00–23:00 WAT"),
        MediaChannelItem("tv_abia_newsdesk", MediaType.TV, "Abia State Newsdesk", "Regional briefings from Umuahia, Aba, Ohafia, and all 17 LGAs.", "Hourly Headlines", "News", null, R.drawable.img_abia_newsroom, "Hourly"),
        MediaChannelItem("tv_nigeria_national", MediaType.TV, "Nigeria National Report", "Policy analysis, federal economic updates, and national correspondents.", "Daily Briefings", "News", null, R.drawable.img_lagos_skyline, "08:00 & 20:00 WAT"),
        MediaChannelItem("tv_world_wire", MediaType.TV, "World Wire Desk", "Global diplomacy, science, climate briefings, and international roundups.", "Global Coverage", "News", null, R.drawable.img_world_summit, "Every 2 Hours"),
        MediaChannelItem("tv_heritage_arts", MediaType.TV, "Heritage & Culture TV", "Igbo storytelling, craft showcases, documentaries, and community festivals.", "Afternoons & Weekends", "Culture", null, R.drawable.img_market_textile, "14:00 WAT"),
        MediaChannelItem("tv_youth_forum", MediaType.TV, "Civic & Youth Forum", "Entrepreneurship roundtables, campus spotlights, and technology talks.", "Tue & Thu", "Education", null, R.drawable.img_school_campus, "18:00 WAT"),
        MediaChannelItem("tv_business_desk", MediaType.TV, "Business & Trade Arena", "Market insights, Aba manufacturing stories, and SME founder interviews.", "Mon–Fri", "Business", null, R.drawable.img_aba_commerce, "12:30 WAT"),
        MediaChannelItem("tv_weekend_stage", MediaType.TV, "Weekend Stage & Music TV", "Live studio sessions, acoustic concerts, and festival recaps.", "Sat & Sun", "Entertainment", null, R.drawable.img_afrobeats_stage, "20:00 WAT"),
        MediaChannelItem("tv_sports_arena", MediaType.TV, "Sports Arena Africa", "Football analysis, Super Eagles bulletins, CAF updates, and athletics.", "Matchday Desk", "Sports", null, R.drawable.img_sports_arena, "17:00 WAT"),
        MediaChannelItem("tv_cinema_club", MediaType.TV, "Nollywood & Cinema Club", "Red carpet premieres, director roundtables, and box office reviews.", "Fri–Sun", "Entertainment", null, R.drawable.img_red_carpet, "21:00 WAT"),
        MediaChannelItem("tv_health_focus", MediaType.TV, "Community Health Desk", "Primary healthcare stories, medical outreaches, and wellness guidance.", "Mon & Wed", "Education", null, R.drawable.img_clinic_modern, "11:00 WAT"),
        MediaChannelItem("tv_agro_horizon", MediaType.TV, "Agro Horizon TV", "Farm innovations, rural market logistics, and cassava and palm sectors.", "Weekly Special", "Business", null, R.drawable.img_farming_harvest, "15:00 WAT"),
        MediaChannelItem("tv_tech_pulse", MediaType.TV, "Tech & Digital Pulse", "Nigerian startups, telecom upgrades, AI literacy, and creator tools.", "Wed & Fri", "Education", null, R.drawable.img_tech_office, "19:00 WAT"),
        MediaChannelItem("tv_justice_civic", MediaType.TV, "Courts & Civic Law", "Constitutional explainers, judicial infrastructure, and public rights.", "Thursdays", "News", null, R.drawable.img_court_building, "16:30 WAT"),
        MediaChannelItem("tv_transit_watch", MediaType.TV, "Roads & Transit Watch", "Highway progress, urban mobility, rail corridors, and commuter reports.", "Tue & Sat", "News", null, R.drawable.img_road_construction, "10:00 WAT"),
        MediaChannelItem("tv_energy_climate", MediaType.TV, "Energy & Climate Desk", "Solar microgrids, power restoration, and global climate transition.", "Fridays", "Education", null, R.drawable.img_energy_grid, "13:30 WAT"),
        MediaChannelItem("tv_documentary_vault", MediaType.TV, "Documentary Vault TV", "Long-form African nonfiction films, archives, and regional portraits.", "Nightly Feature", "Culture", null, R.drawable.img_cinema_reel, "22:00 WAT"),
        MediaChannelItem("tv_concert_nights", MediaType.TV, "Lagos Concert Nights", "Festival retrospectives, behind-the-scenes tours, and live sound.", "Saturdays", "Entertainment", null, R.drawable.img_concert_crowd, "21:30 WAT"),
        MediaChannelItem("tv_studio_talk", MediaType.TV, "Morning Studio Briefing", "Editorial press review, top headlines, and guest commentary desk.", "Mon–Fri", "General", null, R.drawable.img_news_desk, "07:00 WAT"),
        MediaChannelItem("tv_earth_science", MediaType.TV, "Planet & Science TV", "Ocean treaties, weather systems, space research, and climate science.", "Sundays", "Education", null, R.drawable.img_climate_earth, "18:30 WAT")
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

    // 6 Music Lounge Channels
    val musicChannels: List<MediaChannelItem> = listOf(
        MediaChannelItem("music_afrobeats", MediaType.MUSIC, "Afrobeats Heritage Lounge", "Contemporary Nigerian rhythms curated for uninterrupted focus and leisure.", "Afrobeats", "Afrobeats", null, R.drawable.img_afrobeats_stage, "24/7 Format"),
        MediaChannelItem("music_highlife", MediaType.MUSIC, "Highlife Classics", "Timeless brass, palm-wine grooves, and golden Eastern Nigerian evergreens.", "Highlife", "Highlife", null, R.drawable.img_music_lounge, "Classic Vault"),
        MediaChannelItem("music_gospel", MediaType.MUSIC, "Sunday Gospel & Praise", "Uplifting choral worship, acoustic praise, and reflective morning hymns.", "Gospel", "Gospel", null, R.drawable.img_hero_studio, "Morning Praise"),
        MediaChannelItem("music_acoustic", MediaType.MUSIC, "Midnight Acoustic & Jazz", "Warm studio sessions, soul instrumentals, and quiet evening listening.", "Jazz", "Jazz", null, R.drawable.img_concert_crowd, "Late Night"),
        MediaChannelItem("music_indie_soul", MediaType.MUSIC, "New Naija Indie & Soul", "Rising vocalists, alternative grooves, and unplugged live studio recordings.", "Indie", "Indie", null, R.drawable.img_film_set, "Weekly Drops"),
        MediaChannelItem("music_palmwine_gold", MediaType.MUSIC, "Palm-Wine & Folk Essentials", "Acoustic storytelling, warm guitar picking, and heritage percussion.", "Folk", "Highlife", null, R.drawable.img_market_textile, "Weekend Mix")
    )

    // 24 Music Lounge Song Entries (curated programming list — zero invented audio URLs)
    val songUpdates: List<SongUpdateItem> = listOf(
        SongUpdateItem("song_01", "Golden Evening in Umuahia", "Viki’s Studio Collective", "Highlife", "4:12", "2026 Session", "Warm Brass", R.drawable.img_afrobeats_stage),
        SongUpdateItem("song_02", "Rhythm of the Craft", "Eastern Pulse Ensemble", "Afrobeats", "3:38", "2026 Release", "Upbeat Groove", R.drawable.img_aba_commerce),
        SongUpdateItem("song_03", "Emerald Hills (Unplugged)", "Chidi & The Lounge Trio", "Acoustic", "4:45", "Studio Session", "Calm & Warm", R.drawable.img_music_lounge),
        SongUpdateItem("song_04", "Grace Over Every Mile", "Abia Heritage Choir", "Gospel", "5:06", "Choral Selection", "Choral Praise", R.drawable.img_hero_studio),
        SongUpdateItem("song_05", "Brass After Midnight", "Adaeze Sax Project", "Jazz", "4:29", "Late Night", "Smooth Jazz", R.drawable.img_concert_crowd),
        SongUpdateItem("song_06", "Palm-Wine Breeze", "Obinna Folk Band", "Highlife", "3:54", "Classic Revival", "Acoustic Folk", R.drawable.img_cinema_reel),
        SongUpdateItem("song_07", "City Lights of the East", "Kalu Waves", "Indie", "3:27", "Studio Cut", "Soulful Indie", R.drawable.img_abia_newsroom),
        SongUpdateItem("song_08", "Thankful Hearts (Acoustic)", "Ngozi & Friends", "Gospel", "4:08", "Sunday Session", "Reflective", R.drawable.img_film_set),
        SongUpdateItem("song_09", "Ariaria Sunrise", "Ikechukwu Brass Band", "Highlife", "4:33", "2026 Session", "Celebratory", R.drawable.img_market_textile),
        SongUpdateItem("song_10", "Lagos Lagoon Groove", "Tunde Keys Collective", "Jazz", "4:18", "Instrumental", "Late Night", R.drawable.img_lagos_skyline),
        SongUpdateItem("song_11", "Red Carpet Anthem", "Nneka & The Echoes", "Afrobeats", "3:41", "2026 Release", "Energetic", R.drawable.img_red_carpet),
        SongUpdateItem("song_12", "Walk in Morning Light", "Umuahia Praise Ensemble", "Gospel", "4:52", "Choral Selection", "Uplifting", R.drawable.img_school_campus),
        SongUpdateItem("song_13", "Highway to Aba", "Emeka String Quartet", "Highlife", "3:59", "Folk Fusion", "Warm Strings", R.drawable.img_road_construction),
        SongUpdateItem("song_14", "Digital Horizon", "Seyi Beats", "Afrobeats", "3:15", "2026 Release", "Modern Groove", R.drawable.img_tech_office),
        SongUpdateItem("song_15", "Quiet River Blues", "Amaka Soul", "Indie", "4:22", "Unplugged", "Intimate", R.drawable.img_climate_earth),
        SongUpdateItem("song_16", "Stadium Roar (Live)", "Naija Horns Collective", "Afrobeats", "3:49", "Live Cut", "Anthemic", R.drawable.img_sports_arena),
        SongUpdateItem("song_17", "Harvest Thanksgiving", "Bende Rural Voices", "Gospel", "5:14", "Heritage Cut", "Traditional Praise", R.drawable.img_farming_harvest),
        SongUpdateItem("song_18", "Midnight Studio Tape", "Dami & Trio", "Jazz", "4:41", "Studio Session", "Laid Back", R.drawable.img_news_desk),
        SongUpdateItem("song_19", "Velvet Curtains", "Zainab & Strings", "Indie", "3:36", "Acoustic Session", "Mellow", R.drawable.img_red_carpet),
        SongUpdateItem("song_20", "Solar Morning", "Kemi Alternative", "Indie", "3:50", "2026 Release", "Bright Soul", R.drawable.img_energy_grid),
        SongUpdateItem("song_21", "Courtroom Silence (Score)", "Chukwuma Film Ensemble", "Jazz", "4:04", "Original Score", "Cinematic", R.drawable.img_court_building),
        SongUpdateItem("song_22", "Festival Drums of Lagos", "Eko Percussion Group", "Afrobeats", "3:44", "Live Cut", "Rhythmic", R.drawable.img_concert_crowd),
        SongUpdateItem("song_23", "Gentle Care Lullaby", "Uche Acoustic", "Gospel", "4:19", "Reflective", "Peaceful", R.drawable.img_clinic_modern),
        SongUpdateItem("song_24", "One World Chorus", "Pan-African Voices", "Highlife", "4:55", "Special Edition", "Inspirational", R.drawable.img_world_summit)
    )

    // 30 Movies & News Videos covering Abia State, Nigeria, Entertainment, Sports, World & Cinema
    val moviesAndVideos: List<MediaChannelItem> = listOf(
        // News Videos — Abia State (6)
        MediaChannelItem("vid_abia_housing", MediaType.MOVIE, "Inside Umuahia’s Housing & High Court Groundbreaking", "Field report covering the 172-unit Pocket Layout Estate and 16-hall judicial complex.", "News Video", "Abia News", null, R.drawable.img_court_building, "8 min"),
        MediaChannelItem("vid_abia_roads", MediaType.MOVIE, "Aba Road Upgrade Tour: Old Express to Uratta", "Drone and street-level progress briefing on stormwater drainage and asphalt paving.", "News Video", "Abia News", null, R.drawable.img_road_construction, "11 min"),
        MediaChannelItem("vid_abia_budget", MediaType.MOVIE, "Breaking Down Abia’s ₦1.2 Trillion 2027 Budget", "Policy desk explainer detailing capital allocations, civil service pay, and arrears.", "News Video", "Abia News", null, R.drawable.img_abia_newsroom, "14 min"),
        MediaChannelItem("vid_abia_health", MediaType.MOVIE, "Project Ekwu Eme: Inside Revitalized PHCs", "Visits to upgraded community clinics and visiting medical outreach teams.", "News Video", "Abia News", null, R.drawable.img_clinic_modern, "12 min"),
        MediaChannelItem("vid_abia_agro", MediaType.MOVIE, "Mapping Abia’s ₦578.2B Agro-Processing Drive", "Rural logistics roads, cassava value chains, and investor roundtables.", "News Video", "Abia News", null, R.drawable.img_farming_harvest, "10 min"),
        MediaChannelItem("vid_abia_buses", MediaType.MOVIE, "Electric Buses Hit Umuahia–Aba Transit Routes", "A closer look at zero-emission commuter shuttles and terminal upgrades.", "News Video", "Abia News", null, R.drawable.img_transit_hub, "9 min"),
        // News Videos — Nigeria (5)
        MediaChannelItem("vid_ng_gdp", MediaType.MOVIE, "Nigeria Q3 Growth Briefing: 4.99% Explained", "Analysts unpack services momentum, inflation moderation, and household impact.", "News Video", "Nigeria News", null, R.drawable.img_lagos_skyline, "13 min"),
        MediaChannelItem("vid_ng_fdi", MediaType.MOVIE, "Tracking ₦26.14T Revenue & $4B Investor Inflows", "Inside Nigeria’s non-oil revenue push toward a $1 trillion economy.", "News Video", "Nigeria News", null, R.drawable.img_news_desk, "10 min"),
        MediaChannelItem("vid_ng_ict", MediaType.MOVIE, "How Tech Drives 11.74% of Nigeria’s Real GDP", "Founders and engineers discuss fintech, broadband, and digital exports.", "News Video", "Nigeria News", null, R.drawable.img_tech_office, "15 min"),
        MediaChannelItem("vid_ng_telecom", MediaType.MOVIE, "Inside MTN’s ₦1.3T Network & Solar Expansion", "How tower resilience and fiber routes strengthen mobile connectivity.", "News Video", "Nigeria News", null, R.drawable.img_energy_grid, "8 min"),
        MediaChannelItem("vid_ng_schools", MediaType.MOVIE, "Smart Schools & Technical College Reforms", "Touring renovated classrooms and vocational training initiatives.", "News Video", "Nigeria News", null, R.drawable.img_school_campus, "11 min"),
        // News Videos — Entertainment (5)
        MediaChannelItem("vid_ent_flytime", MediaType.MOVIE, "Flytime Fest Recap: Davido & Burna Boy Reunion", "Culture desk breakdown of the surprise Eko Convention Centre performance.", "Entertainment", "Entertainment", null, R.drawable.img_concert_crowd, "9 min"),
        MediaChannelItem("vid_ent_wizkid", MediaType.MOVIE, "Wizkid’s Path to 10 Billion Spotify Streams", "Fifteen years of global hits, collaborations, and African pop growth.", "Entertainment", "Entertainment", null, R.drawable.img_afrobeats_stage, "16 min"),
        MediaChannelItem("vid_ent_fela", MediaType.MOVIE, "Fela Kuti’s Historic Grammy Lifetime Tribute", "Remembering the Afrobeat icon following the Special Merit Award honour.", "Entertainment", "Entertainment", null, R.drawable.img_cinema_reel, "14 min"),
        MediaChannelItem("vid_ent_funke", MediaType.MOVIE, "Inside Nollywood’s New Box Office Benchmark", "How 'Behind the Scenes' reshaped theatrical attendance in West Africa.", "Entertainment", "Entertainment", null, R.drawable.img_red_carpet, "12 min"),
        MediaChannelItem("vid_ent_headies", MediaType.MOVIE, "18th Headies Nominees & Toronto Preview", "Breaking down top categories, streaming records, and breakout artists.", "Entertainment", "Entertainment", null, R.drawable.img_music_lounge, "11 min"),
        // News Videos — Sports (5)
        MediaChannelItem("vid_spt_eagles", MediaType.MOVIE, "Super Eagles: Bronze Highs to 2027 AFCON Prep", "Tactical review of Nigeria’s campaign and emerging squad prospects.", "Sports", "Sports", null, R.drawable.img_sports_arena, "13 min"),
        MediaChannelItem("vid_spt_falcons", MediaType.MOVIE, "Super Falcons Enter New Adidas Era vs Morocco", "Previewing the LA 2028 Olympic qualifier and women’s football investment.", "Sports", "Sports", null, R.drawable.img_hero_studio, "10 min"),
        MediaChannelItem("vid_spt_caf", MediaType.MOVIE, "Highlights from the 2026 CAF Awards in Lagos", "Full roundtable on Hakimi’s back-to-back award and Mané’s tribute.", "Sports", "Sports", null, R.drawable.img_red_carpet, "12 min"),
        MediaChannelItem("vid_spt_europe", MediaType.MOVIE, "Nigerians in Europe: Dele-Bashiru & Yira Sor", "Match analysis of Supercoppa silverware and Turkish Cup scoring form.", "Sports", "Sports", null, R.drawable.img_sports_arena, "9 min"),
        MediaChannelItem("vid_spt_wc", MediaType.MOVIE, "Africa’s 10-Team Milestone on the World Stage", "Reviewing knockout runs, coaching strides, and CAF court decisions.", "Sports", "Sports", null, R.drawable.img_concert_crowd, "14 min"),
        // News Videos — World (4)
        MediaChannelItem("vid_wld_climate", MediaType.MOVIE, "Why the 1.5°C Threshold Matters Right Now", "Visual briefing on global temperatures, El Niño, and clean power.", "World", "World News", null, R.drawable.img_climate_earth, "11 min"),
        MediaChannelItem("vid_wld_cop31", MediaType.MOVIE, "Inside COP31 Antalya Climate Negotiations", "Adaptation finance debates and what Africa seeks from global summits.", "World", "World News", null, R.drawable.img_world_summit, "12 min"),
        MediaChannelItem("vid_wld_tech", MediaType.MOVIE, "Tech Diplomacy & The $24T Digital Economy", "How countries are negotiating AI rules and cross-border data laws.", "World", "World News", null, R.drawable.img_tech_office, "10 min"),
        MediaChannelItem("vid_wld_space", MediaType.MOVIE, "Africa’s Growing Role in the Space Economy", "Satellite mapping for agriculture, flood response, and connectivity.", "World", "World News", null, R.drawable.img_energy_grid, "13 min"),
        // Original Documentaries & Films (5)
        MediaChannelItem("movie_made_in_aba", MediaType.MOVIE, "Made in Aba: Craft & Vision", "Feature documentary on leatherworkers, tailors, and industrial pioneers.", "Documentary", "Documentary", null, R.drawable.img_aba_commerce, "48 min"),
        MediaChannelItem("movie_civic_voices", MediaType.MOVIE, "Voices of the Hills", "Portrait series following educators, farmers, and community leaders in Abia.", "Documentary", "Documentary", null, R.drawable.img_farming_harvest, "36 min"),
        MediaChannelItem("movie_cinema_shorts", MediaType.MOVIE, "Eastern Short Film Showcase", "Independent shorts celebrating emerging regional directors and writers.", "Short Film", "Drama", null, R.drawable.img_film_set, "22 min"),
        MediaChannelItem("movie_studio_sessions", MediaType.MOVIE, "Viki’s Studio Live Sessions", "Recorded acoustic performances, saxophone sets, and artist conversations.", "Music Film", "Music Video", null, R.drawable.img_afrobeats_stage, "35 min"),
        MediaChannelItem("movie_golden_reels", MediaType.MOVIE, "Golden Reels: Behind the Camera", "Inside lighting, sound design, and directing craft of independent crews.", "Documentary", "Documentary", null, R.drawable.img_cinema_reel, "29 min")
    )
}
