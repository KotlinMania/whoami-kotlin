// port-lint: source os/daku.rs
package io.github.kotlinmania.whoami.os.daku

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.os.Target
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal class DakuOs(
    private val isWasm64: Boolean = false,
) : Target {
    override fun langs(): WhoamiRustResult<String> = RustResult.Ok("en/US")

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Unknown"))

    override fun hostname(): WhoamiRustResult<String> = RustResult.Ok("localhost")

    override fun distro(): WhoamiRustResult<String> = RustResult.Ok("Emulated")

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Unknown("Unknown Daku")

    override fun platform(): Platform = Platform.Unknown("Daku")

    override fun arch(): WhoamiRustResult<Arch> =
        RustResult.Ok(if (isWasm64) Arch.Wasm64 else Arch.Wasm32)
}

internal fun Os.langs(): WhoamiRustResult<String> = DakuOs().langs()

internal fun Os.realname(): WhoamiRustResult<OsString> = DakuOs().realname()

internal fun Os.username(): WhoamiRustResult<OsString> = DakuOs().username()

internal fun Os.devicename(): WhoamiRustResult<OsString> = DakuOs().devicename()

internal fun Os.hostname(): WhoamiRustResult<String> = DakuOs().hostname()

internal fun Os.distro(): WhoamiRustResult<String> = DakuOs().distro()

internal fun Os.desktopEnv(): DesktopEnv = DakuOs().desktopEnv()

internal fun Os.platform(): Platform = DakuOs().platform()

internal fun Os.arch(): WhoamiRustResult<Arch> = DakuOs().arch()
