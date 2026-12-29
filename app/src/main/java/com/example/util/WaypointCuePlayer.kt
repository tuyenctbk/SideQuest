package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Permission-free audio cue chime generator for real-world waypoint navigation and co-op radar pings.
 * Uses Android's built-in ToneGenerator wrapped safely so headless/Robolectric environments never throw.
 */
object WaypointCuePlayer {
    private val cueScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playApproachCue() {
        playToneSequence(
            tones = listOf(ToneGenerator.TONE_PROP_BEEP to 110),
            volume = 55
        )
    }

    fun playArrivalChime() {
        playToneSequence(
            tones = listOf(
                ToneGenerator.TONE_PROP_BEEP2 to 130,
                ToneGenerator.TONE_PROP_ACK to 180
            ),
            volume = 72
        )
    }

    fun playPartyPingChime() {
        playToneSequence(
            tones = listOf(ToneGenerator.TONE_PROP_PROMPT to 120),
            volume = 62
        )
    }

    private fun playToneSequence(
        tones: List<Pair<Int, Int>>,
        volume: Int
    ) {
        cueScope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, volume)
                try {
                    tones.forEachIndexed { index, (toneType, durationMs) ->
                        generator.startTone(toneType, durationMs)
                        delay(durationMs.toLong() + if (index < tones.lastIndex) 70L else 40L)
                    }
                } finally {
                    generator.release()
                }
            }
        }
    }
}
