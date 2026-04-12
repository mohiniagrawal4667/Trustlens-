package com.trustlens.data.repository

import com.trustlens.data.model.TrustLevel
import com.trustlens.data.model.ScannedMessage
import com.trustlens.data.local.MessageDao
import com.trustlens.domain.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import com.trustlens.ml.OnDeviceMLPredictor
import java.util.Locale

@Singleton
class SecurityRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao
) : SecurityRepository {

    private val mlPredictor = OnDeviceMLPredictor()

    override fun getScannedMessages(): Flow<List<ScannedMessage>> = messageDao.getAllMessages()
    override suspend fun saveMessage(message: ScannedMessage) = messageDao.insertMessage(message)

    // ─────────────────────────────────────────────────────────────────
    // HEURISTIC RULE SETS
    // ─────────────────────────────────────────────────────────────────

    // Suspicious TLDs commonly used in phishing (clickable links without http://)
    private val PHISHING_TLDS = listOf(
        ".click", ".xyz", ".tk", ".ml", ".ga", ".cf", ".gq", ".top",
        ".icu", ".loan", ".work", ".men", ".win", ".bid", ".review", ".download"
    )

    // Explicit URL patterns
    // Raw string ("""...""") avoids double-escaping; hyphen placed at END of [] to be literal
    private val URL_REGEX = Regex(
        """(https?://[\w./?=#&%+\-]+|www\.[\w./?=#&%+\-]+|bit\.ly/\S+|tinyurl\.com/\S+)""",
        RegexOption.IGNORE_CASE
    )

    // High-risk phrase pairs — any two of these together = very suspicious
    private val CRITICAL_PHRASES = listOf(
        "account" to "blocked",
        "account" to "suspended",
        "account" to "locked",
        "account" to "deactivated",
        "verify" to "account",
        "verify" to "identity",
        "click" to "verify",
        "click" to "blocked",
        "otp" to "share",
        "bank" to "verify",
        "bank" to "blocked",
        "bank" to "update",
        "click" to "claim",
        "winner" to "click",
        "prize" to "claim",
        "cvv" to "enter",
        "pin" to "enter",
        "kyc" to "update",
        "kyc" to "complete",
        "update" to "details",
        "confirm" to "details",
        "suspended" to "click",
        "blocked" to "verify",
        "verify" to "immediately",
        "urgent" to "click",
        "urgent" to "verify",
        "call" to "now",
        "government" to "notice",
        "court" to "notice",
        "arrested" to "call",
        "police" to "call",
        "delivery" to "failed",
        "parcel" to "customs",
        "refund" to "click",
        "cashback" to "click",
        "loan" to "approved"
    )

    // Single high-weight keywords (direct scoring, not pairs)
    private val HIGH_RISK_SOLO = mapOf(
        "otp" to 30,
        "cvv" to 35,
        "kyc" to 30,
        "upi pin" to 35,
        "atm pin" to 35,
        "net banking" to 28,
        "one time password" to 30,
        "bit.ly" to 30,
        "tinyurl" to 28,
        "rbi" to 20,
        "arrested" to 25,
        "court notice" to 28,
        "legal action" to 25,
        "tax refund" to 22,
        "lottery" to 25,
        "congratulations you won" to 30,
        "cashback reward" to 22,
        "free gift" to 18
    )

    private val MEDIUM_RISK_SOLO = mapOf(
        "verify"      to 15,
        "blocked"     to 18,
        "suspended"   to 18,
        "locked"      to 15,
        "urgent"      to 12,
        "immediately" to 12,
        "winner"      to 15,
        "prize"       to 15,
        "click here"  to 16,
        "tap here"    to 14,
        "update"      to 8,
        "account"     to 8,
        "login"       to 12,
        "password"    to 18,
        "credit card" to 20,
        "debit card"  to 20,
        "bank account" to 18,
        "call now"    to 16,
        "delivery failed" to 18,
        "parcel held" to 20
    )

    // Words that reduce risk (legitimate-looking context)
    private val BENIGN_REDUCERS = mapOf(
        "your order has been" to 20,
        "has been shipped"    to 18,
        "out for delivery"    to 15,
        "delivered to"        to 15,
        "booking confirmed"   to 18,
        "recharge successful" to 18,
        "amount credited"     to 16,
        "payment received"    to 16,
        "your appointment"    to 20,
        "meeting tomorrow"    to 20,
        "subscription is active" to 15,
        "reminder for your"   to 15
    )

    // ─────────────────────────────────────────────────────────────────
    // MAIN ANALYSIS FUNCTION
    // ─────────────────────────────────────────────────────────────────

    override suspend fun analyzeMessage(sender: String, content: String): ScannedMessage {
        val findings   = mutableListOf<String>()
        var heuristicRisk = 0
        val lower = content.lowercase(Locale.ROOT)

        // ── 1. ML Layer ───────────────────────────────────────────────
        val mlResult = mlPredictor.predict(content)
        val mlRisk = when {
            mlResult.confidenceScore >= 75 -> mlResult.confidenceScore          // very confident = full weight
            mlResult.confidenceScore >= 55 -> (mlResult.confidenceScore * 0.8).toInt()
            mlResult.confidenceScore >= 40 -> (mlResult.confidenceScore * 0.5).toInt()
            else -> 0
        }
        if (mlRisk > 0) {
            findings.add(
                if (mlResult.isPhishing)
                    "AI Model: High phishing likelihood (${mlResult.confidenceScore}% confidence)"
                else
                    "AI Model: Suspicious language patterns detected"
            )
            if (mlResult.topContributors.isNotEmpty()) {
                findings.add("Trigger words: ${mlResult.topContributors.joinToString(", ")}")
            }
        }

        // ── 2. URL & Domain Analysis ──────────────────────────────────
        val hasExplicitUrl = URL_REGEX.containsMatchIn(lower)
        val hasPhishingTld = PHISHING_TLDS.any { lower.contains(it) }

        if (hasPhishingTld) {
            heuristicRisk += 40
            val matchedTld = PHISHING_TLDS.firstOrNull { lower.contains(it) }
            findings.add("Phishing domain detected: suspicious TLD '$matchedTld' in message")
        } else if (hasExplicitUrl) {
            heuristicRisk += 25
            findings.add("External link found — do not click without verifying the source")
        }

        // ── 3. Critical Phrase Pairs ──────────────────────────────────
        val matchedPairs = CRITICAL_PHRASES.filter { (a, b) -> lower.contains(a) && lower.contains(b) }
        if (matchedPairs.isNotEmpty()) {
            val pairRisk = (matchedPairs.size * 22).coerceAtMost(44)
            heuristicRisk += pairRisk
            val pairStr = matchedPairs.take(3).joinToString(", ") { (a, b) -> "\"$a\" + \"$b\"" }
            findings.add("High-risk phrase combination: $pairStr")
        }

        // ── 4. High-Risk Single Keywords ──────────────────────────────
        val soloHits = HIGH_RISK_SOLO.filter { (kw, _) -> lower.contains(kw) }
        if (soloHits.isNotEmpty()) {
            val soloRisk = soloHits.values.sum().coerceAtMost(40)
            heuristicRisk += soloRisk
            findings.add("Critical keyword(s): ${soloHits.keys.take(4).joinToString(", ")}")
        }

        // ── 5. Medium-Risk Keywords ───────────────────────────────────
        val medHits = MEDIUM_RISK_SOLO.filter { (kw, _) -> lower.contains(kw) }
        if (medHits.isNotEmpty()) {
            val medRisk = medHits.values.sum().coerceAtMost(30)
            heuristicRisk += medRisk
            if (findings.none { it.contains("keyword") }) {
                findings.add("Suspicious keywords: ${medHits.keys.take(4).joinToString(", ")}")
            }
        }

        // ── 6. Sender Analysis ────────────────────────────────────────
        val isMobileNumber = sender.matches(Regex("^[+]?[0-9 -]{7,15}$"))
        val isKnownId      = listOf("HDFC", "SBI", "ICICI", "AXIS", "PAYTM", "JIONET", "AIRTEL", "AMAZON",
                                     "FLIPKRT", "IRCTC", "GPAY", "PHONEPE").any { sender.uppercase().contains(it) }
        if (isMobileNumber && heuristicRisk > 10) {
            heuristicRisk += 15
            findings.add("Sent from a personal mobile number (not a registered business ID)")
        } else if (isKnownId) {
            heuristicRisk -= 10
            findings.add("✓ Sender matches a known registered service ID")
        }

        // ── 7. Benign Context Reducers ────────────────────────────────
        val benignHits = BENIGN_REDUCERS.filter { (kw, _) -> lower.contains(kw) }
        if (benignHits.isNotEmpty()) {
            val reduction = benignHits.values.sum().coerceAtMost(25)
            heuristicRisk -= reduction
            findings.add("✓ Benign context detected: message likely a legitimate notification")
        }

        // ── 8. Combine ML + Heuristics ────────────────────────────────
        // If heuristics flagged it strongly, don't let a low ML score dampen it.
        val combinedRisk = if (heuristicRisk > 40) {
             heuristicRisk.coerceIn(0, 100)
        } else {
             ((mlRisk * 0.40) + (heuristicRisk.coerceIn(0, 100) * 0.60)).toInt()
        }
        val trustScore   = (100 - combinedRisk).coerceIn(0, 100)

        val trustLevel = when {
            trustScore <= 25 -> TrustLevel.RISKY
            trustScore <= 50 -> TrustLevel.SUSPICIOUS
            trustScore <= 72 -> TrustLevel.REGULAR
            else             -> TrustLevel.STABLE
        }

        if (findings.isEmpty()) {
            findings.add("No suspicious indicators found in this message")
        }

        val explanation = when (trustLevel) {
            TrustLevel.RISKY      -> "CRITICAL: Strong phishing signals detected — account threats, suspicious domains, or data solicitation found."
            TrustLevel.SUSPICIOUS -> "WARNING: Multiple suspicious patterns detected. Treat with caution and do not share sensitive data."
            TrustLevel.REGULAR    -> "CAUTION: A few unusual patterns noted, but overall risk is moderate."
            TrustLevel.STABLE     -> "SECURE: No significant threat signals found by TrustLens analysis engine."
        }

        return ScannedMessage(
            sender      = sender,
            content     = content,
            trustScore  = trustScore,
            trustLevel  = trustLevel,
            findings    = findings,
            explanation = explanation
        )
    }
}
