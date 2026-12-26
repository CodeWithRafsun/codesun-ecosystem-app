package com.example.ui

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.config.ConnectivityStatus
import com.example.core.preferences.DEFAULT_NAV_TAB_IDS
import com.example.core.preferences.PROTECTED_NAV_TAB_IDS
import com.example.core.preferences.UserPrefsState
import com.example.data.catalog.CodeSunCatalogData
import com.example.data.repository.CodeSunRepository
import com.example.domain.model.AccountSessionInfo
import com.example.domain.model.ActivityCategory
import com.example.domain.model.ActivityEvent
import com.example.domain.model.AppwritePingResult
import com.example.domain.model.EducationRecord
import com.example.domain.model.MembershipPlan
import com.example.domain.model.NetworkErrorState
import com.example.domain.model.NotificationItem
import com.example.domain.model.Product
import com.example.domain.model.ProductCategory
import com.example.domain.model.UserProfile
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface SubRoute {
    data object Auth : SubRoute
    data object OnboardingReplay : SubRoute
    data class ProductDetail(val productId: String) : SubRoute
    data object Profile : SubRoute
    data object Settings : SubRoute
    data object NavigationCustomization : SubRoute
    data object Security : SubRoute
    data object Privacy : SubRoute
    data object Support : SubRoute
    data object About : SubRoute
    data object DeveloperConsole : SubRoute
    data object Notifications : SubRoute
    data object Membership : SubRoute
    data object Services : SubRoute
    data object Education : SubRoute
}

data class MainUiState(
    val isInitializing: Boolean = true,
    val isRefreshing: Boolean = false,
    val showOnboarding: Boolean = false,
    val user: UserProfile? = null,
    val prefs: UserPrefsState = UserPrefsState(),
    val connectivity: ConnectivityStatus = ConnectivityStatus.CONNECTED,
    val dismissOfflineGate: Boolean = false,
    val isRetryingConnection: Boolean = false,
    val pingResult: AppwritePingResult = AppwritePingResult(),
    val selectedTabId: String = "home",
    val subRouteStack: List<SubRoute> = emptyList(),
    val products: List<Product> = CodeSunCatalogData.products,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val productQuery: String = "",
    val plans: List<MembershipPlan> = CodeSunCatalogData.membershipPlans,
    val billingYearly: Boolean = false,
    val activities: List<ActivityEvent> = emptyList(),
    val activityFilter: ActivityCategory = ActivityCategory.ALL,
    val notifications: List<NotificationItem> = emptyList(),
    val educationRecords: List<EducationRecord> = emptyList(),
    val sessions: List<AccountSessionInfo> = emptyList(),
    val isLoadingSessions: Boolean = false,
    val authBusy: Boolean = false,
    val authError: String? = null,
    val authMessage: String? = null,
    val profileBusy: Boolean = false,
    val cacheSizeBytes: Long = 0L,
    val networkError: NetworkErrorState = NetworkErrorState.None,
    val visitCount: Int = 1,
) {
    val activeSubRoute: SubRoute? get() = subRouteStack.lastOrNull()
    val unreadNotifications: Int get() = notifications.count { !it.isRead }
    val isAuthenticated: Boolean get() = user != null
}

class MainViewModel(
    private val repository: CodeSunRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    init {
        observePreferences()
        observeConnectivity()
        bootstrap()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repository.prefsFlow.collect { prefs ->
                _uiState.update { state ->
                    val safeSelected = if (state.selectedTabId in prefs.navTabIds) {
                        state.selectedTabId
                    } else {
                        prefs.navTabIds.firstOrNull() ?: "home"
                    }
                    state.copy(
                        prefs = prefs,
                        selectedTabId = safeSelected,
                    )
                }
            }
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            var wasOffline = false
            repository.connectivityStatus.collect { status ->
                _uiState.update { it.copy(connectivity = status) }
                if (status == ConnectivityStatus.OFFLINE) {
                    wasOffline = true
                } else if (wasOffline && status != ConnectivityStatus.OFFLINE) {
                    wasOffline = false
                    _uiState.update { it.copy(dismissOfflineGate = false) }
                    emitToast("Back online — refreshing connection")
                    pingAppwrite(silent = true)
                    restoreSessionSilently()
                    viewModelScope.launch { refreshRemoteCatalog() }
                }
            }
        }
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val initialPrefs = repository.prefsFlow.first()
            val cacheBytes = repository.calculateLocalCacheSizeBytes()
            val status = repository.networkMonitor.refresh()
            _uiState.update {
                it.copy(
                    prefs = initialPrefs,
                    cacheSizeBytes = cacheBytes,
                    connectivity = status,
                    showOnboarding = !initialPrefs.onboardingCompleted,
                )
            }

            // Minimum graceful showcase time for the CODE SUN bouncing splash loader
            val restoreJob = launch {
                if (status != ConnectivityStatus.OFFLINE) {
                    val userResult = repository.restoreSession()
                    userResult.onSuccess { profile ->
                        if (profile != null) {
                            _uiState.update { it.copy(user = profile) }
                            repository.preferences.applyRemotePrefs(profile.prefs)
                            logActivity(
                                ActivityCategory.ACCOUNT,
                                "Session Restored",
                                "Signed in as ${profile.email} via Appwrite.",
                            )
                        }
                    }
                    val ping = repository.pingAppwrite()
                    _uiState.update { it.copy(pingResult = ping) }
                    launch { refreshRemoteCatalog() }
                }
            }
            delay(1350L)
            restoreJob.join()
            _uiState.update { it.copy(isInitializing = false) }
        }
    }

    private suspend fun refreshRemoteCatalog() {
        repository.fetchRemoteProducts().onSuccess { remoteProducts ->
            if (remoteProducts.isNotEmpty()) {
                _uiState.update { it.copy(products = remoteProducts) }
            }
        }
        repository.fetchRemoteMembershipPlans().onSuccess { remotePlans ->
            if (remotePlans.isNotEmpty()) {
                _uiState.update { it.copy(plans = remotePlans) }
            }
        }
    }

    private fun restoreSessionSilently() {
        viewModelScope.launch {
            repository.restoreSession().onSuccess { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(user = profile) }
                }
            }
        }
    }

    fun emitToast(message: String) {
        _toast.tryEmit(message)
    }

    fun selectTab(tabId: String) {
        _uiState.update {
            it.copy(
                selectedTabId = tabId,
                subRouteStack = emptyList(),
            )
        }
    }

    fun pushRoute(route: SubRoute) {
        _uiState.update { it.copy(subRouteStack = it.subRouteStack + route) }
        if (route is SubRoute.Security && _uiState.value.user != null) {
            loadSessions()
        }
    }

    fun popRoute(): Boolean {
        val current = _uiState.value.subRouteStack
        if (current.isEmpty()) return false
        _uiState.update { it.copy(subRouteStack = current.dropLast(1)) }
        return true
    }

    fun completeOnboarding(openAuthAfter: Boolean = false) {
        viewModelScope.launch {
            repository.preferences.setOnboardingCompleted(true)
            _uiState.update {
                it.copy(
                    showOnboarding = false,
                    subRouteStack = if (openAuthAfter) listOf(SubRoute.Auth) else it.subRouteStack.filterNot { r -> r is SubRoute.OnboardingReplay },
                )
            }
        }
    }

    fun openProduct(product: Product) {
        viewModelScope.launch {
            repository.preferences.recordProductAccess(product.id)
            logActivity(
                ActivityCategory.PRODUCTS,
                "Opened ${product.name}",
                "${product.category.label} · ${product.status.label}",
            )
            pushRoute(SubRoute.ProductDetail(product.id))
        }
    }

    fun canAccessProduct(product: Product): Boolean =
        repository.canAccessProduct(_uiState.value.user, product)

    fun setProductCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setProductQuery(query: String) {
        _uiState.update { it.copy(productQuery = query) }
    }

    fun setActivityFilter(category: ActivityCategory) {
        _uiState.update { it.copy(activityFilter = category) }
    }

    fun toggleBillingPeriod(yearly: Boolean) {
        _uiState.update { it.copy(billingYearly = yearly) }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch {
            repository.preferences.setPreferredCurrency(currency)
            _uiState.value.user?.let {
                repository.appwrite.syncPrefs(mapOf("preferredCurrency" to currency))
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode, _uiState.value.user, _uiState.value.prefs)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            repository.setLanguage(code, _uiState.value.user)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            repository.preferences.setFontScale(scale)
            _uiState.value.user?.let {
                repository.appwrite.syncPrefs(mapOf("fontScale" to scale))
            }
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setHapticEnabled(enabled)
        }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setHighContrast(enabled)
        }
    }

    fun updateNotificationPrefs(
        push: Boolean? = null,
        product: Boolean? = null,
        membership: Boolean? = null,
        education: Boolean? = null,
    ) {
        viewModelScope.launch {
            repository.preferences.setNotificationToggle(push, product, membership, education)
        }
    }

    fun toggleNavTab(tabId: String) {
        if (tabId in PROTECTED_NAV_TAB_IDS) {
            emitToast("Home and More stay pinned so navigation is always accessible.")
            return
        }
        val current = _uiState.value.prefs.navTabIds.toMutableList()
        if (tabId in current) {
            current.remove(tabId)
        } else {
            if (current.size >= 5) {
                emitToast("Up to 5 tabs fit cleanly in the floating glass bar.")
                return
            }
            val moreIndex = current.indexOf("more").takeIf { it >= 0 } ?: current.size
            current.add(moreIndex, tabId)
        }
        viewModelScope.launch {
            repository.setNavTabs(current, _uiState.value.user)
        }
    }

    fun reorderNavTabs(fromIndex: Int, toIndex: Int) {
        val current = _uiState.value.prefs.navTabIds.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        viewModelScope.launch {
            repository.setNavTabs(current, _uiState.value.user)
        }
    }

    fun restoreDefaultNavTabs() {
        viewModelScope.launch {
            repository.setNavTabs(DEFAULT_NAV_TAB_IDS, _uiState.value.user)
            emitToast("Navigation bar restored to defaults")
        }
    }

    fun clearLocalCache() {
        viewModelScope.launch {
            val remaining = repository.clearLocalCache()
            _uiState.update { it.copy(cacheSizeBytes = remaining) }
            emitToast("Local cache cleared")
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            repository.preferences.resetAllSettings()
            emitToast("Settings reset to defaults")
        }
    }

    fun dismissOfflineGateTemporarily() {
        _uiState.update { it.copy(dismissOfflineGate = true) }
    }

    fun retryConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRetryingConnection = true) }
            val netStatus = repository.networkMonitor.refresh()
            val ping = if (netStatus != ConnectivityStatus.OFFLINE) {
                repository.pingAppwrite()
            } else {
                AppwritePingResult(
                    isChecking = false,
                    success = false,
                    message = "Device is offline",
                    checkedAtMs = System.currentTimeMillis(),
                )
            }
            delay(350L)
            _uiState.update {
                it.copy(
                    connectivity = netStatus,
                    pingResult = ping,
                    isRetryingConnection = false,
                    dismissOfflineGate = if (ping.success == true) false else it.dismissOfflineGate,
                )
            }
            if (ping.success == true) {
                restoreSessionSilently()
                emitToast(ping.message)
            }
        }
    }

    fun pingAppwrite(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(pingResult = it.pingResult.copy(isChecking = true)) }
            }
            val result = repository.pingAppwrite()
            _uiState.update { it.copy(pingResult = result) }
            if (!silent) {
                emitToast(result.message)
            }
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val status = repository.networkMonitor.refresh()
            val ping = repository.pingAppwrite()
            val userResult = if (status != ConnectivityStatus.OFFLINE) {
                refreshRemoteCatalog()
                repository.restoreSession()
            } else null
            _uiState.update { state ->
                state.copy(
                    isRefreshing = false,
                    connectivity = status,
                    pingResult = ping,
                    user = userResult?.getOrNull() ?: state.user,
                    visitCount = state.visitCount + 1,
                )
            }
        }
    }

    fun clearAuthMessages() {
        _uiState.update { it.copy(authError = null, authMessage = null) }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(authError = "Enter a valid email address.") }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(authError = "Password must be at least 8 characters.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null, authMessage = null) }
            repository.signIn(email, password)
                .onSuccess { profile ->
                    repository.preferences.applyRemotePrefs(profile.prefs)
                    logActivity(
                        ActivityCategory.SECURITY,
                        "Signed In",
                        "Authenticated with Appwrite (${profile.email}).",
                    )
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            subRouteStack = it.subRouteStack.filterNot { r -> r is SubRoute.Auth },
                        )
                    }
                    emitToast("Welcome back, ${profile.name}")
                }
                .onFailure { error ->
                    val msg = messageFromError(repository.classifyError(error))
                    _uiState.update { it.copy(authBusy = false, authError = msg) }
                }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        if (name.trim().length < 2) {
            _uiState.update { it.copy(authError = "Enter your full name.") }
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(authError = "Enter a valid email address.") }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(authError = "Password must be at least 8 characters.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null, authMessage = null) }
            repository.signUp(name, email, password)
                .onSuccess { profile ->
                    logActivity(
                        ActivityCategory.ACCOUNT,
                        "Account Created",
                        "Registered CodeSun ID for ${profile.email}.",
                    )
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            subRouteStack = it.subRouteStack.filterNot { r -> r is SubRoute.Auth },
                        )
                    }
                    emitToast("Account created! Check email to verify.")
                }
                .onFailure { error ->
                    val msg = messageFromError(repository.classifyError(error))
                    _uiState.update { it.copy(authBusy = false, authError = msg) }
                }
        }
    }

    fun sendPasswordRecovery(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(authError = "Enter the email associated with your account.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null, authMessage = null) }
            repository.sendPasswordRecovery(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            authBusy = false,
                            authMessage = "Recovery link requested. Check your inbox at $email.",
                        )
                    }
                }
                .onFailure { error ->
                    val msg = messageFromError(repository.classifyError(error))
                    _uiState.update { it.copy(authBusy = false, authError = msg) }
                }
        }
    }

    fun signInWithOAuth(activity: ComponentActivity, provider: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authBusy = true, authError = null) }
            repository.startOAuth(activity, provider)
                .onSuccess { profile ->
                    logActivity(
                        ActivityCategory.SECURITY,
                        "OAuth Sign In",
                        "Signed in via $provider (${profile.email}).",
                    )
                    _uiState.update {
                        it.copy(
                            user = profile,
                            authBusy = false,
                            subRouteStack = it.subRouteStack.filterNot { r -> r is SubRoute.Auth },
                        )
                    }
                    emitToast("Signed in with ${provider.replaceFirstChar { it.uppercase() }}")
                }
                .onFailure { error ->
                    val msg = messageFromError(repository.classifyError(error))
                    _uiState.update { it.copy(authBusy = false, authError = msg) }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
                .onSuccess {
                    logActivity(ActivityCategory.SECURITY, "Signed Out", "Current Appwrite session ended.")
                    _uiState.update {
                        it.copy(
                            user = null,
                            sessions = emptyList(),
                            subRouteStack = emptyList(),
                            selectedTabId = "home",
                        )
                    }
                    emitToast("Signed out")
                }
                .onFailure { error ->
                    emitToast(messageFromError(repository.classifyError(error)))
                }
        }
    }

    fun updateProfileName(newName: String) {
        if (newName.trim().length < 2) {
            emitToast("Name must be at least 2 characters")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(profileBusy = true) }
            repository.updateDisplayName(newName)
                .onSuccess { updated ->
                    logActivity(
                        ActivityCategory.ACCOUNT,
                        "Profile Updated",
                        "Display name updated to ${updated.name}.",
                    )
                    _uiState.update { it.copy(user = updated, profileBusy = false) }
                    emitToast("Profile saved to Appwrite")
                }
                .onFailure { error ->
                    _uiState.update { it.copy(profileBusy = false) }
                    emitToast(messageFromError(repository.classifyError(error)))
                }
        }
    }

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(profileBusy = true) }
            repository.uploadAvatar(uri)
                .onSuccess { url ->
                    _uiState.update { state ->
                        state.copy(
                            profileBusy = false,
                            user = state.user?.copy(avatarUrl = url),
                        )
                    }
                    logActivity(ActivityCategory.ACCOUNT, "Avatar Updated", "Uploaded via Appwrite Storage.")
                    emitToast("Avatar updated")
                }
                .onFailure { error ->
                    _uiState.update { it.copy(profileBusy = false) }
                    emitToast(error.message ?: "Avatar upload unavailable")
                }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            repository.sendEmailVerification()
                .onSuccess { emitToast("Verification email sent") }
                .onFailure { emitToast(messageFromError(repository.classifyError(it))) }
        }
    }

    fun updatePassword(oldPassword: String, newPassword: String) {
        if (newPassword.length < 8) {
            emitToast("New password must be at least 8 characters")
            return
        }
        viewModelScope.launch {
            repository.updatePassword(newPassword, oldPassword)
                .onSuccess {
                    logActivity(ActivityCategory.SECURITY, "Password Changed", "Account password updated.")
                    emitToast("Password updated successfully")
                }
                .onFailure { emitToast(messageFromError(repository.classifyError(it))) }
        }
    }

    fun loadSessions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSessions = true) }
            repository.listSessions()
                .onSuccess { list ->
                    _uiState.update { it.copy(sessions = list, isLoadingSessions = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingSessions = false) }
                }
        }
    }

    fun terminateSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
                .onSuccess {
                    logActivity(ActivityCategory.SECURITY, "Session Revoked", "Terminated remote session.")
                    loadSessions()
                    emitToast("Session removed")
                }
                .onFailure { emitToast(messageFromError(repository.classifyError(it))) }
        }
    }

    private fun logActivity(category: ActivityCategory, title: String, description: String) {
        val event = ActivityEvent(
            id = UUID.randomUUID().toString(),
            category = category,
            title = title,
            description = description,
            timestampMs = System.currentTimeMillis(),
        )
        _uiState.update { it.copy(activities = listOf(event) + it.activities.take(49)) }
    }

    private fun messageFromError(error: NetworkErrorState): String = when (error) {
        is NetworkErrorState.NoInternet -> error.message
        is NetworkErrorState.Timeout -> error.message
        is NetworkErrorState.ServerUnavailable -> error.message
        is NetworkErrorState.Unauthorized -> error.message
        is NetworkErrorState.Forbidden -> error.message
        is NetworkErrorState.Unknown -> error.message
        NetworkErrorState.None -> "Request failed."
    }

    class Factory(private val repository: CodeSunRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
