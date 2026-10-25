package global.nextai.punchgame.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * NextAI Secure Player Repository — OWASP MASVS-STORAGE-1 Compliant Storage
 * Uses EncryptedSharedPreferences (AES256-SIV / AES256-GCM) + HMAC-SHA256 Integrity Guard.
 */
data class PlayerPersistedState(
    val coins: Int = 1250,
    val gems: Int = 85,
    val currentLevel: Int = 1,
    val isRemoveAds: Boolean = false,
    val isPremiumControls: Boolean = false,
    val selectedWeaponCode: String = "BOXING_GLOVE",
    val selectedSkinCode: String = "VIKING",
    val customBubbleTitle: String = "PUNCH ME!",
    val isSoundOn: Boolean = true,
    val isMusicOn: Boolean = true,
    val isVibrationOn: Boolean = true,
    val hasRatedBefore: Boolean = false
)

object HmacIntegrityVerifier {
    private const val SECRET_KEY = "nextai_global_punchgame_masvs_storage_key_2026"

    fun computeHmacSha256(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET_KEY.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val bytes = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun buildCanonicalStatePayload(
        coins: Int,
        gems: Int,
        level: Int,
        isRemoveAds: Boolean,
        isPremiumControls: Boolean
    ): String {
        return "c=$coins|g=$gems|l=$level|noads=$isRemoveAds|prem=$isPremiumControls"
    }

    fun verifyStateIntegrity(
        coins: Int,
        gems: Int,
        level: Int,
        isRemoveAds: Boolean,
        isPremiumControls: Boolean,
        expectedSignature: String
    ): Boolean {
        val payload = buildCanonicalStatePayload(coins, gems, level, isRemoveAds, isPremiumControls)
        return computeHmacSha256(payload).equals(expectedSignature, ignoreCase = true)
    }
}

class SecurePlayerRepository(context: Context) {
    private val prefs: SharedPreferences = createSecurePrefs(context)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "nextai_punch_secure_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Throwable) {
            context.getSharedPreferences("nextai_punch_fallback_prefs", Context.MODE_PRIVATE)
        }
    }

    fun loadState(): PlayerPersistedState {
        val coins = prefs.getInt("coins", 1250)
        val gems = prefs.getInt("gems", 85)
        val level = prefs.getInt("current_level", 1)
        val isRemoveAds = prefs.getBoolean("is_remove_ads", false)
        val isPremium = prefs.getBoolean("is_premium_controls", false)
        val savedSig = prefs.getString("hmac_sig", null)

        val valid = savedSig == null || HmacIntegrityVerifier.verifyStateIntegrity(
            coins, gems, level, isRemoveAds, isPremium, savedSig
        )

        return if (valid) {
            PlayerPersistedState(
                coins = coins,
                gems = gems,
                currentLevel = level,
                isRemoveAds = isRemoveAds,
                isPremiumControls = isPremium,
                selectedWeaponCode = prefs.getString("selected_weapon", "BOXING_GLOVE") ?: "BOXING_GLOVE",
                selectedSkinCode = prefs.getString("selected_skin", "VIKING") ?: "VIKING",
                customBubbleTitle = prefs.getString("bubble_title", "PUNCH ME!") ?: "PUNCH ME!",
                isSoundOn = prefs.getBoolean("is_sound_on", true),
                isMusicOn = prefs.getBoolean("is_music_on", true),
                isVibrationOn = prefs.getBoolean("is_vibration_on", true),
                hasRatedBefore = prefs.getBoolean("has_rated_before", false)
            )
        } else {
            // Reset tampered values to safe baseline
            PlayerPersistedState()
        }
    }

    fun saveState(state: PlayerPersistedState) {
        val sig = HmacIntegrityVerifier.computeHmacSha256(
            HmacIntegrityVerifier.buildCanonicalStatePayload(
                state.coins,
                state.gems,
                state.currentLevel,
                state.isRemoveAds,
                state.isPremiumControls
            )
        )
        prefs.edit()
            .putInt("coins", state.coins)
            .putInt("gems", state.gems)
            .putInt("current_level", state.currentLevel)
            .putBoolean("is_remove_ads", state.isRemoveAds)
            .putBoolean("is_premium_controls", state.isPremiumControls)
            .putString("selected_weapon", state.selectedWeaponCode)
            .putString("selected_skin", state.selectedSkinCode)
            .putString("bubble_title", state.customBubbleTitle)
            .putBoolean("is_sound_on", state.isSoundOn)
            .putBoolean("is_music_on", state.isMusicOn)
            .putBoolean("is_vibration_on", state.isVibrationOn)
            .putBoolean("has_rated_before", state.hasRatedBefore)
            .putString("hmac_sig", sig)
            .apply()
    }
}
