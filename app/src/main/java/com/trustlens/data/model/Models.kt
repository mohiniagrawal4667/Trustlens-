package com.trustlens.data.model

import androidx.room.*
import java.util.UUID

@Entity(tableName = "scanned_messages")
data class ScannedMessage(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val trustScore: Int = 100,
    val trustLevel: TrustLevel = TrustLevel.STABLE,
    val findings: List<String> = emptyList(),
    val explanation: String = ""
)

enum class TrustLevel {
    RISKY,      // 0-25
    SUSPICIOUS, // 26-50
    REGULAR,    // 51-75
    STABLE      // 76-100
}

data class CybersecurityNews(
    val title: String,
    val description: String,
    val date: String,
    val severity: String // Low, Medium, High
)
