package com.itsrobocon.betteryou.feature_core.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="rewards")
data class Reward(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String = "",
    val description: String = "",
    val coinPrice: Int = 0
)
