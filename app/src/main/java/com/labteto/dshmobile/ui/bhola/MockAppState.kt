package com.labteto.dshmobile.ui.bhola

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate

enum class HostTarget(val label: String) {
    OnPhoneProot("On-Phone PRoot"),
    RemoteVm("Remote VM"),
}

object BholaModels {
    val Flash = ModelInfo(id = "flash", displayName = "Flash", costMultiplier = 1)
    val Reasoning = ModelInfo(id = "reasoning", displayName = "Reasoning", costMultiplier = 3)
    val All = listOf(Flash, Reasoning)
}

@Stable
class MockAppState(private val prefs: SharedPreferences) {
    var isSignedIn by mutableStateOf(prefs.getBoolean(KEY_SIGNED_IN, false))
        private set

    var currentTier by mutableStateOf(
        BholaPlanTier.entries.firstOrNull { it.id == prefs.getString(KEY_TIER, BholaPlanTier.Free.id) }
            ?: BholaPlanTier.Free,
    )
        private set

    var dailyPercent by mutableFloatStateOf(prefs.getFloat(KEY_DAILY_PCT, 0.24f))
        private set

    var weeklyPercent by mutableFloatStateOf(prefs.getFloat(KEY_WEEKLY_PCT, 0.12f))
        private set

    var target by mutableStateOf(HostTarget.OnPhoneProot)
        private set

    var selectedModel by mutableStateOf(BholaModels.Flash)
        private set

    var warningChecksToday by mutableIntStateOf(0)
        private set

    private var mutedDate by mutableStateOf(prefs.getString(KEY_MUTED_DATE, "") ?: "")

    val isWarningMutedToday: Boolean
        get() = mutedDate == LocalDate.now().toString()

    fun signInMock() {
        isSignedIn = true
        prefs.edit().putBoolean(KEY_SIGNED_IN, true).apply()
    }

    fun signOutMock() {
        isSignedIn = false
        prefs.edit().putBoolean(KEY_SIGNED_IN, false).apply()
    }

    fun unlockTier(tier: BholaPlanTier) {
        currentTier = tier
        prefs.edit().putString(KEY_TIER, tier.id).apply()
    }

    fun toggleTarget() {
        target = if (target == HostTarget.OnPhoneProot) HostTarget.RemoteVm else HostTarget.OnPhoneProot
    }

    fun selectModel(model: ModelInfo) {
        selectedModel = model
    }

    fun recordWarningSwitch() {
        warningChecksToday += 1
        dailyPercent = (dailyPercent + 0.06f).coerceAtMost(1f)
        weeklyPercent = (weeklyPercent + 0.03f).coerceAtMost(1f)
        prefs.edit()
            .putFloat(KEY_DAILY_PCT, dailyPercent)
            .putFloat(KEY_WEEKLY_PCT, weeklyPercent)
            .apply()
    }

    fun setWarningMutedToday(muted: Boolean) {
        val value = if (muted) LocalDate.now().toString() else ""
        mutedDate = value
        prefs.edit().putString(KEY_MUTED_DATE, value).apply()
    }

    companion object {
        private const val PREFS_NAME = "bhola_mock_state"
        private const val KEY_SIGNED_IN = "signed_in"
        private const val KEY_TIER = "tier"
        private const val KEY_DAILY_PCT = "daily_pct"
        private const val KEY_WEEKLY_PCT = "weekly_pct"
        private const val KEY_MUTED_DATE = "muted_date"

        fun create(context: Context): MockAppState =
            MockAppState(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))
    }
}

val LocalSessionState = compositionLocalOf<MockAppState> {
    error("LocalSessionState not provided")
}

@Composable
fun rememberMockAppState(): MockAppState {
    val context = LocalContext.current.applicationContext
    return remember(context) { MockAppState.create(context) }
}
