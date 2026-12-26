package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.codeSunDataStore: DataStore<Preferences> by preferencesDataStore(name = "codesun_prefs")

data class UserPrefsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "en",
    val onboardingCompleted: Boolean = false,
    val fontScale: Float = 1.0f,
    val hapticEnabled: Boolean = true,
    val highContrast: Boolean = false,
    val pushNotificationsEnabled: Boolean = true,
    val productAlertsEnabled: Boolean = true,
    val membershipAlertsEnabled: Boolean = true,
    val educationAlertsEnabled: Boolean = true,
    val navTabIds: List<String> = DEFAULT_NAV_TAB_IDS,
    val recentProductIds: List<String> = emptyList(),
    val preferredCurrency: String = "BDT",
    val lastCacheTimestamp: Long = 0L,
) {
    fun toAppwritePrefsMap(): Map<String, Any> = mapOf(
        "themeMode" to themeMode.key,
        "language" to language,
        "onboardingCompleted" to onboardingCompleted,
        "fontScale" to fontScale,
        "hapticEnabled" to hapticEnabled,
        "highContrast" to highContrast,
        "navTabIds" to navTabIds.joinToString(","),
        "preferredCurrency" to preferredCurrency,
        "productAlertsEnabled" to productAlertsEnabled,
        "membershipAlertsEnabled" to membershipAlertsEnabled,
        "educationAlertsEnabled" to educationAlertsEnabled,
    )
}

val DEFAULT_NAV_TAB_IDS = listOf("home", "products", "activity", "more")
val PROTECTED_NAV_TAB_IDS = setOf("home", "more")

class UserPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val HAPTIC = booleanPreferencesKey("haptic_enabled")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val PUSH_NOTIF = booleanPreferencesKey("push_notifications")
        val PRODUCT_ALERTS = booleanPreferencesKey("product_alerts")
        val MEMBERSHIP_ALERTS = booleanPreferencesKey("membership_alerts")
        val EDUCATION_ALERTS = booleanPreferencesKey("education_alerts")
        val NAV_TABS = stringPreferencesKey("nav_tab_ids")
        val RECENT_PRODUCTS = stringPreferencesKey("recent_product_ids")
        val CURRENCY = stringPreferencesKey("preferred_currency")
        val LAST_CACHE_TS = stringPreferencesKey("last_cache_ts")
    }

    val prefsFlow: Flow<UserPrefsState> = context.codeSunDataStore.data.map { prefs ->
        val rawTabs = prefs[Keys.NAV_TABS]
        val parsedTabs = rawTabs
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?.takeIf { it.containsAll(PROTECTED_NAV_TAB_IDS) && it.size in 2..5 }
            ?: DEFAULT_NAV_TAB_IDS

        val recents = prefs[Keys.RECENT_PRODUCTS]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        UserPrefsState(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            language = prefs[Keys.LANGUAGE] ?: "en",
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
            hapticEnabled = prefs[Keys.HAPTIC] ?: true,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            pushNotificationsEnabled = prefs[Keys.PUSH_NOTIF] ?: true,
            productAlertsEnabled = prefs[Keys.PRODUCT_ALERTS] ?: true,
            membershipAlertsEnabled = prefs[Keys.MEMBERSHIP_ALERTS] ?: true,
            educationAlertsEnabled = prefs[Keys.EDUCATION_ALERTS] ?: true,
            navTabIds = parsedTabs,
            recentProductIds = recents,
            preferredCurrency = prefs[Keys.CURRENCY] ?: "BDT",
            lastCacheTimestamp = prefs[Keys.LAST_CACHE_TS]?.toLongOrNull() ?: 0L,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.codeSunDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setLanguage(lang: String) {
        context.codeSunDataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.codeSunDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setFontScale(scale: Float) {
        context.codeSunDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.codeSunDataStore.edit { it[Keys.HAPTIC] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.codeSunDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setNotificationToggle(
        push: Boolean? = null,
        product: Boolean? = null,
        membership: Boolean? = null,
        education: Boolean? = null,
    ) {
        context.codeSunDataStore.edit { prefs ->
            push?.let { prefs[Keys.PUSH_NOTIF] = it }
            product?.let { prefs[Keys.PRODUCT_ALERTS] = it }
            membership?.let { prefs[Keys.MEMBERSHIP_ALERTS] = it }
            education?.let { prefs[Keys.EDUCATION_ALERTS] = it }
        }
    }

    suspend fun setNavTabIds(ids: List<String>) {
        val sanitized = ids.distinct().toMutableList()
        if ("home" !in sanitized) sanitized.add(0, "home")
        if ("more" !in sanitized) sanitized.add("more")
        val finalTabs = sanitized.take(5)
        context.codeSunDataStore.edit { it[Keys.NAV_TABS] = finalTabs.joinToString(",") }
    }

    suspend fun resetNavTabs() {
        setNavTabIds(DEFAULT_NAV_TAB_IDS)
    }

    suspend fun recordProductAccess(productId: String) {
        context.codeSunDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_PRODUCTS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf()
            current.remove(productId)
            current.add(0, productId)
            prefs[Keys.RECENT_PRODUCTS] = current.take(8).joinToString(",")
        }
    }

    suspend fun setPreferredCurrency(currency: String) {
        context.codeSunDataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun updateCacheTimestamp(timestamp: Long) {
        context.codeSunDataStore.edit { it[Keys.LAST_CACHE_TS] = timestamp.toString() }
    }

    suspend fun clearCacheMetadata() {
        context.codeSunDataStore.edit {
            it.remove(Keys.RECENT_PRODUCTS)
            it[Keys.LAST_CACHE_TS] = "0"
        }
    }

    suspend fun applyRemotePrefs(remote: Map<String, Any>) {
        context.codeSunDataStore.edit { prefs ->
            (remote["themeMode"] as? String)?.let { prefs[Keys.THEME_MODE] = ThemeMode.fromKey(it).key }
            (remote["language"] as? String)?.takeIf { it == "en" || it == "bn" }?.let { prefs[Keys.LANGUAGE] = it }
            (remote["fontScale"] as? Number)?.let { prefs[Keys.FONT_SCALE] = it.toFloat().coerceIn(0.85f, 1.3f) }
            (remote["hapticEnabled"] as? Boolean)?.let { prefs[Keys.HAPTIC] = it }
            (remote["highContrast"] as? Boolean)?.let { prefs[Keys.HIGH_CONTRAST] = it }
            (remote["preferredCurrency"] as? String)?.takeIf { it == "BDT" || it == "USD" }?.let {
                prefs[Keys.CURRENCY] = it
            }
            (remote["navTabIds"] as? String)?.let { raw ->
                val tabs = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                if (tabs.containsAll(PROTECTED_NAV_TAB_IDS) && tabs.size in 2..5) {
                    prefs[Keys.NAV_TABS] = tabs.joinToString(",")
                }
            }
        }
    }

    suspend fun resetAllSettings() {
        context.codeSunDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = ThemeMode.SYSTEM.key
            prefs[Keys.LANGUAGE] = "en"
            prefs[Keys.FONT_SCALE] = 1.0f
            prefs[Keys.HAPTIC] = true
            prefs[Keys.HIGH_CONTRAST] = false
            prefs[Keys.PUSH_NOTIF] = true
            prefs[Keys.PRODUCT_ALERTS] = true
            prefs[Keys.MEMBERSHIP_ALERTS] = true
            prefs[Keys.EDUCATION_ALERTS] = true
            prefs[Keys.NAV_TABS] = DEFAULT_NAV_TAB_IDS.joinToString(",")
            prefs[Keys.CURRENCY] = "BDT"
        }
    }
}
