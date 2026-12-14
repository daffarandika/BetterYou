package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "active_tasks",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["task_id"],
            childColumns = ["task_source_id"],
            onDelete = ForeignKey.RESTRICT,
        )
    ],
    indices = [Index(value = ["task_source_id"])]
)
data class ActiveTask(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "active_task_id")
    val id: Long = 0,

    @ColumnInfo(name = "task_source_id")
    val taskId: Long = 0,

    val done: Boolean = false,

    // Device-local calendar day as LocalDate.toEpochDay(); defaults to the day the object is created.
    val date: Long = LocalDate.now().toEpochDay(),
)
