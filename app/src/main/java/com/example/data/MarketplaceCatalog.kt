package com.example.data

import com.example.R

object MarketplaceCatalog {
    val spotlights: List<MarketplaceSpotlight> = listOf(
        MarketplaceSpotlight("spot_aba_leather", "Aba Craft & Leatherwork Studio", "Aba, Abia State", "Manufacturing", "Handcrafted bags, footwear, and private-label leather production.", R.drawable.img_market_textile, EnquiryCategory.MARKETPLACE_LISTING),
        MarketplaceSpotlight("spot_event_film", "Multi-Camera Event & Summit Crew", "Umuahia & Environs", "Production", "Full HD filming, highlight reels, photography, and press coverage.", R.drawable.img_film_set, EnquiryCategory.EVENT_COVERAGE),
        MarketplaceSpotlight("spot_live_sound", "Live Stage & Acoustic Booking", "Regional Coverage", "Audio", "Live session production, brand jingles, and voice-over mastering.", R.drawable.img_afrobeats_stage, EnquiryCategory.JINGLES_AUDIO),
        MarketplaceSpotlight("spot_agro_supply", "Southeastern Agro-Produce Network", "Uzuakoli & Bende", "Agriculture", "Direct wholesale supply of cassava flour, palm oil, and packaged staples.", R.drawable.img_farming_harvest, EnquiryCategory.MARKETPLACE_LISTING),
        MarketplaceSpotlight("spot_digital_hub", "Lagos & Aba Creator Tech Desk", "Remote & On-Site", "Technology", "Web design, digital ads, and social commerce setup for SMEs.", R.drawable.img_tech_office, EnquiryCategory.DIGITAL_PR),
        MarketplaceSpotlight("spot_solar_partner", "Clean Energy & Solar Installer Directory", "Abia & Southeast", "Energy", "Commercial inverters, studio backup power, and clinic solar setups.", R.drawable.img_energy_grid, EnquiryCategory.MARKETPLACE_LISTING)
    )

    // 22 Marketplace & Media Services offerings
    val offerings: List<MarketplaceOffering> = listOf(
        MarketplaceOffering("svc_01_sponsorship", EnquiryCategory.ADVERTISING, "Broadcast & Digital Sponsorships", "Feature your brand across Viki’s TV segments, Music Lounge slots, and Newsroom placements.", "Custom quote via WhatsApp", "24–48 hr onboarding", R.drawable.img_hero_studio),
        MarketplaceOffering("svc_02_event_film", EnquiryCategory.EVENT_COVERAGE, "Event Coverage & Video Production", "Multi-camera filming, highlights editing, and press distribution for summits and celebrations.", "Request package rate", "Booking required", R.drawable.img_film_set),
        MarketplaceOffering("svc_03_jingles", EnquiryCategory.JINGLES_AUDIO, "Radio & TV Jingle Production", "Scriptwriting, voice-over recording, and mastered commercial jingles tailored for local audiences.", "Quote by duration", "3–5 business days", R.drawable.img_music_lounge),
        MarketplaceOffering("svc_04_pr", EnquiryCategory.DIGITAL_PR, "Editorial PR & Press Releases", "Structured public announcements, founder profiles, and press desk publication.", "Per-release pricing", "48 hr review", R.drawable.img_abia_newsroom),
        MarketplaceOffering("svc_05_listing", EnquiryCategory.MARKETPLACE_LISTING, "Local Marketplace Listing", "Promote verified Abia State businesses, artisan workshops, and community services.", "Listing enquiry open", "Desk review", R.drawable.img_aba_commerce),
        MarketplaceOffering("svc_06_podcast", EnquiryCategory.JINGLES_AUDIO, "Podcast & Voice-Over Studio Booking", "Acoustically treated recording desk for interviews, audiobooks, and branded shows.", "Half-day & full-day", "Same-week slot", R.drawable.img_news_desk),
        MarketplaceOffering("svc_07_reels", EnquiryCategory.ADVERTISING, "Social Media Reels & Cutdowns", "Short-form graphics, promo edits, and mobile storytelling packages.", "Monthly retainer", "3–7 business days", R.drawable.img_afrobeats_stage),
        MarketplaceOffering("svc_08_leather", EnquiryCategory.MARKETPLACE_LISTING, "Aba Leather & Footwear Showcase", "Bulk corporate shoes, bespoke belts, and private-label leather bags.", "Direct vendor quote", "7–14 days", R.drawable.img_market_textile),
        MarketplaceOffering("svc_09_textiles", EnquiryCategory.MARKETPLACE_LISTING, "Woven Textile & Apparel Wholesale", "Curated West African fabrics, bespoke tailoring, and boutique supply.", "Wholesale tiers", "5–10 days", R.drawable.img_market_textile),
        MarketplaceOffering("svc_10_documentary", EnquiryCategory.EVENT_COVERAGE, "Brand Documentary & Founder Film", "Cinematic 5–15 minute mini-documentaries for companies, NGOs, and institutions.", "Project quote", "2–3 weeks", R.drawable.img_cinema_reel),
        MarketplaceOffering("svc_11_premiere", EnquiryCategory.EVENT_COVERAGE, "Red Carpet & Premiere Photography", "Editorial press photography, instant selects, and media wall coverage.", "Event package", "48 hr gallery", R.drawable.img_red_carpet),
        MarketplaceOffering("svc_12_concert", EnquiryCategory.EVENT_COVERAGE, "Concert & Festival Live Capture", "Multi-angle live stage audio/video capture and artist backstage interviews.", "Custom production", "Booking required", R.drawable.img_concert_crowd),
        MarketplaceOffering("svc_13_agro", EnquiryCategory.MARKETPLACE_LISTING, "Farm-to-Market Agro Bulk Orders", "Connect directly with vetted cassava, palm produce, and grain cooperatives.", "Market-rate quote", "Weekly dispatch", R.drawable.img_farming_harvest),
        MarketplaceOffering("svc_14_solar", EnquiryCategory.MARKETPLACE_LISTING, "Solar & Backup Power Consultation", "Inverter sizing and installation referrals for shops, offices, and clinics.", "Survey-based quote", "3–5 days", R.drawable.img_energy_grid),
        MarketplaceOffering("svc_15_clinic_pr", EnquiryCategory.DIGITAL_PR, "Health & NGO Outreach Communications", "Campaign messaging, press kits, and community awareness media plans.", "Campaign quote", "1 week setup", R.drawable.img_clinic_modern),
        MarketplaceOffering("svc_16_tech_web", EnquiryCategory.DIGITAL_PR, "SME Website & Brand Identity Setup", "Clean editorial websites, product catalogs, and WhatsApp order flows.", "Starter & Pro tiers", "10–14 days", R.drawable.img_tech_office),
        MarketplaceOffering("svc_17_sports_cov", EnquiryCategory.EVENT_COVERAGE, "Tournament & Local Sports Coverage", "Match highlights, player interviews, and league editorial recaps.", "Per-matchday rate", "48 hr edit", R.drawable.img_sports_arena),
        MarketplaceOffering("svc_18_campus", EnquiryCategory.ADVERTISING, "Campus & Youth Event Sponsorships", "Reach university audiences across Abia and neighboring southeastern states.", "Custom campaign", "1 week lead time", R.drawable.img_school_campus),
        MarketplaceOffering("svc_19_legal_notice", EnquiryCategory.DIGITAL_PR, "Public Notice & Civic Announcements", "Formal publication slots for associations, town unions, and public notices.", "Flat slot rate", "24 hr turnaround", R.drawable.img_court_building),
        MarketplaceOffering("svc_20_logistics", EnquiryCategory.MARKETPLACE_LISTING, "Inter-City Freight & Transit Ads", "High-visibility transit placement across Aba–Umuahia commuter corridors.", "Monthly slot", "7 day setup", R.drawable.img_transit_hub),
        MarketplaceOffering("svc_21_real_estate", EnquiryCategory.MARKETPLACE_LISTING, "Property & Estate Video Tours", "Guided video walkthroughs and verified listing features for developers.", "Per-property rate", "3–5 days", R.drawable.img_road_construction),
        MarketplaceOffering("svc_22_global_pr", EnquiryCategory.DIGITAL_PR, "Diaspora Trade & Press Distribution", "Targeted editorial features connecting regional businesses with overseas buyers.", "Package quote", "5 business days", R.drawable.img_world_summit)
    )
}
