package com.mewnest.pet.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.mewnest.pet.R
import com.mewnest.pet.game.PetSound
import com.mewnest.pet.game.PetSoundPlayer

/**
 * Low-latency [SoundPool] manager for short care sound effects with mute control.
 */
class SoundManager(context: Context) : PetSoundPlayer {

    private val soundPool: SoundPool?
    private val loadedIds = mutableSetOf<Int>()
    private val soundMap: Map<PetSound, Int>

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    private var released: Boolean = false

    init {
        val pool = runCatching {
            SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
        }.getOrNull()

        soundPool = pool
        if (pool == null) {
            soundMap = emptyMap()
        } else {
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    synchronized(loadedIds) {
                        loadedIds.add(sampleId)
                    }
                }
            }
            val appContext = context.applicationContext
            soundMap = mapOf(
                PetSound.CHEW to pool.load(appContext, R.raw.sfx_chew, 1),
                PetSound.PURR to pool.load(appContext, R.raw.sfx_purr, 1),
                PetSound.BALL to pool.load(appContext, R.raw.sfx_ball, 1),
                PetSound.SPLASH to pool.load(appContext, R.raw.sfx_splash, 1),
                PetSound.YAWN to pool.load(appContext, R.raw.sfx_yawn, 1)
            )
        }
    }

    override fun play(sound: PetSound) {
        if (isMuted || released) return
        val pool = soundPool ?: return
        val soundId = soundMap[sound] ?: return
        val isReady = synchronized(loadedIds) { soundId in loadedIds }
        if (isReady) {
            runCatching { pool.play(soundId, 0.85f, 0.85f, 1, 0, 1f) }
        }
    }

    fun release() {
        if (released) return
        released = true
        runCatching { soundPool?.release() }
    }
}
