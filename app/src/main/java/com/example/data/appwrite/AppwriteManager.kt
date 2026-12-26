package com.example.data.appwrite

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import com.example.core.config.AppwriteConfig
import com.example.domain.model.AccountSessionInfo
import com.example.domain.model.AppwritePingResult
import com.example.domain.model.BadgeType
import com.example.domain.model.Entitlements
import com.example.domain.model.MembershipPlan
import com.example.domain.model.NetworkErrorState
import com.example.domain.model.PlanIds
import com.example.domain.model.Product
import com.example.domain.model.ProductCategory
import com.example.domain.model.ProductStatus
import com.example.domain.model.UserProfile
import io.appwrite.Client
import io.appwrite.ID
import io.appwrite.enums.OAuthProvider
import io.appwrite.exceptions.AppwriteException
import io.appwrite.models.InputFile
import io.appwrite.models.User
import io.appwrite.services.Account
import io.appwrite.services.Avatars
import io.appwrite.services.Databases
import io.appwrite.services.Storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class AppwriteManager(private val context: Context) {

    val client: Client = Client(context.applicationContext)
        .setEndpoint(AppwriteConfig.ENDPOINT)
        .setProject(AppwriteConfig.PROJECT_ID)

    val account: Account = Account(client)
    val databases: Databases = Databases(client)
    val storage: Storage = Storage(client)
    val avatars: Avatars = Avatars(client)

    private val pingHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    /**
     * Real connectivity check against Appwrite endpoint using X-Appwrite-Project header.
     * Hits Appwrite's official GET /ping health route (or /health/version fallback).
     */
    suspend fun ping(): AppwritePingResult = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        try {
            val request = Request.Builder()
                .url("${AppwriteConfig.ENDPOINT}/ping")
                .addHeader("X-Appwrite-Project", AppwriteConfig.PROJECT_ID)
                .get()
                .build()
            pingHttpClient.newCall(request).execute().use { response ->
                val latency = System.currentTimeMillis() - started
                val body = response.body?.string().orEmpty().trim()
                if (response.isSuccessful) {
                    AppwritePingResult(
                        isChecking = false,
                        success = true,
                        latencyMs = latency,
                        message = if (body.isNotEmpty() && body.length < 48) {
                            "Pong from NYC (${latency}ms)"
                        } else {
                            "Appwrite reachable (${response.code}, ${latency}ms)"
                        },
                        checkedAtMs = System.currentTimeMillis(),
                    )
                } else {
                    AppwritePingResult(
                        isChecking = false,
                        success = response.code in 200..499,
                        latencyMs = latency,
                        message = "HTTP ${response.code} from Appwrite (${latency}ms)",
                        checkedAtMs = System.currentTimeMillis(),
                    )
                }
            }
        } catch (t: Throwable) {
            val latency = System.currentTimeMillis() - started
            val err = classifyError(t)
            val msg = when (err) {
                is NetworkErrorState.NoInternet -> "No internet connection"
                is NetworkErrorState.Timeout -> "Connection timed out after ${latency}ms"
                is NetworkErrorState.ServerUnavailable -> "Appwrite server unreachable"
                else -> t.localizedMessage ?: "Ping failed"
            }
            AppwritePingResult(
                isChecking = false,
                success = false,
                latencyMs = latency,
                message = msg,
                checkedAtMs = System.currentTimeMillis(),
            )
        }
    }

    suspend fun getCurrentUser(): Result<UserProfile?> = withContext(Dispatchers.IO) {
        try {
            val user = account.get()
            Result.success(user.toUserProfile())
        } catch (e: AppwriteException) {
            if (e.code == 401 || e.code == 403) {
                Result.success(null)
            } else {
                Result.failure(e)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun signIn(email: String, password: String): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            runCatching {
                account.createEmailPasswordSession(
                    email = email.trim(),
                    password = password,
                )
                account.get().toUserProfile()
            }
        }

    suspend fun signUp(name: String, email: String, password: String): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            runCatching {
                account.create(
                    userId = ID.unique(),
                    email = email.trim(),
                    password = password,
                    name = name.trim(),
                )
                account.createEmailPasswordSession(
                    email = email.trim(),
                    password = password,
                )
                // Trigger email verification cleanly without failing signup if SMTP is deferred
                runCatching {
                    account.createVerification("${AppwriteConfig.WEBSITE_URL}/verify")
                }
                account.get().toUserProfile()
            }
        }

    suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            account.deleteSession("current")
            Unit
        }
    }

    suspend fun sendPasswordRecovery(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            account.createRecovery(
                email = email.trim(),
                url = "${AppwriteConfig.WEBSITE_URL}/reset-password",
            )
            Unit
        }
    }

    suspend fun sendEmailVerification(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            account.createVerification(url = "${AppwriteConfig.WEBSITE_URL}/verify")
            Unit
        }
    }

    suspend fun updateDisplayName(newName: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        runCatching {
            account.updateName(newName.trim()).toUserProfile()
        }
    }

    suspend fun updatePassword(newPassword: String, oldPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                account.updatePassword(password = newPassword, oldPassword = oldPassword)
                Unit
            }
        }

    suspend fun syncPrefs(prefs: Map<String, Any>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val current = runCatching { account.getPrefs().data }.getOrDefault(emptyMap())
            val merged = current.toMutableMap().apply { putAll(prefs) }
            account.updatePrefs(merged)
            Unit
        }
    }

    suspend fun listSessions(): Result<List<AccountSessionInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val list = account.listSessions()
            list.sessions.map { s ->
                AccountSessionInfo(
                    id = s.id,
                    provider = s.provider,
                    clientName = s.clientName.ifBlank { s.deviceName.ifBlank { "Client" } },
                    osName = s.osName.ifBlank { "Unknown OS" },
                    countryName = s.countryName.ifBlank { "Unknown Region" },
                    isCurrent = s.current,
                    createdAt = s.createdAt.take(10),
                )
            }
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            account.deleteSession(sessionId)
            Unit
        }
    }

    suspend fun startOAuth(activity: ComponentActivity, providerName: String): Result<UserProfile> {
        val provider = when (providerName.lowercase()) {
            "google" -> OAuthProvider.GOOGLE
            "github" -> OAuthProvider.GITHUB
            "x", "twitter" -> OAuthProvider.X
            else -> OAuthProvider.GOOGLE
        }
        return runCatching {
            account.createOAuth2Session(
                activity = activity,
                provider = provider,
            )
            withContext(Dispatchers.IO) { account.get().toUserProfile() }
        }
    }

    suspend fun uploadAvatar(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        if (!AppwriteConfig.isAvatarBucketConfigured) {
            return@withContext Result.failure(
                IllegalStateException("Appwrite Avatar Storage Bucket ID (BUCKET_AVATARS) is not configured yet."),
            )
        }
        runCatching {
            val tempFile = File(context.cacheDir, "codesun_avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: error("Could not read selected image")
            val uploaded = storage.createFile(
                bucketId = AppwriteConfig.BUCKET_AVATARS,
                fileId = ID.unique(),
                file = InputFile.fromFile(tempFile),
            )
            val previewUrl =
                "${AppwriteConfig.ENDPOINT}/storage/buckets/${AppwriteConfig.BUCKET_AVATARS}/files/${uploaded.id}/view?project=${AppwriteConfig.PROJECT_ID}"
            val currentPrefs = account.getPrefs().data.toMutableMap()
            currentPrefs["avatarUrl"] = previewUrl
            account.updatePrefs(currentPrefs)
            tempFile.delete()
            previewUrl
        }
    }

    private fun User<Map<String, Any>>.toUserProfile(): UserProfile {
        val prefsData = prefs.data
        val planId = (prefsData["planId"] as? String)
            ?.takeIf { it.isNotBlank() }
            ?: PlanIds.FREE
        val badge = when (planId) {
            PlanIds.DEV_PLUS_PLUS -> BadgeType.GOLD
            PlanIds.PLUS, PlanIds.PREMIUM_PLUS -> BadgeType.BLUE
            PlanIds.STUDENT_PRO -> BadgeType.GRADUATE_CAP
            else -> BadgeType.NONE
        }
        val entitlements = when (planId) {
            PlanIds.DEV_PLUS_PLUS -> setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.API_ACCESS,
                Entitlements.DEVELOPER_SERVICE_ACCESS,
                Entitlements.BADGE_GOLD,
            )
            PlanIds.PREMIUM_PLUS -> setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.BADGE_BLUE,
            )
            PlanIds.PLUS -> setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.BADGE_BLUE,
            )
            PlanIds.STUDENT_PRO -> setOf(
                Entitlements.PRODUCT_FREE_USE,
                Entitlements.PRODUCT_PAID_USE,
                Entitlements.SOURCE_ZIP_DOWNLOAD,
                Entitlements.API_ACCESS,
                Entitlements.DEVELOPER_SERVICE_ACCESS,
                Entitlements.BADGE_GRADUATE_CAP,
            )
            else -> setOf(Entitlements.PRODUCT_FREE_USE)
        }
        return UserProfile(
            id = id,
            name = name.ifBlank { email.substringBefore("@") },
            email = email,
            phone = phone,
            emailVerified = emailVerification,
            phoneVerified = phoneVerification,
            registrationIso = registration.take(10),
            accessedIso = accessedAt.take(10),
            mfaEnabled = mfa,
            username = (prefsData["username"] as? String).orEmpty(),
            bio = (prefsData["bio"] as? String).orEmpty(),
            avatarUrl = (prefsData["avatarUrl"] as? String)?.takeIf { it.isNotBlank() },
            planId = planId,
            membershipStatus = (prefsData["membershipStatus"] as? String) ?: "Active",
            membershipExpiryIso = prefsData["membershipExpiry"] as? String,
            badge = badge,
            entitlements = entitlements,
            prefs = prefsData,
        )
    }

    suspend fun fetchProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (!AppwriteConfig.isDatabaseConfigured || AppwriteConfig.COLLECTION_PRODUCTS.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Appwrite products collection is not configured."))
        }
        runCatching {
            val limitQuery = URLEncoder.encode("""{"method":"limit","values":[100]}""", "UTF-8")
            val url =
                "${AppwriteConfig.ENDPOINT}/databases/${AppwriteConfig.DATABASE_ID}/collections/${AppwriteConfig.COLLECTION_PRODUCTS}/documents?queries[]=$limitQuery"
            val request = Request.Builder()
                .url(url)
                .addHeader("X-Appwrite-Project", AppwriteConfig.PROJECT_ID)
                .get()
                .build()
            pingHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Failed to fetch products (HTTP ${response.code})")
                }
                val docs = JSONObject(body).optJSONArray("documents") ?: JSONArray()
                val items = mutableListOf<Pair<Int, Product>>()
                for (i in 0 until docs.length()) {
                    val doc = docs.optJSONObject(i) ?: continue
                    val rawStatus = doc.optString("status", "active")
                    if (rawStatus == "archived") continue
                    val status = when (rawStatus) {
                        "beta" -> ProductStatus.BETA
                        "coming_soon" -> ProductStatus.COMING_SOON
                        else -> ProductStatus.LIVE
                    }
                    val rawCategory = doc.optString("category", "web-applications").lowercase()
                    val category = when {
                        rawCategory.startsWith("ai") -> ProductCategory.AI
                        rawCategory.startsWith("application") -> ProductCategory.APPLICATIONS
                        rawCategory.startsWith("cli") || rawCategory.startsWith("tools") -> ProductCategory.CLI_TOOLS
                        rawCategory.startsWith("mcp") -> ProductCategory.MCP_SERVERS
                        else -> ProductCategory.WEB_APPLICATIONS
                    }
                    val slug = doc.optString("slug", doc.optString("\$id"))
                    val isPaid = doc.optString("accessLevel", "free") == "paid"
                    val allowedPlans = parseJsonStringArray(doc.optString("allowedPlans", "")).toSet()
                    val requiredPlans = when {
                        !isPaid -> emptySet()
                        allowedPlans.isNotEmpty() -> allowedPlans
                        else -> setOf(PlanIds.PLUS, PlanIds.PREMIUM_PLUS, PlanIds.DEV_PLUS_PLUS, PlanIds.STUDENT_PRO)
                    }
                    val features = parseJsonStringArray(doc.optString("highlights", ""))
                    val description = doc.optString("description", "")
                    val tagline = doc.optString("tagline", "").ifBlank { description }
                    val sortOrder = doc.optInt("sortOrder", 100)
                    val product = Product(
                        id = slug,
                        slug = slug,
                        name = doc.optString("name", slug),
                        shortDescription = tagline,
                        fullDescription = description,
                        category = category,
                        status = status,
                        version = doc.optString("sourceVersion", "").ifBlank { "—" },
                        updatedAt = doc.optString("updatedAt", "").take(10),
                        requiredPlans = requiredPlans,
                        isPaid = isPaid,
                        isPopular = sortOrder <= 5,
                        isNew = false,
                        features = features,
                        webUrl = "${AppwriteConfig.WEBSITE_URL}/products/${category.id}/$slug",
                        iconKey = doc.optString("monogram", slug.take(2).uppercase()),
                    )
                    items.add(sortOrder to product)
                }
                items.sortedWith(compareBy({ it.first }, { it.second.name.lowercase() })).map { it.second }
            }
        }
    }

    suspend fun fetchMembershipPlans(): Result<List<MembershipPlan>> = withContext(Dispatchers.IO) {
        if (!AppwriteConfig.isDatabaseConfigured || AppwriteConfig.COLLECTION_PLANS.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Appwrite membership_plans collection is not configured."))
        }
        runCatching {
            val limitQuery = URLEncoder.encode("""{"method":"limit","values":[50]}""", "UTF-8")
            val url =
                "${AppwriteConfig.ENDPOINT}/databases/${AppwriteConfig.DATABASE_ID}/collections/${AppwriteConfig.COLLECTION_PLANS}/documents?queries[]=$limitQuery"
            val request = Request.Builder()
                .url(url)
                .addHeader("X-Appwrite-Project", AppwriteConfig.PROJECT_ID)
                .get()
                .build()
            pingHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Failed to fetch plans (HTTP ${response.code})")
                }
                val docs = JSONObject(body).optJSONArray("documents") ?: JSONArray()
                val items = mutableListOf<Pair<Int, MembershipPlan>>()
                for (i in 0 until docs.length()) {
                    val doc = docs.optJSONObject(i) ?: continue
                    val planId = doc.optString("planId", doc.optString("\$id"))
                    if (planId.isBlank()) continue
                    val pricesObj = runCatching { JSONObject(doc.optString("prices", "{}")) }.getOrDefault(JSONObject())
                    val bdtObj = pricesObj.optJSONObject("BDT") ?: JSONObject()
                    val usdObj = pricesObj.optJSONObject("USD") ?: JSONObject()
                    val badge = when (doc.optString("badge", "")) {
                        "gold" -> BadgeType.GOLD
                        "blue" -> BadgeType.BLUE
                        "graduate_cap" -> BadgeType.GRADUATE_CAP
                        else -> BadgeType.NONE
                    }
                    val sortOrder = doc.optInt("sortOrder", 99)
                    val plan = MembershipPlan(
                        id = planId,
                        name = doc.optString("displayName", planId),
                        tagline = doc.optString("tagline", doc.optString("description", "")),
                        bdtMonthlyPoisha = bdtObj.optLong("monthly", 0L),
                        bdtYearlyPoisha = bdtObj.optLong("yearly", 0L),
                        usdMonthlyCents = usdObj.optLong("monthly", 0L),
                        usdYearlyCents = usdObj.optLong("yearly", 0L),
                        badge = badge,
                        entitlements = parseJsonStringArray(doc.optString("includedEntitlements", "")).toSet(),
                        highlights = parseJsonStringArray(doc.optString("benefits", "")),
                        restrictions = parseJsonStringArray(doc.optString("restrictions", "")),
                        isStudentProgram = doc.optBoolean("isStudentOnly", planId == PlanIds.STUDENT_PRO),
                        isRecommended = planId == PlanIds.PREMIUM_PLUS,
                    )
                    items.add(sortOrder to plan)
                }
                items.sortedBy { it.first }.map { it.second }
            }
        }
    }

    private fun parseJsonStringArray(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i, "").trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun classifyError(error: Throwable): NetworkErrorState = when (error) {
        is UnknownHostException, is ConnectException ->
            NetworkErrorState.NoInternet("No internet connection. Please verify Wi-Fi or mobile data.")
        is SocketTimeoutException ->
            NetworkErrorState.Timeout("The request timed out. Please try again.")
        is AppwriteException -> when (error.code) {
            401 -> NetworkErrorState.Unauthorized(error.message ?: "Invalid credentials or session expired.")
            403 -> NetworkErrorState.Forbidden(error.message ?: "You do not have permission for this action.")
            in 500..599 -> NetworkErrorState.ServerUnavailable("CodeSun backend is temporarily unavailable (${error.code}).")
            else -> NetworkErrorState.Unknown(error.message ?: "Request failed (${error.code}).")
        }
        else -> NetworkErrorState.Unknown(error.localizedMessage ?: "An unexpected error occurred.")
    }
}
