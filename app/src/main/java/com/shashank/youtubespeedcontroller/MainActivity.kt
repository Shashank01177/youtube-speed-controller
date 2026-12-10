package com.shashank.youtubespeedcontroller

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val themes = listOf(
        Theme("Modern Gradient", intArrayOf(0xFF7657F6.toInt(), 0xFF3988F5.toInt()), Color.WHITE),
        Theme("Cute Minimal", intArrayOf(0xFFFFD8E8.toInt(), 0xFFFFA9C9.toInt()), 0xFF673A55.toInt()),
        Theme("Modern Card", intArrayOf(0xFFE4F3FF.toInt(), 0xFFB9DEFF.toInt()), 0xFF174A76.toInt()),
        Theme("Floating Bubble", intArrayOf(0xFF9C72F5.toInt(), 0xFF6C4CCB.toInt()), Color.WHITE)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val baseLeft = dp(22)
            val baseTop = dp(28)
            val baseRight = dp(22)
            val baseBottom = dp(24)
            setPadding(baseLeft, baseTop, baseRight, baseBottom)
            setBackgroundColor(Color.rgb(247, 249, 255))
            setOnApplyWindowInsetsListener { v, insets ->
                val bars = if (android.os.Build.VERSION.SDK_INT >= 30) {
                    insets.getInsets(android.view.WindowInsets.Type.systemBars())
                } else {
                    @Suppress("DEPRECATION")
                    android.graphics.Insets.of(
                        insets.systemWindowInsetLeft,
                        insets.systemWindowInsetTop,
                        insets.systemWindowInsetRight,
                        insets.systemWindowInsetBottom
                    )
                }
                v.setPadding(
                    baseLeft + bars.left,
                    baseTop + bars.top,
                    baseRight + bars.right,
                    baseBottom + bars.bottom
                )
                insets
            }
        }
        root.addView(TextView(this).apply {
            text = "Speed Controller"
            textSize = 27f
            setTextColor(Color.rgb(32, 39, 62))
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Choose the floating controller that appears over YouTube."
            textSize = 14f
            setTextColor(Color.rgb(103, 111, 135))
            setPadding(0, dp(7), 0, dp(18))
        })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        themes.forEachIndexed { index, theme ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(14), dp(16), dp(14))
                background = rounded(theme.colors, 22)
                elevation = dp(3).toFloat()
            }
            val selected = getSharedPreferences("controller", MODE_PRIVATE).getInt("theme", 0) == index
            card.addView(TextView(this).apply {
                text = if (selected) "✓  ${theme.name}  ·  Selected" else theme.name
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(theme.text)
            })
            val preview = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = rounded(intArrayOf(Color.argb(65,255,255,255), Color.argb(35,255,255,255)), 18)
            }
            preview.addView(previewText("−", theme.text))
            preview.addView(previewText("  1.5×  ", theme.text, true))
            preview.addView(previewText("+", theme.text))
            card.addView(preview, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
            card.setOnClickListener {
                getSharedPreferences("controller", MODE_PRIVATE).edit().putInt("theme", index).apply()
                recreate()
            }
            list.addView(card, LinearLayout.LayoutParams(-1, dp(126)).apply { bottomMargin = dp(13) })
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val prefs = getSharedPreferences("controller", MODE_PRIVATE)
        root.addView(stepSliderRow("+ Step", "step_plus", prefs))
        root.addView(stepSliderRow("− Step", "step_minus", prefs))
        val overlay = Button(this).apply {
            text = "Enable floating controller"
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(intArrayOf(0xFF6754E8.toInt(), 0xFF3988F5.toInt()), 16)
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    try {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    } catch (_: Exception) {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                    }
                } else {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            }
        }
        root.addView(overlay, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(10) })
        root.addView(TextView(this).apply {
            text = "Setup:\n1. Tap button above → Allow “Display over other apps”.\n2. Tap again → Accessibility → turn ON YouTube Speed Controller.\n   (If greyed out: Settings → Apps → this app → ⋮ → Allow restricted settings.)\n3. Open YouTube — the controller appears only inside YouTube."
            textSize = 12f
            setTextColor(Color.rgb(90, 98, 120))
            setPadding(dp(4), dp(10), dp(4), 0)
        })
        setContentView(root)
    }

    private fun stepSliderRow(title: String, prefKey: String, prefs: android.content.SharedPreferences): LinearLayout {
        val current = prefs.getFloat(prefKey, 0.25f).coerceIn(0.25f, 2.0f)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(2))
        }
        val valueLabel = TextView(this).apply {
            text = "$title: ${formatStep(current)}"
            textSize = 13f
            setTextColor(Color.rgb(32, 39, 62))
            typeface = Typeface.DEFAULT_BOLD
            minWidth = dp(96)
        }
        val seekBar = SeekBar(this).apply {
            max = 7 // 0..7 -> 0.25x .. 2.0x in 0.25x increments
            progress = ((current / 0.25f).toInt() - 1).coerceIn(0, 7)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val step = (p + 1) * 0.25f
                    valueLabel.text = "$title: ${formatStep(step)}"
                    prefs.edit().putFloat(prefKey, step).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        row.addView(valueLabel)
        row.addView(seekBar, LinearLayout.LayoutParams(0, -2, 1f))
        return row
    }

    private fun formatStep(value: Float): String =
        if (value % 1f == 0f) "${value.toInt()}×" else "${value.toString().trimEnd('0').trimEnd('.')}×"

    private fun previewText(value: String, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = 18f; setTextColor(color); gravity = Gravity.CENTER
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun rounded(colors: IntArray, radius: Int) = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
        cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    data class Theme(val name: String, val colors: IntArray, val text: Int)
}
