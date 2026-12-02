package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.ui.floating.FloatingMenuView
import kotlinx.coroutines.*

class FloatingMenuService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1001, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val regUrl = intent?.getStringExtra("REG_URL") ?: "https://example.com/register"
        val gameUrl = intent?.getStringExtra("GAME_URL") ?: "https://example.com/login"
        val betTime = intent?.getStringExtra("BET_TIME") ?: "06:12 PM"
        val cashout = intent?.getStringExtra("CASHOUT") ?: "22.53x"

        if (floatingView == null) {
            showFloatingWindow(regUrl, gameUrl, betTime, cashout)
        }

        return START_STICKY
    }

    private fun showFloatingWindow(regUrl: String, gameUrl: String, betTime: String, cashout: String) {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        val composeView = ComposeView(this).apply {
            val fakeLifecycleOwner = com.example.util.ServiceLifecycleOwner()
            fakeLifecycleOwner.performRestore(null)
            fakeLifecycleOwner.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_CREATE)
            fakeLifecycleOwner.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_START)
            fakeLifecycleOwner.handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_RESUME)
            setViewTreeLifecycleOwner(fakeLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(fakeLifecycleOwner)

            setContent {
                FloatingMenuView(
                    betTime = betTime,
                    cashout = cashout,
                    registrationUrl = regUrl,
                    gameLoginUrl = gameUrl,
                    onRegisterClick = {
                        try {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(regUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(browserIntent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    onGameLoginClick = {
                        try {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(gameUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(browserIntent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    onCloseClick = {
                        stopSelf()
                    }
                )
            }
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        composeView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(composeView, params)
                    true
                }
                else -> false
            }
        }

        floatingView = composeView
        windowManager?.addView(floatingView, params)
    }

    private fun createNotification(): Notification {
        val channelId = "jk_signal_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "JK Signal Floating Menu Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("JK SIGNAL")
                .setContentText("Floating Mod Menu is active")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("JK SIGNAL")
                .setContentText("Floating Mod Menu is active")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        if (floatingView != null) {
            windowManager?.removeView(floatingView)
            floatingView = null
        }
    }
}
