package com.example.data

object AcademyContent {

    val lessons: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "lesson_ethical_hacking",
            categoryAr = "الأساسيات",
            categoryEn = "Foundations",
            titleAr = "القرصنة الأخلاقية وقواعد التفويض",
            titleEn = "Ethical Hacking & Authorization Rules",
            summaryAr = "الفرق بين الباحث الأمني المصرح له والمهاجم، وأهمية الإطار القانوني.",
            summaryEn = "Understanding white-hat authorization, scope boundaries, and responsible disclosure.",
            bodyAr = "القرصنة الأخلاقية تعني فحص الأنظمة والشبكات بموافقة خطية مسبقة من المالك لاكتشاف نقاط الضعف قبل استغلالها.\n\n• التفويض المكتوب (Scope) يحدد الأهداف المسموحة بدقة.\n• مبدأ أقل امتياز (Least Privilege) وحفظ سرية البيانات.\n• كتابة تقارير إصلاح عملية للمطورين.",
            bodyEn = "Ethical hacking evaluates system resilience with explicit written permission from the asset owner.\n\n• Always define Rules of Engagement (RoE) and authorized IP/domain scope.\n• Respect user privacy and minimize data exposure.\n• Deliver actionable remediation steps to engineering teams.",
            safeExample = "# Always document scope before starting an audit:\nSCOPE_HOST=\"10.10.0.5\"  # Authorized lab VM only\nAUTH_TICKET=\"SEC-2026-041\"",
            quizQuestionAr = "ما الشرط الأساسي قبل إجراء أي اختبار اختراق؟",
            quizQuestionEn = "What is mandatory before conducting any penetration test?",
            quizOptionsAr = listOf("الحصول على تفويض مكتوب ونطاق محدد", "استخدام اتصال سريع فقط", "إخفاء الهوية بدون إذن"),
            quizOptionsEn = listOf("Written authorization & defined scope", "High-speed internet only", "Anonymous scanning without permission"),
            correctOptionIndex = 0,
            xpReward = 100L
        ),
        AcademyLesson(
            id = "lesson_cybersecurity",
            categoryAr = "الدفاع",
            categoryEn = "Defense",
            titleAr = "مبادئ الأمن السيبراني (CIA Triad)",
            titleEn = "Cybersecurity & The CIA Triad",
            summaryAr = "السرية والسلامة والتوافر وكيف تحمي البيانات والتطبيقات الحديثة.",
            summaryEn = "Confidentiality, Integrity, Availability, and Zero-Trust defense architecture.",
            bodyAr = "يرتكز الأمن السيبراني على ثلاث ركائز:\n1. السرية (Confidentiality): منع الوصول غير المصرح به عبر التشفير والمصادقة.\n2. السلامة (Integrity): ضمان عدم تعديل البيانات عبر التوقيع الرقمي والتجزئة.\n3. التوافر (Availability): استمرارية الخدمة ومقاومة الأعطال.",
            bodyEn = "Modern defense stands on three core pillars:\n1. Confidentiality: Encryption in transit (TLS 1.3) and strict access control.\n2. Integrity: Cryptographic hashes, signatures, and schema validation.\n3. Availability: Redundancy, rate-limiting, and resilient failover.",
            safeExample = "// Enforce Zero-Trust server rules:\nallow read, write: if request.auth != null && request.auth.uid == userId;",
            quizQuestionAr = "أي ركيزة تعني حماية البيانات من التعديل غير المصرح به؟",
            quizQuestionEn = "Which pillar ensures data has not been tampered with?",
            quizOptionsAr = listOf("السلامة (Integrity)", "التوافر (Availability)", "التشويش"),
            quizOptionsEn = listOf("Integrity", "Availability", "Obfuscation"),
            correctOptionIndex = 0,
            xpReward = 100L
        ),
        AcademyLesson(
            id = "lesson_network_sec",
            categoryAr = "الشبكات",
            categoryEn = "Networking",
            titleAr = "أمن الشبكات والجدران النارية",
            titleEn = "Network Security, DNS & Firewalls",
            summaryAr = "تحليل المنافذ والخدمات، DNS المشفر (DoT/DoH)، وتجزئة الشبكات.",
            summaryEn = "Understanding ports, stateful firewalls, Private DNS (DoT), and network segmentation.",
            bodyAr = "تعتمد حماية الشبكات على تقليل المنافذ المكشوفة وفصل الشبكات الحساسة:\n• استخدم TLS 1.3 وPrivate DNS لمنع التنصت على استعلامات النطاقات.\n• الجدار الناري يطبق سياسة الرفض الافتراضي (Default Deny) للمنافذ غير اللازمة.\n• VPN يشفر حركة البيانات على شبكات Wi-Fi العامة.",
            bodyEn = "Network defense relies on minimizing exposed services and encrypting traffic:\n• Use Private DNS (DNS-over-TLS) to prevent DNS spoofing.\n• Configure firewalls with default-deny inbound policies.\n• Use encrypted VPN tunnels when connecting over untrusted Wi-Fi.",
            safeExample = "# Example UFW defensive firewall policy:\nufw default deny incoming\nufw allow 443/tcp\nufw enable",
            quizQuestionAr = "ما الفائدة الرئيسية من تفعيل DNS الخاص (DoT)؟",
            quizQuestionEn = "What is the main benefit of Private DNS (DNS-over-TLS)?",
            quizOptionsAr = listOf("تشفير استعلامات أسماء النطاقات ومنع التلاعب بها", "زيادة سطوع الشاشة", "تعطيل جدار الحماية"),
            quizOptionsEn = listOf("Encrypts DNS lookups and prevents tampering", "Increases screen brightness", "Disables firewall rules"),
            correctOptionIndex = 0,
            xpReward = 110L
        ),
        AcademyLesson(
            id = "lesson_pentesting",
            categoryAr = "الاختبار",
            categoryEn = "Pentesting",
            titleAr = "منهجية اختبار الاختراق الأخلاقي",
            titleEn = "Authorized Penetration Testing Lifecycle",
            summaryAr = "المراحل الخمس الآمنة: التخطيط، الاستطلاع، تقييم الثغرات، التحقق الآمن، والتقرير.",
            summaryEn = "The 5 safe phases: Scoping, Recon, Vulnerability Analysis, Controlled Validation, and Reporting.",
            bodyAr = "اختبار الاختراق المحترف لا يعتمد على العشوائية:\n1. تحديد النطاق والتوقيع على التفويض.\n2. جمع المعلومات السطحي (Passive Recon) عن النطاقات المصرح بها.\n3. تحليل الثغرات والتحقق غير التخريبي.\n4. توثيق المخاطر وإغلاق الثغرات مع فريق التطوير.",
            bodyEn = "Professional pentesting follows a repeatable, non-destructive workflow:\n1. Scoping & Authorization.\n2. Passive & Active Reconnaissance within scope.\n3. Vulnerability Analysis & Safe Proof-of-Concept.\n4. Prioritized Remediation Report.",
            safeExample = "# Safe TLS & Header check on authorized target:\ncurl -I https://corp-lab.internal",
            quizQuestionAr = "ما الهدف النهائي لتقرير اختبار الاختراق الأخلاقي؟",
            quizQuestionEn = "What is the ultimate goal of an ethical pentest report?",
            quizOptionsAr = listOf("مساعدة المطورين على إصلاح الثغرات بأمان", "نشر البيانات الخاصة", "تعطيل الخادم"),
            quizOptionsEn = listOf("Help engineering teams remediate flaws safely", "Leak private records", "Take systems offline"),
            correctOptionIndex = 0,
            xpReward = 120L
        ),
        AcademyLesson(
            id = "lesson_linux",
            categoryAr = "الأنظمة",
            categoryEn = "Linux",
            titleAr = "أساسيات Linux للمدافعين الأمنيين",
            titleEn = "Linux Essentials for Cyber Defenders",
            summaryAr = "إدارة الصلاحيات، قراءة السجلات في /var/log، وفحص العمليات الجارية.",
            summaryEn = "File permissions (chmod), inspecting /var/log/auth.log, and auditing active processes.",
            bodyAr = "أغلب خوادم السحابة تعمل بنظام Linux، لذا إتقانه ضرورة أمنية:\n• مراقبة محاولات الدخول الفاشلة في /var/log/auth.log.\n• ضبط صلاحيات الملفات الحساسة عبر chmod 600.\n• البحث السريع في السجلات عبر grep و awk.",
            bodyEn = "Most cloud workloads run on Linux, making CLI fluency essential for defense:\n• Audit failed login attempts in /var/log/auth.log.\n• Lock down private keys and configs with chmod 600.\n• Hunt anomalies cleanly with grep and journalctl.",
            safeExample = "chmod 600 ~/.ssh/id_ed25519\ngrep \"Failed password\" /var/log/auth.log | tail -n 10",
            quizQuestionAr = "ما الصلاحية الآمنة لمفتاح SSH الخاص (قراءة وكتابة للمالك فقط)؟",
            quizQuestionEn = "Which permission grants read/write access to the owner only?",
            quizOptionsAr = listOf("chmod 600", "chmod 777", "chmod 444"),
            quizOptionsEn = listOf("chmod 600", "chmod 777", "chmod 444"),
            correctOptionIndex = 0,
            xpReward = 120L
        ),
        AcademyLesson(
            id = "lesson_python",
            categoryAr = "البرمجة",
            categoryEn = "Python",
            titleAr = "بايثون لأتمتة الأمن السيبراني",
            titleEn = "Python for Security Automation",
            summaryAr = "كتابة سكربتات دفاعية لتحليل السجلات والتحقق من التجزئة Hash.",
            summaryEn = "Writing clean Python scripts for SHA-256 integrity checks and log parsing.",
            bodyAr = "تُستخدم بايثون بقوة في مراكز العمليات الأمنية (SOC) لأتمتة الفحص:\n• حساب بصمة الملفات SHA-256 لكشف التعديل.\n• تحليل سجلات JSON واستخراج عناوين IP المشبوهة.\n• تجنب eval() أو تمرير مدخلات المستخدم لأوامر النظام shell=True.",
            bodyEn = "Python powers SOC automation and secure tooling:\n• Compute SHA-256 digests with hashlib to verify file integrity.\n• Parse structured audit logs safely.\n• Avoid dangerous sinks like eval() or subprocess(..., shell=True).",
            safeExample = "import hashlib\ndef sha256_file(path: str) -> str:\n    with open(path, 'rb') as f:\n        return hashlib.file_digest(f, 'sha256').hexdigest()",
            quizQuestionAr = "أي دالة يجب تجنبها مع مدخلات المستخدم غير الموثوقة في Python؟",
            quizQuestionEn = "Which pattern must be avoided with untrusted user input in Python?",
            quizOptionsAr = listOf("eval() و shell=True", "hashlib.sha256()", "json.loads()"),
            quizOptionsEn = listOf("eval() and shell=True", "hashlib.sha256()", "json.loads()"),
            correctOptionIndex = 0,
            xpReward = 130L
        ),
        AcademyLesson(
            id = "lesson_web_sec",
            categoryAr = "الويب",
            categoryEn = "Web Security",
            titleAr = "أمن الويب وثغرات OWASP",
            titleEn = "Web Application Security (OWASP)",
            summaryAr = "الحماية من حقن SQL، وهجمات XSS، وضعف التحكم بالصلاحيات.",
            summaryEn = "Preventing SQL Injection, Cross-Site Scripting (XSS), and Broken Access Control.",
            bodyAr = "أشهر مخاطر تطبيقات الويب وواجهات API وكيفية إغلاقها:\n• حقن SQL: الحل هو الاستعلامات المُعامَلة (Parameterized Queries).\n• XSS: ترميز المخرجات وتطبيق سياسة CSP.\n• كسر الصلاحيات (IDOR): التحقق من ملكية المستخدم في الخادم دائماً.",
            bodyEn = "Mitigating top web vulnerabilities:\n• SQL Injection: Always use parameterized/prepared statements.\n• XSS: Context-aware output encoding and strict Content-Security-Policy.\n• Broken Access Control: Enforce server-side authorization on every object ID.",
            safeExample = "# Safe parameterized SQL query:\ncursor.execute(\"SELECT id, email FROM users WHERE id = ?\", (user_id,))",
            quizQuestionAr = "ما الطريقة القياسية لمنع ثغرة SQL Injection؟",
            quizQuestionEn = "What is the standard defense against SQL Injection?",
            quizOptionsAr = listOf("الاستعلامات المُعامَلة (Parameterized Queries)", "إخفاء اسم الجدول فقط", "تعطيل HTTPS"),
            quizOptionsEn = listOf("Parameterized / Prepared Queries", "Renaming tables only", "Disabling HTTPS"),
            correctOptionIndex = 0,
            xpReward = 130L
        ),
        AcademyLesson(
            id = "lesson_malware",
            categoryAr = "الوقاية",
            categoryEn = "Malware Defense",
            titleAr = "التوعية بالبرامج الضارة والروبوتات",
            titleEn = "Malware & Security Bot Awareness",
            summaryAr = "كيف تتنكر البرمجيات الخبيثة والتصيد وكيف تكتشفها دون تشغيلها.",
            summaryEn = "Recognizing trojans, phishing lures, malicious permissions, and automated bot patterns.",
            bodyAr = "لحماية هاتفك وحساباتك:\n• لا تثبت تطبيقات APK من مصادر مجهولة.\n• راقب الأذونات الحساسة غير المبررة مثل إمكانية الوصول (Accessibility) أو قراءة الرسائل.\n• تعرّف على أساليب التصيد العاطفي والعاجل (Urgency Lures).",
            bodyEn = "Protecting endpoints from malware and automated social-engineering bots:\n• Install apps only from verified stores with Play Protect enabled.\n• Audit excessive permission requests (Accessibility, SMS, Device Admin).\n• Spot urgent account-suspension phishing lures.",
            safeExample = "# Defensive Android checklist:\n1. Verify Play Protect status\n2. Enable 2FA hardware/app keys\n3. Never share OTP codes",
            quizQuestionAr = "ما أول مؤشر خطر في تطبيق مشبوه على الهاتف؟",
            quizQuestionEn = "What is a major red flag in a suspicious mobile app?",
            quizOptionsAr = listOf("طلب أذونات خطيرة لا تناسب وظيفته", "استخدام الوضع الليلي", "دعم اللغة العربية"),
            quizOptionsEn = listOf("Requesting dangerous permissions unrelated to its purpose", "Supporting dark mode", "Small download size"),
            correctOptionIndex = 0,
            xpReward = 110L
        ),
        AcademyLesson(
            id = "lesson_forensics",
            categoryAr = "التحقيق",
            categoryEn = "Forensics",
            titleAr = "الطب الشرعي الرقمي وحفظ الأدلة",
            titleEn = "Digital Forensics & Chain of Custody",
            summaryAr = "جمع السجلات، التحقق من سلسلة الحفظ، وتحليل الحوادث الأمنية.",
            summaryEn = "Evidence preservation, SHA-256 hashing, timeline reconstruction, and incident response.",
            bodyAr = "عند وقوع حادث أمني، يركز المحقق الرقمي على:\n• عدم تعديل الدليل الأصلي (العمل على نسخة مأخوذة ببصمة SHA-256).\n• بناء خط زمني (Timeline) من سجلات النظام والشبكة.\n• عزل الجهاز المصاب قبل جمع الذاكرة والسجلات.",
            bodyEn = "During incident response, digital forensics practitioners focus on:\n• Preserving original evidence via bit-level copies and SHA-256 hashes.\n• Reconstructing an attack timeline across system and firewall logs.\n• Documenting a strict Chain of Custody.",
            safeExample = "# Verify evidence integrity before and after copy:\nsha256sum evidence_image.raw > evidence.sha256\nsha256sum -c evidence.sha256",
            quizQuestionAr = "لماذا نُنشئ بصمة SHA-256 للدليل الرقمي قبل تحليله؟",
            quizQuestionEn = "Why do investigators compute a SHA-256 hash of digital evidence?",
            quizOptionsAr = listOf("لإثبات عدم تغيير الدليل والحفاظ على سلامته", "لتقليص حجم الملف", "لحذف السجلات القديمة"),
            quizOptionsEn = listOf("To prove evidence integrity and detect any alteration", "To compress the file", "To erase system logs"),
            correctOptionIndex = 0,
            xpReward = 140L
        )
    )

    val ctfChallenges: List<CtfChallenge> = listOf(
        CtfChallenge(
            id = "ctf_base64_vault",
            category = "Crypto",
            difficultyAr = "سهل",
            difficultyEn = "Easy",
            titleAr = "فك تشفير الخزنة (Base64)",
            titleEn = "Decode the Secret Vault",
            promptAr = "افتح الطرفية الافتراضية ونفّذ: base64 -d ~/secret.b64 لاستخراج العلم.",
            promptEn = "Open the Virtual Terminal and run: base64 -d ~/secret.b64 to reveal the flag.",
            hintAr = "استخدم الأمر ls ثم base64 -d secret.b64 داخل الطرفية.",
            hintEn = "Use 'ls' then 'base64 -d secret.b64' inside the sandbox terminal.",
            expectedFlag = "RD{l1nux_b4s64_d3n1d3d!}", // wait let's match SandboxedTerminalEngine exact base64!
            xpReward = 150L
        ).let {
            // UkR7bDFudXhfYjRzZTY0X2QzbjFkM2QhfQ== decodes to RD{l1nux_b4se64_d3n1d3d!}
            it.copy(expectedFlag = "RD{l1nux_b4se64_d3n1d3d!}")
        },
        CtfChallenge(
            id = "ctf_log_hunter",
            category = "Forensics",
            difficultyAr = "متوسط",
            difficultyEn = "Medium",
            titleAr = "صيد المتسلل في السجلات",
            titleEn = "Auth Log Forensics Hunt",
            promptAr = "انتقل إلى /var/log وابحث عن رمز التحقيق داخل auth.log باستخدام grep أو cat.",
            promptEn = "Navigate to /var/log and search auth.log with grep or cat to locate the forensics token.",
            hintAr = "جرّب الأمر: grep RD /var/log/auth.log",
            hintEn = "Try running: grep RD /var/log/auth.log",
            expectedFlag = "RD{l0g_hunt3r_f0r3ns1cs}",
            xpReward = 200L
        ),
        CtfChallenge(
            id = "ctf_nmap_recon",
            category = "Network",
            difficultyAr = "سهل",
            difficultyEn = "Easy",
            titleAr = "استطلاع الخادم المصرح به",
            titleEn = "Authorized Lab Port Scan",
            promptAr = "نفّذ فحص منافذ محاكي على الهدف المصرح به 10.10.0.5 عبر أمر nmap في الطرفية.",
            promptEn = "Run the simulated port scanner against authorized lab host 10.10.0.5 using nmap.",
            hintAr = "الأمر: nmap 10.10.0.5",
            hintEn = "Command: nmap 10.10.0.5",
            expectedFlag = "RD{nm4p_p0rt_d1sc0v3ry}",
            xpReward = 150L
        ),
        CtfChallenge(
            id = "ctf_robots_recon",
            category = "Web",
            difficultyAr = "متوسط",
            difficultyEn = "Medium",
            titleAr = "كشف المسار المخفي في robots.txt",
            titleEn = "Web Robots.txt Recon",
            promptAr = "افحص الملف /opt/vault/robots.txt داخل الطرفية لاستخراج العلم.",
            promptEn = "Inspect /opt/vault/robots.txt inside the sandbox terminal to find the flag.",
            hintAr = "الأمر: cat /opt/vault/robots.txt",
            hintEn = "Command: cat /opt/vault/robots.txt",
            expectedFlag = "RD{w3b_r0b0ts_r3c0n}",
            xpReward = 180L
        ),
        CtfChallenge(
            id = "ctf_secure_python",
            category = "Code Audit",
            difficultyAr = "متقدم",
            difficultyEn = "Hard",
            titleAr = "مراجعة كود بايثون الآمن",
            titleEn = "Python Parameterized Query Audit",
            promptAr = "اقرأ /opt/vault/app_audit.py في الطرفية وتحقق من قاعدة الدفاع ضد SQL Injection.",
            promptEn = "Read /opt/vault/app_audit.py in the sandbox terminal to recover the SQL defense flag.",
            hintAr = "الأمر: cat /opt/vault/app_audit.py",
            hintEn = "Command: cat /opt/vault/app_audit.py",
            expectedFlag = "RD{p4r4m_qu3ry_sh13ld}",
            xpReward = 220L
        )
    )

    val phishingDrills: List<PhishingDrillItem> = listOf(
        PhishingDrillItem(
            id = "drill_1",
            senderOrHeader = "security@paypa1-verify-account.xyz",
            previewAr = "عاجل! تم تعليق حسابك. اضغط هنا خلال 15 دقيقة لإدخال كلمة المرور ورمز OTP.",
            previewEn = "URGENT! Your account is suspended. Click within 15 minutes to enter password and OTP.",
            isThreat = true,
            explanationAr = "تصيد واضح: استبدال حرف l برقم 1 (paypa1)، نطاق .xyz مشبوه، وضغط نفسي عاجل لطلب كلمة المرور وOTP.",
            explanationEn = "Phishing: Typosquatting 'paypa1', risky .xyz TLD, urgent panic pressure, and harvesting OTP/password."
        ),
        PhishingDrillItem(
            id = "drill_2",
            senderOrHeader = "no-reply@accounts.google.com (App Alert)",
            previewAr = "تم تسجيل دخول جديد على جهازك. راجع النشاط من داخل تطبيق الإعدادات الرسمي لجهازك.",
            previewEn = "New sign-in detected. Review activity directly inside your device's official Security Settings.",
            isThreat = false,
            explanationAr = "إشعار أمان شرعي: يطلب منك مراجعة النشاط من إعدادات جهازك الرسمية بدون روابط مشبوهة أو طلب كلمة سر.",
            explanationEn = "Legitimate advisory: directs you to official device settings without suspicious links or credential requests."
        ),
        PhishingDrillItem(
            id = "drill_3",
            senderOrHeader = "Automated Bot: @CryptoSupport_Helpdesk99",
            previewAr = "مرحباً! أنا روبوت الدعم الفني، أرسل لي عبارة الاسترداد (12 كلمة) لإصلاح محفظتك فوراً.",
            previewEn = "Hi! I am the automated support bot. Send your 12-word recovery seed phrase to unlock your wallet.",
            isThreat = true,
            explanationAr = "روبوت احتيالي (Scam Bot): الدعم الحقيقي لا يطلب عبارة الاسترداد السرية أو المفاتيح الخاصة أبداً.",
            explanationEn = "Malicious Scam Bot: Legitimate support never asks for private seed phrases or secret keys."
        ),
        PhishingDrillItem(
            id = "drill_4",
            senderOrHeader = "http://198.51.100.42/bank-login?redirect=true",
            previewAr = "رابط لتحديث بيانات البطاقة المصرفية عبر عنوان IP مباشر بدون HTTPS.",
            previewEn = "Link asking to update banking card info via a raw HTTP IP address.",
            isThreat = true,
            explanationAr = "خطر عالٍ: البنوك لا تستخدم روابط HTTP غير مشفرة أو عناوين IP مباشرة.",
            explanationEn = "High Risk: Financial institutions never use unencrypted HTTP or raw IP addresses for login."
        )
    )
}
