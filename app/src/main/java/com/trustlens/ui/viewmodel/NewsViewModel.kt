package com.trustlens.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.trustlens.data.model.CybersecurityNews
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class NewsViewModel @Inject constructor() : ViewModel() {
    private val _news = MutableStateFlow<List<CybersecurityNews>>(listOf(
        CybersecurityNews(
            "New Smishing Wave Targets Banking Users",
            "A sophisticated SMS campaign is impersonating major banks with high-pressure 'unauthorized access' alerts. Neural scan detects 85% similarity with known credential harvesters.",
            "2024-04-10",
            "High"
        ),
        CybersecurityNews(
            "Global Surge in OTP Interception Botnets",
            "Cybersecurity agencies warn of automated systems designed to trick users into sharing One-Time Passwords via convincing social engineering messages.",
            "2024-04-09",
            "High"
        ),
        CybersecurityNews(
            "Zero-Tap Phishing Links Discovered",
            "Security researchers have found new vulnerabilities where simply receiving a malformed URL can trigger background reconnaissance scripts.",
            "2024-04-08",
            "Medium"
        ),
        CybersecurityNews(
            "Local Tax Refund Season Scams",
            "Increased activity in 'tax refund' SMS alerts. These messages use official-looking language but redirect to fraudulent portals.",
            "2024-04-08",
            "Medium"
        ),
        CybersecurityNews(
            "Social Media Account Recovery Frauds",
            "Large scale bot campaign sending fake recovery codes. Users are advised to enable hardware-based 2FA where possible.",
            "2024-04-07",
            "Low"
        )
    ))
    val news = _news.asStateFlow()
}
