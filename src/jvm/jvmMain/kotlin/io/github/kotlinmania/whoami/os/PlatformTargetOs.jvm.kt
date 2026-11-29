package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import java.io.File
import java.net.InetAddress
import java.util.Locale
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private object JvmUnixAccess : UnixSystemAccess {
    private val osNameLower: String
        get() = System.getProperty("os.name", "").lowercase(Locale.ROOT)

    override val isMacOs: Boolean
        get() = "mac" in osNameLower || "darwin" in osNameLower

    override val isIllumos: Boolean
        get() = "sunos" in osNameLower || "illumos" in osNameLower

    override val targetPlatform: Platform
        get() =
            when {
                isMacOs -> Platform.MacOS
                "linux" in osNameLower -> Platform.Linux
                "freebsd" in osNameLower ||
                    "openbsd" in osNameLower ||
                    "netbsd" in osNameLower ||
                    "dragonfly" in osNameLower -> Platform.Bsd
                isIllumos -> Platform.Illumos
                "hurd" in osNameLower -> Platform.Hurd
                else -> Platform.Unknown(System.getProperty("os.name", "Unknown"))
            }

    override fun readEnvVar(name: String): WhoamiRustResult<String> {
        val raw = System.getenv(name)
        return if (raw != null) {
            RustResult.Ok(raw)
        } else {
            RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable not found"))
        }
    }

    override fun readEnvVarOs(name: String): OsString? = System.getenv(name)?.let(OsString::from)

    override fun readPasswdField(field: UnixPasswdField): WhoamiRustResult<OsString> {
        val user =
            System.getProperty("user.name")?.takeIf { it.isNotEmpty() }
                ?: System.getenv("USER")?.takeIf { it.isNotEmpty() }
                ?: System.getenv("LOGNAME")?.takeIf { it.isNotEmpty() }
                ?: return RustResult.Err(errMissingRecord())
        if (field == UnixPasswdField.User) {
            return RustResult.Ok(OsString.from(user))
        }
        val passwdFile = File("/etc/passwd")
        if (passwdFile.isFile && passwdFile.canRead()) {
            val prefix = "$user:"
            for (line in passwdFile.readLines()) {
                if (line.startsWith(prefix)) {
                    val cols = line.split(':')
                    val gecos = cols.getOrNull(4).orEmpty()
                    val fullName = gecos.substringBefore(',')
                    if (fullName.isNotEmpty()) {
                        return RustResult.Ok(OsString.from(fullName))
                    }
                }
            }
        }
        return RustResult.Ok(OsString.from(user))
    }

    override fun readHostname(): WhoamiRustResult<String> {
        val envHost = System.getenv("HOSTNAME")?.takeIf { it.isNotEmpty() }
        if (envHost != null) {
            return RustResult.Ok(envHost)
        }
        val hostFile = File("/etc/hostname")
        if (hostFile.isFile && hostFile.canRead()) {
            val line =
                hostFile
                    .readLines()
                    .firstOrNull()
                    ?.trim()
                    .orEmpty()
            if (line.isNotEmpty()) {
                return RustResult.Ok(line)
            }
        }
        val resolved = runCatchingHostName()
        return if (resolved != null && resolved.isNotEmpty()) {
            RustResult.Ok(resolved)
        } else {
            RustResult.Err(errMissingRecord())
        }
    }

    override fun readUnameMachine(): WhoamiRustResult<String> {
        val rawArch = System.getProperty("os.arch", "").trim()
        return if (rawArch.isNotEmpty()) {
            RustResult.Ok(rawArch)
        } else {
            RustResult.Err(errMissingRecord())
        }
    }

    override fun readMacComputerName(): WhoamiRustResult<OsString> =
        readHostname().map(OsString::from)

    override fun readFileBytes(path: String): WhoamiRustResult<ByteArray> {
        val file = File(path)
        if (!file.isFile || !file.canRead()) {
            return RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "File not found: $path"))
        }
        return RustResult.Ok(file.readBytes())
    }
}

private class JvmUnixTarget : Target {
    private val delegate = UnixOs(JvmUnixAccess)

    override fun langs(): WhoamiRustResult<String> {
        val envResult = delegate.langs()
        if (envResult is RustResult.Ok) {
            return envResult
        }
        val tag = Locale.getDefault().toLanguageTag().takeIf { it.isNotEmpty() && it != "und" }
        return if (tag != null) {
            RustResult.Ok(tag)
        } else {
            envResult
        }
    }

    override fun realname(): WhoamiRustResult<OsString> = delegate.realname()

    override fun username(): WhoamiRustResult<OsString> = delegate.username()

    override fun devicename(): WhoamiRustResult<OsString> = delegate.devicename()

    override fun hostname(): WhoamiRustResult<String> = delegate.hostname()

    override fun distro(): WhoamiRustResult<String> = delegate.distro()

    override fun desktopEnv(): DesktopEnv = delegate.desktopEnv()

    override fun platform(): Platform = delegate.platform()

    override fun arch(): WhoamiRustResult<Arch> = delegate.arch()
}

private object JvmWindowsTarget : Target {
    override fun langs(): WhoamiRustResult<String> {
        val tag = Locale.getDefault().toLanguageTag().takeIf { it.isNotEmpty() && it != "und" } ?: "en-US"
        return RustResult.Ok(tag)
    }

    override fun realname(): WhoamiRustResult<OsString> = username()

    override fun username(): WhoamiRustResult<OsString> {
        val user =
            System.getProperty("user.name")?.takeIf { it.isNotEmpty() }
                ?: System.getenv("USERNAME")?.takeIf { it.isNotEmpty() }
                ?: return RustResult.Err(errMissingRecord())
        return RustResult.Ok(OsString.from(user))
    }

    override fun devicename(): WhoamiRustResult<OsString> {
        val comp =
            System.getenv("COMPUTERNAME")?.takeIf { it.isNotEmpty() }
                ?: runCatchingHostName()
                ?: return RustResult.Err(errMissingRecord())
        return RustResult.Ok(OsString.from(comp))
    }

    override fun hostname(): WhoamiRustResult<String> {
        val host =
            runCatchingHostName()
                ?: System.getenv("COMPUTERNAME")?.takeIf { it.isNotEmpty() }
                ?: return RustResult.Err(errMissingRecord())
        return RustResult.Ok(host)
    }

    override fun distro(): WhoamiRustResult<String> {
        val name = System.getProperty("os.name", "Windows").trim()
        val version = System.getProperty("os.version", "").trim()
        return RustResult.Ok(if (version.isNotEmpty()) "$name ($version)" else name)
    }

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Windows

    override fun platform(): Platform = Platform.Windows

    override fun arch(): WhoamiRustResult<Arch> {
        val rawArch = System.getProperty("os.arch", "").trim()
        return if (rawArch.isNotEmpty()) {
            RustResult.Ok(parseUnameArch(rawArch))
        } else {
            RustResult.Err(errMissingRecord())
        }
    }

    override fun account(): WhoamiRustResult<OsString> {
        val domain = System.getenv("USERDNSDOMAIN")?.takeIf { it.isNotEmpty() }
        return username().map { userOs ->
            if (domain != null) {
                OsString.from("${userOs.toStringLossy()}@$domain")
            } else {
                userOs
            }
        }
    }
}

private fun runCatchingHostName(): String? {
    val address = InetAddress.getLocalHost()
    return address.hostName?.takeIf { it.isNotEmpty() }
}

internal actual fun platformTargetOs(): Target {
    val osName = System.getProperty("os.name", "").lowercase(Locale.ROOT)
    return if ("win" in osName) {
        JvmWindowsTarget
    } else {
        JvmUnixTarget()
    }
}
