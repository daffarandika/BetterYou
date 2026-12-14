package com.itsrobocon.betteryou.feature_core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ids whose "done" can still be undone: [open] starts a 5s window, after which the id locks. */
class UndoWindow {
    private val _ids = MutableStateFlow<Set<Long>>(emptySet())
    val ids: StateFlow<Set<Long>> = _ids
    private val timers = mutableMapOf<Long, Job>()

    fun open(id: Long, scope: CoroutineScope) {
        timers.remove(id)?.cancel()
        _ids.update { it + id }
        timers[id] = scope.launch {
            delay(5_000)
            timers.remove(id)
            _ids.update { it - id }
        }
    }

    fun close(id: Long) {
        timers.remove(id)?.cancel()
        _ids.update { it - id }
    }
}
