package com.itsrobocon.betteryou.feature_core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.ToDoDao
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import java.time.LocalDate

@Database(
    entities = [
        Task::class,
        ActiveTask::class,
        Reward::class,
        CoinTransaction::class,
        ToDo::class,
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun activeTaskDao(): ActiveTaskDao
    abstract fun rewardDao(): RewardDao
    abstract fun coinTransactionDao(): CoinTransactionDao
    abstract fun toDoDao(): ToDoDao
}

/** Adds ActiveTask.date. Pre-existing rows get the upgrade day, so today's Daily list is unchanged and they become history tomorrow. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `active_tasks` ADD COLUMN `date` INTEGER NOT NULL DEFAULT ${LocalDate.now().toEpochDay()}"
        )
    }
}

/** Adds Reward.category and the todos table. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `rewards` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'EASY'")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `todos` (`todo_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, `coinReward` INTEGER NOT NULL, `done` INTEGER NOT NULL)"
        )
    }
}

/** Adds Task.archived and drops Reward.category (by rebuilding the table: DROP COLUMN needs a newer SQLite than minSdk has). */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `tasks` ADD COLUMN `archived` INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "CREATE TABLE `rewards_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `description` TEXT NOT NULL, `coinPrice` INTEGER NOT NULL)"
        )
        db.execSQL("INSERT INTO `rewards_new` SELECT `id`, `name`, `description`, `coinPrice` FROM `rewards`")
        db.execSQL("DROP TABLE `rewards`")
        db.execSQL("ALTER TABLE `rewards_new` RENAME TO `rewards`")
    }
}
