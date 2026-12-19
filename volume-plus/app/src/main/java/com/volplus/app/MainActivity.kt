package com.volplus.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.graphics.Typeface
import kotlin.math.log10

class MainActivity : Activity() {
    private lateinit var value: TextView
    private lateinit var status: TextView
    private var percent = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "Volume Plus"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
        }
        value = TextView(this).apply {
            text = "100%"
            textSize = 48f
            gravity = Gravity.CENTER
            setPadding(0, pad, 0, pad / 2)
        }
        val gain = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, pad / 2)
            text = "+0.0 dB"
        }
        val seek = SeekBar(this).apply { max = 300; progress = 0 }
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(100, 125, 150, 175, 200).forEach { p ->
            presets.addView(Button(this).apply {
                text = "$p%"
                setOnClickListener { setPercent(p, seek, gain) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val highPresets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(250, 300, 350, 400).forEach { p ->
            highPresets.addView(Button(this).apply {
                text = "$p%"
                setOnClickListener { setPercent(p, seek, gain) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val note = TextView(this).apply {
            textSize = 13f
            setPadding(0, pad / 2, 0, 0)
            text = "本版本改用 DynamicsProcessing 全局输出音效，尝试增强手机媒体输出（包括蓝牙）。游戏低延迟音频、通话或部分 HyperOS 音频路径仍可能绕过处理。高档位可能破音，请从低档试听。"
        }
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, pad, 0, pad)
            text = BoostService.lastStatus
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) applyPercent(100 + progress, gain)
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        val off = Button(this).apply {
            text = "关闭增强（恢复 100%）"
            setOnClickListener { setPercent(100, seek, gain) }
        }
        root.addView(title)
        root.addView(value)
        root.addView(gain)
        root.addView(seek, LinearLayout.LayoutParams(-1, -2))
        root.addView(presets, LinearLayout.LayoutParams(-1, -2))
        root.addView(highPresets, LinearLayout.LayoutParams(-1, -2))
        root.addView(note, LinearLayout.LayoutParams(-1, -2))
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        root.addView(off, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun setPercent(p: Int, seek: SeekBar, gain: TextView) {
        percent = p.coerceIn(100, 400)
        seek.progress = percent - 100
        applyPercent(percent, gain)
    }

    private fun applyPercent(p: Int, gain: TextView) {
        percent = p.coerceIn(100, 400)
        value.text = "$percent%"
        val db = 20.0 * log10(percent / 100.0)
        gain.text = "+%.1f dB".format(db)
        val intent = Intent(this, BoostService::class.java).putExtra(BoostService.EXTRA_PERCENT, percent)
        try {
            startService(intent)
            status.text = if (percent == 100) "正在关闭增强…" else "正在请求全局音效…"
            status.postDelayed({ status.text = BoostService.lastStatus }, 350)
        } catch (e: Exception) {
            status.text = "系统未允许启用音效：${e.javaClass.simpleName}"
        }
    }
}
