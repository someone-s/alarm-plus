package com.eden.alarmplus.data.alarms.structure.alarm

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.time.LocalTime

@Immutable
@Serializable
@Parcelize
data class AlarmData(
    val info: AlarmInfo,
    val features: List<AlarmFeature>,
) : Parcelable {

    fun shallowCopy(time: LocalTime, newUuid: Boolean = false) = AlarmData(
        info = this.info.shallowCopy(time, newUuid),
        features = this.features,
    )

    fun shallowCopyAddFeature(feature: AlarmFeature) = AlarmData(
        info = this.info,
        features = this.features + feature
    )

    inline fun <reified T: AlarmFeature> shallowCopyRemoveFeature() = AlarmData(
        info = this.info,
        features = this.features.filter { it !is T }
    )

    inline fun <reified T: AlarmFeature> shallowCopyReplaceFeature(feature: T) = AlarmData(
        info = this.info,
        features = this.features.filter { it !is T } + feature
    )

    inline fun <reified T: AlarmFeature> getFeature(): T? {
        return features.firstOrNull { it is T } as? T
    }
}

val emptyAlarmData = AlarmData(
    info = emptyAlarmInfo,
    features = emptyList(),
)

fun getUniqueAlarmData() = AlarmData(
    info = getUniqueAlarmInfo(),
    features = emptyList(),
)