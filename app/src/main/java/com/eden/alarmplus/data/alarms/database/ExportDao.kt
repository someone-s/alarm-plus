package com.eden.alarmplus.data.alarms.database

import androidx.room3.Dao
import androidx.room3.Query

@Dao
interface ExportDao {

    @Query(
        """
            SELECT *
            FROM `groups`
        """
    )
    suspend fun getAllGroups(): List<GroupEntity>

    @Query(
        """
            SELECT *
            FROM `alarms`
        """
    )
    suspend fun getAllAlarms(): List<AlarmEntity>
}