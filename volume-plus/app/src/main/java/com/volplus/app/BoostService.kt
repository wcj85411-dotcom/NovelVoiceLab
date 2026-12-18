package com.volplus.app

import android.app.Service
import android.content.Intent
import android.media.audiofx.LoudnessEnhancer
import android.os.IBinder
import kotlin.math.roundToInt
import kotlin.math.log10

/**
 * Experimental output-mix effect. Audio session 0 is not guaranteed to be
 * available to third-party apps on modern Android/OEM builds.
 */
class BoostService : Service() {
    private var enhancer: LoudnessEnhancer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val percent = (intent?.getIntExtra(EXTRA_PERCENT, 100) ?: 100).coerceIn(100, 200)
        try {
            if (percent <= 100) {
                enhancer?.release()
                enhancer = null
            } else {
                val effect = enhancer ?: LoudnessEnhancer(0).also { enhancer = it }
                // Convert linear amplitude ratio to millibels (1000 mB = 10 dB).
                val gainMb = (2000.0 * log10(percent / 100.0)).roundToInt()
                effect.setTargetGain(gainMb)
                effect.enabled = true
            }
        } catch (_: Throwable) {
            // The UI remains usable; the device may reject global session 0.
            enhancer?.release()
            enhancer = null
        }
        if (percent <= 100) stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        try { enhancer?.enabled = false; enhancer?.release() } catch (_: Throwable) {}
        enhancer = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object { const val EXTRA_PERCENT = "percent" }
}
