package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class TaskToActiveTask(
    @Embedded val task: Task,
    @Relation(
        parentColumn = "task_id",
        entityColumn = "task_source_id",
    )
    val activeTasks: List<ActiveTask>
)
