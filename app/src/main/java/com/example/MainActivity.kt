package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.config.ConnectivityStatus
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.SubRoute
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.OfflineScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DeveloperConsoleScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NavigationCustomizationScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.CodeSunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CodeSunApplication
        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(app.container.repository),
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.toast.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            val strings = remember(state.prefs.language) { stringsFor(state.prefs.language) }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                CodeSunTheme(
                    themeMode = state.prefs.themeMode,
                    fontScale = state.prefs.fontScale,
                    highContrast = state.prefs.highContrast,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val rootKey = when {
                            state.isInitializing -> "splash"
                            state.showOnboarding -> "onboarding"
                            state.connectivity == ConnectivityStatus.OFFLINE && !state.dismissOfflineGate -> "offline"
                            state.activeSubRoute != null -> "sub:${state.activeSubRoute!!::class.simpleName}"
                            else -> "main"
                        }

                        AnimatedContent(
                            targetState = rootKey,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "root_transition",
                        ) { key ->
                            when {
                                key == "splash" -> SplashScreen()
                                key == "onboarding" -> OnboardingScreen(
                                    onFinishGuest = { viewModel.completeOnboarding(openAuthAfter = false) },
                                    onFinishSignIn = { viewModel.completeOnboarding(openAuthAfter = true) },
                                )
                                key == "offline" -> OfflineScreen(
                                    isRetrying = state.isRetryingConnection,
                                    statusMessage = "NO INTERNET CONNECTION",
                                    onRetry = { viewModel.retryConnection() },
                                    onContinueOffline = { viewModel.dismissOfflineGateTemporarily() },
                                )
                                state.activeSubRoute != null -> {
                                    BackHandler { viewModel.popRoute() }
                                    SubRouteHost(
                                        route = state.activeSubRoute!!,
                                        state = state,
                                        viewModel = viewModel,
                                    )
                                }
                                else -> MainTabShell(
                                    state = state,
                                    viewModel = viewModel,
                                )
                            }
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = if (state.activeSubRoute == null && !state.showOnboarding && !state.isInitializing) 86.dp else 18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabShell(
    state: MainUiState,
    viewModel: MainViewModel,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (state.selectedTabId) {
            "home" -> HomeScreen(
                state = state,
                onRefresh = viewModel::refreshDashboard,
                onNavigateTab = viewModel::selectTab,
                onPushRoute = viewModel::pushRoute,
                onOpenProduct = viewModel::openProduct,
                onPing = { viewModel.pingAppwrite() },
            )
            "products" -> ProductsScreen(
                state = state,
                onSelectCategory = viewModel::setProductCategory,
                onQueryChange = viewModel::setProductQuery,
                onOpenProduct = viewModel::openProduct,
                canAccessProduct = viewModel::canAccessProduct,
            )
            "activity" -> ActivityScreen(
                state = state,
                onSelectFilter = viewModel::setActivityFilter,
                onOpenProducts = { viewModel.selectTab("products") },
            )
            "education" -> EducationScreen(
                state = state,
                showBackButton = false,
                onBack = {},
                onOpenStudentProgram = { viewModel.pushRoute(SubRoute.Membership) },
            )
            "membership" -> MembershipScreen(
                state = state,
                showBackButton = false,
                onBack = {},
                onToggleYearly = viewModel::toggleBillingPeriod,
                onSelectCurrency = viewModel::setCurrency,
            )
            "services" -> ServicesScreen(
                showBack = false,
                onBack = {},
            )
            "notifications" -> NotificationsScreen(
                state = state,
                showBack = false,
                onBack = {},
                onOpenSettings = { viewModel.pushRoute(SubRoute.Settings) },
            )
            else -> MoreScreen(
                state = state,
                onPushRoute = viewModel::pushRoute,
                onSignOut = viewModel::signOut,
            )
        }

        // Floating iPhone-inspired translucent glass navigation bar
        FloatingGlassNavBar(
            tabIds = state.prefs.navTabIds,
            selectedTabId = state.selectedTabId,
            unreadNotifications = state.unreadNotifications,
            hapticEnabled = state.prefs.hapticEnabled,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun SubRouteHost(
    route: SubRoute,
    state: MainUiState,
    viewModel: MainViewModel,
) {
    when (route) {
        SubRoute.Auth -> AuthScreen(
            isBusy = state.authBusy,
            errorMessage = state.authError,
            infoMessage = state.authMessage,
            onClearMessages = viewModel::clearAuthMessages,
            onSignIn = viewModel::signIn,
            onSignUp = viewModel::signUp,
            onRecover = viewModel::sendPasswordRecovery,
            onOAuth = viewModel::signInWithOAuth,
            onBack = { viewModel.popRoute() },
        )
        SubRoute.OnboardingReplay -> OnboardingScreen(
            onFinishGuest = { viewModel.popRoute() },
            onFinishSignIn = {
                viewModel.popRoute()
                viewModel.pushRoute(SubRoute.Auth)
            },
        )
        is SubRoute.ProductDetail -> {
            val product = state.products.firstOrNull { it.id == route.productId }
            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    isUnlocked = viewModel.canAccessProduct(product),
                    onViewPlans = { viewModel.pushRoute(SubRoute.Membership) },
                    onBack = { viewModel.popRoute() },
                )
            } else {
                viewModel.popRoute()
            }
        }
        SubRoute.Profile -> {
            val user = state.user
            if (user != null) {
                ProfileScreen(
                    user = user,
                    isBusy = state.profileBusy,
                    onBack = { viewModel.popRoute() },
                    onSaveName = viewModel::updateProfileName,
                    onUploadAvatar = viewModel::uploadAvatar,
                    onResendVerification = viewModel::resendVerificationEmail,
                    onCopiedToast = viewModel::emitToast,
                )
            } else {
                AuthScreen(
                    isBusy = state.authBusy,
                    errorMessage = state.authError,
                    infoMessage = state.authMessage,
                    onClearMessages = viewModel::clearAuthMessages,
                    onSignIn = viewModel::signIn,
                    onSignUp = viewModel::signUp,
                    onRecover = viewModel::sendPasswordRecovery,
                    onOAuth = viewModel::signInWithOAuth,
                    onBack = { viewModel.popRoute() },
                )
            }
        }
        SubRoute.Settings -> SettingsScreen(
            state = state,
            onBack = { viewModel.popRoute() },
            onSetTheme = viewModel::setThemeMode,
            onSetLanguage = viewModel::setLanguage,
            onOpenNavCustomization = { viewModel.pushRoute(SubRoute.NavigationCustomization) },
            onSetFontScale = viewModel::setFontScale,
            onSetHaptics = viewModel::setHapticEnabled,
            onSetHighContrast = viewModel::setHighContrast,
            onUpdateNotif = viewModel::updateNotificationPrefs,
            onClearCache = viewModel::clearLocalCache,
            onReplayOnboarding = { viewModel.pushRoute(SubRoute.OnboardingReplay) },
            onResetSettings = viewModel::resetAllSettings,
        )
        SubRoute.NavigationCustomization -> NavigationCustomizationScreen(
            activeTabIds = state.prefs.navTabIds,
            hapticEnabled = state.prefs.hapticEnabled,
            onToggleTab = viewModel::toggleNavTab,
            onReorder = viewModel::reorderNavTabs,
            onRestoreDefaults = viewModel::restoreDefaultNavTabs,
            onBack = { viewModel.popRoute() },
        )
        SubRoute.Security -> SecurityScreen(
            state = state,
            onBack = { viewModel.popRoute() },
            onUpdatePassword = viewModel::updatePassword,
            onTerminateSession = viewModel::terminateSession,
            onSignInPrompt = { viewModel.pushRoute(SubRoute.Auth) },
        )
        SubRoute.Privacy -> PrivacyScreen(onBack = { viewModel.popRoute() })
        SubRoute.Support -> SupportScreen(onBack = { viewModel.popRoute() })
        SubRoute.About -> AboutScreen(
            state = state,
            onPing = { viewModel.pingAppwrite() },
            onBack = { viewModel.popRoute() },
        )
        SubRoute.DeveloperConsole -> DeveloperConsoleScreen(
            state = state,
            onBack = { viewModel.popRoute() },
            onOpenPlans = { viewModel.pushRoute(SubRoute.Membership) },
        )
        SubRoute.Notifications -> NotificationsScreen(
            state = state,
            showBack = true,
            onBack = { viewModel.popRoute() },
            onOpenSettings = { viewModel.pushRoute(SubRoute.Settings) },
        )
        SubRoute.Membership -> MembershipScreen(
            state = state,
            showBackButton = true,
            onBack = { viewModel.popRoute() },
            onToggleYearly = viewModel::toggleBillingPeriod,
            onSelectCurrency = viewModel::setCurrency,
        )
        SubRoute.Services -> ServicesScreen(
            showBack = true,
            onBack = { viewModel.popRoute() },
        )
        SubRoute.Education -> EducationScreen(
            state = state,
            showBackButton = true,
            onBack = { viewModel.popRoute() },
            onOpenStudentProgram = { viewModel.pushRoute(SubRoute.Membership) },
        )
    }
}
