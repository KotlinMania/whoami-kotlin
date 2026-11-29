// port-lint: source os/wasi.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * WASI target implementation.
 */
internal class WasiOs(
    private val readEnvVar: (String) -> WhoamiRustResult<String>,
    private val readEnvVarOs: (String) -> OsString? = { name ->
        when (val res = readEnvVar(name)) {
            is RustResult.Ok -> OsString.from(res.value)
            is RustResult.Err -> null
        }
    },
    private val readWasiteUser: () -> WhoamiRustResult<String> = {
        readEnvVar("USER").orElse { readEnvVar("LOGNAME") }
    },
    private val readWasiteName: () -> WhoamiRustResult<String> = {
        readEnvVar("PRETTY_HOSTNAME").orElse { readEnvVar("HOSTNAME") }
    },
    private val readWasiteHostname: () -> WhoamiRustResult<String> = {
        readEnvVar("HOSTNAME").orElse { readEnvVar("HOST") }
    },
    private val pointerWidthBits: Int = 32,
) : Target {
    override fun langs(): WhoamiRustResult<String> = unixLang(readEnvVar)

    override fun realname(): WhoamiRustResult<OsString> {
        val resolved = readWasiteUser().unwrapOrElse { "Anonymous" }
        return RustResult.Ok(OsString.from(resolved))
    }

    override fun username(): WhoamiRustResult<OsString> {
        val resolved = readWasiteUser().unwrapOrElse { "anonymous" }
        return RustResult.Ok(OsString.from(resolved))
    }

    override fun devicename(): WhoamiRustResult<OsString> {
        val resolved = readWasiteName().unwrapOrElse { "Unknown" }
        return RustResult.Ok(OsString.from(resolved))
    }

    override fun hostname(): WhoamiRustResult<String> =
        RustResult.Ok(readWasiteHostname().unwrapOrElse { "localhost" })

    override fun distro(): WhoamiRustResult<String> = RustResult.Ok("Unknown WASI")

    override fun desktopEnv(): DesktopEnv {
        val desktopSession = readEnvVarOs("DESKTOP_SESSION")
        return if (desktopSession != null) {
            DesktopEnv.Unknown(desktopSession.toStringLossy())
        } else {
            DesktopEnv.Unknown("Unknown WASI")
        }
    }

    override fun platform(): Platform = Platform.Unknown("WASI")

    override fun arch(): WhoamiRustResult<Arch> =
        RustResult.Ok(if (pointerWidthBits == 64) Arch.Wasm64 else Arch.Wasm32)
}
