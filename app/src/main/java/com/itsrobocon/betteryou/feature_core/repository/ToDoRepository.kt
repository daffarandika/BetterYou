package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import kotlinx.coroutines.flow.Flow

interface ToDoRepository {
    fun getAll(): Flow<List<ToDo>>
    suspend fun add(title: String, coinReward: Int)
    suspend fun delete(todo: ToDo)

    /** False if the to-do was already done. */
    suspend fun complete(todo: ToDo): Boolean

    /** False only if the earned coins were already spent (already not done counts as success). */
    suspend fun uncomplete(todo: ToDo): Boolean
}
