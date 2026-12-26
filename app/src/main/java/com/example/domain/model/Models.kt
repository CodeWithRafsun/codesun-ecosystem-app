package com.example.domain.model

enum class BadgeType {
    NONE,
    BLUE,
    GOLD,
    GRADUATE_CAP,
}

enum class ProductStatus(val label: String) {
    LIVE("Live"),
    BETA("Beta"),
    COMING_SOON("Coming Soon"),
}

enum class ProductCategory(val id: String, val label: String) {
    ALL("all", "All"),
    AI("ai", "AI"),
    APPLICATIONS("applications", "Applications"),
    CLI_TOOLS("cli-tools", "CLI Tools"),
    WEB_APPLICATIONS("web-applications", "Web Apps"),
    MCP_SERVERS("mcp-servers", "MCP Servers"),
    OPEN_SOURCE("open-source", "Open Source"),
    DEVELOPER_SERVICES("developer-services", "Dev Services"),
}

object PlanIds {
    const val FREE = "free"
    const val PLUS = "codesun_plus"
    const val PREMIUM_PLUS = "codesun_premium_plus"
    const val DEV_PLUS_PLUS = "codesun_dev_plus_plus"
    const val STUDENT_PRO = "sunstudent_pro"
}

object Entitlements {
    const val PRODUCT_FREE_USE = "product.free.use"
    const val PRODUCT_PAID_USE = "product.paid.use"
    const val SOURCE_ZIP_DOWNLOAD = "source.zip.download"
    const val API_ACCESS = "api.access"
    const val DEVELOPER_SERVICE_ACCESS = "developer_service.access"
    const val BADGE_BLUE = "badge.blue"
    const val BADGE_GOLD = "badge.gold"
    const val BADGE_GRADUATE_CAP = "badge.graduate_cap"
}

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String = "",
    val emailVerified: Boolean = false,
    val phoneVerified: Boolean = false,
    val registrationIso: String = "",
    val accessedIso: String = "",
    val mfaEnabled: Boolean = false,
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String? = null,
    val planId: String = PlanIds.FREE,
    val membershipStatus: String = "Active",
    val membershipExpiryIso: String? = null,
    val badge: BadgeType = BadgeType.NONE,
    val entitlements: Set<String> = setOf(Entitlements.PRODUCT_FREE_USE),
    val prefs: Map<String, Any> = emptyMap(),
)

data class AccountSessionInfo(
    val id: String,
    val provider: String,
    val clientName: String,
    val osName: String,
    val countryName: String,
    val isCurrent: Boolean,
    val createdAt: String,
)

data class MembershipPlan(
    val id: String,
    val name: String,
    val tagline: String,
    val bdtMonthlyPoisha: Long,
    val bdtYearlyPoisha: Long,
    val usdMonthlyCents: Long,
    val usdYearlyCents: Long,
    val badge: BadgeType,
    val entitlements: Set<String>,
    val highlights: List<String>,
    val restrictions: List<String>,
    val isStudentProgram: Boolean = false,
    val isRecommended: Boolean = false,
) {
    fun formattedPrice(currency: String, yearly: Boolean): String {
        if (bdtMonthlyPoisha == 0L && usdMonthlyCents == 0L) {
            return if (currency == "BDT") "৳0" else "$0"
        }
        return if (currency == "BDT") {
            val amount = (if (yearly) bdtYearlyPoisha else bdtMonthlyPoisha) / 100L
            "৳${formatWithCommas(amount)}"
        } else {
            val amount = (if (yearly) usdYearlyCents else usdMonthlyCents) / 100L
            "$$amount"
        }
    }

    private fun formatWithCommas(value: Long): String {
        return value.toString().reversed().chunked(3).joinToString(",").reversed()
    }
}

data class PaymentMethodInfo(
    val id: String,
    val name: String,
    val providerType: String,
    val configured: Boolean,
    val statusNote: String,
)

data class Product(
    val id: String,
    val slug: String,
    val name: String,
    val shortDescription: String,
    val fullDescription: String,
    val category: ProductCategory,
    val status: ProductStatus,
    val version: String,
    val updatedAt: String,
    val requiredPlans: Set<String> = emptySet(),
    val isPaid: Boolean = false,
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val features: List<String> = emptyList(),
    val updateNotes: List<String> = emptyList(),
    val webUrl: String,
    val docsUrl: String? = null,
    val iconKey: String,
) {
    val isAccessibleByGuest: Boolean
        get() = !isPaid && requiredPlans.isEmpty() && status != ProductStatus.COMING_SOON
}

data class EngineeringService(
    val number: String,
    val title: String,
    val summary: String,
)

data class ContentHubCategory(
    val id: String,
    val title: String,
    val subtitle: String,
)

data class ActivityEvent(
    val id: String,
    val category: ActivityCategory,
    val title: String,
    val description: String,
    val timestampMs: Long,
)

enum class ActivityCategory(val label: String) {
    ALL("All"),
    ACCOUNT("Account"),
    PRODUCTS("Products"),
    MEMBERSHIP("Membership"),
    EDUCATION("Education"),
    SECURITY("Security"),
}

data class NotificationItem(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val timestampMs: Long,
    val isRead: Boolean,
)

data class EducationRecord(
    val id: String,
    val type: String, // course, exam, certificate
    val title: String,
    val summary: String,
    val status: String,
)

sealed interface NetworkErrorState {
    data object None : NetworkErrorState
    data class NoInternet(val message: String) : NetworkErrorState
    data class Timeout(val message: String) : NetworkErrorState
    data class ServerUnavailable(val message: String) : NetworkErrorState
    data class Unauthorized(val message: String) : NetworkErrorState
    data class Forbidden(val message: String) : NetworkErrorState
    data class Unknown(val message: String) : NetworkErrorState
}

data class AppwritePingResult(
    val isChecking: Boolean = false,
    val success: Boolean? = null,
    val latencyMs: Long? = null,
    val message: String = "Not tested yet",
    val checkedAtMs: Long? = null,
)

data class NavDestinationOption(
    val id: String,
    val protected: Boolean = false,
)

object NavDestinationCatalog {
    val ALL = listOf(
        NavDestinationOption("home", protected = true),
        NavDestinationOption("products"),
        NavDestinationOption("activity"),
        NavDestinationOption("education"),
        NavDestinationOption("membership"),
        NavDestinationOption("services"),
        NavDestinationOption("notifications"),
        NavDestinationOption("more", protected = true),
    )
}
