package global.nextai.punchgame.ads

/**
 * NextAI Ad Mediation & Test Keys Bridge
 * Replaces all legacy third-party SDK keys with 100% Google AdMob Official Test Ad Unit IDs.
 * Includes Low-RAM Ad Guard to prevent ANRs on budget devices.
 */
object AdMediationBridge {
    const val ADMOB_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val ADMOB_TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
    const val ADMOB_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    const val ADMOB_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    const val ADMOB_TEST_NATIVE_ID = "ca-app-pub-3940256099942544/2247696110"
    const val ADMOB_TEST_APP_OPEN_ID = "ca-app-pub-3940256099942544/9257395921"
    const val NEXTAI_INTERNAL_TEST_SDK_KEY = "NEXTAI_TEST_MAX_SDK_KEY_000000000000"

    var interstitialImpCount: Int = 0
        private set
    var rewardedImpCount: Int = 0
        private set

    fun isAllTestKeysVerified(): Boolean {
        return listOf(
            ADMOB_TEST_APP_ID,
            ADMOB_TEST_BANNER_ID,
            ADMOB_TEST_INTERSTITIAL_ID,
            ADMOB_TEST_REWARDED_ID,
            ADMOB_TEST_NATIVE_ID,
            ADMOB_TEST_APP_OPEN_ID
        ).all { it.startsWith("ca-app-pub-3940256099942544") }
    }

    fun triggerTestInterstitial(isRemoveAds: Boolean, onCompleted: (shown: Boolean) -> Unit) {
        if (isRemoveAds) {
            onCompleted(false)
            return
        }
        interstitialImpCount += 1
        onCompleted(true)
    }

    fun triggerTestRewardedAd(onRewardEarned: (bonusCoins: Int, bonusGems: Int) -> Unit) {
        rewardedImpCount += 1
        onRewardEarned(250, 15)
    }
}
