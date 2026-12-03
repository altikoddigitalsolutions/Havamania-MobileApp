package com.havamania

import android.app.Application
import com.havamania.BuildConfig
import kotlinx.coroutines.launch
import kotlinx.coroutines.MainScope

class MainApplication : Application() {
  private val tokenQueueScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    if (BuildConfig.DEBUG) {
        android.util.Log.d("HavamaniaApp", "🚀 Havamania starting...")
    }

    // Firebase/WorkManager automatic initialization belongs to the default process.
    // Secondary processes must not schedule work through its uninitialized instance.
    val processName = if (android.os.Build.VERSION.SDK_INT >= 28) {
        Application.getProcessName()
    } else {
        val manager = getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        manager.runningAppProcesses?.firstOrNull { it.pid == android.os.Process.myPid() }?.processName
    }
    if (processName != packageName) return

    // Auth can change while no Activity is visible. Remove the previous account's
    // visible notifications from the system tray as well as resetting UI state.
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    var notificationOwner = auth.currentUser?.uid
    auth.addAuthStateListener { currentAuth ->
        val nextOwner = currentAuth.currentUser?.uid
        val previousOwner = notificationOwner
        if (nextOwner != notificationOwner) {
            notificationOwner = nextOwner
            NotificationSessionEpoch.changed {
                (getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).cancelAll()
            }
        }
        tokenQueueScope.launch {
            try {
                // A delayed logout callback must not cancel work for an account already signed in again.
                if (previousOwner != null && previousOwner != nextOwner && auth.currentUser?.uid != previousOwner)
                    HistoryDeletionWorker.cancel(this@MainApplication, previousOwner)
                HistoryDeletionWorker.reconcile(this@MainApplication, nextOwner)
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { android.util.Log.w("HistoryDeletion", "Background deletion recovery could not be scheduled") }
        }
        // A busy history mutation must not delay notification or token recovery.
        tokenQueueScope.launch {
            try {
                // Release only interrupted reservations from an older app process. Do not replay stale payloads.
                nextOwner?.let {
                    NotificationDatabase.getDatabase(this@MainApplication).notificationDao().recoverInterruptedDeliveries(it)
                    NotificationDeliveryRecovery.shared.retryForOwner(it)
                }
            }
            catch (error: kotlinx.coroutines.CancellationException) { throw error }
            catch (_: Exception) { android.util.Log.w("NotificationRecovery", "Local delivery recovery could not complete") }
            // A notification-database failure must not prevent independent token reconciliation.
            try { FcmTokenQueue.reconcile(this@MainApplication) }
            catch (error: kotlinx.coroutines.CancellationException) { throw error }
            catch (_: Exception) { android.util.Log.w("FCM", "Token queue could not be reconciled") }
        }
    }

    // Configure Crashlytics collection policy (auto-init handled by FirebaseInitProvider)
    try {
        com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
    } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
            android.util.Log.e("HavamaniaApp", "Crashlytics init failed", e)
        }
    }

    // Schedule background tasks in scope
    MainScope().launch {
        // Schedule daily travel weather analysis
        TravelNotificationWorker.schedule(this@MainApplication)
    }
  }
}
