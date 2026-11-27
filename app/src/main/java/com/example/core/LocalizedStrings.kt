package com.example.core

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLanguage

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.AR }

object AppStrings {
    fun pick(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.AR) ar else en

    fun appTitle(lang: AppLanguage) = pick(lang, "الشيطان الأحمر AI", "RED DEVIL AI")
    fun appSubtitle(lang: AppLanguage) = pick(
        lang,
        "منظومة الأمن السيبراني والذكاء الاصطناعي الأخلاقي",
        "Ethical Cybersecurity & AI Command Center"
    )

    // Bottom Navigation Tabs
    fun navHome(lang: AppLanguage) = pick(lang, "الرئيسية", "Home")
    fun navAi(lang: AppLanguage) = pick(lang, "الذكاء AI", "Devil AI")
    fun navTools(lang: AppLanguage) = pick(lang, "الأمن", "Security")
    fun navLab(lang: AppLanguage) = pick(lang, "المختبر", "Lab")
    fun navAcademy(lang: AppLanguage) = pick(lang, "المكتبة", "Library")

    // Auth Screen
    fun authHeadline(lang: AppLanguage) = pick(lang, "الشيطان الأحمر AI", "RED DEVIL AI")
    fun authTagline(lang: AppLanguage) = pick(
        lang,
        "تعلّم الدفاع السيبراني، اختبر أمان هاتفك، وتدرّب في مختبر الاختراق الأخلاقي المعزول مع مساعد الذكاء الاصطناعي.",
        "Learn ethical cybersecurity, audit device safety, and train in a sandboxed CTF & Linux lab powered by Gemini AI."
    )
    fun authSignInGoogle(lang: AppLanguage) = pick(lang, "تسجيل الدخول بحساب Google", "Sign in with Google")
    fun authPolicyNote(lang: AppLanguage) = pick(
        lang,
        "بيئة تعليمية ودفاعية مستقلة ومصرح بها فقط. لا توجد أي أدوات اختراق غير مصرح بها.",
        "Authorized defensive & educational environment only. Zero unauthorized exploitation tools."
    )
    fun authProviderNote(lang: AppLanguage) = pick(
        lang,
        "المصادقة السحابية مفعّلة عبر Google Sign-In لحفظ رسائلك وتقدمك بأمان.",
        "Cloud sync is secured via Google Sign-In to protect your messages and lab progress."
    )

    // Dashboard
    fun welcomeAgent(lang: AppLanguage, name: String) = pick(lang, "مرحباً، $name", "Welcome, $name")
    fun hackerDashboard(lang: AppLanguage) = pick(lang, "لوحة تحكم الهاكر الأخلاقي", "Ethical Hacker Command")
    fun xpLabel(lang: AppLanguage) = pick(lang, "نقاط الخبرة", "XP")
    fun lessonsLabel(lang: AppLanguage) = pick(lang, "الدروس", "Lessons")
    fun flagsLabel(lang: AppLanguage) = pick(lang, "الأعلام", "Flags")
    fun scansLabel(lang: AppLanguage) = pick(lang, "الفحوصات", "Scans")
    fun quickModules(lang: AppLanguage) = pick(lang, "الوحدات الأساسية", "Core Modules")
    fun recentReports(lang: AppLanguage) = pick(lang, "أحدث التقارير الأمنية", "Recent Security Reports")
    fun noReportsYet(lang: AppLanguage) = pick(
        lang,
        "لم تُجرَ فحوصات بعد. جرّب فحص أمان الهاتف أو تحليل الروابط!",
        "No security reports yet. Run a Device Audit or Link Scan to log your first report!"
    )

    // Module Cards
    fun modAiTitle(lang: AppLanguage) = pick(lang, "مساعد الشيطان الأحمر AI", "Red Devil AI Mentor")
    fun modAiDesc(lang: AppLanguage) = pick(lang, "شرح الأدوات، تحليل الأكواد، وحماية الهواتف", "Code review, cyber Q&A & defense")
    fun modDeviceTitle(lang: AppLanguage) = pick(lang, "فحص أمان الهاتف", "Device Security Audit")
    fun modDeviceDesc(lang: AppLanguage) = pick(lang, "فحص النظام والأذونات والتشفير", "OS patch, lock, ADB & VPN posture")
    fun modUrlTitle(lang: AppLanguage) = pick(lang, "تحليل الروابط والتصيد", "Link & Phishing Check")
    fun modUrlDesc(lang: AppLanguage) = pick(lang, "كشف الروابط المشبوهة والتضليل", "Detect spoofed domains & risks")
    fun modPassTitle(lang: AppLanguage) = pick(lang, "فحص كلمات المرور", "Password Strength Lab")
    fun modPassDesc(lang: AppLanguage) = pick(lang, "حساب الإنتروبيا وتوليد كلمات قوية", "Entropy check & secure generator")
    fun modNetTitle(lang: AppLanguage) = pick(lang, "تحليل الشبكة المحلية", "Authorized Network Check")
    fun modNetDesc(lang: AppLanguage) = pick(lang, "فحص DNS وVPN وحالة الاتصال", "Inspect active interface, DNS & VPN")
    fun modLabTitle(lang: AppLanguage) = pick(lang, "مختبر الاختراق الأخلاقي", "Sandboxed Hacker Lab")
    fun modLabDesc(lang: AppLanguage) = pick(lang, "طرفية Linux افتراضية وتحديات CTF", "Virtual Linux terminal & CTF flags")
    fun modLibTitle(lang: AppLanguage) = pick(lang, "مكتبة تعليم الهكر", "Cyber Academy Library")
    fun modLibDesc(lang: AppLanguage) = pick(lang, "9 مسارات شاملة بالعربية والإنجليزية", "9 bilingual cybersecurity tracks")

    // AI Assistant
    fun aiHeaderSub(lang: AppLanguage) = pick(lang, "مستشار الأمن السيبراني والبرمجة الآمنة", "Ethical Cyber & Secure Code Mentor")
    fun aiInputHint(lang: AppLanguage) = pick(
        lang,
        "اسأل عن الأمن السيبراني أو الصق كوداً لتحليله...",
        "Ask about cybersecurity, Linux, or paste code to audit..."
    )
    fun send(lang: AppLanguage) = pick(lang, "إرسال", "Send")
    fun clearChat(lang: AppLanguage) = pick(lang, "مسح المحادثة", "Clear Chat")

    // Security Tools
    fun tabDevice(lang: AppLanguage) = pick(lang, "الهاتف", "Device")
    fun tabUrl(lang: AppLanguage) = pick(lang, "الروابط", "Links")
    fun tabPassword(lang: AppLanguage) = pick(lang, "كلمات المرور", "Passwords")
    fun tabNetwork(lang: AppLanguage) = pick(lang, "الشبكة", "Network")
    fun tabDrills(lang: AppLanguage) = pick(lang, "التصيد والروبوتات", "Phishing & Bots")
    fun tabReports(lang: AppLanguage) = pick(lang, "التقارير", "Reports")

    // Lab
    fun labTerminalTab(lang: AppLanguage) = pick(lang, "الطرفية الافتراضية", "Virtual Terminal")
    fun labCtfTab(lang: AppLanguage) = pick(lang, "تحديات CTF", "CTF Challenges")
    fun labGuideTab(lang: AppLanguage) = pick(lang, "منهجية آمنة", "Safe Methodology")

    // Profile
    fun profileTitle(lang: AppLanguage) = pick(lang, "الملف الشخصي والإعدادات", "Profile & Settings")
    fun languageSetting(lang: AppLanguage) = pick(lang, "لغة التطبيق", "App Language")
    fun notificationsSetting(lang: AppLanguage) = pick(lang, "تنبيهات الأمان", "Security Notifications")
    fun signOut(lang: AppLanguage) = pick(lang, "تسجيل الخروج", "Sign Out")
    fun saveReport(lang: AppLanguage) = pick(lang, "حفظ التقرير في السحابة", "Save Report to Cloud")
    fun askAiButton(lang: AppLanguage) = pick(lang, "اسأل الشيطان الأحمر AI", "Ask Red Devil AI")
}
