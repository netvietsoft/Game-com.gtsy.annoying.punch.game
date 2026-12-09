package global.nextai.punchgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import global.nextai.punchgame.audio.SoundManager
import global.nextai.punchgame.billing.PlayBillingManager
import global.nextai.punchgame.data.SecurePlayerRepository
import global.nextai.punchgame.ui.NextAiPunchApp

/**
 * MainActivity — Entry Point for NextAI Elastic Punch & Physics Sandbox
 * Clean Package Identity: global.nextai.punchgame (API 36, Play Billing 9.1.0, 16KB Page Aligned)
 */
class MainActivity : ComponentActivity() {
    private lateinit var soundManager: SoundManager
    private lateinit var playerRepository: SecurePlayerRepository
    private lateinit var playBillingManager: PlayBillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        playerRepository = SecurePlayerRepository(applicationContext)
        soundManager = SoundManager(applicationContext)
        playBillingManager = PlayBillingManager(applicationContext) { productId ->
            val current = playerRepository.loadState()
            val updated = when (productId) {
                PlayBillingManager.SKU_REMOVE_ADS -> current.copy(isRemoveAds = true)
                PlayBillingManager.SKU_PREMIUM_CONTROLS -> current.copy(isPremiumControls = true)
                else -> current
            }
            playerRepository.saveState(updated)
        }
        playBillingManager.startConnection()

        setContent {
            NextAiPunchApp(
                repository = playerRepository,
                soundManager = soundManager
            )
        }
    }

    override fun onDestroy() {
        if (::playBillingManager.isInitialized) {
            playBillingManager.endConnection()
        }
        if (::soundManager.isInitialized) {
            soundManager.release()
        }
        super.onDestroy()
    }
}
