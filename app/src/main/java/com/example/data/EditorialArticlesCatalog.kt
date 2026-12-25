package com.example.data

import com.example.R

/**
 * Original editorial articles, opinion columns, and newsroom beat filtering helpers.
 */
object EditorialArticlesCatalog {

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
}
