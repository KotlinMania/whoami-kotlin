// port-lint: source os/redox.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.rustlang.alloc.borrow.Cow
import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Row in the Redox `/etc/passwd` file.
 */
internal class RedoxPasswd(
    private val row: Cow<String, String>,
) {
    constructor(line: String) : this(Cow.Borrowed(line))

    private fun text(): String = row.deref { it }

    fun column(number: Int): String? {
        if (number < 0) return null
        val columns = text().split(';')
        return columns.getOrNull(number)
    }

    fun username(): String? = column(0)

    fun uid(): ULong? = column(1)?.toULongOrNull()

    fun gid(): ULong? = column(2)?.toULongOrNull()

    fun fullname(): String? = column(3)

    fun intoOwned(): RedoxPasswd = RedoxPasswd(Cow.Owned(row.intoOwned { it }))
}

internal class RedoxUname(
    private val content: Cow<String, String>,
) {
    constructor(raw: String) : this(Cow.Owned(raw))

    private fun text(): String = content.deref { it }

    fun row(number: Int): String? {
        if (number < 0) return null
        val lines = text().lines()
        return lines.getOrNull(number)?.takeIf { number < lines.size && (it.isNotEmpty() || text().isNotEmpty()) }
    }

    fun machineArch(): Arch? {
        val archRow = row(4)?.takeIf { it.isNotEmpty() } ?: return null
        return Arch.Unknown(archRow)
    }
}

internal fun toRedoxIoError(errno: Int): WhoamiError = WhoamiError.fromRawOsError(errno)

internal fun parseRedoxPasswdRecord(
    passwdFile: String,
    effectiveUid: ULong,
    effectiveGid: ULong,
): WhoamiRustResult<RedoxPasswd> {
    for (line in passwdFile.lines()) {
        val passwd = RedoxPasswd(line)
        if (passwd.uid() == effectiveUid && passwd.gid() == effectiveGid) {
            return RustResult.Ok(passwd.intoOwned())
        }
    }
    return RustResult.Err(errMissingRecord())
}

internal fun parseRedoxDistro(releaseFile: String): WhoamiRustResult<String> {
    for (kv in releaseFile.lines()) {
        if (kv.startsWith("PRETTY_NAME=\"") && kv.endsWith("\"") && kv.length >= "PRETTY_NAME=\"\"".length) {
            return RustResult.Ok(kv.substring("PRETTY_NAME=\"".length, kv.length - 1))
        }
    }
    return RustResult.Err(errMissingRecord())
}

/**
 * Redox operating system target implementation.
 */
internal class RedoxOs(
    private val readEnvVar: (String) -> WhoamiRustResult<String>,
    private val readTextFile: (String) -> WhoamiRustResult<String>,
    private val readEffectiveUid: () -> WhoamiRustResult<ULong>,
    private val readEffectiveGid: () -> WhoamiRustResult<ULong>,
) : Target {
    private fun passwd(): WhoamiRustResult<RedoxPasswd> =
        readEffectiveUid().andThen { uid ->
            readEffectiveGid().andThen { gid ->
                readTextFile("/etc/passwd").andThen { file ->
                    parseRedoxPasswdRecord(file, uid, gid)
                }
            }
        }

    private fun uname(): WhoamiRustResult<RedoxUname> =
        readTextFile("sys:uname").map { RedoxUname(it) }

    private fun redoxHostname(): WhoamiRustResult<String> =
        readTextFile("/etc/hostname").map { content ->
            content.lines().firstOrNull().orEmpty()
        }

    override fun langs(): WhoamiRustResult<String> = unixLang(readEnvVar)

    override fun realname(): WhoamiRustResult<OsString> =
        passwd().map { record -> OsString.from(record.fullname().orEmpty()) }

    override fun username(): WhoamiRustResult<OsString> =
        passwd().map { record -> OsString.from(record.username().orEmpty()) }

    override fun devicename(): WhoamiRustResult<OsString> =
        redoxHostname().map(OsString::from)

    override fun hostname(): WhoamiRustResult<String> = redoxHostname()

    override fun distro(): WhoamiRustResult<String> =
        readTextFile("/etc/os-release").andThen(::parseRedoxDistro)

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Orbital

    override fun platform(): Platform = Platform.Redox

    override fun arch(): WhoamiRustResult<Arch> =
        uname().andThen { info ->
            val machine = info.machineArch()
            if (machine != null) {
                RustResult.Ok(machine)
            } else {
                RustResult.Err(errMissingRecord())
            }
        }
}
