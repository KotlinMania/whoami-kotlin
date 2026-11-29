// port-lint: source os/unix.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal enum class UnixPasswdField {
    User,
    Real,
}

internal fun osFromCStringBytes(bytes: ByteArray?): WhoamiRustResult<OsString> {
    if (bytes == null) {
        return RustResult.Err(errNullRecord())
    }
    var length = 0
    while (length < bytes.size && bytes[length] != 0.toByte()) {
        length += 1
    }
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(bytes.copyOf(length)))
}

internal fun osFromCStringGecosBytes(bytes: ByteArray?): WhoamiRustResult<OsString> {
    if (bytes == null) {
        return RustResult.Err(errNullRecord())
    }
    var length = 0
    while (length < bytes.size && bytes[length] != 0.toByte() && bytes[length] != ','.code.toByte()) {
        length += 1
    }
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(bytes.copyOf(length)))
}

internal fun distroXml(data: String): WhoamiRustResult<String> {
    var productName: String? = null
    var userVisibleVersion: String? = null

    val start = data.indexOf("<dict>")
    val end = data.indexOf("</dict>")
    if (start >= 0 && end > start + "<dict>".length) {
        var setProductName = false
        var setUserVisibleVersion = false
        val body = data.substring(start + "<dict>".length, end)
        for (rawLine in body.lines()) {
            val line = rawLine.trim()
            if (line.startsWith("<key>")) {
                val keyName = line.substring("<key>".length).removeSuffix("</key>")
                when (keyName) {
                    "ProductName" -> setProductName = true
                    "ProductUserVisibleVersion" -> setUserVisibleVersion = true
                    "ProductVersion" -> {
                        if (userVisibleVersion == null) {
                            setUserVisibleVersion = true
                        }
                    }
                }
            } else if (line.startsWith("<string>")) {
                val value = line.substring("<string>".length).removeSuffix("</string>")
                if (setProductName) {
                    productName = value
                    setProductName = false
                } else if (setUserVisibleVersion) {
                    userVisibleVersion = value
                    setUserVisibleVersion = false
                }
            }
        }
    }

    return if (productName != null) {
        if (userVisibleVersion != null) {
            RustResult.Ok("$productName $userVisibleVersion")
        } else {
            RustResult.Ok(productName)
        }
    } else if (userVisibleVersion != null) {
        RustResult.Ok("Mac OS (Unknown) $userVisibleVersion")
    } else {
        RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "Parsing failed"))
    }
}

internal fun parseOsReleaseDistro(program: ByteArray): WhoamiRustResult<String> {
    val distro = program.decodeToString()
    val parseErr = { WhoamiError.new(ErrorKind.InvalidData, "Parsing failed") }
    var fallback: String? = null

    for (line in distro.split('\n')) {
        val parts = line.split('=', limit = 2)
        val key = parts.firstOrNull() ?: return RustResult.Err(parseErr())
        when (key) {
            "PRETTY_NAME" -> {
                val rawVal = parts.getOrNull(1) ?: return RustResult.Err(parseErr())
                return RustResult.Ok(rawVal.trim('"'))
            }
            "NAME" -> {
                val rawVal = parts.getOrNull(1) ?: return RustResult.Err(parseErr())
                fallback = rawVal.trim('"')
            }
        }
    }

    return if (fallback != null) {
        RustResult.Ok(fallback)
    } else {
        RustResult.Err(parseErr())
    }
}

internal fun parseMachineInfoPrettyHostname(machineInfo: ByteArray): WhoamiRustResult<OsString> {
    val lines = splitBytes(machineInfo, '\n'.code.toByte())
    for (line in lines) {
        val eqPos = indexOfByte(line, '='.code.toByte())
        if (eqPos < 0) continue
        val key = line.copyOfRange(0, eqPos)
        if (!key.contentEquals("PRETTY_HOSTNAME".encodeToByteArray())) {
            continue
        }
        var rawValue = line.copyOfRange(eqPos + 1, line.size)
        if (rawValue.size >= 2 &&
            rawValue.first() == '"'.code.toByte() &&
            rawValue.last() == '"'.code.toByte()
        ) {
            rawValue = rawValue.copyOfRange(1, rawValue.size - 1)
        }
        val out = ByteArray(rawValue.size)
        var outLen = 0
        var idx = 0
        while (idx < rawValue.size) {
            val current = rawValue[idx]
            if (current == '\\'.code.toByte()) {
                idx += 1
                if (idx >= rawValue.size) {
                    return RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "parsing failed"))
                }
                val unescaped: Byte =
                    when (rawValue[idx].toInt().toChar()) {
                        '\\' -> '\\'.code.toByte()
                        't' -> '\t'.code.toByte()
                        'r' -> '\r'.code.toByte()
                        'n' -> '\n'.code.toByte()
                        '\'' -> '\''.code.toByte()
                        '"' -> '"'.code.toByte()
                        else -> {
                            return RustResult.Err(
                                WhoamiError.new(ErrorKind.InvalidData, "parsing failed"),
                            )
                        }
                    }
                out[outLen] = unescaped
                outLen += 1
            } else {
                out[outLen] = current
                outLen += 1
            }
            idx += 1
        }
        return RustResult.Ok(OsString.fromBytes(out.copyOf(outLen)))
    }
    return RustResult.Err(errMissingRecord())
}

internal fun parseIllumosNodename(nodename: ByteArray): WhoamiRustResult<OsString> {
    val newlinePos = indexOfByte(nodename, '\n'.code.toByte())
    val trimmed = if (newlinePos >= 0) nodename.copyOf(newlinePos) else nodename.copyOf()
    if (trimmed.isEmpty()) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(trimmed))
}

internal fun parseDesktopSession(desktopSession: String?): DesktopEnv {
    if (desktopSession == null) {
        return DesktopEnv.Unknown("Unknown")
    }
    return when {
        desktopSession.equals("AQUA", ignoreCase = true) -> DesktopEnv.Aqua
        desktopSession.equals("GNOME", ignoreCase = true) -> DesktopEnv.Gnome
        desktopSession.equals("LXDE", ignoreCase = true) -> DesktopEnv.Lxde
        desktopSession.equals("OPENBOX", ignoreCase = true) -> DesktopEnv.Openbox
        desktopSession.equals("I3", ignoreCase = true) -> DesktopEnv.I3
        desktopSession.equals("UBUNTU", ignoreCase = true) -> DesktopEnv.Ubuntu
        desktopSession.equals("PLASMA5", ignoreCase = true) -> DesktopEnv.Kde
        else -> DesktopEnv.Unknown(desktopSession)
    }
}

internal fun parseUnameArch(archStr: String): Arch =
    when (archStr) {
        "aarch64", "arm64", "aarch64_be", "armv8b", "armv8l" -> Arch.Arm64
        "armv5" -> Arch.ArmV5
        "armv6", "arm" -> Arch.ArmV6
        "armv7" -> Arch.ArmV7
        "i386" -> Arch.I386
        "i586" -> Arch.I586
        "i686", "i686-AT386" -> Arch.I686
        "mips" -> Arch.Mips
        "mipsel" -> Arch.MipsEl
        "mips64" -> Arch.Mips64
        "mips64el" -> Arch.Mips64El
        "powerpc", "ppc", "ppcle" -> Arch.PowerPc
        "powerpc64", "ppc64", "ppc64le" -> Arch.PowerPc64
        "powerpc64le" -> Arch.PowerPc64Le
        "riscv32" -> Arch.Riscv32
        "riscv64" -> Arch.Riscv64
        "s390x" -> Arch.S390x
        "sparc" -> Arch.Sparc
        "sparc64" -> Arch.Sparc64
        "x86_64", "amd64" -> Arch.X64
        else -> Arch.Unknown(archStr)
    }

private fun indexOfByte(
    bytes: ByteArray,
    needle: Byte,
): Int {
    for (index in bytes.indices) {
        if (bytes[index] == needle) return index
    }
    return -1
}

private fun splitBytes(
    bytes: ByteArray,
    delimiter: Byte,
): List<ByteArray> {
    val segments = ArrayList<ByteArray>()
    var start = 0
    for (index in bytes.indices) {
        if (bytes[index] == delimiter) {
            segments.add(bytes.copyOfRange(start, index))
            start = index + 1
        }
    }
    segments.add(bytes.copyOfRange(start, bytes.size))
    return segments
}

internal interface UnixSystemAccess {
    val targetPlatform: Platform
    val isMacOs: Boolean
    val isIllumos: Boolean

    fun readEnvVar(name: String): WhoamiRustResult<String>

    fun readEnvVarOs(name: String): OsString?

    fun readPasswdField(field: UnixPasswdField): WhoamiRustResult<OsString>

    fun readHostname(): WhoamiRustResult<String>

    fun readUnameMachine(): WhoamiRustResult<String>

    fun readMacComputerName(): WhoamiRustResult<OsString>

    fun readFileBytes(path: String): WhoamiRustResult<ByteArray>
}

/**
 * Unix / macOS / BSD / Linux / illumos / Hurd operating system target implementation.
 */
internal class UnixOs(
    private val sys: UnixSystemAccess,
) : Target {
    override fun langs(): WhoamiRustResult<String> = unixLang(sys::readEnvVar)

    override fun realname(): WhoamiRustResult<OsString> = sys.readPasswdField(UnixPasswdField.Real)

    override fun username(): WhoamiRustResult<OsString> = sys.readPasswdField(UnixPasswdField.User)

    override fun devicename(): WhoamiRustResult<OsString> =
        if (sys.isMacOs) {
            sys.readMacComputerName().andThen { name ->
                if (name.isEmpty()) {
                    RustResult.Err(errEmptyRecord())
                } else {
                    RustResult.Ok(name)
                }
            }
        } else if (sys.isIllumos) {
            sys.readFileBytes("/etc/nodename").andThen(::parseIllumosNodename)
        } else {
            sys.readFileBytes("/etc/machine-info").andThen(::parseMachineInfoPrettyHostname)
        }

    override fun hostname(): WhoamiRustResult<String> = sys.readHostname()

    override fun distro(): WhoamiRustResult<String> =
        if (sys.isMacOs) {
            val serverPlist = sys.readFileBytes("/System/Library/CoreServices/ServerVersion.plist")
            if (serverPlist is RustResult.Ok) {
                distroXml(serverPlist.value.decodeToString())
            } else {
                val systemPlist = sys.readFileBytes("/System/Library/CoreServices/SystemVersion.plist")
                if (systemPlist is RustResult.Ok) {
                    distroXml(systemPlist.value.decodeToString())
                } else {
                    RustResult.Err(errMissingRecord())
                }
            }
        } else {
            sys.readFileBytes("/etc/os-release").andThen(::parseOsReleaseDistro)
        }

    override fun desktopEnv(): DesktopEnv =
        if (sys.isMacOs) {
            parseDesktopSession("Aqua")
        } else {
            parseDesktopSession(sys.readEnvVarOs("DESKTOP_SESSION")?.toStringLossy())
        }

    override fun platform(): Platform = sys.targetPlatform

    override fun arch(): WhoamiRustResult<Arch> = sys.readUnameMachine().map(::parseUnameArch)
}
