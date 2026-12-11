package com.eden.alarmplus.data.alarms.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy

@Dao
interface ImportDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGroupsAndAlarms(groups: List<GroupEntity>, alarms: List<AlarmEntity>)
}