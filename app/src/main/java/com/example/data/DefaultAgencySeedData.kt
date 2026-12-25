package com.example.data

object DefaultAgencySeedData {

    val portfolioCategories = listOf(
        "All",
        "Luxury Fashion",
        "Technology Innovation",
        "Travel & Tourism",
        "Beauty & Lifestyle",
        "E-commerce",
        "Business Growth",
    )

    val budgetOptions = listOf(
        "$2,500 – $5,000",
        "$5,000 – $15,000",
        "$15,000 – $35,000",
        "$35,000+",
    )

    val defaultSettings = CmsSettings(
        id = "main",
        companyName = "AZ Digital Marketing Solutions",
        logoMark = "AZ",
        heroTagline = "Strategies. Creativity. Results.",
        heroDescription = "We help brands grow online with powerful marketing strategies, creative content and data-driven solutions that deliver real results.",
        aboutHeading = "We Build Brands That People Love.",
        aboutDescription = "AZ Digital Marketing Solutions combines next-generation creative production, precision audience intelligence, and full-funnel growth architecture to turn ambitious brands into category leaders.",
        ctaHeading = "Ready to Grow Your Brand?",
        ctaSubtitle = "Let's build your digital success story together.",
        contactEmail = "hello@azdigital-solutions.example",
        contactPhone = "+1 (555) 019-4820",
        contactAddress = "400 Cosmic Plaza, Suite 900, Austin, TX (Editable Placeholder)",
    )

    val defaultStatistics = listOf(
        AgencyStatistic(
            id = "stat_projects",
            valueNumber = 250L,
            suffix = "+",
            label = "Projects Delivered",
            iconKey = "projects",
            sampleData = true,
            sortOrder = 1L,
        ),
        AgencyStatistic(
            id = "stat_satisfaction",
            valueNumber = 98L,
            suffix = "%",
            label = "Client Satisfaction",
            iconKey = "satisfaction",
            sampleData = true,
            sortOrder = 2L,
        ),
        AgencyStatistic(
            id = "stat_experience",
            valueNumber = 10L,
            suffix = "+",
            label = "Years Experience",
            iconKey = "experience",
            sampleData = true,
            sortOrder = 3L,
        ),
        AgencyStatistic(
            id = "stat_leads",
            valueNumber = 5L,
            suffix = "M+",
            label = "Leads Generated",
            iconKey = "leads",
            sampleData = true,
            sortOrder = 4L,
        ),
    )

    val defaultServices = listOf(
        AgencyService(
            id = "svc_seo",
            title = "SEO Optimization",
            description = "Improve search engine rankings and organic traffic.",
            detailedOverview = "Technical site architecture audits, semantic keyword clustering, authority link acquisition, and Core Web Vitals optimization engineered to capture high-intent organic demand.",
            iconKey = "seo",
            sortOrder = 1L,
        ),
        AgencyService(
            id = "svc_social",
            title = "Social Media Marketing",
            description = "Grow brands across Instagram, Facebook and other platforms.",
            detailedOverview = "Short-form vertical video studios, community-first content calendars, creator partnerships, and real-time cultural trend activation across Instagram, Facebook, TikTok, and LinkedIn.",
            iconKey = "social",
            sortOrder = 2L,
        ),
        AgencyService(
            id = "svc_ads",
            title = "Paid Advertising",
            description = "Google Ads, Meta Ads and performance advertising.",
            detailedOverview = "Multi-channel customer acquisition across Google Search, Shopping, YouTube, and Meta Advantage+ with live creative testing and ROAS-calibrated bidding.",
            iconKey = "ads",
            sortOrder = 3L,
        ),
        AgencyService(
            id = "svc_content",
            title = "Content Marketing",
            description = "Professional content creation and brand storytelling.",
            detailedOverview = "Editorial brand narratives, 3D motion visuals, interactive landing pages, and thought-leadership assets designed to differentiate your positioning and deepen trust.",
            iconKey = "content",
            sortOrder = 4L,
        ),
        AgencyService(
            id = "svc_email",
            title = "Email Marketing",
            description = "Lead nurturing and customer conversion campaigns.",
            detailedOverview = "Behavior-triggered lifecycle flows, dynamic segmentation, deliverability governance, and retention sequences that compound customer lifetime value.",
            iconKey = "email",
            sortOrder = 5L,
        ),
    )

    val defaultAnalytics = listOf(
        AnalyticsMetric(
            id = "metric_traffic",
            label = "Increase in Website Traffic",
            percentValue = 320L,
            caption = "Sample organic + referral lift benchmark",
            sampleData = true,
            sortOrder = 1L,
        ),
        AnalyticsMetric(
            id = "metric_conversions",
            label = "Growth in Conversions",
            percentValue = 200L,
            caption = "Sample landing page & funnel velocity",
            sampleData = true,
            sortOrder = 2L,
        ),
        AnalyticsMetric(
            id = "metric_roas",
            label = "Increase in ROAS",
            percentValue = 150L,
            caption = "Sample paid media return efficiency",
            sampleData = true,
            sortOrder = 3L,
        ),
        AnalyticsMetric(
            id = "metric_retention",
            label = "Client Retention Rate",
            percentValue = 98L,
            caption = "Sample annual partner continuity",
            sampleData = true,
            sortOrder = 4L,
        ),
    )

    val defaultPortfolio = listOf(
        PortfolioProject(
            id = "proj_lux",
            title = "Vespera Atelier Global Launch",
            category = "Luxury Fashion",
            description = "Omnichannel luxury editorial campaign, VIP lookbook experience, and high-net-worth paid social targeting across Paris, Milan, and New York.",
            clientResult = "Sample Benchmark: 4.2x Launch ROAS",
            sampleData = true,
        ),
        PortfolioProject(
            id = "proj_tech",
            title = "NovaCore AI Cloud Rebrand",
            category = "Technology Innovation",
            description = "Futuristic B2B demand engine pairing technical SEO clusters with interactive product demos and LinkedIn ABM sequences.",
            clientResult = "Sample Benchmark: +280% Pipeline SQLs",
            sampleData = true,
        ),
        PortfolioProject(
            id = "proj_travel",
            title = "Aether Horizon Resorts",
            category = "Travel & Tourism",
            description = "Immersive seasonal booking funnel with geo-personalized search ads and cinematic destination storytelling.",
            clientResult = "Sample Benchmark: +195% Direct Bookings",
            sampleData = true,
        ),
        PortfolioProject(
            id = "proj_beauty",
            title = "Lumiere Botanica Viral Studio",
            category = "Beauty & Lifestyle",
            description = "Creator-led Reels & TikTok launch engine backed by lifecycle SMS/email replenishment flows.",
            clientResult = "Sample Benchmark: 3.8M Organic Views",
            sampleData = true,
        ),
        PortfolioProject(
            id = "proj_ecom",
            title = "Kinetix Gear D2C Scale",
            category = "E-commerce",
            description = "Full-funnel Google Shopping feed architecture, CRO checkout redesign, and retention email automation.",
            clientResult = "Sample Benchmark: +210% Repeat Revenue",
            sampleData = true,
        ),
        PortfolioProject(
            id = "proj_biz",
            title = "Apex FinServe Authority Engine",
            category = "Business Growth",
            description = "Executive thought leadership, organic search dominance, and multi-touch lead scoring for enterprise advisory.",
            clientResult = "Sample Benchmark: -42% Cost Per Lead",
            sampleData = true,
        ),
    )

    val defaultTestimonials = listOf(
        Testimonial(
            id = "test_1",
            customerName = "Elena Vance",
            companyName = "Vespera Atelier",
            rating = 5L,
            feedback = "AZ Digital transformed our seasonal launch into an unforgettable digital showcase. Their blend of futuristic creative direction and disciplined ROAS tracking is unmatched.",
            demoReview = true,
        ),
        Testimonial(
            id = "test_2",
            customerName = "Marcus Thorne",
            companyName = "NovaCore Systems",
            rating = 5L,
            feedback = "From technical SEO overhaul to precision LinkedIn ABM, their team operates like an embedded growth lab with crystal-clear weekly reporting.",
            demoReview = true,
        ),
        Testimonial(
            id = "test_3",
            customerName = "Sophia Lin",
            companyName = "Lumiere Botanica",
            rating = 5L,
            feedback = "Our social engagement and retention email revenue climbed dramatically within one quarter. Every campaign feels genuinely luxury and intentional.",
            demoReview = true,
        ),
    )
}
