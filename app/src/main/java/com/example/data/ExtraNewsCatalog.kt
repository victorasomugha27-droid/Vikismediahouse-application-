package com.example.data

import com.example.R

object ExtraNewsCatalog {
    // Verified Wikimedia / Wikipedia subject-matched URLs
    private const val IMG_WIZKID = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg/330px-Artworks-UWHjOik17qMFy0Sb-64tibA-t500x500.jpg"
    private const val IMG_BURNA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ce/Untold_2024_-Burna_Boy_%2853926047977%29_%28cropped%29.jpg/330px-Untold_2024_-Burna_Boy_%2853926047977%29_%28cropped%29.jpg"
    private const val IMG_DAVIDO = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Davido_2024_%28cropped%29.jpg/330px-Davido_2024_%28cropped%29.jpg"
    private const val IMG_SHAKIRA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b8/2023-11-16_Gala_de_los_Latin_Grammy%2C_03_%28cropped%2902.jpg/330px-2023-11-16_Gala_de_los_Latin_Grammy%2C_03_%28cropped%2902.jpg"
    private const val IMG_FELA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/12/Fela_Kuti_circa_1986.jpg/330px-Fela_Kuti_circa_1986.jpg"
    private const val IMG_FUNKE = "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/08/Funke_Akindele_%28cropped%29.jpg/330px-Funke_Akindele_%28cropped%29.jpg"
    private const val IMG_ASAKE = "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/fc/Asake_in_2024_performing_at_a_Toronto_concert.png/330px-Asake_in_2024_performing_at_a_Toronto_concert.png"
    private const val IMG_TEMS = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Tems_Afro_Plus_Fest_%2855514652102%29.jpg/330px-Tems_Afro_Plus_Fest_%2855514652102%29.jpg"
    private const val IMG_AYRA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1e/Ayra_Starr_performing_in_2023_at_Shoke_Shoke_Festival.jpg/330px-Ayra_Starr_performing_in_2023_at_Shoke_Shoke_Festival.jpg"
    private const val IMG_REMA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9f/Rema_Performing_live_in_Boston_%28May_2025%29_%28cropped%29.jpg/330px-Rema_Performing_live_in_Boston_%28May_2025%29_%28cropped%29.jpg"

    private const val IMG_NFF = "https://thumb.wikimedia.org/wikipedia/en/thumb/a/a9/Nigeria_Football_Federation_logo.svg/330px-Nigeria_Football_Federation_logo.svg.png"
    private const val IMG_HAKIMI = "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/36/Achraf_Hakimi_Morocco_v_Norway_7_June_2026-32.jpg/330px-Achraf_Hakimi_Morocco_v_Norway_7_June_2026-32.jpg"
    private const val IMG_MANE = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/92/Sadio_Mane_France_v_Senegal_16_June_2026-450.jpg/330px-Sadio_Mane_France_v_Senegal_16_June_2026-450.jpg"
    private const val IMG_LAZIO = "https://thumb.wikimedia.org/wikipedia/en/thumb/c/ce/S.S._Lazio_badge.svg/330px-S.S._Lazio_badge.svg.png"
    private const val IMG_CAF = "https://thumb.wikimedia.org/wikipedia/en/thumb/7/72/Confederation_of_African_Football_logo.svg/330px-Confederation_of_African_Football_logo.svg.png"
    private const val IMG_WC26 = "https://thumb.wikimedia.org/wikipedia/en/thumb/1/17/2026_FIFA_World_Cup_emblem.svg/330px-2026_FIFA_World_Cup_emblem.svg.png"
    private const val IMG_NOC = "https://upload.wikimedia.org/wikipedia/en/6/61/Nigeria_OC_%28logo%29.png"
    private const val IMG_OSIMHEN = "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/34/Victor-osimhen-nigeria-2024-3-4.jpg/330px-Victor-osimhen-nigeria-2024-3-4.jpg"
    private const val IMG_AMUSAN = "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/37/Tobi_Amusan_%282024%29.jpg/330px-Tobi_Amusan_%282024%29.jpg"

    private const val IMG_UNESCO = "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d0/Flag_of_UNESCO.svg/330px-Flag_of_UNESCO.svg.png"
    private const val IMG_UN = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2f/Flag_of_the_United_Nations.svg/330px-Flag_of_the_United_Nations.svg.png"
    private const val IMG_EL_NINO = "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e9/NOAA_Nino.jpg/330px-NOAA_Nino.jpg"
    private const val IMG_INDIA = "https://thumb.wikimedia.org/wikipedia/en/thumb/4/41/Flag_of_India.svg/330px-Flag_of_India.svg.png"
    private const val IMG_NASA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ae/NASA_seal.svg/330px-NASA_seal.svg.png"
    private const val IMG_GOOGLE = "https://thumb.wikimedia.org/wikipedia/commons/thumb/3/32/Googleplex_HQ_%28cropped%29.jpg/330px-Googleplex_HQ_%28cropped%29.jpg"

    val articles: List<NewsroomArticle> = listOf(
        // ENTERTAINMENT (9)
        NewsroomArticle(
            id = "ent_01_wizkid_10b",
            title = "Wizkid Becomes First African Artist to Cross 10 Billion Spotify Streams",
            summary = "Fifteen years into his recording career, Wizkid sets an all-time African streaming benchmark across all credits.",
            fullBody = """
                Wizkid has set an unprecedented streaming milestone in 2026, becoming the first African recording artist to surpass 10 billion streams on Spotify across lead and featured credits.

                The achievement caps 15 years of chart-spanning hits that carried Nigerian pop and highlife melodies to audiences on every continent.

                Credit: ThisDay Live
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "ThisDay Live",
            sourceUrl = "https://www.thisdaylive.com",
            imageResId = R.drawable.img_afrobeats_stage,
            imageUrl = IMG_WIZKID,
            publishedLabel = "Music"
        ),
        NewsroomArticle(
            id = "ent_02_burna_shakira",
            title = "Burna Boy and Shakira’s 'Dai Dai' Sets World Cup Anthem Record",
            summary = "The official 2026 FIFA World Cup theme blends Afrobeats drums with Latin pop to reach global chart highs.",
            fullBody = """
                Burna Boy and Colombian star Shakira teamed up for “Dai Dai,” the official theme song of the 2026 FIFA World Cup, achieving the highest Billboard debut ever recorded by a World Cup anthem.

                Built on vibrant African percussion and brass, the track energized fan festivals across the Americas, Africa, and Europe.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_concert_crowd,
            imageUrl = IMG_BURNA,
            publishedLabel = "Global Music"
        ),
        NewsroomArticle(
            id = "ent_03_davido_burna",
            title = "Davido Reunites With Burna Boy Live on Stage at Flytime Fest",
            summary = "Davido’s 'Oriade' album year peaks with a surprise Eko Convention Centre performance alongside Burna Boy.",
            fullBody = """
                Fans at the Eko Convention Centre in Lagos witnessed a landmark moment when Davido and Burna Boy appeared together during Flytime Fest 2026 to perform “Last Last,” capping a blockbuster year led by Davido’s sixth studio album “Oriade.”

                Credit: Legit.ng
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Legit.ng",
            sourceUrl = "https://www.legit.ng",
            imageResId = R.drawable.img_concert_crowd,
            imageUrl = IMG_DAVIDO,
            publishedLabel = "Concerts"
        ),
        NewsroomArticle(
            id = "ent_04_shakira_worldcup",
            title = "Shakira Celebrates Global Crossover Success With Afrobeats Collaboration",
            summary = "The global pop star praises West African rhythms following the worldwide reception of 'Dai Dai'.",
            fullBody = """
                Following her historic World Cup anthem alongside Burna Boy, Shakira spoke warmly about blending Colombian carnival percussion with Nigerian Afrobeats grooves, noting how global audiences instantly embraced the cross-cultural rhythm.

                Credit: ThisDay Live
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "ThisDay Live",
            sourceUrl = "https://www.thisdaylive.com",
            imageResId = R.drawable.img_concert_crowd,
            imageUrl = IMG_SHAKIRA,
            publishedLabel = "Pop Culture"
        ),
        NewsroomArticle(
            id = "ent_05_fela_grammy",
            title = "Fela Kuti Receives Posthumous Grammy Lifetime Achievement Award",
            summary = "Afrobeat pioneer honored at the 68th Grammy Special Merit Awards as family accepts historic tribute.",
            fullBody = """
                Nigerian music pioneer Fela Anikulapo Kuti has been posthumously honoured with a Lifetime Achievement Award at the 2026 Grammy Special Merit Awards—the first Nigerian musician to receive the career recognition. His children Yeni and Femi Kuti accepted the honour on his behalf.

                Credit: OkayAfrica
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "OkayAfrica",
            sourceUrl = "https://www.okayafrica.com",
            imageResId = R.drawable.img_cinema_reel,
            imageUrl = IMG_FELA,
            publishedLabel = "Awards"
        ),
        NewsroomArticle(
            id = "ent_06_funke_boxoffice",
            title = "Funke Akindele’s 'Behind the Scenes' Breaks West Africa Box Office Record",
            summary = "The hit theatrical release cements Funke Akindele’s dominance across Nigerian cinemas.",
            fullBody = """
                Filmmaker and actress Funke Akindele shattered previous box office benchmarks as “Behind the Scenes” surged to become West Africa’s highest-grossing theatrical release of all time, energizing local cinema distribution nationwide.

                Credit: ThisDay Live
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "ThisDay Live",
            sourceUrl = "https://www.thisdaylive.com",
            imageResId = R.drawable.img_red_carpet,
            imageUrl = IMG_FUNKE,
            publishedLabel = "Nollywood"
        ),
        NewsroomArticle(
            id = "ent_07_asake_spotify",
            title = "Asake Tops Spotify Nigeria Streaming Rankings for 2026",
            summary = "Propelled by his blockbuster album run and Afro Nation Portugal headline slot, Asake leads local charts.",
            fullBody = """
                Asake finished 2026 as Spotify’s most-streamed artist in Nigeria, fueled by relentless replay demand across his latest project era and commanding festival performances in Europe and North America.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_afrobeats_stage,
            imageUrl = IMG_ASAKE,
            publishedLabel = "Charts"
        ),
        NewsroomArticle(
            id = "ent_08_tems_grammy",
            title = "Tems and Ayra Starr Shine Across Global Award Nominations",
            summary = "Female Afrobeats stars maintain relentless international touring, soundtrack credits, and festival billing.",
            fullBody = """
                Leading voices including Tems and Ayra Starr continued powering Afrobeats’ global footprint in 2026, earning major international award nominations, sold-out arena stops, and collaborative chart placements worldwide.

                Credit: Premium Times
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_red_carpet,
            imageUrl = IMG_TEMS,
            publishedLabel = "Awards"
        ),
        NewsroomArticle(
            id = "ent_09_ayra_rema",
            title = "Ayra Starr and Rema Lead Next-Generation Afrobeats Touring Wave",
            summary = "Younger Nigerian hitmakers headline major stadiums across Europe, Africa, and the Americas.",
            fullBody = """
                From festival mainstages to record-breaking single collaborations alongside Wizkid, Ayra Starr and Rema exemplify the younger generation turning Nigerian pop into a permanent global arena genre.

                Credit: Voice of Nigeria
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Voice of Nigeria",
            sourceUrl = "https://von.gov.ng",
            imageResId = R.drawable.img_afrobeats_stage,
            imageUrl = IMG_AYRA,
            publishedLabel = "Touring"
        ),
        NewsroomArticle(
            id = "ent_10_rema_live",
            title = "Rema Expands Live Arena Productions Across North America and Europe",
            summary = "Sophisticated stage visuals and live horn arrangements define Afrobeats’ newest global tours.",
            fullBody = """
                Rema’s sold-out live shows have underscored the growing production scale behind Afrobeats touring, pairing live percussionists and choreographed staging with packed arena crowds.

                Credit: OkayAfrica
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "OkayAfrica",
            sourceUrl = "https://www.okayafrica.com",
            imageResId = R.drawable.img_concert_crowd,
            imageUrl = IMG_REMA,
            publishedLabel = "Live Music"
        ),

        // SPORTS (8)
        NewsroomArticle(
            id = "spt_01_super_eagles",
            title = "Super Eagles Turn Focus to 2027 AFCON Qualifiers After Bronze Finish",
            summary = "After beating Egypt on penalties for 2025 AFCON bronze, NFF prioritizes squad depth for the next campaign.",
            fullBody = """
                Nigeria’s Super Eagles are rebuilding tactically toward the 2027 AFCON qualifiers after clinching bronze at the 2025 tournament in Morocco with a 4–2 penalty shootout win over Egypt.

                Credit: Pulse Nigeria
            """.trimIndent(),
            category = "Sports",
            sourceName = "Pulse Nigeria",
            sourceUrl = "https://www.pulse.ng",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_NFF,
            imageIsLogo = true,
            publishedLabel = "Super Eagles"
        ),
        NewsroomArticle(
            id = "spt_02_osimhen_form",
            title = "Victor Osimhen Leads Transfer and National Team Conversations",
            summary = "European scouts and Nigerian supporters closely track the striker’s goal tally ahead of international windows.",
            fullBody = """
                Nigerian talisman Victor Osimhen remains central to both club transfer headlines and Super Eagles attacking preparations heading into upcoming qualifying fixtures.

                Credit: NewsNow Football
            """.trimIndent(),
            category = "Sports",
            sourceName = "NewsNow Football",
            sourceUrl = "https://www.newsnow.co.uk",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_OSIMHEN,
            publishedLabel = "Football"
        ),
        NewsroomArticle(
            id = "spt_03_caf_lagos",
            title = "Lagos Hosts 2026 CAF Awards Celebrating Africa’s Football Elite",
            summary = "Continental federation honors Achraf Hakimi, Sadio Mané, and standout African national teams.",
            fullBody = """
                Africa’s football leadership gathered in Lagos for the 2026 Confederation of African Football Awards, celebrating stellar club and international seasons across men’s, women’s, and youth competitions.

                Credit: LiveScore News
            """.trimIndent(),
            category = "Sports",
            sourceName = "LiveScore News",
            sourceUrl = "https://www.livescore.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_CAF,
            imageIsLogo = true,
            publishedLabel = "CAF"
        ),
        NewsroomArticle(
            id = "spt_04_hakimi_award",
            title = "Achraf Hakimi Wins Back-to-Back African Player of the Year Honours",
            summary = "The Moroccan full-back claims consecutive CAF crowns at the gala ceremony in Lagos.",
            fullBody = """
                Achraf Hakimi secured consecutive African Player of the Year trophies at the 2026 CAF Awards in Lagos after an extraordinary year for both club and Morocco.

                Credit: LiveScore News
            """.trimIndent(),
            category = "Sports",
            sourceName = "LiveScore News",
            sourceUrl = "https://www.livescore.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_HAKIMI,
            publishedLabel = "Awards"
        ),
        NewsroomArticle(
            id = "spt_05_mane_excellence",
            title = "Sadio Mané Honoured With CAF Excellence Award as Senegal Celebrates CAS Ruling",
            summary = "Senegal icon receives lifetime leadership honour as CAS reinstates Senegal as 2025 AFCON champions.",
            fullBody = """
                Senegal legend Sadio Mané received the CAF Excellence Award in Lagos during a proud week for Senegalese football following the Court of Arbitration for Sport’s ruling reinstating Senegal as 2025 AFCON champions.

                Credit: SuperSport
            """.trimIndent(),
            category = "Sports",
            sourceName = "SuperSport",
            sourceUrl = "https://supersport.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_MANE,
            publishedLabel = "Africa"
        ),
        NewsroomArticle(
            id = "spt_06_lazio_dele",
            title = "Fisayo Dele-Bashiru Helps Lazio Lift Supercoppa Italiana",
            summary = "Nigerian midfielder earns major Italian silverware as Lazio edges Inter Milan 2–1.",
            fullBody = """
                Super Eagles midfielder Fisayo Dele-Bashiru contributed to Lazio’s 2–1 Supercoppa Italiana triumph over Inter Milan, while fellow Nigerian forward Yira Sor struck twice in Amedspor’s 3–1 Turkish Cup win.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Sports",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_LAZIO,
            imageIsLogo = true,
            publishedLabel = "Serie A"
        ),
        NewsroomArticle(
            id = "spt_07_wc2026_africa",
            title = "Africa Celebrates Record 10 Teams at 2026 FIFA World Cup",
            summary = "Nine African contenders advance from expanded group battles on football’s biggest stage.",
            fullBody = """
                Ten African nations competed at the expanded 2026 FIFA World Cup, with nine advancing out of their groups—an unprecedented collective benchmark for the continent.

                Credit: SuperSport
            """.trimIndent(),
            category = "Sports",
            sourceName = "SuperSport",
            sourceUrl = "https://supersport.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_WC26,
            imageIsLogo = true,
            publishedLabel = "World Cup"
        ),
        NewsroomArticle(
            id = "spt_08_noc_amusan",
            title = "Nigeria Olympic Committee Elects Board as Athletics Stars Prepare Next Cycle",
            summary = "Habu Gumel earns sixth term at Asaba congress while Tobi Amusan and track peers eye global podiums.",
            fullBody = """
                At the Nigeria Olympic Committee elective congress in Asaba, Habu Gumel was returned for a sixth term with Olumide Oyedeji elected Third Vice-President, while Nigerian athletics leaders including Tobi Amusan remain central to upcoming Commonwealth and Los Angeles 2028 preparations.

                Credit: AllAfrica Sports
            """.trimIndent(),
            category = "Sports",
            sourceName = "AllAfrica Sports",
            sourceUrl = "https://allafrica.com",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_AMUSAN,
            publishedLabel = "Athletics"
        ),
        NewsroomArticle(
            id = "spt_09_noc_logo",
            title = "Super Falcons to Debut New $8.5M Adidas Kits in Olympic Qualifier",
            summary = "Nigeria’s women’s side faces Morocco under a fresh global apparel partnership backed by NOC & NFF.",
            fullBody = """
                The Super Falcons will become the first Nigerian national team to wear the NFF’s new $8.5 million-a-year Adidas kits when facing Morocco in their Los Angeles 2028 Olympic qualifier.

                Credit: Soccernet.ng
            """.trimIndent(),
            category = "Sports",
            sourceName = "Soccernet.ng",
            sourceUrl = "https://soccernet.ng",
            imageResId = R.drawable.img_sports_arena,
            imageUrl = IMG_NOC,
            imageIsLogo = true,
            publishedLabel = "Olympics"
        ),

        // WORLD (6)
        NewsroomArticle(
            id = "wld_01_unesco_tech",
            title = "UNESCO Forum Drafts Frameworks for $24 Trillion Digital Economy",
            summary = "Global tech diplomats gather in Paris to bring developing nations into AI safety and data governance.",
            fullBody = """
                With more than 140 data protection laws across a $24 trillion digital economy, UNESCO’s Tech Diplomacy Global Forum emphasized closing the representation gap for over 170 developing nations in AI and cross-border governance talks.

                Credit: UNESCO
            """.trimIndent(),
            category = "World",
            sourceName = "UNESCO",
            sourceUrl = "https://www.unesco.org",
            imageResId = R.drawable.img_world_summit,
            imageUrl = IMG_UNESCO,
            imageIsLogo = true,
            publishedLabel = "Tech Diplomacy"
        ),
        NewsroomArticle(
            id = "wld_02_un_cop31",
            title = "United Nations Climate Talks at COP31 Focus on Adaptation Finance",
            summary = "Nations gather in Antalya under Türkiye and Australia presidency seeking stronger clean-energy funding.",
            fullBody = """
                Delegates at COP31 pushed for grant-based climate adaptation finance and fossil-fuel transition timelines as African and island-state negotiators pressed wealthier nations to fulfill funding pledges under United Nations climate frameworks.

                Credit: World Economic Forum
            """.trimIndent(),
            category = "World",
            sourceName = "World Economic Forum",
            sourceUrl = "https://www.weforum.org",
            imageResId = R.drawable.img_world_summit,
            imageUrl = IMG_UN,
            imageIsLogo = true,
            publishedLabel = "Diplomacy"
        ),
        NewsroomArticle(
            id = "wld_03_elnino_highseas",
            title = "Strong El Niño Disrupts Weather Patterns as High Seas Treaty Takes Effect",
            summary = "NOAA maps Pacific warming alongside the historic ocean conservation treaty entering into force.",
            fullBody = """
                A strong El Niño cycle shifted rainfall patterns, monsoon timing, and wildfire risks worldwide in 2026 even as the global High Seas Treaty formally entered into force to protect international marine biodiversity.

                Credit: World Resources Institute
            """.trimIndent(),
            category = "World",
            sourceName = "World Resources Institute",
            sourceUrl = "https://www.wri.org",
            imageResId = R.drawable.img_climate_earth,
            imageUrl = IMG_EL_NINO,
            publishedLabel = "Climate"
        ),
        NewsroomArticle(
            id = "wld_04_india_economy",
            title = "India Leads Major-Economy Growth Amid Global Trade Realignment",
            summary = "Strong domestic services and manufacturing offset tariff friction across global supply chains.",
            fullBody = """
                Amid shifting international tariffs and periodic energy shocks, India stood out as one of the fastest-growing major economies of 2026, buoyed by digital services, infrastructure investment, and expanding domestic demand.

                Credit: S&P Global
            """.trimIndent(),
            category = "World",
            sourceName = "S&P Global",
            sourceUrl = "https://www.spglobal.com",
            imageResId = R.drawable.img_lagos_skyline,
            imageUrl = IMG_INDIA,
            imageIsLogo = true,
            publishedLabel = "World Economy"
        ),
        NewsroomArticle(
            id = "wld_05_nasa_space",
            title = "Commercial Space Economy Scales as Satellite Networks Expand Across Africa",
            summary = "Reusable launch milestones and earth-observation missions lower barriers for global space access.",
            fullBody = """
                As reusable rocket launches accelerate commercial spaceflight, space agencies including NASA and regional African partners are expanding earth-observation and direct-to-device satellite programs supporting agriculture, weather alerts, and rural broadband.

                Credit: NASRDA Newsroom
            """.trimIndent(),
            category = "World",
            sourceName = "NASRDA Newsroom",
            sourceUrl = "https://nasrda.gov.ng",
            imageResId = R.drawable.img_energy_grid,
            imageUrl = IMG_NASA,
            imageIsLogo = true,
            publishedLabel = "Space"
        ),
        NewsroomArticle(
            id = "wld_06_google_ai",
            title = "Global Tech Firms Expand Cloud and AI Infrastructure Across Emerging Markets",
            summary = "Major engineering hubs accelerate connectivity, digital skills, and enterprise AI tool adoption.",
            fullBody = """
                Leading global technology companies including Google are deepening investments in subsea cables, cloud regions, and developer training across Africa, Europe, and Asia to keep pace with surging AI and mobile workloads.

                Credit: UNESCO
            """.trimIndent(),
            category = "World",
            sourceName = "UNESCO",
            sourceUrl = "https://www.unesco.org",
            imageResId = R.drawable.img_tech_office,
            imageUrl = IMG_GOOGLE,
            publishedLabel = "Global Tech"
        )
    )
}
