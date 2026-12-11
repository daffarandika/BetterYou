package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.dao.ToDoDao
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import kotlinx.coroutines.flow.Flow

class ToDoRepositoryImpl(private val toDoDao: ToDoDao) : ToDoRepository {

    override fun getAll(): Flow<List<ToDo>> = toDoDao.getAll()

    override suspend fun add(title: String, coinReward: Int) {
        toDoDao.insert(ToDo(title = title, coinReward = coinReward))
    }

    override suspend fun delete(todo: ToDo) = toDoDao.delete(todo)

    override suspend fun complete(todo: ToDo): Boolean = toDoDao.setDoneAndRecord(todo.id, isDone = true)

    override suspend fun uncomplete(todo: ToDo): Boolean = toDoDao.setDoneAndRecord(todo.id, isDone = false)
}
