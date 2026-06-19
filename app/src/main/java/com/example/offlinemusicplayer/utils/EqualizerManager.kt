package com.example.offlinemusicplayer.utils

import android.media.audiofx.Equalizer

object EqualizerManager {
    var equalizer: Equalizer? = null
        private set

    fun init(audioSessionId: Int) {
        if (equalizer != null) {
            equalizer?.release()
            equalizer = null
        }
        try {
            equalizer = Equalizer(0, audioSessionId)
            equalizer?.enabled = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        equalizer?.release()
        equalizer = null
    }
}
