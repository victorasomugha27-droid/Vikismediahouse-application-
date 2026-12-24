package com.example.data

import com.example.R

object NewsCatalog {
    private const val IMG_ALEX_OTTI = "https://upload.wikimedia.org/wikipedia/commons/9/9a/Alex_otti.jpg"
    private const val IMG_ABA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/26/Aerial_view_of_Aba.jpg/330px-Aerial_view_of_Aba.jpg"
    private const val IMG_UMUAHIA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/50/Abia_state_tower.jpg/330px-Abia_state_tower.jpg"
    private const val IMG_ABIA_MAP = "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/df/Nigeria_-_Abia.svg/330px-Nigeria_-_Abia.svg.png"
    private const val IMG_ELECTRIC_BUS = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c0/Autobuses_el%C3%A9ctricos_BYD_en_Bogot%C3%A1.jpg/330px-Autobuses_el%C3%A9ctricos_BYD_en_Bogot%C3%A1.jpg"
    private const val IMG_SOLAR = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/26/Electrical_and_Mechanical_Services_Department_Headquarters_Photovoltaics.jpg/330px-Electrical_and_Mechanical_Services_Department_Headquarters_Photovoltaics.jpg"
    private const val IMG_TINUBU = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Bola_Tinubu_portrait.jpg/330px-Bola_Tinubu_portrait.jpg"
    private const val IMG_APC = "https://upload.wikimedia.org/wikipedia/en/2/23/All_Progressives_Congress_logo.png"
    private const val IMG_PDP = "https://upload.wikimedia.org/wikipedia/en/6/62/Logo_of_the_Peoples_Democratic_Party_%28Nigeria%29.png"
    private const val IMG_LP = "https://upload.wikimedia.org/wikipedia/en/5/5f/Labour_Party_%28Nigeria%29_logo.png"
    private const val IMG_ATIKU = "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5d/Atiku_Abubakar_2023.jpg/330px-Atiku_Abubakar_2023.jpg"
    private const val IMG_PETER_OBI = "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/03/H.E._Peter_Obi_%28cropped%29.jpg/330px-H.E._Peter_Obi_%28cropped%29.jpg"
    private const val IMG_LAGOS = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Lagos-centre-from-executive-lounge-Continental-hotel-2026-IMG_7970.jpg/330px-Lagos-centre-from-executive-lounge-Continental-hotel-2026-IMG_7970.jpg"
    private const val IMG_ABUJA = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1b/Abuja_heritages_30.jpg/330px-Abuja_heritages_30.jpg"
    private const val IMG_SENATE = "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d5/Nigerian_Senate_2026.svg/330px-Nigerian_Senate_2026.svg.png"
    private const val IMG_CBN = "https://thumb.wikimedia.org/wikipedia/en/thumb/3/35/Central_Bank_of_Nigeria_logo.svg/330px-Central_Bank_of_Nigeria_logo.svg.png"
    private const val IMG_MTN = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2a/MTN_2022_logo.svg/330px-MTN_2022_logo.svg.png"
    private const val IMG_NIGERIA_FLAG = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/79/Flag_of_Nigeria.svg/330px-Flag_of_Nigeria.svg.png"

    private val localAndNational: List<NewsroomArticle> = listOf(
        // ABIA STATE (7) — matched to Alex Otti, Aba aerial, Abia Tower Umuahia, Abia map, Electric Bus, Solar
        NewsroomArticle(
            id = "abia_01_housing_court",
            title = "Abia Launches 172-Unit Housing Estate and Four-Storey High Court Complex",
            summary = "Governor Alex Otti flags off residential apartments along Finbarrs Road and a 16-hall High Court complex in Umuahia.",
            fullBody = """
                Construction has officially begun in Umuahia on two landmark civic developments led by Governor Alex Otti’s administration: the 172-unit Pocket Layout Housing Estate along Finbarrs Road on the former Abia Hotels site and a new four-storey High Court complex.

                The housing initiative expands modern urban accommodation near the state capital’s administrative corridor, pairing apartments with upgraded internal roads and drainage. The judicial complex houses 16 courtroom halls alongside a 1,000-seat auditorium designed to modernize court operations.

                State officials note that both projects sit within a multi-year effort to replace aging public assets with durable infrastructure serving residents across Umuahia.

                Credit: The Whistler
            """.trimIndent(),
            category = "Abia State",
            sourceName = "The Whistler",
            sourceUrl = "https://thewhistler.ng",
            imageResId = R.drawable.img_court_building,
            imageUrl = IMG_UMUAHIA,
            publishedLabel = "Umuahia"
        ),
        NewsroomArticle(
            id = "abia_02_aba_roads",
            title = "Aba Road Reconstruction Advances to Old Express and Uratta Corridors",
            summary = "Following Port Harcourt, Ohanku, and Obohia Roads, engineering teams widen drainage and asphalt upgrades across Aba.",
            fullBody = """
                Road renewal work across Aba has shifted into a new phase with full reconstruction underway along Old Express Road and Uratta Road. The corridors serve thousands of daily commuters, market suppliers, and workshops linking Ariaria and adjoining industrial zones.

                Engineers focused first on expanded stormwater channels before laying reinforced asphalt built for heavy freight traffic. Earlier progress along Port Harcourt Road, Ohanku Road, and Obohia Road has already shortened delivery times for traders moving goods across Aba.

                Credit: Premium Times
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_road_construction,
            imageUrl = IMG_ABA,
            publishedLabel = "Aba"
        ),
        NewsroomArticle(
            id = "abia_03_budget_salary",
            title = "Governor Alex Otti Signs ₦1.2 Trillion 2027 Budget and Clears Arrears",
            summary = "Nearly 70,000 civil servants receive 13th-month pay alongside settlements covering 2011–2015 gratuity backlogs.",
            fullBody = """
                Governor Alex Otti has signed Abia State’s ₦1.2 trillion 2027 appropriation into law, anchoring fiscal planning around capital works, health systems, public schools, and sustained civil service stability.

                Alongside the budget assent, the state government disbursed 13th-month salaries to nearly 70,000 civil servants and local government employees while continuing clearance of gratuity arrears dating back to 2011–2015.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_abia_newsroom,
            imageUrl = IMG_ALEX_OTTI,
            publishedLabel = "Governance"
        ),
        NewsroomArticle(
            id = "abia_04_healthcare_model",
            title = "National Council Adopts Abia Primary Healthcare Model as Benchmark",
            summary = "Project Ekwu Eme clinics across Abia’s 17 LGAs win national recognition alongside free international surgical outreaches.",
            fullBody = """
                Abia State’s grassroots healthcare overhaul, Project Ekwu Eme, has been formally endorsed by the National Council on Health as a national benchmark for primary care renewal.

                Hundreds of primary healthcare centres across all 17 LGAs have been renovated, equipped, and staffed alongside tertiary hospital upgrades in Aba, Amachara (Umuahia), and Umunnato (Alayi).

                Credit: The Sun Nigeria
            """.trimIndent(),
            category = "Abia State",
            sourceName = "The Sun Nigeria",
            sourceUrl = "https://thesun.ng",
            imageResId = R.drawable.img_clinic_modern,
            imageUrl = IMG_ABIA_MAP,
            imageIsLogo = true,
            publishedLabel = "Health"
        ),
        NewsroomArticle(
            id = "abia_05_agro_portfolio",
            title = "Abia Unveils ₦578.2 Billion Agricultural Investment Portfolio",
            summary = "Twelve targeted value chains and RAAMP rural logistics roads scale commercial cassava and palm processing.",
            fullBody = """
                Abia State has presented a ₦578.2 billion agricultural investment portfolio covering 12 priority sectors, positioning cassava, palm produce, poultry, and agro-processing hubs for private investment.

                The portfolio pairs with World Bank-backed RAAMP upgrades linking farming communities to agro-logistics markets in Obinto, Uzuakoli, and Ndoru.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_farming_harvest,
            publishedLabel = "Agriculture"
        ),
        NewsroomArticle(
            id = "abia_06_electric_buses",
            title = "Electric Commuter Buses Expand Across Umuahia, Aba, and Bende",
            summary = "Zero-emission public transit connects key Abia routes while modern terminal hubs progress.",
            fullBody = """
                Commuters traveling between Umuahia, Aba, Bende, Arochukwu, and Ikwuano are experiencing cleaner public transit following the rollout of electric buses under Abia State’s green mobility pilot. Supporting works at the modern Aba Bus Terminal are progressing alongside scheduled routes.

                Credit: Tribune Online
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Tribune Online",
            sourceUrl = "https://tribuneonlineng.com",
            imageResId = R.drawable.img_transit_hub,
            imageUrl = IMG_ELECTRIC_BUS,
            publishedLabel = "Transit"
        ),
        NewsroomArticle(
            id = "abia_07_power_solar",
            title = "Solar and Grid Restoration Reconnect Dozens of Abia Communities",
            summary = "Rural settlements exit multi-year blackouts as clean energy infrastructure strengthens local commerce.",
            fullBody = """
                Dozens of rural and semi-urban communities across Abia State have been restored to electricity supply after years of outages, complementing industrial ring-fence generation supporting Aba’s manufacturing base and solar-powered community facilities.

                Credit: Tribune Online
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Tribune Online",
            sourceUrl = "https://tribuneonlineng.com",
            imageResId = R.drawable.img_energy_grid,
            imageUrl = IMG_SOLAR,
            publishedLabel = "Power"
        ),

        // NIGERIA & POLITICS (10) — official APC, PDP, LP logos + Tinubu, Atiku, Peter Obi portraits + CBN, Senate, MTN, Lagos
        NewsroomArticle(
            id = "ng_01_tinubu_campaign",
            title = "President Bola Tinubu Outlines 'From Reforms to Prosperity' Agenda",
            summary = "Speaking at a national rally in Abuja, the President defends macro-fiscal reforms ahead of the 2027 cycle.",
            fullBody = """
                President Bola Tinubu used a major Abuja rally to anchor his administration’s messaging around the theme “From Reforms to Prosperity,” arguing that petrol subsidy removal, exchange-rate unification, and tax modernization are laying groundwork for durable growth.

                Addressing supporters alongside federal lawmakers and governors, the President credited expanding non-oil exports and improved foreign reserves as early markers of recovery while pledging sustained social-credit and student-loan programs.

                Credit: The Nation Nigeria
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "The Nation Nigeria",
            sourceUrl = "https://thenationonlineng.net",
            imageResId = R.drawable.img_lagos_skyline,
            imageUrl = IMG_TINUBU,
            publishedLabel = "Presidency"
        ),
        NewsroomArticle(
            id = "ng_02_apc_abia",
            title = "APC Mobilizes State Chapters While Drawing Line on Local Coalitions",
            summary = "The All Progressives Congress reaffirms party structure in Abia State while backing federal continuity.",
            fullBody = """
                The All Progressives Congress (APC) has intensified nationwide mobilization ahead of 2027, defending economic reforms alongside its legislative majority in Abuja.

                In Abia State, APC executives pushed back against talk of an all-encompassing cross-party “Rainbow Coalition,” maintaining that state-level governorship structures remain separate even as stakeholders rally support for President Tinubu’s federal agenda and seek stronger ministerial representation.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_news_desk,
            imageUrl = IMG_APC,
            imageIsLogo = true,
            publishedLabel = "Politics"
        ),
        NewsroomArticle(
            id = "ng_03_pdp_rebuild",
            title = "PDP Rebuilds Structures Amid Debate Over Abia Presidential Alignment",
            summary = "Peoples Democratic Party figures balance national opposition repositioning with independent local strategies.",
            fullBody = """
                Leaders within the Peoples Democratic Party (PDP) continue working to rebuild ward and state structures nationwide following internal strategy debates and court rulings affecting opposition coalitions.

                In Abia State, public declarations by select PDP chieftains expressing support for President Tinubu’s re-election bid ignited spirited debate inside the party over loyalty, coalition politics, and protecting state governorship ambitions.

                Credit: Tribune Online
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Tribune Online",
            sourceUrl = "https://tribuneonlineng.com",
            imageResId = R.drawable.img_news_desk,
            imageUrl = IMG_PDP,
            imageIsLogo = true,
            publishedLabel = "Politics"
        ),
        NewsroomArticle(
            id = "ng_04_atiku_response",
            title = "Atiku Abubakar Counters Administration Over Privatization Remarks",
            summary = "Former Vice President pushes back on federal criticism and highlights alternative economic proposals.",
            fullBody = """
                Former Vice President Atiku Abubakar responded sharply to criticisms voiced at the Abuja rally over past privatization policies, urging the government to prioritize easing living costs, food inflation, and energy reliability for Nigerian households.

                Political analysts note that exchanges between ruling-party figures and leading opposition voices indicate early momentum building well ahead of formal primary timelines.

                Credit: Legit.ng
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Legit.ng",
            sourceUrl = "https://www.legit.ng",
            imageResId = R.drawable.img_news_desk,
            imageUrl = IMG_ATIKU,
            publishedLabel = "Politics"
        ),
        NewsroomArticle(
            id = "ng_05_peter_obi_lp",
            title = "Peter Obi and Labour Party Stakeholders Focus on Education and Governance",
            summary = "Opposition advocates emphasize classroom investments, healthcare delivery, and prudent public borrowing.",
            fullBody = """
                Former presidential candidate Peter Obi and Labour Party stakeholders have continued touring universities, small-business hubs, and civic forums, calling for disciplined public spending focused on education, healthcare, and small-scale manufacturing.

                Supporters argue that credible opposition dialogue strengthens accountability across both federal and state budgets.

                Credit: Premium Times
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_news_desk,
            imageUrl = IMG_PETER_OBI,
            publishedLabel = "Politics"
        ),
        NewsroomArticle(
            id = "ng_06_lp_structure",
            title = "Labour Party Advances Internal Reforms Ahead of Upcoming Polls",
            summary = "Party executives coordinate grassroots registration drives and state-level congress preparations.",
            fullBody = """
                National and state chapters of the Labour Party are reviewing organizational frameworks and digital membership tools as part of broader preparations for upcoming electoral cycles, seeking unity across regional caucuses.

                Credit: The Whistler
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "The Whistler",
            sourceUrl = "https://thewhistler.ng",
            imageResId = R.drawable.img_news_desk,
            imageUrl = IMG_LP,
            imageIsLogo = true,
            publishedLabel = "Politics"
        ),
        NewsroomArticle(
            id = "ng_07_national_assembly",
            title = "National Assembly Backs Student Loan and Infrastructure Financing Bills",
            summary = "Lawmakers advance legislative measures linking consumer credit and capital project funding to macro reforms.",
            fullBody = """
                Nigeria’s National Assembly has progressed legislative frameworks anchored around expanded student loans, consumer credit schemes, and infrastructure financing intended to cushion structural economic adjustments and spur domestic productivity.

                Credit: Premium Times
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_court_building,
            imageUrl = IMG_SENATE,
            imageIsLogo = true,
            publishedLabel = "National Assembly"
        ),
        NewsroomArticle(
            id = "ng_08_cbn_gdp",
            title = "Nigeria Records 4.99% Real GDP Growth as Inflation Moderates",
            summary = "CBN policy observers track easing headline inflation toward 13.92% alongside stronger FX liquidity.",
            fullBody = """
                Fresh national accounts data show Nigeria’s economy expanded by 4.99 percent in real terms in Q3 2026, led by services, telecommunications, financial institutions, and trade. Headline inflation simultaneously eased toward 13.92 percent amid steadier harvests and firmer Central Bank of Nigeria FX market liquidity.

                Credit: Premium Times
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_lagos_skyline,
            imageUrl = IMG_CBN,
            imageIsLogo = true,
            publishedLabel = "Economy"
        ),
        NewsroomArticle(
            id = "ng_09_mtn_infra",
            title = "MTN Nigeria Commits ₦1.3 Trillion to 2026 Network Infrastructure Upgrade",
            summary = "Capital spending prioritizes fiber capacity, 5G reach, rural connectivity, and hybrid solar towers.",
            fullBody = """
                Telecommunications leader MTN Nigeria has earmarked ₦1.3 trillion for network infrastructure upgrades in 2026, strengthening fiber backhaul, rural broadband access, and solar-backed tower resilience across the country.

                Credit: The Guardian Nigeria
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "The Guardian Nigeria",
            sourceUrl = "https://guardian.ng",
            imageResId = R.drawable.img_energy_grid,
            imageUrl = IMG_MTN,
            imageIsLogo = true,
            publishedLabel = "Telecoms"
        ),
        NewsroomArticle(
            id = "ng_10_lagos_fdi",
            title = "Lagos Services Boom Helps Drive ₦26.14T Revenue and $4B FDI Inflows",
            summary = "Commercial hubs power ICT’s 11.74% GDP contribution and renewed rail transit planning.",
            fullBody = """
                Nigeria’s statutory revenue collections reached ₦26.14 trillion between January and October 2026 while foreign direct investment climbed toward $4 billion. Lagos’ thriving fintech, creative, and transport corridors—highlighted by the Green Line rail expansion—continue anchoring non-oil growth.

                Credit: Leadership Newspaper
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Leadership Newspaper",
            sourceUrl = "https://leadership.ng",
            imageResId = R.drawable.img_lagos_skyline,
            imageUrl = IMG_LAGOS,
            publishedLabel = "Lagos"
        ),
        NewsroomArticle(
            id = "ng_11_abuja_fct",
            title = "Abuja Satellite Road and Bridge Inspections Accelerate Across FCT",
            summary = "Urban engineers expand arterial links and streetlight corridors supporting commuter safety.",
            fullBody = """
                Federal Capital Territory authorities have stepped up inspections across satellite-town arterial roads and interchanges in Abuja to ease rush-hour bottlenecks and improve commuter access between residential estates and central business districts.

                Credit: Voice of Nigeria
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Voice of Nigeria",
            sourceUrl = "https://von.gov.ng",
            imageResId = R.drawable.img_road_construction,
            imageUrl = IMG_ABUJA,
            publishedLabel = "Abuja"
        ),
        NewsroomArticle(
            id = "ng_12_nigeria_flag",
            title = "ICT Sector Contributes 11.74% to Nigeria’s Real GDP",
            summary = "Digital payments, cloud services, and broadband expansion cement tech as a national growth engine.",
            fullBody = """
                Digital technology and telecommunications accounted for 11.74 percent of Nigeria’s real GDP in Q2 2026, driven by mobile internet growth, local software hubs, and surging electronic payment volumes.

                Credit: NITDA Official Bulletin
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "NITDA Official Bulletin",
            sourceUrl = "https://nitda.gov.ng",
            imageResId = R.drawable.img_tech_office,
            imageUrl = IMG_NIGERIA_FLAG,
            imageIsLogo = true,
            publishedLabel = "Technology"
        )
    )

    val articles: List<NewsroomArticle> = localAndNational + ExtraNewsCatalog.articles
}
