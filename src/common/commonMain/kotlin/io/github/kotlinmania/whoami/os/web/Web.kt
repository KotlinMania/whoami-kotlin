// port-lint: source os/web.rs
package io.github.kotlinmania.whoami.os.web

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.os.Target
import io.github.kotlinmania.whoami.os.unix.webWindowHostname
import io.github.kotlinmania.whoami.os.unix.webWindowLanguages
import io.github.kotlinmania.whoami.os.unix.webWindowUserAgent
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal fun userAgent(): String? = webWindowUserAgent()

internal fun documentDomain(): String? = webWindowHostname()

internal fun parseWebDevicename(origString: String): OsString {
    val start = origString.lastIndexOf(' ')
    if (start < 0) {
        return OsString.from("Unknown Browser")
    }
    val tail = origString.substring(start + 1).replace('/', ' ')
    val safariIdx = tail.lastIndexOf("Safari")
    val resolved =
        if (safariIdx >= 0) {
            val chromeIdx = origString.lastIndexOf("Chrome")
            if (chromeIdx >= 0) {
                val fromChrome = origString.substring(chromeIdx)
                val spaceIdx = fromChrome.indexOf(' ')
                if (spaceIdx >= 0) {
                    fromChrome.substring(0, spaceIdx).replace('/', ' ')
                } else {
                    "Chrome"
                }
            } else if (origString.contains("Linux")) {
                "GNOME Web"
            } else {
                tail.substring(safariIdx).replace('/', ' ')
            }
        } else if (tail.contains("Edg ")) {
            tail.replace("Edg ", "Edge ")
        } else if (tail.contains("OPR ")) {
            tail.replace("OPR ", "Opera ")
        } else {
            tail
        }
    return OsString.from(resolved)
}

internal fun parseWebDistro(ua: String?): WhoamiRustResult<String> {
    if (ua == null) {
        return RustResult.Err(WhoamiError.from(ErrorKind.PermissionDenied))
    }
    val begin = ua.indexOf('(')
    val end = ua.indexOf(')')
    if (begin < 0 || end <= begin) {
        return RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "Parsing failed"))
    }
    val inner = ua.substring(begin + 1, end)
    if (inner.contains("Win32") || inner.contains("Win64")) {
        val ntIdx = inner.indexOf("NT")
        if (ntIdx < 0) {
            return RustResult.Ok("Windows")
        }
        val dotIdx = inner.indexOf('.', startIndex = ntIdx)
        if (dotIdx <= ntIdx + 3) {
            return RustResult.Ok("Windows")
        }
        val ver = inner.substring(ntIdx + 3, dotIdx)
        return RustResult.Ok("Windows $ver")
    }
    if (inner.contains("Linux")) {
        val afterDisplay =
            if (inner.contains("X11") || inner.contains("Wayland")) {
                val semi = inner.indexOf(';')
                if (semi < 0 || semi + 2 > inner.length) {
                    return RustResult.Ok("Unknown Linux")
                }
                inner.substring(semi + 2)
            } else {
                inner
            }
        if (afterDisplay.startsWith("Linux")) {
            return RustResult.Ok("Unknown Linux")
        }
        val endSemi = afterDisplay.indexOf(';')
        if (endSemi < 0) {
            return RustResult.Ok("Unknown Linux")
        }
        return RustResult.Ok(afterDisplay.substring(0, endSemi))
    }
    val macIdx = inner.indexOf("Mac OS X")
    if (macIdx >= 0) {
        val macTail = inner.substring(macIdx)
        val semi = macTail.indexOf(';')
        return if (semi >= 0) {
            RustResult.Ok(macTail.substring(0, semi))
        } else {
            RustResult.Ok(macTail.replace('_', '.'))
        }
    }
    return RustResult.Ok(inner)
}

internal fun parseWebPlatform(ua: String): Platform {
    val begin = ua.indexOf('(')
    val end = ua.indexOf(')')
    if (begin < 0 || end <= begin) {
        return Platform.Unknown("Unknown")
    }
    val inner = ua.substring(begin + 1, end)
    return when {
        inner.contains("Win32") || inner.contains("Win64") -> Platform.Windows
        inner.contains("Linux") -> Platform.Linux
        inner.contains("Mac OS X") -> Platform.MacOS
        else -> Platform.Unknown(inner)
    }
}

internal class WebOs(
    private val userAgentProvider: () -> String? = ::userAgent,
    private val documentDomainProvider: () -> String? = ::documentDomain,
    private val languagesProvider: () -> String? = ::webWindowLanguages,
    private val isWasm64: Boolean = false,
) : Target {
    override fun langs(): WhoamiRustResult<String> {
        val langs = languagesProvider()
        return if (langs == null) {
            RustResult.Err(
                WhoamiError.new(ErrorKind.NotFound, "Failed to retrieve languages: Window object is missing"),
            )
        } else {
            RustResult.Ok(langs)
        }
    }

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> =
        RustResult.Ok(parseWebDevicename(userAgentProvider().orEmpty()))

    override fun hostname(): WhoamiRustResult<String> {
        val domain = documentDomainProvider()?.takeIf { it.isNotEmpty() }
        return if (domain != null) {
            RustResult.Ok(domain)
        } else {
            RustResult.Err(
                WhoamiError.new(ErrorKind.NotFound, "Domain missing, failed to retrieve document domain from window"),
            )
        }
    }

    override fun distro(): WhoamiRustResult<String> = parseWebDistro(userAgentProvider())

    override fun desktopEnv(): DesktopEnv = DesktopEnv.WebBrowser

    override fun platform(): Platform = parseWebPlatform(userAgentProvider().orEmpty())

    override fun arch(): WhoamiRustResult<Arch> =
        RustResult.Ok(if (isWasm64) Arch.Wasm64 else Arch.Wasm32)
}

internal fun Os.langs(): WhoamiRustResult<String> = WebOs().langs()

internal fun Os.realname(): WhoamiRustResult<OsString> = WebOs().realname()

internal fun Os.username(): WhoamiRustResult<OsString> = WebOs().username()

internal fun Os.devicename(): WhoamiRustResult<OsString> = WebOs().devicename()

internal fun Os.hostname(): WhoamiRustResult<String> = WebOs().hostname()

internal fun Os.distro(): WhoamiRustResult<String> = WebOs().distro()

internal fun Os.desktopEnv(): DesktopEnv = WebOs().desktopEnv()

internal fun Os.platform(): Platform = WebOs().platform()

internal fun Os.arch(): WhoamiRustResult<Arch> = WebOs().arch()
