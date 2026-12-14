package com.oneplusisland.app

import android.Manifest
import android.app.*
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowInsets
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private val prefs by lazy { getSharedPreferences("live_switch", MODE_PRIVATE) }
    private var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) { prefs.edit().putBoolean("enabled", value).apply() }
    private lateinit var mark: IslandMark
    private lateinit var toggle: Switch
    private lateinit var help: TextView
    private var waitingForSettings = false
    private val checkResult = Runnable { render() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        findViewById<View>(android.R.id.content).setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        mark = findViewById(R.id.mark)
        mark.setActive(enabled, animate = false)
        toggle = findViewById(R.id.toggle)
        help = findViewById(R.id.help)
        waitingForSettings = savedInstanceState?.getBoolean("settings") ?: false
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.channel), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { setSound(null, null); enableVibration(false) }
        )
        toggle.setOnClickListener {
            enabled = toggle.isChecked
            mark.setActive(enabled, animate = true)
            if (!enabled) {
                notifications.cancel(ID)
                render()
            } else if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST)
            } else postStatus()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("settings", waitingForSettings)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        if (waitingForSettings && enabled) postStatus() else render()
        waitingForSettings = false
    }

    override fun onPause() {
        help.removeCallbacks(checkResult)
        super.onPause()
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, permissions, results)
        if (code == REQUEST && enabled) postStatus()
    }

    private fun canNotify() = notifications.areNotificationsEnabled() &&
        notifications.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE

    private fun postStatus() {
        if (!enabled || !canNotify()) {
            render()
            return
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val update = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.notification)
            .setContentTitle(getString(R.string.running))
            .setShortCriticalText(getString(R.string.running))
            .setContentText(getString(R.string.open_switch))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setShowWhen(false)
            // Same public extras key as NotificationCompat.Builder.setRequestPromotedOngoing.
            .addExtras(Bundle().apply { putBoolean("android.requestPromotedOngoing", true) })
            .build()
        notifications.notify(ID, update)
        help.visibility = View.GONE
        // Read back the system-assigned flag once, after asynchronous posting.
        help.removeCallbacks(checkResult)
        help.postDelayed(checkResult, 900)
    }

    private fun render() {
        toggle.isChecked = enabled
        val posted = notifications.activeNotifications.firstOrNull { it.id == ID }?.notification
        val result = status(enabled, canNotify(), notifications.canPostPromotedNotifications(),
            posted?.let { it.flags and Notification.FLAG_PROMOTED_ONGOING != 0 })
        help.setOnClickListener(null)
        help.isClickable = false
        help.isFocusable = false
        help.visibility = if (result == AlertStatus.OFF) View.GONE else View.VISIBLE
        help.setText(when (result) {
            AlertStatus.OFF -> return
            AlertStatus.BLOCKED -> R.string.permission
            AlertStatus.DISABLED -> R.string.promotion
            AlertStatus.MISSING -> R.string.missing
            AlertStatus.ORDINARY -> R.string.ordinary
            AlertStatus.PROMOTED -> R.string.promoted
        })
        if (result == AlertStatus.DISABLED || result == AlertStatus.BLOCKED) {
            help.isFocusable = true
            help.setOnClickListener {
                val settings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                waitingForSettings = true
                try {
                    val target = if (result == AlertStatus.DISABLED) {
                        Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    } else settings
                    startActivity(target)
                } catch (_: ActivityNotFoundException) {
                    startActivity(settings)
                }
            }
        }
    }

    private companion object {
        const val CHANNEL = "island_switch"
        const val ID = 20
        const val REQUEST = 42
    }
}
