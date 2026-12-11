package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class ToDo(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "todo_id")
    val id: Long = 0,

    val title: String = "",

    /** 0 = no reward. */
    val coinReward: Int = 0,

    val done: Boolean = false,
)
