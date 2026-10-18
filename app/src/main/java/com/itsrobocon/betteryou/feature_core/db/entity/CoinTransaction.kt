package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coin_transactions")
data class CoinTransaction(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transaction_id")
    val id: Long = 0,

    val amount: Int = 0,

    val title: String = "",

    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "source_task_id")
    val sourceTaskId: Long? = null,

    @ColumnInfo(name = "source_reward_id")
    val sourceRewardId: Long? = null,
)
