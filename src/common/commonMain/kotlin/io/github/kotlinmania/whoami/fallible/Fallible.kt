// port-lint: source fallible.rs
package io.github.kotlinmania.whoami.fallible

import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.OsStringResult
import io.github.kotlinmania.whoami.StringResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.stringFromOs
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Get the user's account name; usually just the username, but may include an
 * account server hostname.
 *
 * If you do not want the account server hostname, use [username].
 */
public fun account(): StringResult =
    when (val raw = accountOs().toRust()) {
        is RustResult.Ok -> stringFromOs(raw.value)
        is RustResult.Err -> StringResult.err(raw.error)
    }

/**
 * Get the user's account name as an [OsString]; usually just the username, but may include an
 * account server hostname.
 *
 * If you do not want the account server hostname, use [usernameOs].
 */
public fun accountOs(): OsStringResult = OsStringResult.fromRust(Os.current().account())

/**
 * Get the user's username.
 *
 * On Unix systems this differs from [realname] most notably in that spaces are not allowed in the username.
 */
public fun username(): StringResult =
    when (val raw = usernameOs().toRust()) {
        is RustResult.Ok -> stringFromOs(raw.value)
        is RustResult.Err -> StringResult.err(raw.error)
    }

/**
 * Get the user's username as an [OsString].
 *
 * On Unix systems this differs from [realnameOs] most notably in that spaces are not allowed in the username.
 */
public fun usernameOs(): OsStringResult = OsStringResult.fromRust(Os.current().username())

/**
 * Get the user's real (full) name.
 */
public fun realname(): StringResult =
    when (val raw = realnameOs().toRust()) {
        is RustResult.Ok -> stringFromOs(raw.value)
        is RustResult.Err -> StringResult.err(raw.error)
    }

/**
 * Get the user's real (full) name as an [OsString].
 */
public fun realnameOs(): OsStringResult = OsStringResult.fromRust(Os.current().realname())

/**
 * Get the name of the operating system distribution and (possibly) version.
 *
 * Example: `"Windows 10"` or `"Fedora 26 (Workstation Edition)"`
 */
public fun distro(): StringResult = StringResult.fromRust(Os.current().distro())

/**
 * Get the device name (also known as "Pretty Name").
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicename(): StringResult =
    when (val raw = devicenameOs().toRust()) {
        is RustResult.Ok -> stringFromOs(raw.value)
        is RustResult.Err -> StringResult.err(raw.error)
    }

/**
 * Get the device name (also known as "Pretty Name") as an [OsString].
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicenameOs(): OsStringResult = OsStringResult.fromRust(Os.current().devicename())

/**
 * Get the host device's hostname.
 *
 * Usually hostnames are case-insensitive, though case preservation is retained here.
 */
public fun hostname(): StringResult = StringResult.fromRust(Os.current().hostname())
