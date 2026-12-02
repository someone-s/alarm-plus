package com.eden.alarmplus.data.alarms.structure

import com.eden.alarmplus.data.alarms.structure.alarm.AlarmFeature
import com.eden.alarmplus.data.alarms.structure.alarm.feature.AudioFeature
import com.eden.alarmplus.data.alarms.structure.alarm.feature.IntervalCloneFeature
import com.eden.alarmplus.data.alarms.structure.alarm.feature.IntervalMainFeature
import com.eden.alarmplus.data.alarms.structure.alarm.feature.PinStartFeature
import com.eden.alarmplus.data.alarms.structure.alarm.feature.VibrateFeature
import com.eden.alarmplus.data.alarms.structure.group.GroupFeature
import com.eden.alarmplus.data.alarms.structure.group.feature.DayOfWeekFeature
import com.eden.alarmplus.data.alarms.structure.group.feature.RestrictionFeature
import com.eden.alarmplus.data.alarms.structure.group.feature.ScheduleBeginFeature
import com.eden.alarmplus.data.alarms.structure.group.feature.ScheduleEndFeature
import com.eden.alarmplus.data.alarms.structure.group.feature.DayWeekOfMonthFeature
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass


val formatter = Json {
    serializersModule = SerializersModule {
        polymorphic(GroupFeature::class) {
            subclass(DayOfWeekFeature::class)
            subclass(DayWeekOfMonthFeature::class)
            subclass(ScheduleBeginFeature::class)
            subclass(ScheduleEndFeature::class)
        }
        polymorphic(RestrictionFeature::class) {
            subclass(DayOfWeekFeature::class)
            subclass(DayWeekOfMonthFeature::class)
            subclass(ScheduleBeginFeature::class)
            subclass(ScheduleEndFeature::class)
        }
        polymorphic(RestrictionFeature::class) {
            subclass(DayOfWeekFeature::class)
            subclass(ScheduleBeginFeature::class)
            subclass(ScheduleEndFeature::class)
        }
        polymorphic(AlarmFeature::class) {
            subclass(AudioFeature::class)
            subclass(VibrateFeature::class)
            subclass(PinStartFeature::class)
            subclass(IntervalMainFeature::class)
            subclass(IntervalCloneFeature::class)
        }
    }
}