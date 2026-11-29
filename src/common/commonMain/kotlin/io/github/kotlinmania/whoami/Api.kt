// port-lint: source api.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.fmt.DebugList
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.rustlang.core.result.Result as RustResult
import io.github.kotlinmania.whoami.fallible.devicename as fallibleDevicename
import io.github.kotlinmania.whoami.fallible.devicenameOs as fallibleDevicenameOs
import io.github.kotlinmania.whoami.fallible.distro as fallibleDistro
import io.github.kotlinmania.whoami.fallible.hostname as fallibleHostname
import io.github.kotlinmania.whoami.fallible.realname as fallibleRealname
import io.github.kotlinmania.whoami.fallible.realnameOs as fallibleRealnameOs
import io.github.kotlinmania.whoami.fallible.username as fallibleUsername
import io.github.kotlinmania.whoami.fallible.usernameOs as fallibleUsernameOs

private const val REPORT_MESSAGE: String =
    "Please report this issue at https://github.com/ardaku/whoami/issues"

internal const val DEFAULT_USERNAME: String = "Unknown"
internal const val DEFAULT_HOSTNAME: String = "LocalHost"

/**
 * Get the CPU architecture.
 */
public fun arch(): Arch =
    Os.current().arch().expect("arch() failed.  $REPORT_MESSAGE")

/**
 * Get the user's username.
 *
 * On Unix systems this differs from [realname] most notably in that spaces are not allowed in the username.
 */
public fun username(): String =
    fallibleUsername().unwrapOrElse { DEFAULT_USERNAME.lowercase() }

/**
 * Get the user's username as an [OsString].
 *
 * On Unix systems this differs from [realnameOs] most notably in that spaces are not allowed in the username.
 */
public fun usernameOs(): OsString =
    fallibleUsernameOs().unwrapOrElse { OsString.from(DEFAULT_USERNAME.lowercase()) }

/**
 * Get the user's real (full) name.
 */
public fun realname(): String =
    fallibleRealname()
        .orElse { fallibleUsername() }
        .unwrapOrElse { DEFAULT_USERNAME }

/**
 * Get the user's real (full) name as an [OsString].
 */
public fun realnameOs(): OsString =
    fallibleRealnameOs()
        .orElse { fallibleUsernameOs() }
        .unwrapOrElse { OsString.from(DEFAULT_USERNAME) }

/**
 * Get the device name (also known as "Pretty Name").
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicename(): String =
    fallibleDevicename()
        .orElse { fallibleHostname() }
        .unwrapOrElse { DEFAULT_HOSTNAME }

/**
 * Get the device name (also known as "Pretty Name") as an [OsString].
 *
 * Often used to identify a device for Bluetooth pairing.
 */
public fun devicenameOs(): OsString =
    fallibleDevicenameOs()
        .orElse {
            when (val host = fallibleHostname().toRust()) {
                is RustResult.Ok -> OsStringResult.ok(OsString.from(host.value))
                is RustResult.Err -> OsStringResult.err(host.error)
            }
        }.unwrapOrElse { OsString.from(DEFAULT_HOSTNAME) }

/**
 * Get the host device's hostname normalized to ASCII lowercase.
 *
 * Prefer [io.github.kotlinmania.whoami.fallible.hostname] for a case-preserving fallible query.
 */
public fun hostname(): String {
    val raw = fallibleHostname().unwrapOrElse { DEFAULT_HOSTNAME.lowercase() }
    return asciiLowercase(raw)
}

/**
 * Get the host device's hostname as an [OsString] normalized to ASCII lowercase.
 *
 * Prefer [io.github.kotlinmania.whoami.fallible.hostname] for a case-preserving fallible query.
 */
public fun hostnameOs(): OsString = OsString.from(hostname())

/**
 * Get the name of the operating system distribution and (possibly) version.
 *
 * Example: `"Windows 10"` or `"Fedora 26 (Workstation Edition)"`
 */
public fun distro(): String =
    fallibleDistro().unwrapOrElse { "Unknown ${platform()}" }

/**
 * Get the name of the operating system distribution and (possibly) version as an [OsString].
 *
 * Prefer [distro] instead.
 */
public fun distroOs(): OsString =
    when (val result = fallibleDistro().toRust()) {
        is RustResult.Ok -> OsString.from(result.value)
        is RustResult.Err -> OsString.from("Unknown ${platform()}")
    }

/**
 * Get the desktop environment.
 */
public fun desktopEnv(): DesktopEnv = Os.current().desktopEnv()

/**
 * Get the platform.
 */
public fun platform(): Platform = Os.current().platform()

/**
 * Get the user's preferred language codes formatted with `-` separators (for example `"en-US"`).
 *
 * Prefer [langs] instead.
 */
public fun lang(): List<String> {
    val result = langs()
    val resolved = result.getOrNull()
    return if (resolved != null) {
        resolved.map { item -> item.toString().replace('/', '-') }
    } else {
        listOf("en-US")
    }
}

/**
 * Get the user's preferred [Language] list, ordered from most preferred to least preferred.
 */
public fun langs(): LanguageListResult =
    LanguageListResult.fromRust(
        Os.current().langs().map(::parseLanguagePreferences),
    )

internal fun parseLanguagePreferences(rawLangs: String): List<Language> {
    val entries = rawLangs.split(':', ';')
    val result = ArrayList<Language>(entries.size)
    for (entry in entries) {
        val withoutEncoding =
            if (entry.isEmpty()) {
                ""
            } else {
                entry.substringBefore('.')
            }
        val normalized =
            buildString(withoutEncoding.length) {
                for (ch in withoutEncoding) {
                    if (ch == '_' || ch == '-') {
                        append('/')
                    } else {
                        append(ch)
                    }
                }
            }
        if (normalized == "C" || normalized.isEmpty()) {
            continue
        }
        result.add(Language.Custom(normalized))
    }
    return result
}

private fun asciiLowercase(input: String): String =
    buildString(input.length) {
        for (ch in input) {
            if (ch in 'A'..'Z') {
                append((ch.code + ('a'.code - 'A'.code)).toChar())
            } else {
                append(ch)
            }
        }
    }

/**
 * Platform-native operating system string capable of preserving arbitrary byte sequences
 * prior to UTF-8 validation.
 */
public class OsString private constructor(
    private val bytes: ByteArray,
) {
    public constructor(value: String) : this(value.encodeToByteArray())

    public fun len(): Int = bytes.size

    public fun isEmpty(): Boolean = bytes.isEmpty()

    public fun isNotEmpty(): Boolean = bytes.isNotEmpty()

    public fun asBytes(): ByteArray = bytes.copyOf()

    internal fun intoBytes(): ByteArray = bytes.copyOf()

    public fun intoVec(): ByteArray = bytes.copyOf()

    public fun intoString(): StringResult {
        val unsignedBytes = List(bytes.size) { index -> bytes[index].toUByte() }
        return when (val decoded = fromUtf8(unsignedBytes)) {
            is RustResult.Ok -> StringResult.ok(decoded.value)
            is RustResult.Err -> StringResult.err(WhoamiError.new(ErrorKind.InvalidData, "Not valid unicode"))
        }
    }

    public fun toStringLossy(): String = bytes.decodeToString()

    public fun clone(): OsString = OsString(bytes.copyOf())

    public fun fmt(f: StringBuilder) {
        f.append(toStringLossy())
    }

    public fun debugFmt(f: StringBuilder) {
        DebugTuple(f, "OsString").fieldWith { appendDebugString(it, toStringLossy()) }.finish()
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OsString) return false
        return bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int = bytes.contentHashCode()

    override fun toString(): String = toStringLossy()

    public companion object {
        public fun from(value: String): OsString = OsString(value.encodeToByteArray())

        public fun fromBytes(bytes: ByteArray): OsString = OsString(bytes.copyOf())

        public fun fromWide(codeUnits: ShortArray): OsString = fromStringLossyUtf16(codeUnits)

        private fun fromStringLossyUtf16(codeUnits: ShortArray): OsString {
            val sb = StringBuilder(codeUnits.size)
            var index = 0
            while (index < codeUnits.size) {
                val unit = codeUnits[index].toInt() and 0xFFFF
                if (unit in 0xD800..0xDBFF) {
                    val nextUnit =
                        if (index + 1 < codeUnits.size) {
                            codeUnits[index + 1].toInt() and 0xFFFF
                        } else {
                            -1
                        }
                    if (nextUnit in 0xDC00..0xDFFF) {
                        sb.append(unit.toChar())
                        sb.append(nextUnit.toChar())
                        index += 2
                    } else {
                        sb.append('\uFFFD')
                        index += 1
                    }
                } else if (unit in 0xDC00..0xDFFF) {
                    sb.append('\uFFFD')
                    index += 1
                } else {
                    sb.append(unit.toChar())
                    index += 1
                }
            }
            return OsString(sb.toString().encodeToByteArray())
        }
    }
}

/**
 * Concrete outcome of fallible string-returning whoami functions.
 */
public class StringResult internal constructor(
    public val value: String?,
    public val error: WhoamiError?,
) {
    init {
        require((value == null) != (error == null)) {
            "StringResult must carry exactly one of value or error"
        }
    }

    public val isSuccess: Boolean
        get() = error == null

    public val isFailure: Boolean
        get() = error != null

    public fun isOk(): Boolean = error == null

    public fun isErr(): Boolean = error != null

    public fun getOrNull(): String? = value

    public fun errorOrNull(): WhoamiError? = error

    public fun getOrThrow(): String {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException(err.toString())
    }

    public fun unwrap(): String = getOrThrow()

    public fun expect(message: String): String {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException("$message: $err")
    }

    public fun unwrapOr(defaultValue: String): String = value ?: defaultValue

    public fun unwrapErr(): WhoamiError =
        error ?: throw WhoamiException("called unwrapErr on a successful StringResult: $value")

    internal inline fun orElse(fallback: (WhoamiError) -> StringResult): StringResult {
        if (value != null) return this
        return fallback(checkNotNull(error))
    }

    internal inline fun unwrapOrElse(fallback: (WhoamiError) -> String): String {
        val current = value
        if (current != null) return current
        return fallback(checkNotNull(error))
    }

    internal fun toRust(): WhoamiRustResult<String> {
        val current = value
        return if (current != null) {
            RustResult.Ok(current)
        } else {
            RustResult.Err(checkNotNull(error))
        }
    }

    public fun debugFmt(f: StringBuilder) {
        val current = value
        if (current != null) {
            DebugTuple(f, "Ok").fieldWith { appendDebugString(it, current) }.finish()
        } else {
            DebugTuple(f, "Err").fieldWith { checkNotNull(error).debugFmt(it) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StringResult) return false
        return value == other.value && error == other.error
    }

    override fun hashCode(): Int = 31 * (value?.hashCode() ?: 0) + (error?.hashCode() ?: 0)

    override fun toString(): String = debugString()

    public companion object {
        public fun ok(value: String): StringResult = StringResult(value = value, error = null)

        public fun err(error: WhoamiError): StringResult = StringResult(value = null, error = error)

        internal fun fromRust(result: WhoamiRustResult<String>): StringResult =
            when (result) {
                is RustResult.Ok -> ok(result.value)
                is RustResult.Err -> err(result.error)
            }
    }
}

/**
 * Concrete outcome of fallible [OsString]-returning whoami functions.
 */
public class OsStringResult internal constructor(
    public val value: OsString?,
    public val error: WhoamiError?,
) {
    init {
        require((value == null) != (error == null)) {
            "OsStringResult must carry exactly one of value or error"
        }
    }

    public val isSuccess: Boolean
        get() = error == null

    public val isFailure: Boolean
        get() = error != null

    public fun isOk(): Boolean = error == null

    public fun isErr(): Boolean = error != null

    public fun getOrNull(): OsString? = value

    public fun errorOrNull(): WhoamiError? = error

    public fun getOrThrow(): OsString {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException(err.toString())
    }

    public fun unwrap(): OsString = getOrThrow()

    public fun expect(message: String): OsString {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException("$message: $err")
    }

    public fun unwrapOr(defaultValue: OsString): OsString = value ?: defaultValue

    public fun unwrapErr(): WhoamiError =
        error ?: throw WhoamiException("called unwrapErr on a successful OsStringResult: $value")

    internal inline fun orElse(fallback: (WhoamiError) -> OsStringResult): OsStringResult {
        if (value != null) return this
        return fallback(checkNotNull(error))
    }

    internal inline fun unwrapOrElse(fallback: (WhoamiError) -> OsString): OsString {
        val current = value
        if (current != null) return current
        return fallback(checkNotNull(error))
    }

    internal fun toRust(): WhoamiRustResult<OsString> {
        val current = value
        return if (current != null) {
            RustResult.Ok(current)
        } else {
            RustResult.Err(checkNotNull(error))
        }
    }

    public fun debugFmt(f: StringBuilder) {
        val current = value
        if (current != null) {
            DebugTuple(f, "Ok").fieldWith { current.debugFmt(it) }.finish()
        } else {
            DebugTuple(f, "Err").fieldWith { checkNotNull(error).debugFmt(it) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OsStringResult) return false
        return value == other.value && error == other.error
    }

    override fun hashCode(): Int = 31 * (value?.hashCode() ?: 0) + (error?.hashCode() ?: 0)

    override fun toString(): String = debugString()

    public companion object {
        public fun ok(value: OsString): OsStringResult = OsStringResult(value = value, error = null)

        public fun err(error: WhoamiError): OsStringResult = OsStringResult(value = null, error = error)

        internal fun fromRust(result: WhoamiRustResult<OsString>): OsStringResult =
            when (result) {
                is RustResult.Ok -> ok(result.value)
                is RustResult.Err -> err(result.error)
            }
    }
}

/**
 * Concrete outcome of [langs].
 */
public class LanguageListResult internal constructor(
    public val value: List<Language>?,
    public val error: WhoamiError?,
) {
    init {
        require((value == null) != (error == null)) {
            "LanguageListResult must carry exactly one of value or error"
        }
    }

    public val isSuccess: Boolean
        get() = error == null

    public val isFailure: Boolean
        get() = error != null

    public fun isOk(): Boolean = error == null

    public fun isErr(): Boolean = error != null

    public fun getOrNull(): List<Language>? = value

    public fun errorOrNull(): WhoamiError? = error

    public fun getOrThrow(): List<Language> {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException(err.toString())
    }

    public fun unwrap(): List<Language> = getOrThrow()

    public fun expect(message: String): List<Language> {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException("$message: $err")
    }

    public fun unwrapErr(): WhoamiError =
        error ?: throw WhoamiException("called unwrapErr on a successful LanguageListResult: $value")

    public fun debugFmt(f: StringBuilder) {
        val current = value
        if (current != null) {
            DebugTuple(f, "Ok")
                .fieldWith { out ->
                    val listFmt = DebugList(out)
                    for (langItem in current) {
                        listFmt.entryWith { langItem.debugFmt(it) }
                    }
                    listFmt.finish()
                }.finish()
        } else {
            DebugTuple(f, "Err").fieldWith { checkNotNull(error).debugFmt(it) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LanguageListResult) return false
        return value == other.value && error == other.error
    }

    override fun hashCode(): Int = 31 * (value?.hashCode() ?: 0) + (error?.hashCode() ?: 0)

    override fun toString(): String = debugString()

    public companion object {
        public fun ok(value: List<Language>): LanguageListResult =
            LanguageListResult(value = value.toList(), error = null)

        public fun err(error: WhoamiError): LanguageListResult =
            LanguageListResult(value = null, error = error)

        internal fun fromRust(result: WhoamiRustResult<List<Language>>): LanguageListResult =
            when (result) {
                is RustResult.Ok -> ok(result.value)
                is RustResult.Err -> err(result.error)
            }
    }
}
