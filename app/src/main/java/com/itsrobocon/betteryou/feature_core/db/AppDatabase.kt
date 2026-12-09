package com.itsrobocon.betteryou.feature_core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import java.time.LocalDate

@Database(
    entities = [
        Task::class,
        ActiveTask::class,
        Reward::class,
        CoinTransaction::class,
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun activeTaskDao(): ActiveTaskDao
    abstract fun rewardDao(): RewardDao
    abstract fun coinTransactionDao(): CoinTransactionDao
}

/** Adds ActiveTask.date. Pre-existing rows get the upgrade day, so today's Daily list is unchanged and they become history tomorrow. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `active_tasks` ADD COLUMN `date` INTEGER NOT NULL DEFAULT ${LocalDate.now().toEpochDay()}"
        )
    }
}
