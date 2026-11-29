// port-lint: source fallible.rs
package io.github.kotlinmania.whoami.fallible

import io.github.kotlinmania.whoami.OsStringResult
import io.github.kotlinmania.whoami.StringResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.stringFromOsRust

/**
 * Get the user's account name; usually just the username, or including an account server hostname.
 *
 * If you do not want the account server hostname, use [username].
 *
 * Example: `username@example.com`
 */
public fun account(): StringResult =
    StringResult.fromRust(Os.current().account().andThen(::stringFromOsRust))

/**
 * Get the user's account name as an operating system string.
 *
 * If you do not want the account server hostname, use [username].
 *
 * Example: `username@example.com`
 */
public fun accountOs(): OsStringResult =
    OsStringResult.fromRust(Os.current().account())

/**
 * Get the user's username.
 *
 * On Unix systems this differs from [realname] most notably in that spaces are not allowed in the username.
 */
public fun username(): StringResult =
    StringResult.fromRust(Os.current().username().andThen(::stringFromOsRust))

/**
 * Get the user's username as an operating system string.
 *
 * On Unix systems this differs from [realnameOs] most notably in that spaces are not allowed in the username.
 */
public fun usernameOs(): OsStringResult =
    OsStringResult.fromRust(Os.current().username())

/**
 * Get the user's real (full) name.
 */
public fun realname(): StringResult =
    StringResult.fromRust(Os.current().realname().andThen(::stringFromOsRust))

/**
 * Get the user's real (full) name as an operating system string.
 */
public fun realnameOs(): OsStringResult =
    OsStringResult.fromRust(Os.current().realname())

/**
 * Get the name of the operating system distribution and (possibly) version.
 *
 * Example: `"Windows 10"` or `"Fedora 26 (Workstation Edition)"`
 */
public fun distro(): StringResult =
    StringResult.fromRust(Os.current().distro())

/**
 * Get the device name (also known as "Pretty Name").
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicename(): StringResult =
    StringResult.fromRust(Os.current().devicename().andThen(::stringFromOsRust))

/**
 * Get the device name (also known as "Pretty Name") as an operating system string.
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicenameOs(): OsStringResult =
    OsStringResult.fromRust(Os.current().devicename())

/**
 * Get the host device's hostname.
 *
 * Usually hostnames are case-insensitive, though that is not a hard requirement.
 */
public fun hostname(): StringResult =
    StringResult.fromRust(Os.current().hostname())
