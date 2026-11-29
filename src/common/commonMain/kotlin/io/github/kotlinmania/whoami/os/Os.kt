// port-lint: source os.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.unix.UnixOs
import io.github.kotlinmania.whoami.os.unix.readUnixEnvVar
import io.github.kotlinmania.whoami.os.unix.unixHostKind
import io.github.kotlinmania.whoami.os.wasi.WasiOs
import io.github.kotlinmania.whoami.os.web.WebOs
import io.github.kotlinmania.whoami.os.windows.WindowsOs
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implement [Target] for [Os] to add platform support for a target.
 */
internal object Os {
    fun current(): Target =
        when (val kind = unixHostKind()) {
            1 -> WindowsOs
            2, 3, 4, 5, 6, 7, 8, 9 -> UnixOs(kind)
            10 -> WebOs()
            11 -> WasiOs()
            else -> TargetOs(kind)
        }
}

/**
 * Target platform support.
 */
internal interface Target {
    /**
     * Return a semicolon-delimited string of `language/COUNTRY` codes.
     */
    fun langs(): WhoamiRustResult<String>

    /**
     * Return the user's "real" / "full" name.
     */
    fun realname(): WhoamiRustResult<OsString>

    /**
     * Return the user's username.
     */
    fun username(): WhoamiRustResult<OsString>

    /**
     * Return the computer's "fancy" / "pretty" name.
     */
    fun devicename(): WhoamiRustResult<OsString>

    /**
     * Return the computer's hostname.
     */
    fun hostname(): WhoamiRustResult<String>

    /**
     * Return the OS distribution's name.
     */
    fun distro(): WhoamiRustResult<String>

    /**
     * Return the desktop environment.
     */
    fun desktopEnv(): DesktopEnv

    /**
     * Return the target platform.
     */
    fun platform(): Platform

    /**
     * Return the computer's CPU architecture.
     */
    fun arch(): WhoamiRustResult<Arch>

    /**
     * Return the user's account name (usually just the username, but may include an account server hostname).
     */
    fun account(): WhoamiRustResult<OsString> = username()
}

internal fun errMissingRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Missing record")

internal fun errNullRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Null record")

internal fun errEmptyRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Empty record")

/**
 * Resolve Unix locale environment variables following GNU gettext precedence (`LC_ALL` -> `LANG`,
 * overridden by `LANGUAGE` when localization is not `"C"`).
 */
internal fun unixLang(
    readEnvVar: (String) -> WhoamiRustResult<String> = ::readUnixEnvVar,
): WhoamiRustResult<String> {
    val locale = readEnvVar("LC_ALL").orElse { readEnvVar("LANG") }
    val resolved =
        when (locale) {
            is RustResult.Ok -> {
                if (locale.value != "C") {
                    readEnvVar("LANGUAGE").or(locale)
                } else {
                    locale
                }
            }
            is RustResult.Err -> locale
        }
    return when (resolved) {
        is RustResult.Ok -> {
            if (resolved.value.isEmpty()) {
                RustResult.Err(errEmptyRecord())
            } else {
                resolved
            }
        }
        is RustResult.Err -> resolved
    }
}
