package com.eden.alarmplus.migration

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.os.UserManagerCompat
import com.eden.alarmplus.AlarmPlusApplication
import com.eden.alarmplus.BuildConfig
import com.eden.alarmplus.data.alarms.database.AlarmsDatabase
import com.eden.alarmplus.logic.internal.SystemReceiver.InvalidActionException
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime

class MigrationReceiver: BroadcastReceiver() {

    companion object {
        const val ACTION_CREATE_APPLICATION = "${BuildConfig.APPLICATION_ID}.ACTION_CREATE_APPLICATION"
    }

    override fun onReceive(context: Context, intent: Intent) {

        when (intent.action) {
            Intent.ACTION_USER_UNLOCKED -> {}
            ACTION_CREATE_APPLICATION -> {
                if (!UserManagerCompat.isUserUnlocked(context)) return
            }
            else -> throw InvalidActionException()
        }

        val shouldReinitialize = runBlocking {

            val transferred = AlarmsDatabase.transferDatabase(
                context,
                context.createDeviceProtectedStorageContext()
            )

            if (transferred)
                AlarmsDatabase.deleteDatabase(context)

            transferred
        }

        if (shouldReinitialize) {
            (context.applicationContext as AlarmPlusApplication)
                .logicScope.stateHookProvider
                .initializeState(LocalDateTime.now())
        }
    }
}