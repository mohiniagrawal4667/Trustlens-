package com.trustlens.domain.repository

import com.trustlens.data.model.ScannedMessage
import kotlinx.coroutines.flow.Flow

interface SecurityRepository {
    fun getScannedMessages(): Flow<List<ScannedMessage>>
    suspend fun analyzeMessage(sender: String, content: String): ScannedMessage
    suspend fun saveMessage(message: ScannedMessage)
}
