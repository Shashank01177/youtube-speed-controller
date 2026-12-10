package com.shashank.youtubespeedcontroller

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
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
        val stepCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), 0xFFE2E8F6.toInt())
            }
            elevation = dp(2).toFloat()
        }
        stepCard.addView(TextView(this).apply {
            text = "Step Sensitivity (+ / −)"
            textSize = 14f
            setTextColor(Color.rgb(32, 39, 62))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(6))
        })
        stepCard.addView(stepSliderRow("+", "step_plus", prefs))
        stepCard.addView(stepSliderRow("−", "step_minus", prefs))
        root.addView(stepCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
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
        root.addView(overlay, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
        val instructionsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(0xFFEEF2FB.toInt())
                cornerRadius = dp(14).toFloat()
            }
        }
        instructionsCard.addView(TextView(this).apply {
            text = "How to use:\n1. Tap the button above → Allow “Display over other apps”.\n2. Tap it again → Accessibility → turn ON YouTube Speed Controller.\n   (If greyed out: Settings → Apps → this app → ⋮ → Allow restricted settings.)\n3. Open YouTube — the controller appears only inside YouTube."
            textSize = 14f
            setTextColor(Color.rgb(48, 56, 82))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        root.addView(instructionsCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        setContentView(root)
    }

    private fun stepSliderRow(sign: String, prefKey: String, prefs: android.content.SharedPreferences): LinearLayout {
        val current = prefs.getFloat(prefKey, 0.25f).coerceIn(0.05f, 2.0f)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(5))
        }
        val titleBadge = TextView(this).apply {
            text = sign
            textSize = 15f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF5243D6.toInt())
            background = rounded(intArrayOf(0xFFEEF1FE.toInt(), 0xFFEEF1FE.toInt()), 10)
        }
        val valueBadge = TextView(this).apply {
            text = formatStep(current)
            textSize = 13f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF5243D6.toInt())
            background = rounded(intArrayOf(0xFFEEF1FE.toInt(), 0xFFEEF1FE.toInt()), 10)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            minWidth = dp(64)
        }
        val trackBg = GradientDrawable().apply {
            setColor(0xFFE4E9F7.toInt())
            cornerRadius = dp(4).toFloat()
        }
        val trackProgress = ClipDrawable(
            GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0xFF6754E8.toInt(), 0xFF3988F5.toInt())
            ).apply { cornerRadius = dp(4).toFloat() },
            Gravity.START,
            ClipDrawable.HORIZONTAL
        )
        val seekBar = SeekBar(this).apply {
            max = 39 // 0..39 -> 0.05x .. 2.00x smoothly in 0.05x steps
            progress = (kotlin.math.round(current / 0.05f).toInt() - 1).coerceIn(0, 39)
            splitTrack = false
            progressDrawable = LayerDrawable(arrayOf(trackBg, trackProgress)).apply {
                setId(0, android.R.id.background)
                setId(1, android.R.id.progress)
            }
            thumb = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setSize(dp(20), dp(20))
                setColor(0xFF6754E8.toInt())
                setStroke(dp(3), Color.WHITE)
            }
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val step = (p + 1) * 0.05f
                    valueBadge.text = formatStep(step)
                    prefs.edit().putFloat(prefKey, step).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        row.addView(titleBadge, LinearLayout.LayoutParams(dp(30), dp(30)))
        row.addView(seekBar, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(valueBadge)
        return row
    }

    private fun formatStep(value: Float): String {
        val rounded = kotlin.math.round(value * 100f) / 100f
        return if (rounded % 1f == 0f) "${rounded.toInt()}×"
        else "${String.format(java.util.Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')}×"
    }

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
