package com.example.data

import android.util.Base64

class SandboxedTerminalEngine {

    private var currentDir = "/home/reddevil"

    private val virtualFiles = mapOf(
        "/home/reddevil/README.txt" to
            "RED DEVIL SANDBOX LAB v2.4 (Authorized Virtual Environment)\n" +
            "Target host in lab subnet: 10.10.0.5 (corp-lab.internal)\n" +
            "Try: ls, cd /var/log, cat auth.log, nmap 10.10.0.5, grep RD /var/log/auth.log",
        "/home/reddevil/secret.b64" to "UkR7bDFudXhfYjRzZTY0X2QzbjFkM2QhfQ==",
        "/etc/lab_banner" to
            "=== AUTHORIZED ETHICAL PENTEST SANDBOX ===\n" +
            "All scans are isolated to virtual lab memory. Never scan external networks without written authorization.",
        "/var/log/auth.log" to
            "Nov 27 01:12:04 lab sshd[1021]: Accepted publickey for secops from 10.10.0.2 port 51234\n" +
            "Nov 27 01:14:22 lab sshd[1044]: Failed password for invalid user admin from 192.0.2.99 port 44120\n" +
            "Nov 27 01:14:25 lab sshd[1044]: Failed password for invalid user root from 192.0.2.99 port 44121\n" +
            "Nov 27 01:15:01 lab auditd[812]: Note: Forensics Token -> RD{l0g_hunt3r_f0r3ns1cs}\n" +
            "Nov 27 01:16:40 lab firewall[300]: Blocked brute-force IP 192.0.2.99 via fail2ban",
        "/opt/vault/robots.txt" to
            "User-agent: *\n" +
            "Disallow: /backup-config/\n" +
            "# Lab Note: RD{w3b_r0b0ts_r3c0n}",
        "/opt/vault/app_audit.py" to
            "# Vulnerable snippet for educational review:\n" +
            "import sqlite3\n" +
            "def find_user(conn, name):\n" +
            "    # Always use parameterized queries instead of f-strings!\n" +
            "    return conn.execute('SELECT id, role FROM users WHERE name = ?', (name,)).fetchall()\n" +
            "# Flag: RD{p4r4m_qu3ry_sh13ld}"
    )

    private val virtualDirs = mapOf(
        "/home/reddevil" to listOf("README.txt", "secret.b64"),
        "/etc" to listOf("lab_banner"),
        "/var/log" to listOf("auth.log"),
        "/opt/vault" to listOf("robots.txt", "app_audit.py"),
        "/" to listOf("etc", "home", "opt", "var")
    )

    fun execute(rawCommand: String): List<TerminalLine> {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return emptyList()

        val parts = cmd.split(Regex("\\s+"))
        val base = parts.first().lowercase()
        val args = parts.drop(1)

        val output = mutableListOf<TerminalLine>()
        output += TerminalLine("$currentDir $ $cmd", isCommand = true)

        when (base) {
            "help" -> {
                output += TerminalLine(
                    "Available sandbox commands:\n" +
                        "  help              Show this help\n" +
                        "  pwd | ls [dir]    Inspect sandbox directory\n" +
                        "  cd <dir>          Change virtual directory (/var/log, /opt/vault, /etc, ~)\n" +
                        "  cat <file>        Read sandbox file\n" +
                        "  grep <pat> <file> Search pattern in file\n" +
                        "  base64 -d <file>  Decode base64 file\n" +
                        "  whoami | id       Current sandbox identity\n" +
                        "  uname -a          Virtual kernel details\n" +
                        "  ifconfig | ip     Inspect sandbox interface (10.10.0.2/24)\n" +
                        "  nmap <target>     Authorized port simulation (10.10.0.5)\n" +
                        "  ping <host>       Simulated ICMP check (10.10.0.5)\n" +
                        "  clear             Clear terminal output",
                    isHighlight = true
                )
            }
            "pwd" -> output += TerminalLine(currentDir)
            "whoami" -> output += TerminalLine("reddevil-student")
            "id" -> output += TerminalLine("uid=1000(reddevil-student) gid=1000(cyber-lab) groups=1000(cyber-lab)")
            "uname" -> output += TerminalLine("Linux reddevil-sandbox 6.8.0-ethical-lab #1 SMP x86_64 GNU/Linux")
            "ifconfig", "ip" -> {
                output += TerminalLine(
                    "eth0: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500\n" +
                        "      inet 10.10.0.2  netmask 255.255.255.0  broadcast 10.10.0.255\n" +
                        "      status: ISOLATED SANDBOX INTERFACE"
                )
            }
            "ls" -> {
                val target = resolvePath(args.firstOrNull() ?: currentDir)
                val entries = virtualDirs[target]
                if (entries != null) {
                    output += TerminalLine(entries.joinToString("   "), isHighlight = true)
                } else {
                    output += TerminalLine("ls: cannot access '$target': No such directory in sandbox", isError = true)
                }
            }
            "cd" -> {
                val targetArg = args.firstOrNull() ?: "/home/reddevil"
                val target = resolvePath(targetArg)
                if (virtualDirs.containsKey(target)) {
                    currentDir = target
                } else {
                    output += TerminalLine("cd: $targetArg: No such directory in sandbox", isError = true)
                }
            }
            "cat" -> {
                val fileArg = args.firstOrNull()
                if (fileArg == null) {
                    output += TerminalLine("Usage: cat <filename>", isError = true)
                } else {
                    val path = resolvePath(fileArg)
                    val content = virtualFiles[path]
                    if (content != null) {
                        output += TerminalLine(content)
                    } else {
                        output += TerminalLine("cat: $fileArg: No such file in sandbox", isError = true)
                    }
                }
            }
            "grep" -> {
                if (args.size < 2) {
                    output += TerminalLine("Usage: grep <pattern> <file>", isError = true)
                } else {
                    val pattern = args[0]
                    val path = resolvePath(args[1])
                    val content = virtualFiles[path]
                    if (content == null) {
                        output += TerminalLine("grep: ${args[1]}: No such file", isError = true)
                    } else {
                        val matches = content.lines().filter { it.contains(pattern, ignoreCase = true) }
                        if (matches.isEmpty()) {
                            output += TerminalLine("(no matches)")
                        } else {
                            matches.forEach { output += TerminalLine(it, isHighlight = true) }
                        }
                    }
                }
            }
            "base64" -> {
                val fileArg = args.lastOrNull()
                if (fileArg == null || !args.contains("-d")) {
                    output += TerminalLine("Usage: base64 -d <file>", isError = true)
                } else {
                    val path = resolvePath(fileArg)
                    val content = virtualFiles[path]?.trim()
                    if (content == null) {
                        output += TerminalLine("base64: $fileArg: No such file", isError = true)
                    } else {
                        val decoded = try {
                            String(Base64.decode(content, Base64.DEFAULT), Charsets.UTF_8)
                        } catch (_: Exception) {
                            "Invalid base64 input"
                        }
                        output += TerminalLine(decoded, isHighlight = true)
                    }
                }
            }
            "ping" -> {
                val host = args.firstOrNull() ?: "10.10.0.5"
                if (host == "10.10.0.5" || host == "corp-lab.internal" || host == "127.0.0.1") {
                    output += TerminalLine(
                        "PING $host (10.10.0.5): 56 data bytes\n" +
                            "64 bytes from 10.10.0.5: icmp_seq=0 ttl=64 time=0.42 ms\n" +
                            "64 bytes from 10.10.0.5: icmp_seq=1 ttl=64 time=0.39 ms\n" +
                            "--- $host sandbox ping statistics --- 2 packets transmitted, 2 received, 0% loss"
                    )
                } else {
                    output += TerminalLine(
                        "Sandbox Policy: Outbound network probing is restricted to authorized lab host 10.10.0.5.",
                        isError = true
                    )
                }
            }
            "nmap" -> {
                val target = args.firstOrNull { !it.startsWith("-") } ?: ""
                if (target == "10.10.0.5" || target == "corp-lab.internal") {
                    output += TerminalLine(
                        "Starting Authorized Sandbox Port Scan against $target...\n" +
                            "PORT     STATE SERVICE VERSION\n" +
                            "22/tcp   open  ssh     OpenSSH 9.6 (key-only auth)\n" +
                            "80/tcp   open  http    nginx 1.24 (check /opt/vault/robots.txt)\n" +
                            "443/tcp  open  https   TLS 1.3 hardened\n" +
                            "Lab Recon Flag: RD{nm4p_p0rt_d1sc0v3ry}",
                        isHighlight = true
                    )
                } else {
                    output += TerminalLine(
                        "Blocked: Nmap simulator only permits authorized lab target '10.10.0.5' or 'corp-lab.internal'.",
                        isError = true
                    )
                }
            }
            else -> {
                output += TerminalLine("Command '$base' not available in sandbox. Type 'help'.", isError = true)
            }
        }
        return output
    }

    private fun resolvePath(raw: String): String {
        return when {
            raw == "~" -> "/home/reddevil"
            raw.startsWith("~/") -> "/home/reddevil/${raw.removePrefix("~/")}"
            raw == ".." -> currentDir.substringBeforeLast('/').ifBlank { "/" }
            raw.startsWith("/") -> raw.trimEnd('/').ifBlank { "/" }
            else -> if (currentDir == "/") "/$raw" else "$currentDir/$raw"
        }
    }
}
