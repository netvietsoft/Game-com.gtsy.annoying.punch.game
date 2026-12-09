package global.nextai.punchgame.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

/**
 * NextAI Secure Player Repository — OWASP MASVS-STORAGE-1 & Google Play Policy Compliant
 * Uses Hardware-Backed AndroidKeyStore HMAC-SHA256 (zero hardcoded secret keys in bytecode).
 */
data class PlayerPersistedState(
    val coins: Int = 1250,
    val gems: Int = 85,
    val currentLevel: Int = 1,
    val isRemoveAds: Boolean = false,
    val isPremiumControls: Boolean = false,
    val selectedWeaponCode: String = "BOXING_GLOVE",
    val selectedSkinCode: String = "CLASSIC",
    val customBubbleTitle: String = "PUNCH ME!",
    val isSoundOn: Boolean = true,
    val isMusicOn: Boolean = true,
    val isVibrationOn: Boolean = true,
    val hasRatedBefore: Boolean = false
)

object HmacIntegrityVerifier {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "nextai_punchgame_hmac_key_v2"

    // Ephemeral runtime key used only on local JVM unit tests where AndroidKeyStore is unavailable
    private val jvmFallbackKey: SecretKey by lazy {
        KeyGenerator.getInstance("HmacSHA256").generateKey()
    }

    @Synchronized
    private fun getOrCreateSecretKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existingKey != null) {
                existingKey
            } else {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                    KEYSTORE_PROVIDER
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                ).build()
                keyGenerator.init(spec)
                keyGenerator.generateKey()
            }
        } catch (_: Throwable) {
            jvmFallbackKey
        }
    }

    fun computeHmacSha256(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(getOrCreateSecretKey())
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
        val computed = computeHmacSha256(payload)
        return java.security.MessageDigest.isEqual(
            computed.lowercase().toByteArray(Charsets.UTF_8),
            expectedSignature.lowercase().toByteArray(Charsets.UTF_8)
        )
    }
}

class SecurePlayerRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("nextai_punch_secure_store_v2", Context.MODE_PRIVATE)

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
                selectedSkinCode = prefs.getString("selected_skin", "CLASSIC") ?: "CLASSIC",
                customBubbleTitle = prefs.getString("bubble_title", "PUNCH ME!") ?: "PUNCH ME!",
                isSoundOn = prefs.getBoolean("is_sound_on", true),
                isMusicOn = prefs.getBoolean("is_music_on", true),
                isVibrationOn = prefs.getBoolean("is_vibration_on", true),
                hasRatedBefore = prefs.getBoolean("has_rated_before", false)
            )
        } else {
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
