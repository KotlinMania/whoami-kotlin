// port-lint: source os/target.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal class TargetOs(
    private val hostKind: Int = 0,
    private val pointerWidthBits: Int = 64,
) : Target {
    override fun langs(): WhoamiRustResult<String> = RustResult.Ok("en/US")

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Unknown"))

    override fun hostname(): WhoamiRustResult<String> = RustResult.Ok("localhost")

    override fun distro(): WhoamiRustResult<String> = RustResult.Ok("Unknown ${platform()}")

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Unknown("Unknown")

    override fun platform(): Platform =
        when (hostKind) {
            1 -> Platform.Windows
            2 -> Platform.MacOS
            3 -> Platform.Unknown("iOS")
            4 -> Platform.Unknown("tvOS")
            5 -> Platform.Unknown("watchOS")
            6 -> Platform.Android
            7 -> Platform.Linux
            8 -> Platform.Bsd
            9 -> Platform.Illumos
            11 -> Platform.Unknown("WASI")
            else -> Platform.Unknown("Unknown")
        }

    override fun arch(): WhoamiRustResult<Arch> =
        when (pointerWidthBits) {
            64 -> RustResult.Ok(Arch.Wasm64)
            32 -> RustResult.Ok(Arch.Wasm32)
            else ->
                RustResult.Err(
                    WhoamiError.new(ErrorKind.Other, "Unexpected pointer width for target platform"),
                )
        }
}
