// port-lint: source os/wasi.rs
package io.github.kotlinmania.whoami.os.wasi

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.os.Target
import io.github.kotlinmania.whoami.os.unixLang
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal class WasiOs(
    private val readEnvVar: (String) -> WhoamiRustResult<String> = { name ->
        RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable $name not present"))
    },
    private val isWasm64: Boolean = false,
) : Target {
    override fun langs(): WhoamiRustResult<String> = unixLang(readEnvVar)

    override fun realname(): WhoamiRustResult<OsString> =
        RustResult.Ok(OsString.from(readEnvVar("USER").unwrapOr("Anonymous")))

    override fun username(): WhoamiRustResult<OsString> =
        RustResult.Ok(OsString.from(readEnvVar("USER").unwrapOr("anonymous")))

    override fun devicename(): WhoamiRustResult<OsString> =
        RustResult.Ok(OsString.from(readEnvVar("NAME").unwrapOr("Unknown")))

    override fun hostname(): WhoamiRustResult<String> =
        RustResult.Ok(readEnvVar("HOSTNAME").unwrapOr("localhost"))

    override fun distro(): WhoamiRustResult<String> = RustResult.Ok("Unknown WASI")

    override fun desktopEnv(): DesktopEnv =
        when (val ds = readEnvVar("DESKTOP_SESSION")) {
            is RustResult.Ok -> DesktopEnv.Unknown(ds.value)
            is RustResult.Err -> DesktopEnv.Unknown("Unknown WASI")
        }

    override fun platform(): Platform = Platform.Unknown("WASI")

    override fun arch(): WhoamiRustResult<Arch> =
        RustResult.Ok(if (isWasm64) Arch.Wasm64 else Arch.Wasm32)
}

internal fun Os.langs(): WhoamiRustResult<String> = WasiOs().langs()

internal fun Os.realname(): WhoamiRustResult<OsString> = WasiOs().realname()

internal fun Os.username(): WhoamiRustResult<OsString> = WasiOs().username()

internal fun Os.devicename(): WhoamiRustResult<OsString> = WasiOs().devicename()

internal fun Os.hostname(): WhoamiRustResult<String> = WasiOs().hostname()

internal fun Os.distro(): WhoamiRustResult<String> = WasiOs().distro()

internal fun Os.desktopEnv(): DesktopEnv = WasiOs().desktopEnv()

internal fun Os.platform(): Platform = WasiOs().platform()

internal fun Os.arch(): WhoamiRustResult<Arch> = WasiOs().arch()
