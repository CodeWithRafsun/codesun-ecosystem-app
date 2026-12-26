package com.example.data.catalog

import com.example.core.config.AppwriteConfig
import com.example.domain.model.BadgeType
import com.example.domain.model.ContentHubCategory
import com.example.domain.model.EngineeringService
import com.example.domain.model.Entitlements
import com.example.domain.model.MembershipPlan
import com.example.domain.model.PaymentMethodInfo
import com.example.domain.model.PlanIds
import com.example.domain.model.Product
import com.example.domain.model.ProductCategory
import com.example.domain.model.ProductStatus

/**
 * Exact ecosystem metadata mirror from codesunorg.vercel.app codebase summary.
 * Zero fabricated courses, exams, certificates, notifications, or activity records.
 */
object CodeSunCatalogData {

    val membershipPlans: List<MembershipPlan> = listOf(
        MembershipPlan(
            id = PlanIds.FREE,
            name = "Free Account",
            tagline = "Core access to public tools, documentation, and community.",
            bdtMonthlyPoisha = 0L,
            bdtYearlyPoisha = 0L,
            usdMonthlyCents = 0L,
            usdYearlyCents = 0L,
            badge = BadgeType.NONE,
            entitlements = setOf(Entitlements.PRODUCT_FREE_USE),
            highlights = listOf(
                "Access all free Live & Beta products",
                "Standard CodeSun profile & public page",
                "Public documentation & community access",
            ),
            restrictions = listOf(
                "No paid product access",
                "No downloadable source-code ZIPs",
                "No Developer API key access",
            ),
        ),
        MembershipPlan(
            id = PlanIds.PLUS,
            name = "CodeSun+",
            tagline = "Unlock all eligible paid ecosystem tools with priority support.",
            bdtMonthlyPoisha = 30_000L,   // ৳300
            bdtYearlyPoisha = 130_000L,   // ৳1,300
            usdMonthlyCents = 200L,       // $2
            usdYearlyCents = 800L,        // $8
            badge = BadgeType.BLUE,
            entitlements = setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.BADGE_BLUE,
            ),
            highlights = listOf(
                "Everything in Free Account",
                "All eligible paid products unlocked",
                "Blue verified member badge",
                "Priority support channel",
            ),
            restrictions = listOf(
                "No source-code ZIP downloads",
                "No Developer API access",
            ),
        ),
        MembershipPlan(
            id = PlanIds.PREMIUM_PLUS,
            name = "CodeSun Premium+",
            tagline = "Full product access plus authorized source-code ZIP downloads.",
            bdtMonthlyPoisha = 80_000L,   // ৳800
            bdtYearlyPoisha = 250_000L,   // ৳2,500
            usdMonthlyCents = 1_000L,     // $10
            usdYearlyCents = 1_800L,      // $18
            badge = BadgeType.BLUE,
            entitlements = setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.BADGE_BLUE,
            ),
            highlights = listOf(
                "Everything in CodeSun+",
                "Authorized source-code ZIP packages",
                "Blue verified member badge",
                "Direct project release access",
            ),
            restrictions = listOf(
                "No Developer API access by default",
            ),
            isRecommended = true,
        ),
        MembershipPlan(
            id = PlanIds.DEV_PLUS_PLUS,
            name = "CodeSun Dev++",
            tagline = "Complete ecosystem tier with Developer API & services.",
            bdtMonthlyPoisha = 100_000L,  // ৳1,000
            bdtYearlyPoisha = 280_000L,   // ৳2,800
            usdMonthlyCents = 1_500L,     // $15
            usdYearlyCents = 1_900L,      // $19
            badge = BadgeType.GOLD,
            entitlements = setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.API_ACCESS,
                Entitlements.DEVELOPER_SERVICE_ACCESS,
                Entitlements.BADGE_GOLD,
            ),
            highlights = listOf(
                "Everything in CodeSun Premium+",
                "SHA-256 Developer API keys (10,000 units/mo)",
                "Developer Services access",
                "Gold Dev++ profile badge",
            ),
            restrictions = emptyList(),
        ),
        MembershipPlan(
            id = PlanIds.STUDENT_PRO,
            name = "SunStudent Pro",
            tagline = "Academic bundle activated upon manual student verification.",
            bdtMonthlyPoisha = 0L,
            bdtYearlyPoisha = 0L,
            usdMonthlyCents = 0L,
            usdYearlyCents = 0L,
            badge = BadgeType.GRADUATE_CAP,
            entitlements = setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.API_ACCESS,
                Entitlements.DEVELOPER_SERVICE_ACCESS,
                Entitlements.BADGE_GRADUATE_CAP,
            ),
            highlights = listOf(
                "CodeSun+ (Lifetime)",
                "CodeSun Premium+ (1 Year)",
                "CodeSun Dev++ (6 Months)",
                "Graduate Cap verified student badge",
            ),
            restrictions = listOf(
                "Requires valid student verification & admin approval",
            ),
            isStudentProgram = true,
        ),
    )

    val paymentMethods: List<PaymentMethodInfo> = listOf(
        PaymentMethodInfo(
            id = "bkash",
            name = "bKash",
            providerType = "Mobile Banking",
            configured = false,
            statusNote = "Awaiting admin account setup in CodeSun Console.",
        ),
        PaymentMethodInfo(
            id = "nagad",
            name = "Nagad",
            providerType = "Mobile Banking",
            configured = false,
            statusNote = "Awaiting admin account setup in CodeSun Console.",
        ),
        PaymentMethodInfo(
            id = "rocket",
            name = "Rocket (DBBL)",
            providerType = "Mobile Banking",
            configured = false,
            statusNote = "Awaiting admin account setup in CodeSun Console.",
        ),
        PaymentMethodInfo(
            id = "bank_transfer",
            name = "Bank Transfer",
            providerType = "Direct Bank",
            configured = false,
            statusNote = "Awaiting admin bank details in CodeSun Console.",
        ),
    )

    val products: List<Product> = listOf(
        Product(
            id = "sungrad",
            slug = "sungrad",
            name = "SunGrad",
            shortDescription = "Editorial gradient generator studio for modern UI systems.",
            fullDescription = "SunGrad is CodeSun's live gradient design studio built for crisp multi-stop linear, radial, and mesh-inspired palettes with instant CSS and code exports.",
            category = ProductCategory.WEB_APPLICATIONS,
            status = ProductStatus.LIVE,
            version = "Live",
            updatedAt = "CodeSun Web",
            isPaid = false,
            isPopular = true,
            isNew = true,
            features = listOf(
                "Interactive multi-stop gradient studio",
                "Real-time visual preview across surfaces",
                "Clean CSS & design-token export",
                "Zero sign-up friction for free tier",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/products/web-applications/sungrad",
            docsUrl = "${AppwriteConfig.WEBSITE_URL}/products/web-applications/sungrad",
            iconKey = "palette",
        ),
        Product(
            id = "sunbot",
            slug = "sunbot",
            name = "SunBot",
            shortDescription = "Modular Telegram LLM bot framework built for production automation.",
            fullDescription = "SunBot provides a clean, extensible framework for deploying LLM-powered Telegram bots with structured command routing, memory abstractions, and workflow integrations.",
            category = ProductCategory.AI,
            status = ProductStatus.LIVE,
            version = "Live",
            updatedAt = "CodeSun AI",
            isPaid = false,
            isPopular = true,
            isNew = true,
            features = listOf(
                "Telegram bot automation framework",
                "LLM provider-agnostic agent routing",
                "Command & session state management",
                "Designed for clean self-hosted deployment",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/products/ai/sunbot",
            docsUrl = "${AppwriteConfig.WEBSITE_URL}/products/ai/sunbot",
            iconKey = "bot",
        ),
        Product(
            id = "sunbeam",
            slug = "sunbeam",
            name = "SunBeam",
            shortDescription = "WebRTC peer-to-peer ephemeral file sharing directly between devices.",
            fullDescription = "SunBeam transfers files directly peer-to-peer over WebRTC without storing payloads permanently on central servers, prioritizing speed and privacy.",
            category = ProductCategory.WEB_APPLICATIONS,
            status = ProductStatus.BETA,
            version = "Beta",
            updatedAt = "CodeSun Web",
            isPaid = false,
            isPopular = true,
            features = listOf(
                "Direct browser-to-browser WebRTC transport",
                "Ephemeral session rooms",
                "Zero long-term cloud file retention",
                "Fast lightweight cross-device transfers",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/products/web-applications/sunbeam",
            iconKey = "swap",
        ),
        Product(
            id = "sundit",
            slug = "sundit",
            name = "SunDit",
            shortDescription = "Local-first markdown editor focused on distraction-free writing.",
            fullDescription = "SunDit is a calm, local-first markdown workspace crafted for engineers, researchers, and technical writers who value instant responsiveness and offline ownership.",
            category = ProductCategory.APPLICATIONS,
            status = ProductStatus.BETA,
            version = "Beta",
            updatedAt = "CodeSun Apps",
            isPaid = false,
            isNew = true,
            features = listOf(
                "Local-first markdown storage",
                "Clean live formatting preview",
                "Fast keyboard-driven writing workflow",
                "Privacy-preserving offline editing",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/products/applications/sundit",
            iconKey = "document",
        ),
        Product(
            id = "renamer",
            slug = "renamer",
            name = "Renamer",
            shortDescription = "High-speed Rust CLI batch renaming utility for large directories.",
            fullDescription = "Written in Rust for maximum safety and speed, Renamer helps developers and creators batch-rename thousands of files with deterministic rules and dry-run previews.",
            category = ProductCategory.CLI_TOOLS,
            status = ProductStatus.BETA,
            version = "Beta",
            updatedAt = "CodeSun CLI",
            isPaid = false,
            isPopular = false,
            features = listOf(
                "Native Rust execution performance",
                "Deterministic batch transformation rules",
                "Preview changes safely before committing",
                "Zero-bloat command line experience",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/products/cli-tools/renamer",
            iconKey = "terminal",
        ),
        Product(
            id = "core-dev-tools",
            slug = "codesun-core-developer-tools",
            name = "CodeSun Core Developer Tools",
            shortDescription = "Curated suite of paid developer utilities inside the CodeSun Hub.",
            fullDescription = "Seeded membership tool suite providing premium developer utilities, productivity scripts, and workflow templates gated by CodeSun+ or higher.",
            category = ProductCategory.DEVELOPER_SERVICES,
            status = ProductStatus.LIVE,
            version = "Seeded",
            updatedAt = "Membership Hub",
            isPaid = true,
            requiredPlans = setOf(PlanIds.PLUS, PlanIds.PREMIUM_PLUS, PlanIds.DEV_PLUS_PLUS, PlanIds.STUDENT_PRO),
            features = listOf(
                "Requires CodeSun+, Premium+, Dev++, or SunStudent Pro",
                "Server-verified product.paid.use entitlement",
                "Managed centrally in the Membership Engine",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/pricing",
            iconKey = "code",
        ),
        Product(
            id = "cloud-ai-agents",
            slug = "codesun-cloud-ai-agents",
            name = "CodeSun Cloud AI Agents",
            shortDescription = "Managed autonomous workflow agents gated for CodeSun members.",
            fullDescription = "Cloud AI agent modules integrating LLM orchestration with developer pipelines, restricted to authorized CodeSun+ and higher memberships.",
            category = ProductCategory.AI,
            status = ProductStatus.LIVE,
            version = "Seeded",
            updatedAt = "Membership Hub",
            isPaid = true,
            requiredPlans = setOf(PlanIds.PLUS, PlanIds.PREMIUM_PLUS, PlanIds.DEV_PLUS_PLUS, PlanIds.STUDENT_PRO),
            features = listOf(
                "Protected via product.paid.use entitlement",
                "Workflow intelligence & automation templates",
                "Unified billing with CodeSun Web",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/pricing",
            iconKey = "spark",
        ),
        Product(
            id = "public-dev-api",
            slug = "codesun-public-developer-api",
            name = "CodeSun Public Developer API",
            shortDescription = "Typed, versioned API with SHA-256 keys and 10K monthly units.",
            fullDescription = "Access versioned CodeSun endpoints with scoped SHA-256 hashed API credentials and monthly quota tracking exclusively for Dev++ and active SunStudent Pro members.",
            category = ProductCategory.MCP_SERVERS,
            status = ProductStatus.LIVE,
            version = "v1",
            updatedAt = "Dev++",
            isPaid = true,
            requiredPlans = setOf(PlanIds.DEV_PLUS_PLUS, PlanIds.STUDENT_PRO),
            features = listOf(
                "SHA-256 hashed API key issuance",
                "Scoped permissions & revocation controls",
                "10,000 units/month default quota",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/account/api",
            iconKey = "api",
        ),
        Product(
            id = "hub-source-code",
            slug = "codesun-ecosystem-hub-source-code",
            name = "CodeSun Ecosystem Hub Source",
            shortDescription = "Authorized ZIP source package for Premium+, Dev++, and Students.",
            fullDescription = "Downloadable source-code ZIP package authorized dynamically via entitlement verification (source.zip.download) on the CodeSun backend.",
            category = ProductCategory.OPEN_SOURCE,
            status = ProductStatus.LIVE,
            version = "ZIP",
            updatedAt = "Premium+",
            isPaid = true,
            requiredPlans = setOf(PlanIds.PREMIUM_PLUS, PlanIds.DEV_PLUS_PLUS, PlanIds.STUDENT_PRO),
            features = listOf(
                "Authorized ZIP package downloads",
                "Protected via source.zip.download entitlement",
                "Synced with web account downloads portal",
            ),
            webUrl = "${AppwriteConfig.WEBSITE_URL}/account/source-downloads",
            iconKey = "archive",
        ),
        // Coming Soon Ecosystem Roadmap Stubs
        Product(
            id = "cs-ai",
            slug = "codesun-ai",
            name = "CodeSun AI",
            shortDescription = "Unified intelligence workspace & automation platform.",
            fullDescription = "Planned flagship AI pillar of the CodeSun Ecosystem currently marked as Coming Soon on codesunorg.vercel.app.",
            category = ProductCategory.AI,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "spark",
        ),
        Product(
            id = "cs-cloud",
            slug = "codesun-cloud",
            name = "CodeSun Cloud",
            shortDescription = "Edge-native compute and managed runtime infrastructure.",
            fullDescription = "Planned cloud compute pillar listed in the CodeSun Ecosystem roadmap.",
            category = ProductCategory.DEVELOPER_SERVICES,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "cloud",
        ),
        Product(
            id = "cs-studio",
            slug = "codesun-studio",
            name = "CodeSun Studio",
            shortDescription = "Creative engineering studio for modern visual interfaces.",
            fullDescription = "Planned design & prototyping environment inside the CodeSun Ecosystem.",
            category = ProductCategory.WEB_APPLICATIONS,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "palette",
        ),
        Product(
            id = "cs-security",
            slug = "codesun-security",
            name = "CodeSun Security",
            shortDescription = "Privacy engineering, hardening, and threat-modeling suite.",
            fullDescription = "Planned cybersecurity toolkit from the CodeSun Ecosystem.",
            category = ProductCategory.APPLICATIONS,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "shield",
        ),
        Product(
            id = "cs-drive",
            slug = "codesun-drive",
            name = "CodeSun Drive",
            shortDescription = "Encrypted personal workspace storage across ecosystem apps.",
            fullDescription = "Planned cloud storage experience for CodeSun members.",
            category = ProductCategory.APPLICATIONS,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "cloud",
        ),
        Product(
            id = "cs-cli",
            slug = "codesun-cli",
            name = "CodeSun CLI",
            shortDescription = "Unified terminal companion for CodeSun services.",
            fullDescription = "Planned command-line interface connecting local workflows to CodeSun APIs.",
            category = ProductCategory.CLI_TOOLS,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "terminal",
        ),
        Product(
            id = "cs-labs",
            slug = "codesun-labs",
            name = "CodeSun Labs",
            shortDescription = "Experimental research builds and early ecosystem prototypes.",
            fullDescription = "Dedicated home for experimental releases and R&D projects.",
            category = ProductCategory.OPEN_SOURCE,
            status = ProductStatus.COMING_SOON,
            version = "Planned",
            updatedAt = "Roadmap",
            webUrl = "${AppwriteConfig.WEBSITE_URL}/overview",
            iconKey = "lab",
        ),
    )

    val services: List<EngineeringService> = listOf(
        EngineeringService("01", "Consulting", "Architecture, systems thinking, and technical strategy."),
        EngineeringService("02", "Web Development", "Modern, accessible end-to-end web applications."),
        EngineeringService("03", "AI Automation", "LLM agents, MCP servers, and workflow intelligence."),
        EngineeringService("04", "Cyber Security", "Hardening, audits, threat modeling, and privacy engineering."),
        EngineeringService("05", "Prompt Engineering", "Structured prompts, evals, and production pipelines."),
        EngineeringService("06", "API Development", "Typed, versioned, and clearly documented APIs."),
        EngineeringService("07", "Performance", "Bundle, database, and rendering optimization."),
        EngineeringService("08", "Education", "Practical training, exams, and developer mentorship."),
    )

    val contentHubCategories: List<ContentHubCategory> = listOf(
        ContentHubCategory("blog", "Blog", "Engineering essays & deep dives"),
        ContentHubCategory("news", "News", "Ecosystem announcements"),
        ContentHubCategory("anime", "Anime", "Curated editorial corner"),
        ContentHubCategory("videos", "Videos", "Walkthroughs & release demos"),
        ContentHubCategory("gallery", "Gallery", "Interface snapshots & art"),
        ContentHubCategory("showcase", "Showcase", "Community & featured builds"),
    )

    fun planById(id: String): MembershipPlan =
        membershipPlans.firstOrNull { it.id == id } ?: membershipPlans.first()
}
