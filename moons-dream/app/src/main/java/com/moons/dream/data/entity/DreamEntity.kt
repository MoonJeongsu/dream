package com.moons.dream.data.entity

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Entity(tableName = "dreams")
data class DreamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keyword: String,
    val interpretation: String,
    val fullText: String,
)

@Fts4(contentEntity = DreamEntity::class)
@Entity(tableName = "dreams_fts")
data class DreamFts(
    val keyword: String,
    val interpretation: String,
    val fullText: String,
)
