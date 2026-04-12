package com.trustlens.domain.usecase

import com.trustlens.data.model.ScannedMessage
import com.trustlens.domain.repository.SecurityRepository
import javax.inject.Inject

class AnalyzeMessageUseCase @Inject constructor(
    private val repository: SecurityRepository
) {
    suspend operator fun invoke(sender: String, content: String): ScannedMessage {
        val analysis = repository.analyzeMessage(sender, content)
        repository.saveMessage(analysis)
        return analysis
    }
}
