// port-lint: source os.rs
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
 * Marker singleton representing the active operating system target.
 */
internal object Os {
    fun current(): Target = platformTargetOs()
}

/**
 * Target platform support contract implemented by each operating system backend.
 */
internal interface Target {
    /**
     * Return a colon- or semicolon-delimited string of language/COUNTRY codes.
     */
    fun langs(): WhoamiRustResult<String>

    /**
     * Return the user's real (full) name.
     */
    fun realname(): WhoamiRustResult<OsString>

    /**
     * Return the user's username.
     */
    fun username(): WhoamiRustResult<OsString>

    /**
     * Return the computer's pretty device name.
     */
    fun devicename(): WhoamiRustResult<OsString>

    /**
     * Return the computer's hostname.
     */
    fun hostname(): WhoamiRustResult<String>

    /**
     * Return the operating system distribution's name.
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
     * Return the user's account name (usually just the username, or including an account server hostname).
     */
    fun account(): WhoamiRustResult<OsString> = username()
}

internal fun errMissingRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Missing record")

internal fun errNullRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Null record")

internal fun errEmptyRecord(): WhoamiError = WhoamiError.new(ErrorKind.NotFound, "Empty record")

internal fun unixLang(readEnvVar: (String) -> WhoamiRustResult<String>): WhoamiRustResult<String> {
    // Follows GNU gettext locale environment variable precedence: LC_ALL, then LANG,
    // with LANGUAGE taking precedence only when localization is enabled (not "C").
    val locale = readEnvVar("LC_ALL").orElse { readEnvVar("LANG") }
    val resolved =
        when {
            locale is RustResult.Ok && locale.value != "C" -> readEnvVar("LANGUAGE").or(locale)
            else -> locale
        }
    return when (resolved) {
        is RustResult.Ok -> {
            if (resolved.value.isEmpty()) {
                RustResult.Err(errEmptyRecord())
            } else {
                RustResult.Ok(resolved.value)
            }
        }
        is RustResult.Err -> resolved
    }
}

internal fun envLookupFromMap(values: Map<String, String?>): (String) -> WhoamiRustResult<String> =
    { name ->
        val raw = values[name]
        if (raw == null) {
            RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable not found: $name"))
        } else {
            RustResult.Ok(raw)
        }
    }

internal expect fun platformTargetOs(): Target
