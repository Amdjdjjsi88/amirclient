package com.amir.client

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var button: TextView? = null

    private val prefs by lazy {
        getSharedPreferences("amir_client", MODE_PRIVATE)
    }

    override fun onCreate() {
        super.onCreate()

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        showButton()
    }

    private fun showButton() {

        if (!prefs.getBoolean("enabled", false)) {
            stopSelf()
            return
        }

        val buttonName =
            prefs.getString("button_name", "Text") ?: "Text"

        val view = TextView(this).apply {
            text = buttonName
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(25, 15, 25, 15)
            setBackgroundColor(0xDD303030.toInt())
        }

        val type =
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = prefs.getInt("pos_x", 100)
        params.y = prefs.getInt("pos_y", 300)

        var startX = 0
        var startY = 0
        var downX = 0f
        var downY = 0f
        var moved = false

        view.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downX = event.rawX
                    downY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()

                    if (kotlin.math.abs(dx) > 5 ||
                        kotlin.math.abs(dy) > 5
                    ) moved = true

                    params.x = startX + dx
                    params.y = startY + dy

                    windowManager.updateViewLayout(view, params)
                    true
                }

                MotionEvent.ACTION_UP -> {

                    if (moved) {

                        prefs.edit()
                            .putInt("pos_x", params.x)
                            .putInt("pos_y", params.y)
                            .apply()

                    } else {

                        val text =
                            prefs.getString("custom_text", "") ?: ""

                        val clipboard =
                            getSystemService(CLIPBOARD_SERVICE)
                                    as android.content.ClipboardManager

                        clipboard.setPrimaryClip(
                            ClipData.newPlainText(
                                "Amir Client",
                                text
                            )
                        )

                        Toast.makeText(
                            this,
                            "Text copied! Paste it in chat.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    true
                }

                else -> false
            }
        }

        button = view
        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        button?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {}
        }

        button = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
