// port-lint: source os/web.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal fun parseBrowserDeviceName(origString: String): OsString {
    val start = origString.lastIndexOf(' ')
    if (start < 0) {
        return OsString.from("Unknown Browser")
    }
    val tail =
        if (start + 1 <= origString.length) {
            origString.substring(start + 1).replace('/', ' ')
        } else {
            "Unknown Browser"
        }
    val safariIndex = tail.lastIndexOf("Safari")
    val resolved =
        if (safariIndex >= 0) {
            val chromeIndex = origString.lastIndexOf("Chrome")
            if (chromeIndex >= 0) {
                val fromChrome = origString.substring(chromeIndex)
                val spaceOffset = fromChrome.indexOf(' ')
                if (spaceOffset >= 0) {
                    fromChrome.substring(0, spaceOffset).replace('/', ' ')
                } else {
                    "Chrome"
                }
            } else if ("Linux" in origString) {
                "GNOME Web"
            } else {
                tail.substring(safariIndex).replace('/', ' ')
            }
        } else if ("Edg " in tail) {
            tail.replace("Edg ", "Edge ")
        } else if ("OPR " in tail) {
            tail.replace("OPR ", "Opera ")
        } else {
            tail
        }
    return OsString.from(resolved)
}

internal fun parseBrowserDistro(rawUserAgent: String?): WhoamiRustResult<String> {
    if (rawUserAgent == null) {
        return RustResult.Err(WhoamiError.from(ErrorKind.PermissionDenied))
    }
    val parseFailure = { WhoamiError.new(ErrorKind.InvalidData, "Parsing failed") }
    val begin = rawUserAgent.indexOf('(')
    val end = rawUserAgent.indexOf(')')
    if (begin < 0 || end < 0 || end <= begin) {
        return RustResult.Err(parseFailure())
    }
    val inside = rawUserAgent.substring(begin + 1, end)
    val distro =
        if ("Win32" in inside || "Win64" in inside) {
            val ntIndex = inside.indexOf("NT")
            if (ntIndex < 0) {
                return RustResult.Ok("Windows")
            }
            val dotIndex = inside.indexOf('.')
            if (dotIndex < 0 || dotIndex < ntIndex + 3) {
                return RustResult.Ok("Windows")
            }
            "Windows ${inside.substring(ntIndex + 3, dotIndex)}"
        } else if ("Linux" in inside) {
            val linuxTail =
                if ("X11" in inside || "Wayland" in inside) {
                    val firstSemi = inside.indexOf(';')
                    if (firstSemi < 0 || firstSemi + 2 > inside.length) {
                        return RustResult.Ok("Unknown Linux")
                    }
                    inside.substring(firstSemi + 2)
                } else {
                    inside
                }
            if (linuxTail.startsWith("Linux")) {
                "Unknown Linux"
            } else {
                val nextSemi = linuxTail.indexOf(';')
                if (nextSemi < 0) {
                    return RustResult.Ok("Unknown Linux")
                }
                linuxTail.substring(0, nextSemi)
            }
        } else {
            val macIndex = inside.indexOf("Mac OS X")
            if (macIndex >= 0) {
                val fromMac = inside.substring(macIndex)
                val semiOffset = fromMac.indexOf(';')
                if (semiOffset >= 0) {
                    inside.substring(macIndex, macIndex + semiOffset)
                } else {
                    fromMac.replace('_', '.')
                }
            } else {
                inside
            }
        }
    return RustResult.Ok(distro)
}

internal fun parseBrowserPlatform(origString: String): Platform {
    val begin = origString.indexOf('(')
    val end = origString.indexOf(')')
    if (begin < 0 || end < 0 || end <= begin) {
        return Platform.Unknown("Unknown")
    }
    val inside = origString.substring(begin + 1, end)
    return when {
        "Win32" in inside || "Win64" in inside -> Platform.Windows
        "Linux" in inside -> Platform.Linux
        "Mac OS X" in inside -> Platform.MacOS
        else -> Platform.Unknown(inside)
    }
}

/**
 * Browser WebAssembly / JavaScript DOM target implementation.
 */
internal class WebOs(
    private val hasWindow: () -> Boolean,
    private val readNavigatorLanguages: () -> List<String>,
    private val readUserAgent: () -> String?,
    private val readDocumentDomain: () -> String?,
    private val pointerWidthBits: Int = 32,
) : Target {
    override fun langs(): WhoamiRustResult<String> =
        if (hasWindow()) {
            RustResult.Ok(readNavigatorLanguages().joinToString(";"))
        } else {
            RustResult.Err(
                WhoamiError.new(
                    ErrorKind.NotFound,
                    "Failed to retrieve languages: Window object is missing",
                ),
            )
        }

    override fun realname(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("Anonymous"))

    override fun username(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("anonymous"))

    override fun devicename(): WhoamiRustResult<OsString> =
        RustResult.Ok(parseBrowserDeviceName(readUserAgent().orEmpty()))

    override fun hostname(): WhoamiRustResult<String> {
        val domain = readDocumentDomain()?.takeIf { it.isNotEmpty() }
        return if (domain != null) {
            RustResult.Ok(domain)
        } else {
            RustResult.Err(
                WhoamiError.new(
                    ErrorKind.NotFound,
                    "Domain missing, failed to retrieve document domain from window",
                ),
            )
        }
    }

    override fun distro(): WhoamiRustResult<String> = parseBrowserDistro(readUserAgent())

    override fun desktopEnv(): DesktopEnv = DesktopEnv.WebBrowser

    override fun platform(): Platform = parseBrowserPlatform(readUserAgent().orEmpty())

    override fun arch(): WhoamiRustResult<Arch> =
        RustResult.Ok(if (pointerWidthBits == 64) Arch.Wasm64 else Arch.Wasm32)
}
