@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.toKString
import platform.posix.errno
import platform.posix.getenv
import platform.posix.geteuid
import platform.posix.gethostname
import platform.posix.getpwuid
import platform.posix.strlen
import platform.posix.uname
import platform.posix.utsname
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private object AndroidNativeTargetOs : Target {
    private fun readEnvVar(name: String): WhoamiRustResult<String> {
        val ptr = getenv(name) ?: return RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "not present"))
        return RustResult.Ok(ptr.toKString())
    }

    override fun langs(): WhoamiRustResult<String> =
        unixLang(::readEnvVar).orElse { RustResult.Ok("en/US") }

    override fun realname(): WhoamiRustResult<OsString> = username()

    override fun username(): WhoamiRustResult<OsString> {
        val pwd = getpwuid(geteuid())
        if (pwd != null) {
            val namePtr = pwd.pointed.pw_name
            if (namePtr != null) {
                val len = strlen(namePtr).toInt()
                if (len > 0) {
                    return RustResult.Ok(OsString.fromBytes(namePtr.readBytes(len)))
                }
            }
        }
        val envUser = getenv("USER")?.toKString()?.takeIf { it.isNotEmpty() } ?: "anonymous"
        return RustResult.Ok(OsString.from(envUser))
    }

    override fun devicename(): WhoamiRustResult<OsString> =
        hostname().map(OsString::from)

    override fun hostname(): WhoamiRustResult<String> =
        memScoped {
            val buf = allocArray<ByteVar>(256)
            if (gethostname(buf, 255.convert()) == 0) {
                val len = strlen(buf).toInt()
                if (len > 0) {
                    return@memScoped OsString.fromBytes(buf.readBytes(len)).intoString().toRust()
                }
            }
            RustResult.Ok("localhost")
        }

    override fun distro(): WhoamiRustResult<String> =
        memScoped {
            val uts = alloc<utsname>()
            if (uname(uts.ptr) == 0) {
                val release = uts.release.toKString()
                RustResult.Ok(if (release.isNotEmpty()) "Android ($release)" else "Android")
            } else {
                RustResult.Err(WhoamiError.fromRawOsError(errno))
            }
        }

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Android

    override fun platform(): Platform = Platform.Android

    override fun arch(): WhoamiRustResult<Arch> =
        memScoped {
            val uts = alloc<utsname>()
            if (uname(uts.ptr) == -1) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(errno))
            }
            RustResult.Ok(parseUnameArch(uts.machine.toKString()))
        }
}

internal actual fun platformTargetOs(): Target = AndroidNativeTargetOs
