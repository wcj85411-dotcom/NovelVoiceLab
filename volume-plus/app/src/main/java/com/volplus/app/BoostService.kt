package com.volplus.app

import android.app.Service
import android.content.Intent
import android.media.audiofx.DynamicsProcessing
import android.os.IBinder
import kotlin.math.log10

/** Global output-mix gain via DynamicsProcessing session 0. OEM routing may bypass some streams. */
class BoostService : Service() {
    private var processor: DynamicsProcessing? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val percent = (intent?.getIntExtra(EXTRA_PERCENT, 100) ?: 100).coerceIn(100, 400)
        if (percent <= 100) {
            releaseProcessor()
            lastStatus = "增强已关闭。"
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            val effect = processor ?: DynamicsProcessing(0).also { processor = it }
            val gainDb = (20.0 * log10(percent / 100.0)).toFloat()
            effect.setInputGainAllChannelsTo(gainDb)
            val result = effect.setEnabled(true)
            lastStatus = when {
                result != 0 -> "系统音效引擎拒绝启用（错误码 $result）。"
                !effect.hasControl() -> "音效已创建，但系统没有把控制权交给本应用；可能没有实际增强。"
                effect.enabled -> "全局 DynamicsProcessing 已启用，系统已授予控制权（${percent}%% / +%.1f dB）。".format(gainDb)
                else -> "系统未能启用全局音效。"
            }
        } catch (t: Throwable) {
            releaseProcessor()
            lastStatus = "启用失败：${t.javaClass.simpleName}: ${t.message ?: "系统不支持此音效"}"
        }
        return START_NOT_STICKY
    }

    private fun releaseProcessor() {
        try { processor?.enabled = false; processor?.release() } catch (_: Throwable) {}
        processor = null
    }

    override fun onDestroy() {
        releaseProcessor()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val EXTRA_PERCENT = "percent"
        @Volatile var lastStatus: String = "尚未启用。"
            private set
    }
}
