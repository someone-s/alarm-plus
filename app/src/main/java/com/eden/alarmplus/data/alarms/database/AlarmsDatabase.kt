package com.eden.alarmplus.data.alarms.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [
        GroupEntity::class,
        AlarmEntity::class,
    ],
    version = 5,
)
abstract class AlarmsDatabase: RoomDatabase() {
    protected abstract fun groupsInternalDao(): GroupsInternalDao
    fun groupsDao() = groupsInternalDao() as GroupsDao
    abstract fun stateDao(): StateDao

    protected abstract fun importDao(): ImportDao

    protected abstract fun exportDao(): ExportDao

    companion object {
        @Volatile
        private var Instance: AlarmsDatabase? = null

        private const val DB_NAME = "alarms-database"

        suspend fun transferDatabase(sourceContext: Context, destinationContext: Context): Boolean {
            val sourceFile = sourceContext.getDatabasePath(DB_NAME)
            if (!sourceFile.exists()) return false

            val sourceDatabase = buildDatabase(sourceContext)
            val destinationDatabase = buildDatabase(destinationContext)

            val exportDao = sourceDatabase.exportDao()
            val groups = exportDao.getAllGroups()
            val alarms = exportDao.getAllAlarms()

            val importDao = destinationDatabase.importDao()
            importDao.insertGroupsAndAlarms(groups, alarms)

            destinationDatabase.close()
            sourceDatabase.close()

            return true
        }

        suspend fun deleteDatabase(context: Context) {
            context.deleteDatabase(DB_NAME)
        }

        private fun buildDatabase(context: Context): AlarmsDatabase =
            Room.databaseBuilder(context, AlarmsDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()

        fun getDatabase(context: Context): AlarmsDatabase {
            return Instance ?: synchronized(this) {
                buildDatabase(context).also { Instance = it }
            }
        }
    }
}