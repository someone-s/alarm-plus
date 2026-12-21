package com.eden.alarmplus.logic.internal

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.eden.alarmplus.data.alarms.repository.StateRepository
import com.eden.alarmplus.data.alarms.structure.group.feature.RestrictionFeature
import com.eden.alarmplus.data.alarms.structure.state.StateType
import com.eden.alarmplus.logic.internal.restrictions.RestrictionProviders
import com.eden.alarmplus.logic.internal.restrictions.RestrictionProviders.getFirstStartFrom
import com.eden.alarmplus.logic.internal.restrictions.RestrictionProviders.isDateAllowed
import com.eden.alarmplus.ui.main.MainActivity
import com.eden.alarmplus.util.time.isTimeRightBeforeAndNotAnchor
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

class WakeScheduler(
    private val context: Context,
    private val stateRepository: StateRepository,
    private val dismissWindow: Duration,
) {

    suspend fun tryScheduleWake(fromDateTime: LocalDateTime = LocalDateTime.now()): Boolean {

        val alarmDateTime = getNextAlarmDateTime(fromDateTime)

        if (alarmDateTime != null)
            alarmSchedulingScope.setAlarm(alarmDateTime)
        else
            alarmSchedulingScope.clearAlarm()

        val dismissDateTime = getNextDismissDateTime(fromDateTime)

        if (dismissDateTime != null && dismissDateTime != alarmDateTime)
            dismissSchedulingScope.setAlarm(dismissDateTime)
        else
            dismissSchedulingScope.clearAlarm()

        return alarmDateTime != null || dismissDateTime != null
    }

    private suspend fun getNextAlarmDateTime(fromDateTime: LocalDateTime): LocalDateTime? {

        val fromDate = fromDateTime.toLocalDate()
        val fromTime = fromDateTime.toLocalTime()

        return stateRepository.getAllGroups()
            .filterNot { it.info.state == StateType.DISABLED }
            .filterNot { it.alarms.isEmpty() }
            .mapNotNull { group ->

                val restrictions = group.info
                    .getFeaturesOf<RestrictionFeature>()
                    .let { RestrictionProviders.getScopes(it) }

                val startTime = group.alarms.first().info.time

                val isDismissed = group.info.state == StateType.ENABLED_DISMISSED
                val inDismissableWindow = isTimeRightBeforeAndNotAnchor(
                    startTime,
                    dismissWindow,
                    fromTime,
                )
                val isDismissibleForYesterday = fromTime.isBefore(startTime) && !inDismissableWindow

                val allowYesterday =
                    restrictions.isDateAllowed(fromDate.minusDays(1))
                    && !isDismissed
                val allowToday =
                    restrictions.isDateAllowed(fromDate)
                    && (!isDismissed || isDismissibleForYesterday)

                var nextAlarmDateTime: LocalDateTime? = null

                if (allowYesterday) {
                    group.alarms.map { it.info.time }
                        .filter { it.isBefore(startTime) }
                        .firstOrNull { it.isAfter(fromTime) }
                        ?.also { nextAlarmDateTime = LocalDateTime.of(fromDate, it) }
                }

                if (nextAlarmDateTime == null && allowToday) {
                    group.alarms.map { it.info.time }
                        .filter { !it.isBefore(startTime) }
                        .firstOrNull { it.isAfter(fromTime) }
                        ?.also { nextAlarmDateTime = LocalDateTime.of(fromDate, it) }
                }

                if (nextAlarmDateTime == null) {
                    val baseStartDate = fromDate.plusDays(1)

                    val nextStartDate = restrictions
                        .getFirstStartFrom(baseStartDate)
                        .let { result ->
                            result.nextStartPeriod?.on
                        }

                    if (nextStartDate != null)
                        group.alarms.firstOrNull()
                            ?.also { nextAlarmDateTime = LocalDateTime.of(nextStartDate, it.info.time) }
                }

                nextAlarmDateTime
            }
            .minOrNull()
    }

    private suspend fun getNextDismissDateTime(fromDateTime: LocalDateTime): LocalDateTime? {

        val fromDate = fromDateTime.toLocalDate()
        val fromTime = fromDateTime.toLocalTime()

        return stateRepository.getAllGroups()
            .filterNot { it.info.state == StateType.DISABLED }
            .filterNot { it.alarms.isEmpty() }
            .mapNotNull { group ->

                val restrictions = group.info
                    .getFeaturesOf<RestrictionFeature>()
                    .let { RestrictionProviders.getScopes(it) }

                val startTime = group.alarms.first().info.time
                val isDismissed = group.info.state == StateType.ENABLED_DISMISSED
                val inDismissableWindow = isTimeRightBeforeAndNotAnchor(
                    startTime,
                    dismissWindow,
                    fromTime,
                )
                val isDismissibleForYesterday = fromTime.isBefore(startTime) && !inDismissableWindow

                val allowToday =
                    restrictions.isDateAllowed(fromDate)
                    && (!isDismissed || isDismissibleForYesterday)
                val allowTomorrow =
                    restrictions.isDateAllowed(fromDate.plusDays(1))

                var nextDismissDateTime: LocalDateTime? = null
                if (allowToday)
                    group.alarms.firstOrNull()
                        ?.let { LocalDateTime.of(fromDate, it.info.time) }
                        ?.minus(dismissWindow)
                        ?.also { if (it.isAfter(fromDateTime)) nextDismissDateTime = it }

                if (nextDismissDateTime == null && allowTomorrow)
                    group.alarms.firstOrNull()
                        ?.let { LocalDateTime.of(fromDate.plusDays(1), it.info.time) }
                        ?.minus(dismissWindow)
                        ?.also { if (it.isAfter(fromDateTime)) nextDismissDateTime = it }

                if (nextDismissDateTime == null) {
                    val baseDismissDate = fromDate.plusDays(2)

                    val nextDismissDate = restrictions
                        .getFirstStartFrom(baseDismissDate)
                        .let { result ->
                            result.nextStartPeriod?.on
                        }

                    if (nextDismissDate != null)
                        group.alarms.firstOrNull()
                            ?.let { LocalDateTime.of(nextDismissDate, it.info.time) }
                            ?.minus(dismissWindow)
                            ?.also { nextDismissDateTime = it }
                }

                nextDismissDateTime
            }
            .minOrNull()
    }

    abstract inner class SchedulingScope(
        protected val requestCode: Int
    ) {
        private fun createReceiverIntent(dateTime: LocalDateTime?) = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, WakeReceiver::class.java).apply {
                if (dateTime != null)
                    putExtra(WakeReceiver.EXTRA_TO_DATE_TIME, dateTime.toString())
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT,
        )

        fun clearAlarm() {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
                ?: throw NoAlarmManagerException()

            alarmManager.cancel(createReceiverIntent(null))
        }

        fun setAlarm(dateTime: LocalDateTime) {

            val alarmManager = context.getSystemService(AlarmManager::class.java)
                ?: throw NoAlarmManagerException()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms())
                    throw CannotScheduleExactAlarmException()
            }

            val zonedToDateTime = dateTime.atZone(ZoneId.systemDefault())
            val triggerTime = zonedToDateTime.toInstant().toEpochMilli()

            val receiverIntent = createReceiverIntent(dateTime)

            setIntent(alarmManager, triggerTime, receiverIntent)
        }

        protected abstract fun setIntent(alarmManager: AlarmManager, triggerTime: Long, receiverIntent: PendingIntent)
    }

    val alarmSchedulingScope = object : SchedulingScope(requestCode = 0) {
        override fun setIntent(
            alarmManager: AlarmManager,
            triggerTime: Long,
            receiverIntent: PendingIntent
        ) {
            val showIntent = PendingIntent.getActivity(
                context,
                requestCode,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT
            )

            // as the receiverIntent is exactly the same
            // (extras are not considered by comparing),
            // previously set alarm will be overwritten
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(
                    triggerTime,
                    showIntent,
                ),
                receiverIntent
            )
        }
    }

    val dismissSchedulingScope = object : SchedulingScope(requestCode = 1) {
        override fun setIntent(
            alarmManager: AlarmManager,
            triggerTime: Long,
            receiverIntent: PendingIntent
        ) {
            // as the receiverIntent is exactly the same
            // (extras are not considered by comparing),
            // previously set alarm will be overwritten
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                receiverIntent
            )
        }
    }


    class NoAlarmManagerException: RuntimeException("No alarm manager found")
    class CannotScheduleExactAlarmException: RuntimeException("Does not have permission to schedule exact alarms")
}