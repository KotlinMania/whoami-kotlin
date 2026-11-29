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

/**
 * Fallback target implementation for platforms without dedicated OS bindings.
 */
internal class FallbackOs(
    private val targetOsName: String = "unknown",
    private val pointerWidthBits: Int = 64,
    private val dakuEnabled: Boolean = false,
) : Target {
    override fun langs(): WhoamiRustResult<String> = RustResult.Ok("en/US")

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Unknown"))

    override fun hostname(): WhoamiRustResult<String> = RustResult.Ok("localhost")

    override fun distro(): WhoamiRustResult<String> = RustResult.Ok("Unknown ${platform()}")

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Unknown("Unknown")

    override fun platform(): Platform =
        if (dakuEnabled) {
            Platform.Unknown("Daku")
        } else {
            when (targetOsName) {
                "wasi" -> Platform.Unknown("WASI")
                "windows" -> Platform.Windows
                "macos" -> Platform.MacOS
                "redox" -> Platform.Redox
                "linux" -> Platform.Linux
                "android" -> Platform.Android
                "tvos" -> Platform.Unknown("tvOS")
                "watchos" -> Platform.Unknown("watchOS")
                "ios" -> Platform.Unknown("iOS")
                "fuchsia" -> Platform.Fuchsia
                "illumos" -> Platform.Illumos
                "dragonfly", "freebsd", "netbsd", "openbsd" -> Platform.Bsd
                "haiku" -> Platform.Unknown("Haiku")
                "vxworks" -> Platform.Unknown("VxWorks")
                "nto" -> Platform.Unknown("QNX Neutrino")
                "horizon" -> Platform.Nintendo
                "vita" -> Platform.PlayStation
                "hurd" -> Platform.Hurd
                "aix" -> Platform.Unknown("AIX OS")
                "espidf" -> Platform.Unknown("ESP-IDF")
                "emscripten" -> Platform.Unknown("Emscripten")
                "solaris" -> Platform.Unknown("Solaris")
                "l4re" -> Platform.Unknown("L4 Runtime Environment")
                else -> Platform.Unknown("Unknown")
            }
        }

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
