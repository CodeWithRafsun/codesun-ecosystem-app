package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import com.example.core.config.ConnectivityStatus
import com.example.core.config.NetworkMonitor
import com.example.core.preferences.UserPreferences
import com.example.core.preferences.UserPrefsState
import com.example.data.appwrite.AppwriteManager
import com.example.data.catalog.CodeSunCatalogData
import com.example.domain.model.AccountSessionInfo
import com.example.domain.model.AppwritePingResult
import com.example.domain.model.MembershipPlan
import com.example.domain.model.NetworkErrorState
import com.example.domain.model.PlanIds
import com.example.domain.model.Product
import com.example.domain.model.UserProfile
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class CodeSunRepository(
    private val context: Context,
    val appwrite: AppwriteManager,
    val preferences: UserPreferences,
    val networkMonitor: NetworkMonitor,
) {
    val prefsFlow: Flow<UserPrefsState> = preferences.prefsFlow
    val connectivityStatus: StateFlow<ConnectivityStatus> = networkMonitor.status

    val products: List<Product> = CodeSunCatalogData.products
    val membershipPlans: List<MembershipPlan> = CodeSunCatalogData.membershipPlans

    suspend fun fetchRemoteProducts(): Result<List<Product>> = appwrite.fetchProducts()

    suspend fun fetchRemoteMembershipPlans(): Result<List<MembershipPlan>> =
        appwrite.fetchMembershipPlans()

    fun canAccessProduct(user: UserProfile?, product: Product): Boolean {
        if (product.status == com.example.domain.model.ProductStatus.COMING_SOON) return false
        if (!product.isPaid && product.requiredPlans.isEmpty()) return true
        val activePlan = user?.planId ?: PlanIds.FREE
        return activePlan in product.requiredPlans
    }

    suspend fun pingAppwrite(): AppwritePingResult = appwrite.ping()

    suspend fun restoreSession(): Result<UserProfile?> = appwrite.getCurrentUser()

    suspend fun signIn(email: String, password: String): Result<UserProfile> =
        appwrite.signIn(email, password)

    suspend fun signUp(name: String, email: String, password: String): Result<UserProfile> =
        appwrite.signUp(name, email, password)

    suspend fun signOut(): Result<Unit> = appwrite.signOut()

    suspend fun sendPasswordRecovery(email: String): Result<Unit> =
        appwrite.sendPasswordRecovery(email)

    suspend fun sendEmailVerification(): Result<Unit> = appwrite.sendEmailVerification()

    suspend fun updateDisplayName(name: String): Result<UserProfile> = appwrite.updateDisplayName(name)

    suspend fun updatePassword(newPassword: String, oldPassword: String): Result<Unit> =
        appwrite.updatePassword(newPassword, oldPassword)

    suspend fun listSessions(): Result<List<AccountSessionInfo>> = appwrite.listSessions()

    suspend fun deleteSession(sessionId: String): Result<Unit> = appwrite.deleteSession(sessionId)

    suspend fun startOAuth(activity: ComponentActivity, provider: String): Result<UserProfile> =
        appwrite.startOAuth(activity, provider)

    suspend fun uploadAvatar(uri: Uri): Result<String> = appwrite.uploadAvatar(uri)

    suspend fun syncPrefsToAccount(user: UserProfile?, state: UserPrefsState) {
        if (user != null) {
            appwrite.syncPrefs(state.toAppwritePrefsMap())
        }
    }

    suspend fun setThemeMode(mode: ThemeMode, user: UserProfile?, state: UserPrefsState) {
        preferences.setThemeMode(mode)
        if (user != null) appwrite.syncPrefs(mapOf("themeMode" to mode.key))
    }

    suspend fun setLanguage(lang: String, user: UserProfile?) {
        preferences.setLanguage(lang)
        if (user != null) appwrite.syncPrefs(mapOf("language" to lang))
    }

    suspend fun setNavTabs(ids: List<String>, user: UserProfile?) {
        preferences.setNavTabIds(ids)
        if (user != null) appwrite.syncPrefs(mapOf("navTabIds" to ids.joinToString(",")))
    }

    fun calculateLocalCacheSizeBytes(): Long {
        val dir = context.cacheDir ?: return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun clearLocalCache(): Long {
        val dir = context.cacheDir
        dir?.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
        preferences.clearCacheMetadata()
        return calculateLocalCacheSizeBytes()
    }

    fun classifyError(error: Throwable): NetworkErrorState = appwrite.classifyError(error)
}
