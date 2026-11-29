// port-lint: source os/daku.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Daku WebAssembly target implementation.
 */
internal class DakuOs(
    private val pointerWidthBits: Int = 32,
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
        when (pointerWidthBits) {
            64 -> RustResult.Ok(Arch.Wasm64)
            32 -> RustResult.Ok(Arch.Wasm32)
            else ->
                RustResult.Err(
                    WhoamiError.new(
                        ErrorKind.Other,
                        "Unexpected pointer width for target platform",
                    ),
                )
        }
}
