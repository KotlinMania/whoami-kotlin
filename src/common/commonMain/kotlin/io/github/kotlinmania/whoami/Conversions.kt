// port-lint: source conversions.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal fun stringFromOsRust(string: OsString): WhoamiRustResult<String> {
    val rawBytes = string.intoBytes()
    val unsignedBytes = List(rawBytes.size) { index -> rawBytes[index].toUByte() }
    return fromUtf8(unsignedBytes).mapErr { err ->
        WhoamiError.new(ErrorKind.InvalidData, "Not valid unicode ($err)")
    }
}

/**
 * Convert an [OsString] into a valid UTF-8 [String], returning [ErrorKind.InvalidData]
 * when the underlying bytes are not valid Unicode.
 */
public fun stringFromOs(string: OsString): StringResult =
    StringResult.fromRust(stringFromOsRust(string))
