package com.sieve.declutter.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "sieve_entries")
data class SieveEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val rawText: String,
    val timestamp: Long,
    val actionsJson: String,
    val decisionsJson: String,
    val thoughtsJson: String
)

@Serializable
data class SieveAction(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val isCompleted: Boolean = false
)

@Serializable
data class SieveDecision(
    val id: String,
    val title: String,
    val recommendation: String,
    val reason: String,
    val category: String,
    val isRecommended: Boolean = true
)

@Serializable
data class SieveThought(
    val id: String,
    val title: String,
    val reflection: String,
    val tags: List<String>,
    val category: String
)
