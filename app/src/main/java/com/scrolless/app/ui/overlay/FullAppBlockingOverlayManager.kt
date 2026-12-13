
package com.scrolless.app.ui.overlay

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import com.scrolless.app.designsystem.theme.backgroundDark
import com.scrolless.app.designsystem.theme.onSurfaceVariantDark
import com.scrolless.app.designsystem.theme.primaryDark
import javax.inject.Inject
import timber.log.Timber

/**
 * Displays a full-screen blocker over a selected application.
 *
 * The overlay consumes interaction with the blocked app while keeping
 * a single action available to return to the home screen.
 */
class FullAppBlockingOverlayManager @Inject constructor() {

    private var service: AccessibilityService? = null
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var shownPackageName: String? = null

    fun attachServiceContext(service: AccessibilityService) {
        this.service = service
        windowManager = service.getSystemService(WindowManager::class.java)
    }

    /**
     * Shows the blocker for the selected package.
     * Returns true when the overlay is successfully attached.
     */
    @SuppressLint("RtlHardcoded")
    fun show(packageName: String): Boolean {
        val accessibilityService = service ?: return false
        val wm = windowManager ?: return false

        if (
            shownPackageName == packageName &&
            overlayView?.isAttachedToWindow == true
        ) {
            return true
        }

        hide()

        val blockerView = createBlockerView(accessibilityService, packageName)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE,
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT

            // Use the full display area, including system-bar insets.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setFitInsetsTypes(0)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        return try {
            wm.addView(blockerView, params)
            overlayView = blockerView
            shownPackageName = packageName
            Timber.i("Full-app blocker shown for %s", packageName)
            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to show full-app blocker for %s", packageName)
            false
        }
    }

    /**
     * Removes the blocker when the selected application is no longer foreground.
     */
    fun hide() {
        val currentView = overlayView
        overlayView = null
        shownPackageName = null

        if (currentView != null) {
            try {
                windowManager?.removeViewImmediate(currentView)
            } catch (e: Exception) {
                Timber.w(e, "Failed to remove full-app blocker")
            }
        }
    }

    fun cleanup() {
        hide()
        service = null
        windowManager = null
    }

    private fun createBlockerView(
        service: AccessibilityService,
        packageName: String,
    ): View {
        val packageManager = service.packageManager

        @Suppress("DEPRECATION")
        val appInfo = runCatching {
            packageManager.getApplicationInfo(packageName, 0)
        }.getOrNull()

        val appLabel = appInfo?.let {
            packageManager.getApplicationLabel(it).toString()
        } ?: packageName

        val appIcon = appInfo?.let {
            runCatching { packageManager.getApplicationIcon(it) }.getOrNull()
        }

        val density = service.resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        return LinearLayout(service).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(32), dp(32), dp(32))
            setBackgroundColor(backgroundDark.toArgb() or 0xFF000000.toInt())

            // Consume touches outside the action button.
            isClickable = true
            setOnTouchListener { _, _ -> true }

            if (appIcon != null) {
                addView(
                    ImageView(service).apply {
                        setImageDrawable(appIcon)
                        contentDescription = appLabel
                    },
                    LinearLayout.LayoutParams(dp(64), dp(64)).apply {
                        bottomMargin = dp(24)
                    },
                )
            }

            addView(
                View(service).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(2).toFloat()
                        setColor(primaryDark.toArgb())
                    }
                },
                LinearLayout.LayoutParams(dp(28), dp(4)).apply {
                    bottomMargin = dp(20)
                },
            )

            addView(
                TextView(service).apply {
                    text = "App blocked"
                    textSize = 24f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                },
            )

            addView(
                TextView(service).apply {
                    text = "$appLabel is currently blocked."
                    textSize = 15f
                    setTextColor(onSurfaceVariantDark.toArgb())
                    gravity = Gravity.CENTER
                    setPadding(0, dp(12), 0, dp(28))
                },
            )

            addView(
                TextView(service).apply {
                    text = "Go to Home"
                    textSize = 14f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    isClickable = true
                    isFocusable = true
                    setPadding(dp(28), dp(14), dp(28), dp(14))

                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(24).toFloat()
                        setColor(primaryDark.toArgb())
                    }

                    setOnClickListener {
                        service.performGlobalAction(
                            AccessibilityService.GLOBAL_ACTION_HOME,
                        )
                    }
                },
                LinearLayout.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                ),
            )
        }
    }
}
