package com.itsrobocon.betteryou.feature_core.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import com.itsrobocon.betteryou.feature_core.db.entity.Task

@Database(
    entities = [
        Task::class,
        ActiveTask::class,
        Reward::class,
        CoinTransaction::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun activeTaskDao(): ActiveTaskDao
    abstract fun rewardDao(): RewardDao
    abstract fun coinTransactionDao(): CoinTransactionDao
}
