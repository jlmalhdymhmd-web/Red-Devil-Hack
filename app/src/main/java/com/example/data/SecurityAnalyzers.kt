package com.example.data

import android.app.KeyguardManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.security.NetworkSecurityPolicy
import java.net.URI
import java.security.SecureRandom
import kotlin.math.log2

object DeviceSecurityInspector {

    fun runAudit(context: Context): DeviceAuditResult {
        val checks = mutableListOf<DeviceCheckItem>()

        // 1. Device Lock / Biometric Security
        val keyguardManager = try {
            context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        } catch (_: Throwable) {
            null
        }
        val isDeviceSecure = try {
            keyguardManager?.isDeviceSecure ?: false
        } catch (_: Throwable) {
            false
        }
        checks += DeviceCheckItem(
            id = "device_lock",
            titleAr = "قفل الشاشة والتشفير",
            titleEn = "Screen Lock & Credential Guard",
            detailAr = if (isDeviceSecure) "تم تفعيل قفل الشاشة الآمن (PIN/نمط/بصمة)." else "لم يتم تفعيل قفل شاشة آمن؛ يُنصح بتفعيله فوراً.",
            detailEn = if (isDeviceSecure) "Secure screen lock (PIN/Pattern/Biometric) is active." else "No secure lock screen detected; enable PIN or biometrics.",
            passed = isDeviceSecure,
            severityWeight = 25
        )

        // 2. USB Debugging (ADB) Check
        val adbEnabled = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        } catch (_: Throwable) {
            false
        }
        checks += DeviceCheckItem(
            id = "adb_check",
            titleAr = "تصحيح أخطاء USB (ADB)",
            titleEn = "USB Debugging (ADB)",
            detailAr = if (!adbEnabled) "تصحيح USB معطل — حماية ممتازة ضد الوصول الفيزيائي." else "تصحيح USB مفعّل حالياً؛ أوقفه عند عدم التطوير.",
            detailEn = if (!adbEnabled) "USB debugging is disabled, reducing physical attack surface." else "USB debugging is active; turn off when not developing.",
            passed = !adbEnabled,
            severityWeight = 15
        )

        // 3. Developer Options Check
        val devEnabled = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        } catch (_: Throwable) {
            false
        }
        checks += DeviceCheckItem(
            id = "dev_options",
            titleAr = "خيارات المطورين",
            titleEn = "Developer Options",
            detailAr = if (!devEnabled) "خيارات المطورين مغلقة." else "خيارات المطورين مفتوحة على الجهاز.",
            detailEn = if (!devEnabled) "Developer options are hidden/disabled." else "Developer options are currently enabled.",
            passed = !devEnabled,
            severityWeight = 10
        )

        // 4. Build Integrity (Release keys vs test-keys)
        val buildTags = try { Build.TAGS.orEmpty() } catch (_: Throwable) { "" }
        val releaseSigned = !buildTags.contains("test-keys", ignoreCase = true)
        checks += DeviceCheckItem(
            id = "build_tags",
            titleAr = "سلامة توقيع النظام",
            titleEn = "System Build Integrity",
            detailAr = if (releaseSigned) "النظام موقع بمفاتيح إصدار رسمية ($buildTags)." else "تم رصد مفاتيح اختبارية (test-keys) في بناء النظام.",
            detailEn = if (releaseSigned) "OS signed with release-keys ($buildTags)." else "System build uses test-keys; verify ROM integrity.",
            passed = releaseSigned,
            severityWeight = 20
        )

        // 5. Security Patch Level
        val patch = try { Build.VERSION.SECURITY_PATCH.orEmpty() } catch (_: Throwable) { "" }
        val patchRecent = patch >= "2024-01-01"
        checks += DeviceCheckItem(
            id = "security_patch",
            titleAr = "تحديث التصحيح الأمني",
            titleEn = "Android Security Patch",
            detailAr = "مستوى التصحيح الأمني الحالي: ${patch.ifBlank { "غير متوفر" }}",
            detailEn = "Current OS Security Patch level: ${patch.ifBlank { "Unavailable" }}",
            passed = patchRecent,
            severityWeight = 15
        )

        // 6. Cleartext Network Traffic Policy
        val cleartextAllowed = try {
            NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted
        } catch (_: Throwable) {
            true
        }
        checks += DeviceCheckItem(
            id = "tls_policy",
            titleAr = "سياسة التشفير HTTPS/TLS",
            titleEn = "App Cleartext Traffic Policy",
            detailAr = if (!cleartextAllowed) "حظر الاتصال غير المشفر HTTP مفعّل في هذا التطبيق." else "الاتصال النصي غير المشفر مسموح افتراضياً.",
            detailEn = if (!cleartextAllowed) "Cleartext HTTP traffic is blocked in app policy." else "Cleartext HTTP traffic is permitted by default policy.",
            passed = !cleartextAllowed,
            severityWeight = 10
        )

        // 7. Active Network Protection (VPN or Private DNS)
        val netInfo = LocalNetworkInspector.inspect(context)
        val netProtected = netInfo.vpnActive || netInfo.privateDnsActive
        checks += DeviceCheckItem(
            id = "net_guard",
            titleAr = "حماية DNS الخاص أو VPN",
            titleEn = "Private DNS / VPN Guard",
            detailAr = if (netProtected) "يوجد نفق VPN أو DNS مشفر (DoT) نشط." else "لا يوجد VPN أو Private DNS نشط حالياً.",
            detailEn = if (netProtected) "Active VPN tunnel or Private DNS (DoT) detected." else "Neither VPN nor Private DNS is currently active.",
            passed = netProtected,
            severityWeight = 5
        )

        // Self-app permissions audit (Play-policy compliant without QUERY_ALL_PACKAGES)
        val selfPerms = try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            }
            pkgInfo.requestedPermissions?.map { it.substringAfterLast('.') } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val totalWeight = checks.sumOf { it.severityWeight }
        val earnedWeight = checks.filter { it.passed }.sumOf { it.severityWeight }
        val score = if (totalWeight > 0) (earnedWeight * 100) / totalWeight else 100
        val riskLevel = when {
            score >= 85 -> RiskLevel.SAFE
            score >= 70 -> RiskLevel.LOW
            score >= 50 -> RiskLevel.MEDIUM
            score >= 30 -> RiskLevel.HIGH
            else -> RiskLevel.CRITICAL
        }

        return DeviceAuditResult(
            score = score,
            riskLevel = riskLevel,
            checks = checks,
            appPermissions = selfPerms
        )
    }
}

object UrlPhishingAnalyzer {

    private val suspiciousTlds = setOf(
        "xyz", "top", "gq", "tk", "ml", "cf", "ga", "click", "zip", "mov", "ru", "buzz", "work"
    )
    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "goo.gl", "rb.gy", "is.gd", "cutt.ly", "ow.ly"
    )
    private val spoofedBrands = listOf(
        "paypal", "google", "microsoft", "apple", "amazon", "facebook", "instagram", "whatsapp", "netflix", "binance", "bank"
    )

    fun analyze(rawInput: String): UrlAnalysisResult {
        val trimmed = rawInput.trim()
        val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val findings = mutableListOf<UrlFinding>()
        var penalty = 0

        val uri = try {
            URI(normalized)
        } catch (_: Exception) {
            null
        }

        val scheme = uri?.scheme?.lowercase().orEmpty()
        val host = uri?.host?.lowercase().orEmpty()
        val userInfo = uri?.userInfo
        val pathAndQuery = "${uri?.path.orEmpty()}?${uri?.query.orEmpty()}"

        if (scheme == "http") {
            penalty += 30
            findings += UrlFinding(
                "بروتوكول غير مشفر (HTTP) — البيانات مكشوفة أثناء النقل.",
                "Insecure HTTP scheme — traffic is unencrypted.",
                isRisk = true
            )
        } else if (scheme == "https") {
            findings += UrlFinding(
                "يستخدم بروتوكول HTTPS المشفر.",
                "Uses encrypted HTTPS transport.",
                isRisk = false
            )
        }

        if (host.isBlank()) {
            penalty += 40
            findings += UrlFinding(
                "تعذر استخراج اسم نطاق صالح من الرابط.",
                "Unable to parse a valid domain hostname.",
                isRisk = true
            )
        } else {
            // IP literal check
            val ipRegex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
            if (ipRegex.matches(host) || host.contains(":")) {
                penalty += 35
                findings += UrlFinding(
                    "الرابط يستخدم عنوان IP مباشر بدلاً من نطاق رسمي (مؤشر تصيد شائع).",
                    "URL uses a raw IP literal instead of a domain name (common phishing sign).",
                    isRisk = true
                )
            }

            // Punycode IDN homograph check
            if (host.contains("xn--")) {
                penalty += 30
                findings += UrlFinding(
                    "تم اكتشاف ترميز Punycode (xn--) الذي قد يُستخدم لانتحال أحرف النطاق.",
                    "Punycode (xn--) detected — potential IDN homograph spoofing.",
                    isRisk = true
                )
            }

            // Shortener check
            if (shorteners.any { host == it || host.endsWith(".$it") }) {
                penalty += 20
                findings += UrlFinding(
                    "رابط مختصر يخفي الوجهة الحقيقية؛ تحقق منه قبل الفتح.",
                    "URL shortener hides final destination; expand before trusting.",
                    isRisk = true
                )
            }

            // Suspicious TLD check
            val tld = host.substringAfterLast('.', "")
            if (tld in suspiciousTlds) {
                penalty += 20
                findings += UrlFinding(
                    "امتداد النطاق (.$tld) يُستخدم بكثرة في حملات التصيد.",
                    "High-risk TLD (.$tld) frequently abused in phishing kits.",
                    isRisk = true
                )
            }

            // Subdomain depth & brand spoofing
            val parts = host.split('.').filter { it.isNotBlank() }
            if (parts.size >= 4) {
                penalty += 15
                findings += UrlFinding(
                    "عدد كبير من النطاقات الفرعية (${parts.size}) لإخفاء النطاق الرئيسي.",
                    "Excessive subdomains (${parts.size}) masking the root domain.",
                    isRisk = true
                )
            }

            val rootDomain = if (parts.size >= 2) "${parts[parts.size - 2]}.${parts.last()}" else host
            val matchedBrand = spoofedBrands.firstOrNull { brand ->
                host.contains(brand) && !rootDomain.startsWith("$brand.")
            }
            if (matchedBrand != null) {
                penalty += 35
                findings += UrlFinding(
                    "اشتباه انتحال علامة تجارية ($matchedBrand) داخل النطاق الفرعي بينما النطاق الحقيقي هو $rootDomain.",
                    "Possible brand spoofing ('$matchedBrand') while root domain is $rootDomain.",
                    isRisk = true
                )
            }
        }

        if (!userInfo.isNullOrBlank() || normalized.contains("@")) {
            penalty += 30
            findings += UrlFinding(
                "يحتوي الرابط على رمز '@' الذي يُستعمل لتضليل المستخدم حول الوجهة الحقيقية.",
                "Contains '@' userinfo credential trick used to deceive users.",
                isRisk = true
            )
        }

        val lowerPath = pathAndQuery.lowercase()
        val lureKeywords = listOf("login", "verify", "update-account", "wallet", "free-gift", "otp", "password")
        val foundLures = lureKeywords.filter { lowerPath.contains(it) }
        if (foundLures.isNotEmpty() && penalty > 0) {
            penalty += 15
            findings += UrlFinding(
                "مسار الرابط يحتوي على كلمات استدراج حساسة: ${foundLures.joinToString(", ")}",
                "Suspicious credential lure keywords in path: ${foundLures.joinToString(", ")}",
                isRisk = true
            )
        }

        if (findings.none { it.isRisk }) {
            findings += UrlFinding(
                "لم يتم العثور على مؤشرات تصيد هيكلية في بنية الرابط.",
                "No structural phishing indicators detected in URL syntax.",
                isRisk = false
            )
        }

        val score = (100 - penalty).coerceIn(0, 100)
        val riskLevel = when {
            score >= 85 -> RiskLevel.SAFE
            score >= 70 -> RiskLevel.LOW
            score >= 45 -> RiskLevel.MEDIUM
            score >= 25 -> RiskLevel.HIGH
            else -> RiskLevel.CRITICAL
        }

        return UrlAnalysisResult(
            normalizedUrl = normalized,
            host = host.ifBlank { trimmed },
            score = score,
            riskLevel = riskLevel,
            findings = findings
        )
    }
}

object PasswordStrengthAuditor {

    private val commonWeak = setOf(
        "123456", "12345678", "password", "qwerty", "admin", "letmein",
        "welcome", "111111", "abc123", "iloveyou", "reddevil", "000000"
    )

    fun analyze(password: String): PasswordAnalysisResult {
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        var pool = 0
        if (hasLower) pool += 26
        if (hasUpper) pool += 26
        if (hasDigit) pool += 10
        if (hasSymbol) pool += 32

        val rawEntropy = if (password.isEmpty() || pool == 0) 0.0 else password.length * log2(pool.toDouble())
        val warningsAr = mutableListOf<String>()
        val warningsEn = mutableListOf<String>()
        var penalty = 0

        if (password.length < 12) {
            penalty += 25
            warningsAr += "الطول أقل من 12 حرفاً؛ يُفضل 14 حرفاً فأكثر."
            warningsEn += "Length under 12 characters; aim for 14+ characters."
        }
        if (password.lowercase() in commonWeak) {
            penalty += 60
            warningsAr += "كلمة مرور شائعة وموجودة في قوائم الاختراق المسربة!"
            warningsEn += "Common password found in breach dictionaries!"
        }
        if (Regex("(.)\\1{2,}").containsMatchIn(password)) {
            penalty += 15
            warningsAr += "تكرار متتالي لنفس الحرف يقلل العشوائية."
            warningsEn += "Repeated consecutive characters reduce randomness."
        }
        if (listOf("1234", "abcd", "qwer", "asdf").any { password.lowercase().contains(it) }) {
            penalty += 15
            warningsAr += "تسلسل لوحة مفاتيح أو أرقام متوقعة."
            warningsEn += "Predictable keyboard or numeric sequence detected."
        }
        if (!hasUpper || !hasLower || !hasDigit || !hasSymbol) {
            penalty += 10
            warningsAr += "اجمع بين أحرف كبيرة وصغيرة وأرقام ورموز لزيادة المقاومة."
            warningsEn += "Mix uppercase, lowercase, digits, and symbols."
        }

        val entropyBits = (rawEntropy - penalty / 2).toInt().coerceAtLeast(0)
        val score = ((entropyBits * 100) / 85 - penalty / 3).coerceIn(0, 100)

        val (crackAr, crackEn) = when {
            entropyBits < 28 -> "أقل من ثانية (ضعيفة جداً)" to "Instant (< 1 second)"
            entropyBits < 42 -> "دقائق إلى ساعات" to "Minutes to hours"
            entropyBits < 60 -> "أشهر إلى بضع سنوات" to "Months to a few years"
            entropyBits < 78 -> "مئات السنين" to "Centuries"
            else -> "ملايين السنين (ممتازة)" to "Millennia+ (Excellent)"
        }

        val riskLevel = when {
            score >= 85 -> RiskLevel.SAFE
            score >= 65 -> RiskLevel.LOW
            score >= 45 -> RiskLevel.MEDIUM
            score >= 25 -> RiskLevel.HIGH
            else -> RiskLevel.CRITICAL
        }

        return PasswordAnalysisResult(
            length = password.length,
            entropyBits = entropyBits,
            score = score,
            riskLevel = riskLevel,
            crackTimeAr = crackAr,
            crackTimeEn = crackEn,
            warningsAr = warningsAr,
            warningsEn = warningsEn,
            hasUpper = hasUpper,
            hasLower = hasLower,
            hasDigit = hasDigit,
            hasSymbol = hasSymbol
        )
    }

    fun generateStrongPassword(length: Int = 16): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "!@#\$%^&*_-+="
        val all = upper + lower + digits + symbols
        val rng = SecureRandom()
        val chars = mutableListOf(
            upper[rng.nextInt(upper.length)],
            lower[rng.nextInt(lower.length)],
            digits[rng.nextInt(digits.length)],
            symbols[rng.nextInt(symbols.length)]
        )
        repeat((length - 4).coerceAtLeast(4)) {
            chars += all[rng.nextInt(all.length)]
        }
        chars.shuffle(rng)
        return chars.joinToString("")
    }
}

object LocalNetworkInspector {

    fun inspect(context: Context): NetworkStatusInfo {
        return try {
            inspectInternal(context)
        } catch (_: Throwable) {
            disconnectedResult()
        }
    }

    private fun disconnectedResult() = NetworkStatusInfo(
        connected = false,
        transportTypeAr = "غير متصل",
        transportTypeEn = "Disconnected",
        vpnActive = false,
        privateDnsActive = false,
        privateDnsHost = null,
        dnsServers = emptyList(),
        localAddresses = emptyList(),
        downBandwidthMbps = 0,
        upBandwidthMbps = 0,
        validated = false,
        securityScore = 50,
        riskLevel = RiskLevel.MEDIUM
    )

    private fun inspectInternal(context: Context): NetworkStatusInfo {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = if (activeNetwork != null) cm.getNetworkCapabilities(activeNetwork) else null
        val linkProps = if (activeNetwork != null) cm.getLinkProperties(activeNetwork) else null

        if (activeNetwork == null || caps == null) {
            return disconnectedResult()
        }

        val (typeAr, typeEn) = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "نفق VPN مشفر" to "Encrypted VPN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "شبكة Wi-Fi محلية" to "Local Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "بيانات الجوال" to "Cellular Network"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "شبكة سلكية Ethernet" to "Ethernet"
            else -> "شبكة أخرى" to "Other Network"
        }

        val vpnActive = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val privateDnsActive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            linkProps?.isPrivateDnsActive == true
        } else {
            false
        }
        val privateDnsHost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            linkProps?.privateDnsServerName
        } else {
            null
        }

        val dnsServers = linkProps?.dnsServers?.mapNotNull { it.hostAddress }.orEmpty()
        val localAddresses = linkProps?.linkAddresses?.mapNotNull { it.address?.hostAddress }.orEmpty()
        val downMbps = (caps.linkDownstreamBandwidthKbps / 1000).coerceAtLeast(0)
        val upMbps = (caps.linkUpstreamBandwidthKbps / 1000).coerceAtLeast(0)

        var score = 60
        if (validated) score += 15
        if (privateDnsActive) score += 15
        if (vpnActive) score += 10
        val finalScore = score.coerceIn(0, 100)

        val riskLevel = when {
            finalScore >= 85 -> RiskLevel.SAFE
            finalScore >= 70 -> RiskLevel.LOW
            else -> RiskLevel.MEDIUM
        }

        return NetworkStatusInfo(
            connected = true,
            transportTypeAr = typeAr,
            transportTypeEn = typeEn,
            vpnActive = vpnActive,
            privateDnsActive = privateDnsActive,
            privateDnsHost = privateDnsHost,
            dnsServers = dnsServers,
            localAddresses = localAddresses,
            downBandwidthMbps = downMbps,
            upBandwidthMbps = upMbps,
            validated = validated,
            securityScore = finalScore,
            riskLevel = riskLevel
        )
    }
}
