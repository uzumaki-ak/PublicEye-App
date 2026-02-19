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
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        wm.addView(overlay, params)
        overlayView = overlay
    }

    fun hide() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { hide() }
            return
        }
        overlayView?.let { view ->
            windowManager?.removeView(view)
        }
        overlayView = null
        windowManager = null
        currentPackage = null
    }

    private fun buildOverlayView(context: Context, packageName: String): View {
        val root = LinearLayout(context).apply {
            setBackgroundColor(Color.parseColor("#CC0F1222"))
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(context, 24), dp(context, 24), dp(context, 24), dp(context, 24))
        }

        val appName = packageName.substringAfterLast(".").replaceFirstChar { it.uppercase() }

        val title = TextView(context).apply {
            text = "You reached your $appName limit"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(context).apply {
            text = "Request more time to keep using this app."
            setTextColor(Color.parseColor("#C7CAD9"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
        }

        val requestBtn = Button(context).apply {
            text = "Request more time"
            setOnClickListener {
                openBlockingActivity(context, packageName, false)
            }
        }

        val emergencyBtn = Button(context).apply {
            text = "Emergency unlock"
            setOnClickListener {
                openBlockingActivity(context, packageName, true)
            }
        }

        root.addView(title)
        root.addView(space(context, 12))
        root.addView(subtitle)
        root.addView(space(context, 24))
        root.addView(requestBtn)
        root.addView(space(context, 12))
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

    private fun space(context: Context, dp: Int): View =
        View(context).apply { layoutParams = LinearLayout.LayoutParams(1, dp(context, dp)) }

    private fun dp(context: Context, value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
}
