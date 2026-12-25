package com.example.data

import com.example.R

object JobsAndRadioAdsCatalog {

    val radioPartnerStations: List<RadioAdStation> = listOf(
        RadioAdStation(
            id = "don_fm_103_7",
            name = "Don FM 103.7",
            frequency = "103.7 FM",
            city = "Umuahia, Abia State",
            groupName = "Don Media Group",
            audienceFocus = "Urban & youth listeners — contemporary & classic music, lifestyle, entertainment, news & sports.",
            address = "Ogu’s Oil Mill, Umuawa Alaocha Road, Ohuhu, Umuahia North LGA",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_DONFM,
            imageResId = R.drawable.img_hero_studio
        ),
        RadioAdStation(
            id = "ikoro_93_3_fm",
            name = "Ikoro 93.3 FM",
            frequency = "93.3 FM",
            city = "Umuahia, Abia State",
            groupName = "Don Media Group",
            audienceFocus = "Indigenous Igbo heritage, language, folklore, traditional music & grassroots community listeners.",
            address = "Umuawa Alaocha, Ohuhu, Umuahia North LGA, Abia State",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_IKORO,
            imageResId = R.drawable.img_abia_newsroom
        )
    )

    val radioAdPackages: List<RadioAdPackage> = listOf(
        RadioAdPackage(
            id = "rad_jingle_30s",
            stationId = "both",
            title = "30-Second Commercial Jingle Slot",
            format = "Recorded Spot",
            durationOrFreq = "30 sec • Daily rotation",
            audienceNote = "Available on Don FM 103.7, Ikoro 93.3 FM, or dual-station combo",
            priceNote = "Rate card via advert desk",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_DONFM
        ),
        RadioAdPackage(
            id = "rad_live_mention",
            stationId = "both",
            title = "Live Presenter Mention (Hype / Shout-Out)",
            format = "On-Air Live Read",
            durationOrFreq = "Morning / Drive-Time",
            audienceNote = "Natural host read connecting brands directly with active callers",
            priceNote = "Confirm time slot on WhatsApp",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_DONFM
        ),
        RadioAdPackage(
            id = "rad_igbo_community",
            stationId = "ikoro_93_3_fm",
            title = "Igbo Language Broadcast & Community Notice",
            format = "Indigenous Announcement",
            durationOrFreq = "Ikoro 93.3 FM",
            audienceNote = "Ideal for town unions, markets, events, cooperatives & public notices",
            priceNote = "Per-announcement quote",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_IKORO
        ),
        RadioAdPackage(
            id = "rad_sponsored_show",
            stationId = "both",
            title = "Sponsored Show or News Bulletin Segment",
            format = "Program Sponsorship",
            durationOrFreq = "Weekly / Monthly",
            audienceNote = "Headline opening & closing credits during news, sports, or music blocks",
            priceNote = "Custom campaign quote",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_DONFM
        ),
        RadioAdPackage(
            id = "rad_dual_combo",
            stationId = "both",
            title = "Dual-Station Launch Package (103.7 + 93.3 FM)",
            format = "Combo Campaign",
            durationOrFreq = "7–30 day burst",
            audienceNote = "Pair Don FM 103.7 urban reach with Ikoro 93.3 FM grassroots reach",
            priceNote = "Bundled quote on enquiry",
            enquiryCategory = EnquiryCategory.RADIO_ADVERT_DONFM
        ),
        RadioAdPackage(
            id = "rad_script_voice",
            stationId = "both",
            title = "Scriptwriting, Igbo/English Voice-Over & Mastering",
            format = "Audio Production",
            durationOrFreq = "3–5 business days",
            audienceNote = "Ready-to-air commercial master delivered for both FM stations",
            priceNote = "Production quote via desk",
            enquiryCategory = EnquiryCategory.JINGLES_AUDIO
        )
    )

    val jobCategories: List<String> = listOf(
        "All",
        "Media & Radio",
        "News & Editorial",
        "Tech & Digital",
        "Sales & Marketing",
        "Creative & Video"
    )

    val jobOffers: List<JobOfferItem> = listOf(
        JobOfferItem(
            id = "job_reporter_abia",
            title = "Field News Reporter (Abia State Desk)",
            company = "Viki’s Media House",
            location = "Umuahia / Aba, Abia State",
            category = "News & Editorial",
            workType = "Full-time / Contract",
            compensationNote = "Discussed at interview",
            summary = "Cover civic updates, market trade, infrastructure, and community stories with accurate sourcing and clear photos.",
            requirements = listOf(
                "Strong written English; Igbo fluency is an advantage",
                "Basic smartphone photography & voice note reporting",
                "Familiarity with Umuahia, Aba, or surrounding LGAs"
            ),
            imageResId = R.drawable.img_abia_newsroom
        ),
        JobOfferItem(
            id = "job_radio_oap",
            title = "On-Air Presenter / Show Producer (Enquiry Desk)",
            company = "Broadcast Partner Network",
            location = "Umuahia, Abia State",
            category = "Media & Radio",
            workType = "Full-time / Part-time",
            compensationNote = "Competitive — per role",
            summary = "Assist with show scripting, caller coordination, music clocks, and live radio advert reads for urban and cultural formats.",
            requirements = listOf(
                "Clear broadcast voice and confident live delivery",
                "Experience in English or Igbo presenting is a plus",
                "Reliability for morning or drive-time shifts"
            ),
            imageResId = R.drawable.img_hero_studio
        ),
        JobOfferItem(
            id = "job_ad_sales",
            title = "Media & Radio Advert Sales Executive",
            company = "Viki’s Media House Commercial Desk",
            location = "Aba & Umuahia (Hybrid)",
            category = "Sales & Marketing",
            workType = "Commission + Retainer",
            compensationNote = "Base + advert commission",
            summary = "Connect SMEs, event organizers, and brands with TV, Newsroom, Marketplace, Don FM 103.7, and Ikoro 93.3 FM ad slots.",
            requirements = listOf(
                "Proven local business relationships or sales track record",
                "Comfortable presenting packages via WhatsApp & in person",
                "Accurate tracking of client briefs and slot schedules"
            ),
            imageResId = R.drawable.img_aba_commerce
        ),
        JobOfferItem(
            id = "job_video_editor",
            title = "Video Editor & Short-Form Reels Producer",
            company = "Viki’s Media House Production",
            location = "Remote / Umuahia",
            category = "Creative & Video",
            workType = "Freelance / Full-time",
            compensationNote = "Per-project or monthly",
            summary = "Cut crisp news recaps, event highlight reels, and sponsor promos tailored for mobile feeds and Viki’s TV.",
            requirements = listOf(
                "Proficiency in CapCut, Premiere Pro, or DaVinci Resolve",
                "Strong ear for audio leveling and clean subtitles",
                "Portfolio link or 2–3 sample edits"
            ),
            imageResId = R.drawable.img_film_set
        ),
        JobOfferItem(
            id = "job_social_manager",
            title = "Digital Content & Social Media Coordinator",
            company = "Viki’s Media House",
            location = "Remote (Nigeria)",
            category = "Tech & Digital",
            workType = "Full-time",
            compensationNote = "Discussed at interview",
            summary = "Schedule daily newsroom summaries, sports updates, music highlights, and partner store showcases across mobile channels.",
            requirements = listOf(
                "Sharp headline judgment and spelling accuracy",
                "Familiarity with analytics, Canva, and video posting",
                "Responsiveness to breaking news & live matches"
            ),
            imageResId = R.drawable.img_tech_office
        ),
        JobOfferItem(
            id = "job_camera_ops",
            title = "Event Videographer & Press Photographer",
            company = "Viki’s Media House Crew",
            location = "Abia & Southeast States",
            category = "Creative & Video",
            workType = "Per-Assignment",
            compensationNote = "Per-event rate",
            summary = "Capture conferences, launches, sports fixtures, and cultural festivals for editorial news and client packages.",
            requirements = listOf(
                "Own DSLR/mirrorless camera or gimbal kit preferred",
                "Fast turnaround for press selects and raw footage",
                "Willingness to travel on weekends when scheduled"
            ),
            imageResId = R.drawable.img_red_carpet
        ),
        JobOfferItem(
            id = "job_igbo_translator",
            title = "Igbo Language Scriptwriter & Voice-Over Artist",
            company = "Radio Advert Desk",
            location = "Remote / Umuahia",
            category = "Media & Radio",
            workType = "Freelance",
            compensationNote = "Per-script / per-read",
            summary = "Write natural, culturally resonant Igbo radio ad scripts and record clear voice-overs for Ikoro 93.3 FM & community announcements.",
            requirements = listOf(
                "Fluent spoken and written Igbo",
                "Clean home mic or access to a recording studio",
                "24–48 hour delivery turnaround"
            ),
            imageResId = R.drawable.img_music_lounge
        ),
        JobOfferItem(
            id = "job_ecommerce_rep",
            title = "Marketplace Store & Customer Support Rep",
            company = "Partner Retail Network (Aba / Lagos)",
            location = "Hybrid / Remote",
            category = "Sales & Marketing",
            workType = "Full-time",
            compensationNote = "Monthly pay + bonus",
            summary = "Respond promptly to WhatsApp product enquiries, coordinate dispatch updates, and keep catalog pricing accurate.",
            requirements = listOf(
                "Polite, fast WhatsApp and phone communication",
                "Basic spreadsheet or inventory tracking comfort",
                "Honesty and reliable order follow-up"
            ),
            imageResId = R.drawable.img_market_textile
        )
    )
}
