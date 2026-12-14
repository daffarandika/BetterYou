package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "task_id")
    val id: Long = 0,

    val name: String = "",
    val description: String = "",
    val coinReward: Int = 0,

    /** Removed by the user; the row stays because past ActiveTasks still reference it. */
    val archived: Boolean = false
)
