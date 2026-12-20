package com.privacyguard.app

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.WindowManager

object OverlayManager {

    private val activeViews = mutableListOf<View>()

    fun clearAll(context: Context) {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        for (v in activeViews) {
            try {
                wm.removeView(v)
            } catch (e: Exception) {
            }
        }
        activeViews.clear()
    }

    fun coverArea(context: Context, bounds: Rect) {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val overlayView = View(context).apply {
            setBackgroundColor(Color.parseColor("#F0F0F0"))
        }

        val type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY

        val params = WindowManager.LayoutParams(
            bounds.width(),
            bounds.height(),
            bounds.left,
            bounds.top,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        try {
            wm.addView(overlayView, params)
            activeViews.add(overlayView)
        } catch (e: Exception) {
        }
    }
}
