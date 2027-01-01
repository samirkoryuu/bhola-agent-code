package com.labteto.dshmobile.ui.bhola

enum class BholaPlanTier(
    val id: String,
    val title: String,
    val priceBdt: String,
    val subtitle: String,
) {
    Free("free", "Free", "৳0/mo", "Plan free · preview workspaces"),
    Beta("beta", "Beta", "৳99/mo", "Unlock On-Phone & Remote VM harness"),
    Plus("plus", "Plus", "৳199/mo", "2x daily quota for regular coding"),
    Pro("pro", "Pro", "৳399/mo", "5x quota + priority remote VM"),
    Premium("premium", "Premium", "৳599/mo", "10x quota + heavy model headroom"),
    Ultra("ultra", "Ultra", "৳999/mo", "25x quota + maximum burn headroom"),
}

data class UserSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val isMock: Boolean = true,
)

data class QuotaState(
    val plan: BholaPlanTier = BholaPlanTier.Free,
    val dailyPercent: Float = 0.24f,
    val weeklyPercent: Float = 0.12f,
)

data class ModelInfo(
    val id: String,
    val displayName: String,
    val costMultiplier: Int,
) {
    val pillLabel: String get() = "$displayName · ${costMultiplier}x"
}

sealed interface CheckoutResult {
    data class RedirectReady(val url: String) : CheckoutResult
    data class Cancelled(val reason: String) : CheckoutResult
}

interface CheckoutLauncher {
    suspend fun startCheckout(tier: BholaPlanTier): CheckoutResult
}

interface BholaApiClient {
    suspend fun signInWithGoogleMock(): UserSession
    suspend fun fetchQuota(): QuotaState
}

class MockCheckoutLauncher : CheckoutLauncher {
    override suspend fun startCheckout(tier: BholaPlanTier): CheckoutResult {
        val oneTimeId = "mock_${tier.id}_001"
        return CheckoutResult.RedirectReady("https://eternaldream.studio/pay?checkout=$oneTimeId")
    }
}

class MockBholaApiClient : BholaApiClient {
    override suspend fun signInWithGoogleMock(): UserSession = UserSession(
        userId = "mock-user-01",
        displayName = "Bhola Developer",
        email = "dev@bholacode.local",
        isMock = true,
    )

    override suspend fun fetchQuota(): QuotaState = QuotaState()
}
