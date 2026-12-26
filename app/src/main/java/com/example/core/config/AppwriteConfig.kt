package com.example.core.config

/**
 * Centralized public Appwrite & CodeSun Ecosystem configuration.
 *
 * SECURITY RULE: Only public identifiers belong in the Android client.
 * Never place an Appwrite Server API Key, admin secret, or private webhook key here.
 */
object AppwriteConfig {
    const val PROJECT_NAME = "CodeSun Ecosystem"
    const val PROJECT_ID = "6ac3d1a6000eb2cefd9d"
    const val ENDPOINT = "https://nyc.cloud.appwrite.io/v1"
    const val OAUTH_CALLBACK_SCHEME = "appwrite-callback-$PROJECT_ID"

    const val WEBSITE_URL = "https://codesunorg.vercel.app"
    const val FOUNDED_YEAR = "2025"
    const val FOUNDER_NAME = "Mahedi Hasan Rafsun"
    const val LOCATION = "Gazipur, Bangladesh · Remote First"
    const val SUPPORT_EMAIL = "support@codesun.org"
    const val TAGLINE = "Excellence in Every Line."

    /**
     * Optional Appwrite Database / Collection / Bucket identifiers from the web repo's
     * scripts/setup-appwrite-membership.mjs. Left intentionally blank rather than
     * substituting fabricated placeholder IDs. Once supplied, live Databases and Storage
     * calls activate automatically with zero architectural changes.
     */
    const val DATABASE_ID = "6ac698ef00090a6ae5a7"
    const val COLLECTION_PRODUCTS = "products"
    const val COLLECTION_MEMBERSHIPS = "subscriptions"
    const val COLLECTION_PLANS = "membership_plans"
    const val COLLECTION_PAYMENTS = "payments"
    const val COLLECTION_BANNERS = ""
    const val COLLECTION_ACTIVITY = ""
    const val COLLECTION_NOTIFICATIONS = ""
    const val COLLECTION_EDUCATION = ""
    const val COLLECTION_STUDENT_VERIFICATIONS = "student_verifications"
    const val BUCKET_AVATARS = "6ac6a0ac002750af4eb5"
    const val BUCKET_SOURCE_ZIPS = ""

    val isDatabaseConfigured: Boolean
        get() = DATABASE_ID.isNotBlank()

    val isAvatarBucketConfigured: Boolean
        get() = BUCKET_AVATARS.isNotBlank()

    val missingResourceIdentifiers: List<String>
        get() = buildList {
            if (DATABASE_ID.isBlank()) add("DATABASE_ID")
            if (COLLECTION_PRODUCTS.isBlank()) add("COLLECTION_PRODUCTS")
            if (COLLECTION_MEMBERSHIPS.isBlank()) add("COLLECTION_MEMBERSHIPS")
            if (COLLECTION_PLANS.isBlank()) add("COLLECTION_PLANS")
            if (COLLECTION_PAYMENTS.isBlank()) add("COLLECTION_PAYMENTS")
            if (COLLECTION_BANNERS.isBlank()) add("COLLECTION_BANNERS")
            if (COLLECTION_ACTIVITY.isBlank()) add("COLLECTION_ACTIVITY")
            if (COLLECTION_NOTIFICATIONS.isBlank()) add("COLLECTION_NOTIFICATIONS")
            if (COLLECTION_EDUCATION.isBlank()) add("COLLECTION_EDUCATION")
            if (BUCKET_AVATARS.isBlank()) add("BUCKET_AVATARS")
        }
}
