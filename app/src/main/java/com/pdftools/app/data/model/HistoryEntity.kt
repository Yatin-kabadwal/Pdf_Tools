package com.pdftools.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fileName: String,
    val filePath: String,
    val toolType: String,
    val fileSizeKb: Long,
    val createdAt: Long = System.currentTimeMillis()
)