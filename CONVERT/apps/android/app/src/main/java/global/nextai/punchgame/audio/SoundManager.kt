package global.nextai.punchgame.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import global.nextai.punchgame.R
import global.nextai.punchgame.model.PunchWeaponType

/**
 * NextAI Audio Manager — Manages 12 PCM WAV Sound Effects & Background Music Loop
 * Package Identity: global.nextai.punchgame
 */
class SoundManager(private val context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<String, Int>()
    private var bgMediaPlayer: MediaPlayer? = null

    var isSoundEnabled: Boolean = true
    var isMusicEnabled: Boolean = true

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()

        try {
            soundIds["punch_hit"] = soundPool.load(context, R.raw.punch_hit, 1)
            soundIds["slap_hit"] = soundPool.load(context, R.raw.slap_hit, 1)
            soundIds["ragdoll_ko"] = soundPool.load(context, R.raw.ragdoll_ko, 1)
            soundIds["barrel_explode"] = soundPool.load(context, R.raw.barrel_explode, 1)
            soundIds["glass_break"] = soundPool.load(context, R.raw.glass_break, 1)
            soundIds["freeze_ice"] = soundPool.load(context, R.raw.freeze_ice, 1)
            soundIds["acid_zap"] = soundPool.load(context, R.raw.acid_zap, 1)
            soundIds["whip_crack"] = soundPool.load(context, R.raw.whip_crack, 1)
            soundIds["cannon_fire"] = soundPool.load(context, R.raw.cannon_fire, 1)
            soundIds["level_win"] = soundPool.load(context, R.raw.level_win, 1)
            soundIds["ui_click"] = soundPool.load(context, R.raw.ui_click, 1)
        } catch (_: Throwable) {
            // Safe guard for headless test environments
        }
    }

    fun playWeaponSound(weapon: PunchWeaponType) {
        val key = when (weapon) {
            PunchWeaponType.BOXING_GLOVE -> "punch_hit"
            PunchWeaponType.SPIDER_WEB, PunchWeaponType.WHIP_LASH -> "whip_crack"
            PunchWeaponType.HEAVY_CANNON -> "cannon_fire"
            PunchWeaponType.FREEZE_RAY -> "freeze_ice"
            PunchWeaponType.ACID_LIGHTNING -> "acid_zap"
            else -> "slap_hit"
        }
        playSound(key)
    }

    fun playSound(name: String, rate: Float = 1.0f) {
        if (!isSoundEnabled) return
        val id = soundIds[name] ?: return
        try {
            soundPool.play(id, 0.85f, 0.85f, 1, 0, rate.coerceIn(0.5f, 2.0f))
        } catch (_: Throwable) {
        }
    }

    fun updateMusicState(enable: Boolean) {
        isMusicEnabled = enable
        try {
            if (enable) {
                if (bgMediaPlayer == null) {
                    bgMediaPlayer = MediaPlayer.create(context, R.raw.bg_music_loop)?.apply {
                        isLooping = true
                        setVolume(0.32f, 0.32f)
                    }
                }
                if (bgMediaPlayer?.isPlaying == false) {
                    bgMediaPlayer?.start()
                }
            } else {
                if (bgMediaPlayer?.isPlaying == true) {
                    bgMediaPlayer?.pause()
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            soundPool.release()
            bgMediaPlayer?.release()
            bgMediaPlayer = null
        } catch (_: Throwable) {
        }
    }
}
