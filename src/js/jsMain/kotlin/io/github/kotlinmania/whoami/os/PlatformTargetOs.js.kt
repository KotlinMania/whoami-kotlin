package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// Hide Node's require from webpack static analysis when bundling for browsers.
private fun jsHasBrowserWindow(): Boolean =
    js("typeof window !== 'undefined' && window !== null") as Boolean

private fun jsBrowserLanguages(): Array<String> =
    js(
        "(function() { if (typeof window === 'undefined' || !window.navigator || !window.navigator.languages) return []; return Array.prototype.slice.call(window.navigator.languages).map(String); })()",
    ) as Array<String>

private fun jsBrowserUserAgent(): String? =
    js(
        "(function() { if (typeof window === 'undefined' || !window.navigator || typeof window.navigator.userAgent !== 'string') return null; return window.navigator.userAgent; })()",
    ) as String?

private fun jsBrowserDomain(): String? =
    js(
        "(function() { if (typeof window === 'undefined' || !window.document || !window.document.location || typeof window.document.location.hostname !== 'string') return null; return window.document.location.hostname; })()",
    ) as String?

private fun jsNodeEnv(key: String): String? =
    js(
        "(function(k) { if (typeof process === 'undefined' || !process || !process.env) return null; var v = process.env[k]; return typeof v === 'string' ? v : null; })(key)",
    ) as String?

private fun jsNodeOsCall(field: String): String? =
    js(
        "(function(f) { var rq = (new Function('return typeof require === \"function\" ? require : null'))(); if (!rq) return null; var os = rq('os'); if (!os) return null; if (f === 'username') { var info = os.userInfo(); return info && info.username ? String(info.username) : null; } if (f === 'hostname') return String(os.hostname()); if (f === 'platform') return String(os.platform()); if (f === 'release') return String(os.release()); if (f === 'arch') return String(os.arch()); return null; })(field)",
    ) as String?

private object JsNodeTargetOs : Target {
    private fun readEnv(name: String): WhoamiRustResult<String> {
        val raw = jsNodeEnv(name)
        return if (raw != null) {
            RustResult.Ok(raw)
        } else {
            RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable not found"))
        }
    }

    override fun langs(): WhoamiRustResult<String> =
        unixLang(::readEnv).orElse { RustResult.Ok("en-US") }

    override fun realname(): WhoamiRustResult<OsString> = username()

    override fun username(): WhoamiRustResult<OsString> {
        val user =
            jsNodeOsCall("username")?.takeIf { it.isNotEmpty() }
                ?: jsNodeEnv("USER")?.takeIf { it.isNotEmpty() }
                ?: jsNodeEnv("USERNAME")?.takeIf { it.isNotEmpty() }
                ?: return RustResult.Err(errMissingRecord())
        return RustResult.Ok(OsString.from(user))
    }

    override fun devicename(): WhoamiRustResult<OsString> = hostname().map(OsString::from)

    override fun hostname(): WhoamiRustResult<String> {
        val host =
            jsNodeOsCall("hostname")?.takeIf { it.isNotEmpty() }
                ?: return RustResult.Err(errMissingRecord())
        return RustResult.Ok(host)
    }

    override fun distro(): WhoamiRustResult<String> {
        val plat = jsNodeOsCall("platform").orEmpty()
        val rel = jsNodeOsCall("release").orEmpty()
        return if (plat.isNotEmpty() && rel.isNotEmpty()) {
            RustResult.Ok("$plat $rel")
        } else {
            RustResult.Ok("Unknown ${platform()}")
        }
    }

    override fun desktopEnv(): DesktopEnv {
        val plat = jsNodeOsCall("platform").orEmpty()
        return when (plat) {
            "darwin" -> DesktopEnv.Aqua
            "win32" -> DesktopEnv.Windows
            else -> parseDesktopSession(jsNodeEnv("DESKTOP_SESSION"))
        }
    }

    override fun platform(): Platform =
        when (jsNodeOsCall("platform")) {
            "darwin" -> Platform.MacOS
            "linux" -> Platform.Linux
            "win32" -> Platform.Windows
            "freebsd", "openbsd", "netbsd" -> Platform.Bsd
            "sunos" -> Platform.Illumos
            "android" -> Platform.Android
            else -> Platform.Unknown("Unknown")
        }

    override fun arch(): WhoamiRustResult<Arch> {
        val nodeArch = jsNodeOsCall("arch").orEmpty()
        val mapped =
            when (nodeArch) {
                "arm64" -> Arch.Arm64
                "arm" -> Arch.ArmV7
                "x64" -> Arch.X64
                "ia32" -> Arch.I686
                "riscv64" -> Arch.Riscv64
                "ppc64" -> Arch.PowerPc64
                "s390x" -> Arch.S390x
                "mips" -> Arch.Mips
                "mipsel" -> Arch.MipsEl
                else -> Arch.Wasm32
            }
        return RustResult.Ok(mapped)
    }
}

internal actual fun platformTargetOs(): Target =
    if (jsHasBrowserWindow()) {
        WebOs(
            hasWindow = ::jsHasBrowserWindow,
            readNavigatorLanguages = { jsBrowserLanguages().toList() },
            readUserAgent = ::jsBrowserUserAgent,
            readDocumentDomain = ::jsBrowserDomain,
            pointerWidthBits = 32,
        )
    } else {
        JsNodeTargetOs
    }
