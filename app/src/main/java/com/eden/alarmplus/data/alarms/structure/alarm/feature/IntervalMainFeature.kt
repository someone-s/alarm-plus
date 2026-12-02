package com.eden.alarmplus.data.alarms.structure.alarm.feature

import androidx.compose.runtime.Stable
import com.eden.alarmplus.data.alarms.structure.DurationSerializer
import com.eden.alarmplus.data.alarms.structure.alarm.AlarmFeature
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Duration
import kotlin.uuid.Uuid

@Stable
@Serializable
@SerialName("interval-main-feature")
@Parcelize
data class IntervalMainFeature(
    val uuid: Uuid,
    val count: Int,
    @Serializable(DurationSerializer::class)
    val interval: Duration,
): AlarmFeature {
}