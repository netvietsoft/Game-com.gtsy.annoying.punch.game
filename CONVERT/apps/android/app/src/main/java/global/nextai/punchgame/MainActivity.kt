package global.nextai.punchgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import global.nextai.punchgame.audio.SoundManager
import global.nextai.punchgame.data.SecurePlayerRepository
import global.nextai.punchgame.ui.NextAiPunchApp

/**
 * MainActivity — Entry Point for NextAI Elastic Punch & Physics Sandbox
 * Clean Package Identity: global.nextai.punchgame
 */
class MainActivity : ComponentActivity() {
    private lateinit var soundManager: SoundManager
    private lateinit var playerRepository: SecurePlayerRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        playerRepository = SecurePlayerRepository(applicationContext)
        soundManager = SoundManager(applicationContext)

        setContent {
            NextAiPunchApp(
                repository = playerRepository,
                soundManager = soundManager
            )
        }
    }

    override fun onDestroy() {
        soundManager.release()
        super.onDestroy()
    }
}
