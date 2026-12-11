package com.shashank.youtubespeedcontroller

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView

class SpeedAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var expanded = false
    private var minimized = false
    private var speed = 1.0f
    private var pendingApply = false
    private var tappedPlayer = false
    private var applyStartTime = 0L
    private var lastAction = 0L
    private val uiHandler = Handler(Looper.getMainLooper())
    private var collapseTask: Runnable? = null
    private val applyRetryTask = Runnable {
        if (pendingApply && System.currentTimeMillis() - applyStartTime <= 5000) {
            applySpeedToYouTube()
        } else {
            pendingApply = false
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootPkg = rootInActiveWindow?.packageName?.toString()
        val eventPkg = event?.packageName?.toString()
        val pkg = rootPkg ?: eventPkg
        if (pkg == YOUTUBE_PACKAGE) {
            if (panel == null) showController()
            if (pendingApply) {
                val now = System.currentTimeMillis()
                if (now - applyStartTime > 5000) {
                    pendingApply = false
                } else if (now - lastAction > 450) {
                    applySpeedToYouTube()
                }
            }
        } else if (panel != null && pkg != packageName && pkg != "com.android.systemui") {
            if (rootPkg != null || event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                removeController()
            }
        }
    }

    override fun onInterrupt() { removeController() }

    override fun onDestroy() {
        uiHandler.removeCallbacksAndMessages(null)
        removeController()
        super.onDestroy()
    }

    private fun showController() {
        if (panel != null || !Settings.canDrawOverlays(this)) return
        if (windowManager == null) windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("controller", MODE_PRIVATE)
        val theme = prefs.getInt("theme", 0)
        val palettes = arrayOf(
            intArrayOf(0xFF7657F6.toInt(), 0xFF3988F5.toInt()) to Color.WHITE,
            intArrayOf(0xFFFFD8E8.toInt(), 0xFFFFA9C9.toInt()) to 0xFF673A55.toInt(),
            intArrayOf(0xFFE4F3FF.toInt(), 0xFFB9DEFF.toInt()) to 0xFF174A76.toInt(),
            intArrayOf(0xFF9C72F5.toInt(), 0xFF6C4CCB.toInt()) to Color.WHITE
        )
        val (colors, foreground) = palettes[theme.coerceIn(0, 3)]
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
                cornerRadius = dp(if (theme == 3) 36 else 20).toFloat()
                setStroke(dp(1), 0x55FFFFFF)
            }
            elevation = dp(8).toFloat()
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        if (minimized) {
            row.addView(control("${speedLabel()}×", foreground, true) {
                minimized = false
                removeController()
                showController()
            })
        } else {
            row.addView(control("−", foreground) {
                val step = getSharedPreferences("controller", MODE_PRIVATE).getFloat("step_minus", 0.25f)
                changeSpeed(-step)
            })
            row.addView(control("${speedLabel()}×", foreground, true) { toggleExpanded(container, foreground) })
            row.addView(control("+", foreground) {
                val step = getSharedPreferences("controller", MODE_PRIVATE).getFloat("step_plus", 0.25f)
                changeSpeed(step)
            })
            row.addView(control("×", foreground) {
                minimized = true
                expanded = false
                removeController()
                showController()
            })
        }
        container.addView(row)
        panel = container
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = dp(12); y = dp(210) }
        try { windowManager?.addView(container, params) } catch (_: Exception) { panel = null }
    }

    private fun toggleExpanded(container: LinearLayout, foreground: Int) {
        expanded = !expanded
        renderExpanded(container, foreground)
        collapseTask?.let { uiHandler.removeCallbacks(it) }
        if (expanded) {
            val task = Runnable {
                expanded = false
                renderExpanded(container, foreground)
            }
            collapseTask = task
            uiHandler.postDelayed(task, 3000)
        }
    }

    private fun renderExpanded(container: LinearLayout, foreground: Int) {
        while (container.childCount > 1) container.removeViewAt(1)
        if (!expanded) return
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f, 4f).forEach { value ->
            presets.addView(control("${value}×", foreground, value == speed) {
                speed = value
                pendingApply = true
                tappedPlayer = false
                applyStartTime = System.currentTimeMillis()
                lastAction = applyStartTime
                applySpeedToYouTube()
                expanded = false
                collapseTask?.let { uiHandler.removeCallbacks(it) }
                renderExpanded(container, foreground)
                refreshMainSpeed(container)
            })
        }
        container.addView(presets)
    }

    private fun refreshMainSpeed(container: LinearLayout) {
        val row = container.getChildAt(0) as? LinearLayout ?: return
        val idx = if (minimized) 0 else 1
        (row.getChildAt(idx) as? TextView)?.text = "${speedLabel()}×"
    }

    private fun changeSpeed(delta: Float) {
        speed = (speed + delta).coerceIn(0.25f, 4f)
        speed = (kotlin.math.round(speed * 20) / 20f)
        Log.w("YTSpeed", "changeSpeed -> ${speedLabel()}x")
        pendingApply = true
        tappedPlayer = false
        applyStartTime = System.currentTimeMillis()
        lastAction = applyStartTime
        applySpeedToYouTube()
        panel?.let { refreshMainSpeed(it) }
    }

    private fun getYouTubeRoot(): AccessibilityNodeInfo? {
        val active = rootInActiveWindow
        if (active?.packageName?.toString() == YOUTUBE_PACKAGE) return active
        return windows?.firstOrNull { it.root?.packageName?.toString() == YOUTUBE_PACKAGE }?.root
    }

    private fun applySpeedToYouTube() {
        val root = getYouTubeRoot()
        if (root == null) {
            Log.w("YTSpeed", "getYouTubeRoot() is null; retrying")
            scheduleApplyRetry()
            return
        }
        val targetX = "${speedLabel()}x".lowercase()
        val targetMul = "${speedLabel()}×".lowercase()
        val targetPlain = speedLabel().lowercase()
        val nodes = ArrayList<AccessibilityNodeInfo>()
        collectNodes(root, nodes)

        val speedOption = nodes.firstOrNull { node ->
            val t = node.text?.toString()?.replace(" ", "")?.lowercase()
            val d = node.contentDescription?.toString()?.replace(" ", "")?.lowercase()
            val matchText = t == targetX || t == targetMul || t == targetPlain || (speed == 1.0f && t == "normal")
            val matchDesc = d == targetX || d == targetMul || d == targetPlain || (speed == 1.0f && d == "normal")
            (matchText || matchDesc) && findClickable(node) != null
        }
        if (speedOption != null) {
            Log.w("YTSpeed", "Clicking speed option: ${speedOption.text ?: speedOption.contentDescription}")
            findClickable(speedOption)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            pendingApply = false
            uiHandler.removeCallbacks(applyRetryTask)
            return
        }

        val playback = nodes.firstOrNull { node ->
            val t = node.text?.toString()?.lowercase() ?: ""
            val d = node.contentDescription?.toString()?.lowercase() ?: ""
            (t.contains("playback speed") || d.contains("playback speed")) &&
                findClickable(node) != null
        }
        if (playback != null) {
            Log.w("YTSpeed", "Clicking Playback speed row")
            findClickable(playback)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            lastAction = System.currentTimeMillis()
            scheduleApplyRetry()
            return
        }

        val settingsBtn = nodes.firstOrNull { node ->
            val d = node.contentDescription?.toString()?.lowercase() ?: ""
            val id = node.viewIdResourceName?.lowercase() ?: ""
            (id.endsWith("player_overflow_button") ||
                d == "video settings" ||
                (d == "settings" && id.contains("player"))) &&
                findClickable(node) != null
        }
        if (settingsBtn != null) {
            Log.w("YTSpeed", "Clicking Settings button: ${settingsBtn.viewIdResourceName} / ${settingsBtn.contentDescription}")
            findClickable(settingsBtn)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            lastAction = System.currentTimeMillis()
            scheduleApplyRetry()
            return
        }

        if (!tappedPlayer) {
            val playerSurface = nodes.firstOrNull { node ->
                val id = node.viewIdResourceName?.lowercase() ?: ""
                (id.endsWith("player_overlays") ||
                    id.endsWith("player_view") ||
                    id.endsWith("watch_player") ||
                    id.endsWith("touch_area") ||
                    id.endsWith("youtube_player_view")) &&
                    findClickable(node) != null
            }
            if (playerSurface != null) {
                Log.w("YTSpeed", "Clicking player surface: ${playerSurface.viewIdResourceName}")
                tappedPlayer = true
                findClickable(playerSurface)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                lastAction = System.currentTimeMillis()
                scheduleApplyRetry()
                return
            }
        }
        Log.w("YTSpeed", "No matching YouTube UI node found (${nodes.size} nodes); retrying")
        scheduleApplyRetry()
        // YouTube UI differs by version, so a menu that cannot be located is left untouched.
    }

    private fun scheduleApplyRetry() {
        uiHandler.removeCallbacks(applyRetryTask)
        if (pendingApply && System.currentTimeMillis() - applyStartTime <= 5000) {
            uiHandler.postDelayed(applyRetryTask, 450)
        } else {
            pendingApply = false
        }
    }

    private fun findClickable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var current: AccessibilityNodeInfo? = node
        var depth = 0
        while (current != null && depth < 5) {
            if (current.isClickable) return current
            current = current.parent
            depth++
        }
        return null
    }

    private fun collectNodes(node: AccessibilityNodeInfo, output: MutableList<AccessibilityNodeInfo>) {
        output.add(node)
        for (i in 0 until node.childCount) node.getChild(i)?.let { collectNodes(it, output) }
    }

    private fun control(label: String, color: Int, emphasized: Boolean = false, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label; textSize = if (emphasized) 16f else 18f
            setTextColor(color); gravity = Gravity.CENTER
            typeface = if (emphasized) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setPadding(dp(9), dp(7), dp(9), dp(7))
            setOnClickListener { action() }
        }

    private fun removeController() {
        panel?.let { try { windowManager?.removeView(it) } catch (_: Exception) { } }
        panel = null; expanded = false
    }
    private fun speedLabel(): String = if (speed % 1f == 0f) speed.toInt().toString() else speed.toString().trimEnd('0').trimEnd('.')
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object { private const val YOUTUBE_PACKAGE = "com.google.android.youtube" }
}
