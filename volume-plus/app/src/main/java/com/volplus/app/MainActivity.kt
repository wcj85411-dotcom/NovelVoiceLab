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
        val seek = SeekBar(this).apply {
            max = 200
            progress = 0
        }
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(100, 125, 150, 175, 200, 250, 300).forEach { p ->
            presets.addView(Button(this).apply {
                text = "$p%"
                setOnClickListener { setPercent(p, seek) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val note = TextView(this).apply {
            textSize = 13f
            setPadding(0, pad / 2, 0, 0)
            text = "支持尝试手机扬声器和蓝牙输出；是否生效取决于 HyperOS。300% 增益较高，请从低档逐步试听，出现破音或不适立即调低。"
        }
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, pad, 0, pad)
            text = "尚未启用。"
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) applyPercent(100 + progress)
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        val off = Button(this).apply {
            text = "关闭增强（恢复 100%）"
            setOnClickListener { setPercent(100, seek) }
        }
        root.addView(title)
        root.addView(value)
        root.addView(seek, LinearLayout.LayoutParams(-1, -2))
        root.addView(presets, LinearLayout.LayoutParams(-1, -2))
        root.addView(note, LinearLayout.LayoutParams(-1, -2))
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        root.addView(off, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun setPercent(p: Int, seek: SeekBar) {
        percent = p.coerceIn(100, 300)
        seek.progress = percent - 100
        applyPercent(percent)
    }

    private fun applyPercent(p: Int) {
        percent = p.coerceIn(100, 300)
        value.text = "$percent%"
        val intent = Intent(this, BoostService::class.java).putExtra(BoostService.EXTRA_PERCENT, percent)
        try {
            startService(intent)
            status.text = if (percent == 100) "增强已关闭。" else
                "已请求输出增强至 $percent%。这只是系统请求，不代表手机或蓝牙设备已实际应用增益。"
        } catch (e: Exception) {
            status.text = "系统未允许启用音效：${e.javaClass.simpleName}"
        }
    }
}
