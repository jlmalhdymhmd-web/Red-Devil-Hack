package com.example

import com.example.data.PasswordStrengthAuditor
import com.example.data.RiskLevel
import com.example.data.UrlPhishingAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityAnalyzersTest {

    @Test
    fun urlAnalyzer_flagsPhishingIndicators() {
        val result = UrlPhishingAnalyzer.analyze("http://paypa1-verify.xyz/login?otp=1")
        assertTrue(result.score < 60)
        assertTrue(result.riskLevel == RiskLevel.HIGH || result.riskLevel == RiskLevel.CRITICAL)
    }

    @Test
    fun urlAnalyzer_acceptsCleanHttpsUrl() {
        val result = UrlPhishingAnalyzer.analyze("https://developer.android.com/guide")
        assertEquals(RiskLevel.SAFE, result.riskLevel)
        assertTrue(result.score >= 85)
    }

    @Test
    fun passwordAuditor_distinguishesWeakAndStrong() {
        val weak = PasswordStrengthAuditor.analyze("123456")
        assertEquals(RiskLevel.CRITICAL, weak.riskLevel)

        val generated = PasswordStrengthAuditor.generateStrongPassword(18)
        val strong = PasswordStrengthAuditor.analyze(generated)
        assertTrue(strong.entropyBits >= 65)
        assertTrue(strong.score >= 70)
    }
}
