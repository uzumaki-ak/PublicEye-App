package com.vouch.app.core.service

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.vouch.app.ui.BlockingActivity
import com.vouch.app.R

object OverlayBlocker {
    private var overlayView: View? = null
    private var windowManager: WindowManager? = null
    private var currentPackage: String? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun show(context: Context, packageName: String) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { show(context, packageName) }
            return
        }
        if (overlayView != null && currentPackage == packageName) return
        hide()

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm
        currentPackage = packageName

        val overlay = buildOverlayView(context, packageName)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            wm.addView(overlay, params)
            overlayView = overlay
        } catch (e: Exception) {
            // This usually happens if overlay permission is missing
        }
    }

    fun hide() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { hide() }
            return
        }
        overlayView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {}
        }
        overlayView = null
        windowManager = null
        currentPackage = null
    }

    private fun buildOverlayView(context: Context, packageName: String): View {
        val root = LinearLayout(context).apply {
            setBackgroundColor(Color.parseColor("#EE0D0D0D")) // Match new deep black
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(context, 32), dp(context, 32), dp(context, 32), dp(context, 32))
        }

        val appName = packageName.substringAfterLast(".").replaceFirstChar { it.uppercase() }

        // Icon placeholder (Optional: could add a real lock icon here)
        val title = TextView(context).apply {
            text = "Time's up for $appName"
            setTextColor(Color.parseColor("#B9FF61")) // Match new lime green
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitle = TextView(context).apply {
            text = "You've reached your focus limit. Ask your circle for more time or take a break."
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            gravity = Gravity.CENTER
            setPadding(0, dp(context, 16), 0, dp(context, 32))
        }

        val requestBtn = Button(context).apply {
            text = "Request more time"
            setBackgroundColor(Color.parseColor("#B9FF61"))
            setTextColor(Color.BLACK)
            setOnClickListener {
                openBlockingActivity(context, packageName, false)
            }
        }

        val emergencyBtn = TextView(context).apply {
            text = "Emergency unlock"
            setTextColor(Color.parseColor("#9E9E9E"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(context, 24), 0, 0)
            gravity = Gravity.CENTER
            setOnClickListener {
                openBlockingActivity(context, packageName, true)
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(requestBtn)
        root.addView(emergencyBtn)

        return root
    }

    private fun openBlockingActivity(context: Context, packageName: String, emergency: Boolean) {
        hide()
        val intent = Intent(context, BlockingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("BLOCKED_PACKAGE", packageName)
            putExtra("OPEN_UNLOCK_REQUEST", true)
            putExtra("EMERGENCY_UNLOCK", emergency)
        }
        context.startActivity(intent)
    }

    private fun dp(context: Context, value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
}
