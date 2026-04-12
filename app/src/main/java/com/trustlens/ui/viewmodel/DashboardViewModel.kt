package com.trustlens.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trustlens.data.model.ScannedMessage
import com.trustlens.domain.repository.SecurityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val recentMessages: List<ScannedMessage> = emptyList(),
    val totalScanned: Int = 0,
    val threatsDetected: Int = 0,
    val riskTrend: String = "Stable"
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: SecurityRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = repository.getScannedMessages()
        .map { messages ->
            DashboardUiState(
                recentMessages = messages,
                totalScanned = messages.size,
                threatsDetected = messages.count { it.trustScore < 50 },
                riskTrend = if (messages.count { it.trustScore < 30 } > 2) "High" else "Stable"
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState()
        )
}
