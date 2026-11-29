@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import platform.Foundation.NSLocale
import platform.Foundation.NSProcessInfo
import platform.Foundation.preferredLanguages
import platform.posix.errno
import platform.posix.gethostname
import platform.posix.uname
import platform.posix.utsname
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private object IosTargetOs : Target {
    override fun langs(): WhoamiRustResult<String> {
        val langs = NSLocale.preferredLanguages.mapNotNull { it as? String }
        return RustResult.Ok(if (langs.isNotEmpty()) langs.joinToString(";") else "en/US")
    }

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> =
        hostname().map(OsString::from)

    override fun hostname(): WhoamiRustResult<String> =
        memScoped {
            val buf = allocArray<ByteVar>(256)
            if (gethostname(buf, 255.convert()) == 0) {
                val resolved = buf.toKString().takeIf { it.isNotEmpty() }
                if (resolved != null) {
                    return@memScoped RustResult.Ok(resolved)
                }
            }
            val nsHost = NSProcessInfo.processInfo.hostName.takeIf { it.isNotEmpty() }
            if (nsHost != null) {
                RustResult.Ok(nsHost)
            } else {
                RustResult.Err(WhoamiError.fromRawOsError(errno))
            }
        }

    override fun distro(): WhoamiRustResult<String> =
        RustResult.Ok("iOS ${NSProcessInfo.processInfo.operatingSystemVersionString}")

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Ios

    override fun platform(): Platform = Platform.Ios

    override fun arch(): WhoamiRustResult<Arch> =
        memScoped {
            val uts = alloc<utsname>()
            if (uname(uts.ptr) == 0) {
                val machine = uts.machine.toKString()
                if (machine.startsWith("iPhone") || machine.startsWith("iPad") || machine.startsWith("iPod")) {
                    RustResult.Ok(Arch.Arm64)
                } else {
                    RustResult.Ok(parseUnameArch(machine))
                }
            } else {
                RustResult.Ok(Arch.Arm64)
            }
        }
}

internal actual fun platformTargetOs(): Target = IosTargetOs
