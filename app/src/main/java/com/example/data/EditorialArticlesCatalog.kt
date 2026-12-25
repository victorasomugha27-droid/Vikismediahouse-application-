package com.example.data

import com.example.R

/**
 * Original editorial articles, opinion columns, and the structured 300-slot feed builder.
 * Demo slots are ALWAYS explicitly marked with isDemoSlot = true and ArticleKind.DEMO_SLOT
 * so readers can distinguish open/placeholder desk slots from reported news and editorials.
 */
object EditorialArticlesCatalog {
    const val TARGET_STORY_SLOTS = 300

    val newsroomFilterTabs: List<String> = listOf(
        "All",
        "Editorials",
        "Current Affairs",
        "Business",
        "Technology",
        "Entertainment",
        "Lifestyle",
        "Sports",
        "Abia State"
    )

    val coreBeats: List<String> = listOf(
        "Current Affairs",
        "Business",
        "Technology",
        "Entertainment",
        "Lifestyle",
        "Sports"
    )

    val originalEditorials: List<NewsroomArticle> = listOf(
        NewsroomArticle(
            id = "ed_01_local_trust",
            title = "Why Local Journalism Still Anchors Democratic Trust Across Nigerian States",
            summary = "An editorial on why verified reporting from state capitals like Umuahia and Aba matters more than viral rumor feeds.",
            fullBody = """
                Fast social feeds reward outrage and speed, yet communities still rely on disciplined reporting to understand budgets, road projects, public clinics, and school reforms.

                When local newsrooms check documents, attribute claims clearly, and separate opinion from fact, citizens gain the practical clarity needed to participate in civic life. That standard requires patience, transparent corrections, and visible sourcing.

                At Viki’s Media House, every original commentary piece carries an explicit Editorial or Opinion label so readers never confuse analysis with straight news reporting.

                Credit: Viki’s Media House Editorial Board
            """.trimIndent(),
            category = "Current Affairs",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_abia_newsroom,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Viki’s Editorial Board",
            authorRole = "Editorial",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (2L * 3600_000L),
            readTime = "4 min read",
            isEditorialPreview = false,
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_02_ariaria_scale",
            title = "Opinion: Turning Aba’s Manufacturing Grit Into an Export Supply Engine",
            summary = "Power reliability, standardized quality marks, and digital storefronts can push Abia workshops into continental retail.",
            fullBody = """
                Walk through Ariaria and neighbouring footwear and garment clusters and you witness extraordinary craft operating under relentless logistical pressure.

                Pairing steady industrial power with cooperative quality testing and direct online catalogues lets independent makers retain more margin while serving buyers across West Africa and the diaspora.

                Infrastructure upgrades alone are not the finish line; trade financing and transparent shipping standards decide whether local makers become enduring regional brands.

                Credit: Viki’s Media House Opinion Desk
            """.trimIndent(),
            category = "Business",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_aba_commerce,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Chidinma Okafor",
            authorRole = "Senior Business Columnist",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (5L * 3600_000L),
            readTime = "5 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        ),
        NewsroomArticle(
            id = "ed_03_fintech_guardrails",
            title = "Editorial: Faster Digital Payments Demand Clearer Consumer Protection",
            summary = "As mobile banking deepens across Nigeria, clear dispute timelines and plain-language security cues must keep pace.",
            fullBody = """
                Nigeria’s instant payment rails have reshaped commerce from corner kiosks to cross-border freelancing. Yet speed without dependable recourse erodes user confidence quickly.

                Stronger in-app security prompts, transparent transaction logs, and swift chargeback mediation should be treated as core product quality—not compliance afterthoughts.

                Consumers trust platforms that explain plainly what is verified, what is pending, and where to turn when something fails.

                Credit: Viki’s Media House Editorial Board
            """.trimIndent(),
            category = "Technology",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_tech_office,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Ibrahim Bello",
            authorRole = "Technology Editor",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (8L * 3600_000L),
            readTime = "4 min read",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_04_afrobeats_ownership",
            title = "Opinion: After Global Streams, Catalogue Ownership Is Afrobeats’ Next Frontier",
            summary = "Billions of streams create cultural reach; publishing discipline and touring equity build generational wealth.",
            fullBody = """
                Nigerian artists now headline arenas from London to Los Angeles, yet streaming numbers tell only half the business story.

                Long-term resilience depends on transparent publishing splits, regional touring circuits inside Africa, and local live-venue acoustics that honor both legacy acts and emerging voices.

                Entertainment desks owe audiences deeper reporting on creative economics, not only chart screenshots.

                Credit: Viki’s Media House Opinion Desk
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_afrobeats_stage,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Ngozi Nwosu",
            authorRole = "Arts & Culture Columnist",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (11L * 3600_000L),
            readTime = "4 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        ),
        NewsroomArticle(
            id = "ed_05_city_rest",
            title = "Opinion: Reclaiming Slow Weekends in Nigeria’s Fastest-Moving Cities",
            summary = "Why walkable green parks, neighborhood libraries, and unhurried family meals are essential urban health infrastructure.",
            fullBody = """
                Lagos, Abuja, Port Harcourt, and Aba reward ambition, yet urban livability requires places where residents can exhale without spending a fortune.

                Tree-lined footpaths, clean neighbourhood markets, and quiet civic parks transform weekend well-being as powerfully as any highway overpass.

                Lifestyle coverage is at its most useful when it celebrates practical balance alongside aspiration.

                Credit: Viki’s Media House Lifestyle Desk
            """.trimIndent(),
            category = "Lifestyle",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_school_campus,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Amaka Eze",
            authorRole = "Lifestyle & Wellness Editor",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (14L * 3600_000L),
            readTime = "3 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        ),
        NewsroomArticle(
            id = "ed_06_african_football_nba",
            title = "Editorial: Bridging African Football Academies and Global Basketball Pathways",
            summary = "Consistent match data, safe pitches, and school-first coaching turn raw talent into lasting sporting careers.",
            fullBody = """
                Across Europe’s top leagues, Saudi Arabia’s expanding clubs, and the NBA, athletes of African heritage define modern elite sport.

                Yet the domestic foundation still matters most: reliable league schedules, accurate player statistics, certified youth coaches, and broadcast access that lets families follow home clubs alongside international stars.

                Our Sports Hub tracks local and global competitions side by side—keeping Nigerian leagues, Europe, Saudi Arabia, and the NBA under one roof.

                Credit: Viki’s Media House Sports Desk
            """.trimIndent(),
            category = "Sports",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_sports_arena,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Tunde Adeyemi",
            authorRole = "Chief Sports Analyst",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (18L * 3600_000L),
            readTime = "4 min read",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_07_media_literacy",
            title = "Editorial: Five Habits for Spotting Manipulated News Graphics Before Sharing",
            summary = "A practical newsroom checklist covering reverse source checks, publish timestamps, and original photo credits.",
            fullBody = """
                Misleading screenshots spread fastest when readers see only a headline stamped over an unrelated image.

                Before forwarding breaking news, check five basics: who published it, when it actually occurred, whether the image credit matches the event, whether other independent outlets corroborate it, and whether it is opinion or reported fact.

                Credible journalism earns trust by showing its work plainly.

                Credit: Viki’s Media House Editorial Board
            """.trimIndent(),
            category = "Current Affairs",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_news_desk,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Viki’s Editorial Board",
            authorRole = "Editorial Standards",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (22L * 3600_000L),
            readTime = "3 min read",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_08_solar_microgrids",
            title = "Opinion: Solar Microgrids Are Quietly Rewriting Small-Business Economics",
            summary = "Predictable daytime power is helping clinics, cold rooms, and creative studios reduce fuel volatility.",
            fullBody = """
                For years, diesel costs acted as an invisible tax on every neighborhood pharmacy, tailoring shop, and recording studio.

                Modular solar storage paired with transparent pay-as-you-go metering is finally giving small operators predictable monthly energy budgets—and quieter streets after dusk.

                Credit: Viki’s Media House Business Desk
            """.trimIndent(),
            category = "Business",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_energy_grid,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Chidinma Okafor",
            authorRole = "Senior Business Columnist",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (26L * 3600_000L),
            readTime = "4 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        ),
        NewsroomArticle(
            id = "ed_09_mobile_first_apps",
            title = "Editorial: Building Fast News & Sports Apps for Real-World Mobile Networks",
            summary = "Lightweight caching, legible typography, and honest offline states respect readers on every connection speed.",
            fullBody = """
                A trustworthy digital newsroom should open smoothly on commuter 3G just as cleanly as on home Wi-Fi.

                Local caching, lazy pagination, clear timestamps, and graceful empty states ensure readers are never left staring at blank spinners or stale guesswork.

                Credit: Viki’s Media House Product Desk
            """.trimIndent(),
            category = "Technology",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_lagos_skyline,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Ibrahim Bello",
            authorRole = "Technology Editor",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (30L * 3600_000L),
            readTime = "3 min read",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_10_nollywood_craft",
            title = "Opinion: Why Regional Nigerian Storytelling Is Nollywood’s Strongest Export",
            summary = "Audiences globally connect deeply with specific accents, landscapes, and grounded everyday drama.",
            fullBody = """
                The films that travel furthest rarely imitate another continent’s clichés. They capture specific family humor, local architecture, and authentic community stakes.

                Investing in sound mixing, script editing, and regional cinema screens gives Nigerian stories the shelf life they deserve.

                Credit: Viki’s Media House Culture Desk
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_cinema_reel,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Ngozi Nwosu",
            authorRole = "Arts & Culture Columnist",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (34L * 3600_000L),
            readTime = "4 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        ),
        NewsroomArticle(
            id = "ed_11_preventive_health",
            title = "Editorial: Everyday Preventive Health Starts With Trusted Plain-Language Advice",
            summary = "Hydration, regular blood-pressure checks, and walkable routines save families far more than late interventions.",
            fullBody = """
                Access to tertiary hospitals is vital, yet primary clinics and clear public health journalism do the quiet daily work of preventing avoidable crises.

                Accurate, calm health explainers help readers ask better questions during clinic visits without sparking fear.

                Credit: Viki’s Media House Lifestyle Desk
            """.trimIndent(),
            category = "Lifestyle",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_clinic_modern,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Amaka Eze",
            authorRole = "Lifestyle & Wellness Editor",
            publishedLabel = "Editorial",
            publishedEpochMs = System.currentTimeMillis() - (38L * 3600_000L),
            readTime = "3 min read",
            isLiveFetched = false,
            kind = ArticleKind.EDITORIAL
        ),
        NewsroomArticle(
            id = "ed_12_womens_sport_coverage",
            title = "Opinion: Equal Visibility for Women’s Football and Basketball Builds Bigger Audiences",
            summary = "Consistent match listings, respectful analysis, and timely highlights convert casual viewers into loyal fans.",
            fullBody = """
                Nigerian women’s teams have repeatedly delivered elite tournament drama across football and basketball. Consistent calendar placement and editorial respect—not once-a-year headlines—are how sports brands grow lasting fan communities.

                Credit: Viki’s Media House Sports Desk
            """.trimIndent(),
            category = "Sports",
            sourceName = "Viki’s Media House",
            sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
            imageResId = R.drawable.img_concert_crowd,
            imageSource = "Viki’s Media Archive",
            imageCredit = "Photo: Viki’s Media House Desk Archive",
            authorName = "Tunde Adeyemi",
            authorRole = "Chief Sports Analyst",
            publishedLabel = "Opinion",
            publishedEpochMs = System.currentTimeMillis() - (42L * 3600_000L),
            readTime = "3 min read",
            isLiveFetched = false,
            kind = ArticleKind.OPINION
        )
    )

    fun mapToBeatCategory(rawCategory: String): String {
        val c = rawCategory.trim().lowercase()
        return when {
            c.contains("business") || c.contains("finance") || c.contains("market") || c.contains("econ") -> "Business"
            c.contains("tech") || c.contains("ai") || c.contains("science") || c.contains("space") || c.contains("digital") -> "Technology"
            c.contains("entertain") || c.contains("music") || c.contains("film") || c.contains("nollywood") || c.contains("culture") -> "Entertainment"
            c.contains("life") || c.contains("health") || c.contains("travel") || c.contains("fashion") || c.contains("food") -> "Lifestyle"
            c.contains("sport") || c.contains("football") || c.contains("soccer") || c.contains("nba") || c.contains("basketball") -> "Sports"
            else -> "Current Affairs"
        }
    }

    fun matchesFilterTab(article: NewsroomArticle, tab: String): Boolean {
        return when (tab) {
            "All" -> true
            "Editorials" -> article.kind == ArticleKind.EDITORIAL || article.kind == ArticleKind.OPINION
            "Abia State" -> article.category.equals("Abia State", ignoreCase = true) ||
                article.title.contains("Abia", ignoreCase = true) ||
                article.title.contains("Umuahia", ignoreCase = true) ||
                article.title.contains("Aba", ignoreCase = true)
            else -> article.category.equals(tab, ignoreCase = true) ||
                mapToBeatCategory(article.category).equals(tab, ignoreCase = true)
        }
    }

    /**
     * Ensures the Newsroom always exposes 300 image-led story slots.
     * Real fetched stories and original editorials always appear FIRST.
     * Any remaining slots up to 300 are explicitly labeled as DEMO_SLOT so readers
     * clearly distinguish live journalism from open/demo slots.
     */
    fun build300StorySlots(realAndEditorial: List<NewsroomArticle>): List<NewsroomArticle> {
        if (realAndEditorial.size >= TARGET_STORY_SLOTS) {
            return realAndEditorial.take(TARGET_STORY_SLOTS)
        }
        val out = ArrayList<NewsroomArticle>(TARGET_STORY_SLOTS)
        out.addAll(realAndEditorial)

        val remaining = TARGET_STORY_SLOTS - out.size
        val nowMs = System.currentTimeMillis()
        for (i in 0 until remaining) {
            val slotNumber = out.size + 1
            val beat = coreBeats[i % coreBeats.size]
            val drawable = drawableForBeat(beat, i)
            val deskTopic = topicLabelForBeat(beat, i)
            out.add(
                NewsroomArticle(
                    id = "demo_slot_${slotNumber}",
                    title = "Open $beat Slot #$slotNumber — $deskTopic",
                    summary = "Demo editorial slot reserved for incoming live RSS dispatches, NewsAPI feeds, or original Viki’s Media House reporting.",
                    fullBody = """
                        This card is clearly labeled as a Demo Slot in our 300-slot image-led newsroom grid.

                        As live feeds sync automatically (or when you configure NEWS_API_KEY in AI Studio Secrets), real verified stories with source links and image credits fill these slots automatically.

                        No fictional news claims are displayed here.

                        Credit: Viki’s Media House Newsroom Template (Demo Slot)
                    """.trimIndent(),
                    category = beat,
                    sourceName = "Viki’s Media House (Demo Slot)",
                    sourceUrl = BrandCatalog.PUBLIC_SITE_URL,
                    imageResId = drawable,
                    imageSource = "Viki’s Media Archive (Illustrative)",
                    imageCredit = "Illustrative Desk Image • Viki’s Media Archive",
                    authorName = "Assignment Desk",
                    authorRole = "Demo Slot",
                    publishedLabel = "Demo Slot #$slotNumber",
                    publishedEpochMs = nowMs - ((100L + i) * 3600_000L),
                    readTime = "Slot preview",
                    isEditorialPreview = false,
                    isLiveFetched = false,
                    kind = ArticleKind.DEMO_SLOT,
                    isDemoSlot = true
                )
            )
        }
        return out
    }

    private fun drawableForBeat(beat: String, index: Int): Int {
        val pool = when (beat) {
            "Current Affairs" -> listOf(
                R.drawable.img_abia_newsroom,
                R.drawable.img_news_desk,
                R.drawable.img_world_summit,
                R.drawable.img_court_building,
                R.drawable.img_road_construction
            )
            "Business" -> listOf(
                R.drawable.img_aba_commerce,
                R.drawable.img_lagos_skyline,
                R.drawable.img_energy_grid,
                R.drawable.img_transit_hub,
                R.drawable.img_farming_harvest
            )
            "Technology" -> listOf(
                R.drawable.img_tech_office,
                R.drawable.img_energy_grid,
                R.drawable.img_climate_earth,
                R.drawable.img_lagos_skyline
            )
            "Entertainment" -> listOf(
                R.drawable.img_afrobeats_stage,
                R.drawable.img_concert_crowd,
                R.drawable.img_cinema_reel,
                R.drawable.img_red_carpet,
                R.drawable.img_film_set,
                R.drawable.img_music_lounge
            )
            "Lifestyle" -> listOf(
                R.drawable.img_market_textile,
                R.drawable.img_clinic_modern,
                R.drawable.img_school_campus,
                R.drawable.img_music_lounge,
                R.drawable.img_climate_earth
            )
            "Sports" -> listOf(
                R.drawable.img_sports_arena,
                R.drawable.img_concert_crowd,
                R.drawable.img_transit_hub
            )
            else -> listOf(R.drawable.img_news_desk)
        }
        return pool[index % pool.size]
    }

    private fun topicLabelForBeat(beat: String, index: Int): String {
        val labels = when (beat) {
            "Current Affairs" -> listOf("Civic Briefing", "Policy Update", "Regional Dispatch", "World Affairs", "Public Works")
            "Business" -> listOf("Markets Watch", "SME Trade Desk", "Infrastructure Brief", "Energy & Industry", "Export Pulse")
            "Technology" -> listOf("Fintech & Payments", "AI & Policy", "Telecoms & Cloud", "Startup Signal", "Cyber Safety")
            "Entertainment" -> listOf("Music Release", "Nollywood Desk", "Festival Report", "Live Stage", "Screen Review")
            "Lifestyle" -> listOf("Health & Wellness", "Style & Craft", "City Living", "Food & Travel", "Community Guide")
            "Sports" -> listOf("Matchday Brief", "NPFL & Africa Watch", "Europe & Saudi Desk", "NBA Court Watch", "Tactical Notebook")
            else -> listOf("News Desk")
        }
        return labels[index % labels.size]
    }
}
