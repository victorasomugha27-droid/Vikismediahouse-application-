package com.example.data

import com.example.R

object NewsCatalog {
    val articles: List<NewsroomArticle> = listOf(
        // ABIA STATE (6)
        NewsroomArticle(
            id = "abia_01_housing_court",
            title = "Abia Launches 172-Unit Housing Estate and Four-Storey High Court Complex",
            summary = "Umuahia adds major residential and judicial infrastructure along Finbarrs Road, featuring 16 court halls and a 1,000-seat auditorium.",
            fullBody = """
                Construction has officially begun in Umuahia on two landmark civic developments led by Governor Alex Otti’s administration: the 172-unit Pocket Layout Housing Estate along Finbarrs Road on the former Abia Hotels site and a new four-storey High Court complex.

                The housing initiative is structured to expand modern urban accommodation near the state capital’s administrative corridor, pairing residential apartments with upgraded internal roads and drainage. Adjacent to the broader civic upgrade, the judicial complex will house 16 courtroom halls alongside a 1,000-seat auditorium designed to ease caseload congestion and modernize court operations.

                State officials note that both projects sit within a multi-year effort to replace aging public assets with durable, income-generating and service-oriented infrastructure. Legal practitioners and urban planners across Umuahia welcomed the flag-off as a timely investment in public institutions.

                Credit: The Whistler
            """.trimIndent(),
            category = "Abia State",
            sourceName = "The Whistler",
            sourceUrl = "https://thewhistler.ng",
            imageResId = R.drawable.img_court_building,
            publishedLabel = "Umuahia"
        ),
        NewsroomArticle(
            id = "abia_02_aba_roads",
            title = "Aba Road Reconstruction Advances to Old Express and Uratta Corridors",
            summary = "Following work on Port Harcourt, Ohanku, and Obohia Roads, engineering teams widen drainage and asphalt upgrades across key commercial arteries.",
            fullBody = """
                Road renewal work across Aba has shifted into a new phase with full reconstruction underway along Old Express Road and Uratta Road. The corridors serve thousands of daily commuters, market suppliers, and small workshops linking Ariaria and adjoining industrial zones.

                Engineers on site have focused first on expanded stormwater channels before laying reinforced asphalt designed to withstand heavy freight traffic during peak rainy seasons. Recent completions and major progress along Port Harcourt Road, Ohanku Road, and Obohia Road have already shortened travel times for traders moving goods between Aba and neighboring states.

                Local business associations report that smoother access is encouraging workshop owners to expand delivery routes and extend operating hours across the commercial hub.

                Credit: Premium Times
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_road_construction,
            publishedLabel = "Aba"
        ),
        NewsroomArticle(
            id = "abia_03_budget_salary",
            title = "Abia Enacts ₦1.2 Trillion 2027 Budget While Clearing Worker Arrears",
            summary = "Nearly 70,000 civil servants and local government workers receive 13th-month pay alongside settlements covering 2011–2015 gratuity backlogs.",
            fullBody = """
                Governor Alex Otti has signed Abia State’s ₦1.2 trillion 2027 appropriation into law, anchoring fiscal planning around capital works, health systems, public schools, and sustained civil service stability.

                Alongside the budget assent, the state government disbursed 13th-month salaries to nearly 70,000 civil servants and local government employees, closing the year with strengthened household morale across all 17 LGAs. Officials also confirmed continued clearance of long-standing gratuity arrears dating back to the 2011–2015 period.

                Economic observers point out that combining timely payroll obligations with structured debt clearance is helping restore confidence in public-sector employment and local retail spending throughout Umuahia and Aba.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_abia_newsroom,
            publishedLabel = "Governance"
        ),
        NewsroomArticle(
            id = "abia_04_healthcare_model",
            title = "National Council Adopts Abia Primary Healthcare Model as Benchmark",
            summary = "Revitalized community clinics under Project Ekwu Eme win national recognition alongside free international surgical outreach missions.",
            fullBody = """
                Abia State’s grassroots healthcare overhaul, known locally as Project Ekwu Eme, has been formally endorsed by the National Council on Health as a reference standard for primary care renewal across Nigeria.

                Hundreds of primary healthcare centres across rural and urban wards have undergone structural renovation, diagnostic equipping, and staffing upgrades. In parallel, the state is expanding tertiary capacity across all three senatorial zones, strengthening facilities in Aba, Umuahia’s Amachara district, and Umunnato in Alayi.

                The momentum has attracted sustained international medical collaborations, including 2026 surgical and screening outreaches partnering local clinicians with visiting specialists from the United States and Belgium.

                Credit: The Sun Nigeria
            """.trimIndent(),
            category = "Abia State",
            sourceName = "The Sun Nigeria",
            sourceUrl = "https://thesun.ng",
            imageResId = R.drawable.img_clinic_modern,
            publishedLabel = "Health"
        ),
        NewsroomArticle(
            id = "abia_05_agro_portfolio",
            title = "Abia Unveils ₦578.2 Billion Agricultural Investment Portfolio",
            summary = "Twelve targeted value chains and RAAMP rural logistics roads aim to scale commercial farming and agro-processing across the state.",
            fullBody = """
                Abia State has presented a ₦578.2 billion agricultural investment portfolio covering 12 priority sectors, positioning cassava, palm produce, poultry, and agro-processing hubs for expanded private-sector funding.

                The portfolio complements ongoing World Bank-backed Rural Access and Agricultural Marketing Project upgrades, which are connecting farming settlements to modern agro-logistics markets in communities such as Obinto, Uzuakoli, and Ndoru.

                By reducing post-harvest losses and lowering haulage costs between rural farms and urban buyers, state agriculture planners expect stronger farmer incomes and greater food-price stability across southeastern Nigeria.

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
            title = "Green Electric Buses and Rural Power Restoration Expand Across Abia",
            summary = "Zero-emission commuter fleets begin linking Umuahia, Aba, Bende, Arochukwu, and Ikwuano while dozens of communities reconnect to electricity.",
            fullBody = """
                Commuters traveling between Umuahia, Aba, Bende, Arochukwu, and Ikwuano are experiencing cleaner, quieter public transit following the rollout of electric buses under Abia State’s green mobility pilot. Construction on modern supporting hubs, including the Aba Bus Terminal, is progressing in tandem to streamline scheduling and passenger safety.

                Simultaneously, electricity restoration initiatives have brought dozens of rural and semi-urban communities back onto reliable supply after years of outages, complementing industrial ring-fence generation supporting Aba’s manufacturing base.

                Together, cleaner transit and steadier power supply are expected to ease household transport costs while supporting artisans, schools, and cold-chain businesses across the state.

                Credit: Tribune Online
            """.trimIndent(),
            category = "Abia State",
            sourceName = "Tribune Online",
            sourceUrl = "https://tribuneonlineng.com",
            imageResId = R.drawable.img_transit_hub,
            publishedLabel = "Infrastructure"
        ),

        // NIGERIA (6)
        NewsroomArticle(
            id = "ng_01_gdp_inflation",
            title = "Nigeria Records 4.99% Real GDP Growth in Third Quarter as Inflation Eases",
            summary = "Services, telecoms, and trade buoy quarterly expansion while headline inflation moderates toward 13.92%.",
            fullBody = """
                Fresh national accounts data show Nigeria’s economy expanded by 4.99 percent in real terms during the third quarter of 2026, reflecting resilient momentum across non-oil services, telecommunications, financial institutions, and domestic commerce.

                Over the same cycle, headline inflation moderated to roughly 13.92 percent, offering cautious relief to households and manufacturers navigating input costs over the past two years. Analysts credit steadier food harvests and improved foreign-exchange liquidity for helping slow price acceleration.

                Economists emphasize that sustaining momentum will require consistent power reliability, efficient transport corridors, and lower borrowing costs for small and medium-sized enterprises.

                Credit: Premium Times
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_lagos_skyline,
            publishedLabel = "Economy"
        ),
        NewsroomArticle(
            id = "ng_02_fdi_revenue",
            title = "Federal Revenue Reaches ₦26.14 Trillion as FDI Climbs to $4 Billion",
            summary = "Fiscal planners anchor long-term $1 trillion economy ambitions on rising non-oil collections and renewed investor inflows.",
            fullBody = """
                Nigeria’s statutory revenue collections reached ₦26.14 trillion between January and October 2026, supported by broadened tax administration and stronger non-oil receipts. Over the same reporting window, foreign direct investment climbed toward $4 billion across energy, manufacturing, and digital infrastructure.

                Federal economic policymakers say the gains reinforce Nigeria’s broader ambition to scale toward a $1 trillion economy by 2030 through diversified exports, domestic value addition, and predictable investment rules.

                Business chambers note that while capital inflows are improving, consistent policy clarity and transparent procurement remain decisive for turning commitments into lasting jobs.

                Credit: Leadership Newspaper
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Leadership Newspaper",
            sourceUrl = "https://leadership.ng",
            imageResId = R.drawable.img_news_desk,
            publishedLabel = "Business"
        ),
        NewsroomArticle(
            id = "ng_03_ict_gdp",
            title = "Information and Communications Sector Contributes 11.74% to Real GDP",
            summary = "Fintech platforms, broadband expansion, and cloud startups cement digital services as a cornerstone of Nigeria’s economy.",
            fullBody = """
                Digital technology and telecommunications have reinforced their role as one of Nigeria’s strongest economic pillars, contributing 11.74 percent to real gross domestic product in the second quarter of 2026.

                Growth has been propelled by expanding mobile internet adoption, digital payments processing, software outsourcing hubs, and enterprise cloud services operated by local founders in Lagos, Abuja, Port Harcourt, and Enugu.

                Sector leaders highlight that deeper rural fiber access and predictable power supply could unlock even wider participation for students, freelancers, and regional small businesses.

                Credit: NITDA Official Bulletin
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "NITDA Official Bulletin",
            sourceUrl = "https://nitda.gov.ng",
            imageResId = R.drawable.img_tech_office,
            publishedLabel = "Technology"
        ),
        NewsroomArticle(
            id = "ng_04_mtn_infra",
            title = "MTN Nigeria Commits ₦1.3 Trillion to 2026 Network Infrastructure Upgrade",
            summary = "Major capital outlay focuses on fiber capacity, 5G reach, rural connectivity, and renewable-backed base stations.",
            fullBody = """
                Telecommunications operator MTN Nigeria has earmarked ₦1.3 trillion for network infrastructure investments in 2026, targeting stronger voice reliability, faster broadband throughput, and expanded coverage in underserved towns.

                A substantial share of the spending is directed toward fiber backhaul resilience, site modernization, and hybrid energy systems designed to keep towers online despite grid fluctuations and elevated fuel expenses.

                Industry watchers say large-scale telecom capital expenditures are essential to support streaming media, digital banking, remote work, and online commerce across all six geopolitical zones.

                Credit: The Guardian Nigeria
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "The Guardian Nigeria",
            sourceUrl = "https://guardian.ng",
            imageResId = R.drawable.img_energy_grid,
            publishedLabel = "Telecoms"
        ),
        NewsroomArticle(
            id = "ng_05_rail_transit",
            title = "Urban Rail and Port Upgrades Accelerate Around Lagos Green Line",
            summary = "Transit expansion plans pair new commuter rail phases with higher Abuja–Kaduna service frequency and port logistics modernization.",
            fullBody = """
                Nigeria’s public transport modernization push is advancing across both urban commuter rail and inter-state corridors, highlighted by planning milestones for the Lagos Green Line alongside expanded Abuja–Kaduna rail frequencies.

                Transport infrastructure partners say tighter coordination between sea ports, cargo yards, and passenger lines is central to cutting gridlock and reducing freight expenses for manufacturers moving goods inland.

                Regular commuters emphasize that dependable timetables, safe stations, and affordable electronic ticketing will be the clearest measures of long-term success.

                Credit: Aluko & Oyebode Infrastructure Review
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Aluko & Oyebode Review",
            sourceUrl = "https://www.aluko-oyebode.com",
            imageResId = R.drawable.img_transit_hub,
            publishedLabel = "Transport"
        ),
        NewsroomArticle(
            id = "ng_06_school_reform",
            title = "Public Schools Upgrade Classrooms and Technical Curricula Nationwide",
            summary = "State education ministries accelerate perimeter fencing, smart classroom pilots, and dual-mandate vocational pathways.",
            fullBody = """
                Across multiple Nigerian states, education authorities are pairing physical classroom renovation with practical curriculum updates aimed at improving student safety and career readiness.

                Recent initiatives include perimeter fencing, solar-backed digital learning rooms, and updated legislation allowing technical colleges to offer expanded degree and vocational mandates side by side.

                Parents and educators say consistent teacher training, laboratory materials, and reliable maintenance funding remain vital to turning renovated campuses into measurable learning gains.

                Credit: Federal Ministry of Information
            """.trimIndent(),
            category = "Nigeria",
            sourceName = "Federal Ministry of Information",
            sourceUrl = "https://fmino.gov.ng",
            imageResId = R.drawable.img_school_campus,
            publishedLabel = "Education"
        ),

        // ENTERTAINMENT (6)
        NewsroomArticle(
            id = "ent_01_davido_burna",
            title = "Davido and Burna Boy Share Landmark Stage Reunion at Flytime Fest",
            summary = "Two of Afrobeats’ biggest stars surprise fans inside Eko Convention Centre with a joint live performance of 'Last Last'.",
            fullBody = """
                Audience members at the Eko Convention Centre in Lagos witnessed one of the defining live music moments of the year when Davido and Burna Boy appeared side by side during Flytime Fest 2026.

                Their unexpected joint performance of Burna Boy’s global anthem “Last Last” drew roaring applause across the packed auditorium and immediately trended across fan communities in Nigeria and the diaspora.

                Music critics described the reunion as a celebratory milestone for Afrobeats unity, underscoring the camaraderie powering West African music’s global stage presence.

                Credit: Legit.ng
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Legit.ng",
            sourceUrl = "https://www.legit.ng",
            imageResId = R.drawable.img_concert_crowd,
            publishedLabel = "Music"
        ),
        NewsroomArticle(
            id = "ent_02_wizkid_10b",
            title = "Wizkid Becomes First African Artist to Cross 10 Billion Spotify Streams",
            summary = "Fifteen years into his recording career, the Lagos superstar achieves a historic global streaming benchmark across all credits.",
            fullBody = """
                Wizkid has set an unprecedented streaming milestone in 2026, becoming the first African recording artist to surpass 10 billion streams on Spotify across lead and featured credits.

                The achievement caps 15 years of chart-spanning hits that introduced Nigerian pop melodies, subtle highlife sensibilities, and collaborations with international stars to audiences on every continent.

                Industry observers say the landmark reflects both deep catalog replay value and the rapid rise of young African listeners driving global music charts.

                Credit: ThisDay Live
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "ThisDay Live",
            sourceUrl = "https://www.thisdaylive.com",
            imageResId = R.drawable.img_afrobeats_stage,
            publishedLabel = "Music"
        ),
        NewsroomArticle(
            id = "ent_03_burna_shakira",
            title = "Burna Boy and Shakira’s 'Dai Dai' Sets World Cup Anthem Chart Record",
            summary = "The official 2026 FIFA World Cup theme blends Afrobeats percussion with Latin pop energy to top global playlists.",
            fullBody = """
                The collaboration between Burna Boy and Colombian superstar Shakira on “Dai Dai,” the official theme song of the 2026 FIFA World Cup, has achieved the highest Billboard chart debut ever recorded by a World Cup anthem.

                Built around vibrant African drum patterns, brass swells, and multilingual choruses, the single turned stadium celebrations and fan festivals into a cross-continental soundscape throughout the tournament year.

                Booking agents note that the track’s success has widened demand for Nigerian producers and live instrumentalists across major global sporting and cultural events.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_music_lounge,
            publishedLabel = "Global Music"
        ),
        NewsroomArticle(
            id = "ent_04_fela_grammy",
            title = "Fela Kuti Receives Posthumous Grammy Lifetime Achievement Award",
            summary = "Afrobeat pioneer honored at the 68th Grammy Special Merit ceremony as family members accept the historic recognition.",
            fullBody = """
                Nigerian music legend Fela Anikulapo Kuti has been posthumously honored with a Lifetime Achievement Award at the 2026 Grammy Special Merit Awards, becoming the first Nigerian musician to receive the prestigious career tribute.

                Members of the Kuti family, including Yeni and Femi Kuti, accepted the honor on behalf of the Afrobeat originator whose fearless horns, polyrhythms, and social commentary reshaped contemporary music worldwide.

                In the same Grammy cycle, Nigerian nominees including Burna Boy, Davido, Omah Lay, Ayra Starr, and Wizkid earned prominent nods across global and African music categories.

                Credit: OkayAfrica
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "OkayAfrica",
            sourceUrl = "https://www.okayafrica.com",
            imageResId = R.drawable.img_cinema_reel,
            publishedLabel = "Awards"
        ),
        NewsroomArticle(
            id = "ent_05_funke_boxoffice",
            title = "Funke Akindele’s 'Behind the Scenes' Breaks West African Box Office Record",
            summary = "The hit feature extends Akindele’s commercial streak while drawing renewed investment into Nigerian cinema distribution.",
            fullBody = """
                Filmmaker and actress Funke Akindele has achieved another towering box office milestone as her feature “Behind the Scenes” surged past previous regional benchmarks to become West Africa’s highest-grossing theatrical release of all time.

                Strong word-of-mouth attendance across Lagos, Abuja, Port Harcourt, and Aba cinemas reinforced the growing appetite for polished Nigerian storytelling tailored to theatrical group outings.

                Distributors credit sharper audience marketing, festive release windows, and improved screen quality for helping local productions outperform major imported titles week after week.

                Credit: ThisDay Live
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "ThisDay Live",
            sourceUrl = "https://www.thisdaylive.com",
            imageResId = R.drawable.img_red_carpet,
            publishedLabel = "Nollywood"
        ),
        NewsroomArticle(
            id = "ent_06_headies_asake",
            title = "Headies Nominations and Streaming Charts Spotlight New Nigerian Wave",
            summary = "Asake tops Spotify Nigeria streaming rankings while Davido’s 'Oriade' sets opening-day marks ahead of the 18th Headies in Toronto.",
            fullBody = """
                Preparations are gathering pace for the 18th Headies Awards in Toronto following the release of a competitive nominations list celebrating both veteran hitmakers and fast-rising street-pop and alternative voices.

                Meanwhile, year-end streaming tallies placed Asake at the summit of Spotify’s most-streamed artists in Nigeria on the strength of his blockbuster album era, while Davido’s sixth studio project “Oriade” set opening-day streaming records upon release.

                Together with strong international festival headlines from Portugal to London, 2026 closes as another landmark commercial season for Nigerian music exports.

                Credit: Premium Times
            """.trimIndent(),
            category = "Entertainment",
            sourceName = "Premium Times",
            sourceUrl = "https://www.premiumtimesng.com",
            imageResId = R.drawable.img_film_set,
            publishedLabel = "Culture"
        ),

        // SPORTS (6)
        NewsroomArticle(
            id = "spt_01_super_eagles",
            title = "Super Eagles Turn Focus to 2027 AFCON Qualifiers After Bronze Finish",
            summary = "Following penalty victory over Egypt for AFCON bronze in Morocco, coaching staff overhaul tactical depth for the next campaign.",
            fullBody = """
                Nigeria’s Super Eagles are entering a decisive rebuild phase as attention shifts squarely toward the 2027 Africa Cup of Nations qualifiers after a mixed calendar year.

                The senior men’s side opened 2026 on a high by clinching bronze at the 2025 AFCON in Morocco, outlasting Egypt 4–2 on penalties after a disciplined goalless draw. However, subsequent setbacks underscored the urgency of sharper midfield balance and squad continuity ahead of the next tournament cycle.

                Supporters are watching incoming call-ups closely as emerging European-based and domestic talents compete for regular starting shirts.

                Credit: Pulse Nigeria
            """.trimIndent(),
            category = "Sports",
            sourceName = "Pulse Nigeria",
            sourceUrl = "https://www.pulse.ng",
            imageResId = R.drawable.img_sports_arena,
            publishedLabel = "Football"
        ),
        NewsroomArticle(
            id = "spt_02_super_falcons",
            title = "Super Falcons Set to Debut New Adidas Kit Era in Olympic Qualifier",
            summary = "Nigeria’s women’s side prepares for a crucial clash against Morocco under the NFF’s $8.5 million annual apparel partnership.",
            fullBody = """
                The Super Falcons will become the first Nigerian national team to step onto the pitch in newly unveiled Adidas match kits when they face Morocco in their third-round Los Angeles 2028 Olympic qualifier.

                The Nigeria Football Federation’s $8.5 million-a-year partnership with Adidas concludes an 11-year run with Nike and ushers in a fresh commercial chapter across both senior and youth squads.

                Following a challenging WAFCON quarter-final exit, players and former internationals alike have called for consistent camp logistics and equitable backing to sustain Nigeria’s proud women’s football legacy.

                Credit: Soccernet.ng
            """.trimIndent(),
            category = "Sports",
            sourceName = "Soccernet.ng",
            sourceUrl = "https://soccernet.ng",
            imageResId = R.drawable.img_hero_studio,
            publishedLabel = "Women’s Football"
        ),
        NewsroomArticle(
            id = "spt_03_caf_awards",
            title = "Lagos Hosts 2026 CAF Awards as Hakimi and Mané Claim Top Honours",
            summary = "Africa’s football elite gather in Nigeria’s commercial capital to celebrate standout club and international performances.",
            fullBody = """
                Football legends, coaches, and national federation leaders converged on Lagos for the 2026 Confederation of African Football Awards, turning the city into the continent’s sporting spotlight for the evening.

                Achraf Hakimi captured consecutive African Player of the Year honours after an exceptional club and national season, while Senegal icon Sadio Mané received the CAF Excellence Award recognizing enduring leadership and inspiration across African football.

                Local organizers praised the smooth showcase and strong youth fan engagement across Lagos venues during awards week.

                Credit: LiveScore News
            """.trimIndent(),
            category = "Sports",
            sourceName = "LiveScore News",
            sourceUrl = "https://www.livescore.com",
            imageResId = R.drawable.img_red_carpet,
            publishedLabel = "Awards"
        ),
        NewsroomArticle(
            id = "spt_04_europe_stars",
            title = "Dele-Bashiru Wins Supercoppa With Lazio as Yira Sor Nets Cup Brace",
            summary = "Nigerian internationals enjoy standout mid-season form across Italy and Turkey ahead of upcoming window fixtures.",
            fullBody = """
                Midfielder Fisayo Dele-Bashiru helped Lazio lift the Supercoppa Italiana after a hard-fought 2–1 triumph over Inter Milan, adding major silverware to his breakthrough European campaign.

                In Turkey, forward Yira Sor struck twice to power Amedspor to a 3–1 victory in domestic cup action, showcasing composed finishing inside the penalty area.

                With the January transfer window and international fixtures approaching, Nigerian scouts are closely tracking form lines across Serie A, Süper Lig, and top continental leagues.

                Credit: Punch Newspapers
            """.trimIndent(),
            category = "Sports",
            sourceName = "Punch Newspapers",
            sourceUrl = "https://punchng.com",
            imageResId = R.drawable.img_sports_arena,
            publishedLabel = "Overseas"
        ),
        NewsroomArticle(
            id = "spt_05_world_cup_africa",
            title = "Africa Celebrates Record 10-Team Representation on World Cup Stage",
            summary = "Nine African contenders advance from expanded group battles while CAS confirms ruling on the 2025 AFCON championship.",
            fullBody = """
                The expanded 2026 FIFA World Cup marked a watershed tournament for African football, with 10 nations from the continent competing on the global stage and nine progressing deeper into knockout contention.

                Elsewhere in continental governance, the Court of Arbitration for Sport formally reinstated Senegal as champions of the 2025 Africa Cup of Nations, bringing closure to months of legal debate among federations and supporters.

                Commentators highlight that deeper academy investment and tactical coaching exchanges are narrowing historic gaps between Africa and traditional football powerhouses.

                Credit: SuperSport
            """.trimIndent(),
            category = "Sports",
            sourceName = "SuperSport",
            sourceUrl = "https://supersport.com",
            imageResId = R.drawable.img_concert_crowd,
            publishedLabel = "World Football"
        ),
        NewsroomArticle(
            id = "spt_06_noc_asaba",
            title = "Habu Gumel Wins Sixth Term at Nigeria Olympic Committee Congress",
            summary = "Asaba elective assembly extends Gumel’s leadership while former basketball star Olumide Oyedeji joins the executive board.",
            fullBody = """
                Delegates at the Nigeria Olympic Committee elective congress in Asaba, Delta State, returned Habu Gumel unopposed for a sixth term as president, extending his tenure at the helm of Nigeria’s Olympic movement beyond two decades.

                Former national basketball captain Olumide Oyedeji was also elected Third Vice-President, bringing athlete representation directly into strategic planning ahead of the next Commonwealth and Olympic cycles.

                Stakeholders across athletics, boxing, and basketball reiterated calls for steady grassroots funding, timely athlete welfare, and transparent federation administration.

                Credit: AllAfrica Sports
            """.trimIndent(),
            category = "Sports",
            sourceName = "AllAfrica Sports",
            sourceUrl = "https://allafrica.com",
            imageResId = R.drawable.img_school_campus,
            publishedLabel = "Olympics"
        ),

        // WORLD (6)
        NewsroomArticle(
            id = "wld_01_climate_15c",
            title = "Global Climate Trackers Warn 1.5°C Warming Threshold Remains Under Strain",
            summary = "Annual scientific assessments and WMO bulletins urge faster clean-energy deployment to limit extreme heat and coastal risks.",
            fullBody = """
                Leading climate researchers publishing the 2026 Ten New Insights in Climate Science report alongside World Meteorological Organization alerts warn that average global temperatures continue pressing against the 1.5°C Paris Agreement benchmark.

                Scientists emphasize that every fraction of a degree matters for tropical agriculture, coastal flood resilience, and urban cooling demands across West Africa, South Asia, and island nations.

                Accelerating grid-scale solar storage, methane reduction, and climate-smart urban design remains the most practical path to lowering economic shocks over the coming decade.

                Credit: European Space Agency
            """.trimIndent(),
            category = "World",
            sourceName = "European Space Agency",
            sourceUrl = "https://www.esa.int",
            imageResId = R.drawable.img_climate_earth,
            publishedLabel = "Climate"
        ),
        NewsroomArticle(
            id = "wld_02_high_seas_elnino",
            title = "High Seas Treaty Enters Into Force Amid Strong El Niño Weather Shifts",
            summary = "New ocean conservation rules take effect globally while unusual Pacific warmth disrupts monsoons and forest fire seasons.",
            fullBody = """
                Marine conservation reached a historic legal milestone in 2026 as the global High Seas Treaty formally entered into force, creating binding frameworks to protect biodiversity across international waters beyond national borders.

                The diplomatic advance arrived alongside a powerful El Niño weather phase that scientists linked to shifting monsoon patterns, severe dry spells, and heightened wildfire pressures across the Amazon and Southeast Asia.

                Environmental policy groups stress that effective satellite monitoring and equitable funding will determine how rapidly nations translate treaty commitments into protected marine corridors.

                Credit: World Resources Institute
            """.trimIndent(),
            category = "World",
            sourceName = "World Resources Institute",
            sourceUrl = "https://www.wri.org",
            imageResId = R.drawable.img_world_summit,
            publishedLabel = "Environment"
        ),
        NewsroomArticle(
            id = "wld_03_cop31_antalya",
            title = "COP31 Climate Talks in Antalya Face Tough Divide on Adaptation Finance",
            summary = "Delegates under Türkiye and Australia presidency push for concrete fossil-fuel transition timelines and developing-nation support.",
            fullBody = """
                Negotiators gathered in Antalya for the COP31 climate summit confronted stubborn disagreements over fossil-fuel phaseout timelines and the scale of direct adaptation financing owed to climate-vulnerable countries.

                Jointly guided by Türkiye and Australia, plenary sessions drew intense advocacy from African and island-state coalitions seeking grant-based funding rather than debt-heavy loans for flood defenses and clean power grids.

                Observers note that practical bilateral clean-tech partnerships are steadily moving forward even as multilateral consensus remains difficult.

                Credit: World Economic Forum
            """.trimIndent(),
            category = "World",
            sourceName = "World Economic Forum",
            sourceUrl = "https://www.weforum.org",
            imageResId = R.drawable.img_world_summit,
            publishedLabel = "Diplomacy"
        ),
        NewsroomArticle(
            id = "wld_04_tech_diplomacy",
            title = "Global Leaders Draft New Frameworks to Govern $24 Trillion Digital Economy",
            summary = "UNESCO forum highlights the urgent need to include developing nations in shared rules for AI safety and cross-border data.",
            fullBody = """
                With the global digital economy now valued near $24 trillion and spanning more than 140 separate data protection laws, foreign ministries are treating technology diplomacy as a core pillar of international relations.

                At the Tech Diplomacy Global Forum hosted at UNESCO in Paris, delegates underscored that more than 170 developing nations still lack dedicated tech-diplomacy representation even as AI and cloud governance rules reshape trade and education.

                Advocates urged shared safety standards that balance innovation with privacy, transparency, and fair digital market access for emerging economies.

                Credit: UNESCO
            """.trimIndent(),
            category = "World",
            sourceName = "UNESCO",
            sourceUrl = "https://www.unesco.org",
            imageResId = R.drawable.img_tech_office,
            publishedLabel = "Global Tech"
        ),
        NewsroomArticle(
            id = "wld_05_space_economy",
            title = "Commercial Space Industry Enters Industrial Phase as Africa Expands Satellite Use",
            summary = "Reusable rocket trials and direct-to-device constellations lower launch barriers while regional agencies prioritize earth observation.",
            fullBody = """
                Commercial spaceflight moved decisively from experimental demonstration to routine industrialization in 2026, buoyed by reusable launch testing and expanding satellite constellations built for direct-to-device mobile connectivity.

                Across Africa, conferences such as the Africa Space Economy, Innovation and Communication Conference highlighted practical priorities: satellite crop mapping, flood forecasting, maritime security, and rural broadband links.

                Analysts expect steady growth in public-private space partnerships as governments seek dependable earth-observation data for agriculture and infrastructure planning.

                Credit: NASRDA Newsroom
            """.trimIndent(),
            category = "World",
            sourceName = "NASRDA Newsroom",
            sourceUrl = "https://nasrda.gov.ng",
            imageResId = R.drawable.img_energy_grid,
            publishedLabel = "Science"
        ),
        NewsroomArticle(
            id = "wld_06_global_economy",
            title = "India Leads Major-Economy Growth Amid Global Energy and Trade Realignment",
            summary = "Resilient domestic services offset tariff friction and Middle East supply ripples across global commodity markets.",
            fullBody = """
                Global trade watchers navigating shifting tariffs and periodic energy supply disruptions across the Middle East point to India as one of the fastest-growing major economies of 2026, propelled by manufacturing expansion, digital services, and domestic consumption.

                Elsewhere, central banks and finance ministries have focused on domestic resilience—diversifying critical semiconductor supply lines and accelerating local renewable electricity to shield industries from sudden price spikes.

                Economists note that agile regional trade blocs across Asia and Africa are capturing new investment flows as global firms spread supply risk more evenly.

                Credit: S&P Global Market Intelligence
            """.trimIndent(),
            category = "World",
            sourceName = "S&P Global",
            sourceUrl = "https://www.spglobal.com",
            imageResId = R.drawable.img_lagos_skyline,
            publishedLabel = "World Economy"
        )
    )
}
