package com.example.kreedaprerana.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "trials",
    foreignKeys = [
        ForeignKey(
            entity = Athlete::class,
            parentColumns = ["id"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Trial(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val athleteId: Int,
    val eventType: String,
    val result: Float, // Time in seconds (e.g. 10.53)
    val date: Long = System.currentTimeMillis(),
    val remoteId: String? = null,
    val lastModified: Long = System.currentTimeMillis()
)
