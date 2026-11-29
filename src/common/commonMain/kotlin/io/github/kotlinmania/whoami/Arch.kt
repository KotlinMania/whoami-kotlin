// port-lint: source arch.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal typealias WhoamiRustResult<T> = Result<T>

/**
 * The address width of a CPU architecture.
 */
public enum class Width {
    /**
     * 32 bits.
     */
    Bits32,

    /**
     * 64 bits.
     */
    Bits64,
    ;

    public fun fmt(f: StringBuilder) {
        f.append(
            when (this) {
                Bits32 -> "32 bits"
                Bits64 -> "64 bits"
            },
        )
    }

    public fun debugFmt(f: StringBuilder) {
        DebugTuple(f, name).finish()
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun toString(): String = buildString { fmt(this) }
}

/**
 * The architecture of a CPU.
 */
public sealed class Arch {
    /**
     * ARMv5.
     */
    public data object ArmV5 : Arch()

    /**
     * ARMv6. Sometimes just referred to as ARM.
     */
    public data object ArmV6 : Arch()

    /**
     * ARMv7. May or may not support Neon or Thumb.
     */
    public data object ArmV7 : Arch()

    /**
     * ARM64, also known as aarch64.
     */
    public data object Arm64 : Arch()

    /**
     * i386, or x86.
     */
    public data object I386 : Arch()

    /**
     * i586, or x86.
     */
    public data object I586 : Arch()

    /**
     * i686, or x86.
     */
    public data object I686 : Arch()

    /**
     * 64-bit x86 or Amd64.
     */
    public data object X64 : Arch()

    /**
     * MIPS.
     */
    public data object Mips : Arch()

    /**
     * MIPS, little-endian.
     */
    public data object MipsEl : Arch()

    /**
     * MIPS64.
     */
    public data object Mips64 : Arch()

    /**
     * MIPS64, little-endian.
     */
    public data object Mips64El : Arch()

    /**
     * PowerPC.
     */
    public data object PowerPc : Arch()

    /**
     * PowerPC64.
     */
    public data object PowerPc64 : Arch()

    /**
     * PowerPC64LE.
     */
    public data object PowerPc64Le : Arch()

    /**
     * 32-bit RISC-V.
     */
    public data object Riscv32 : Arch()

    /**
     * 64-bit RISC-V.
     */
    public data object Riscv64 : Arch()

    /**
     * S390x.
     */
    public data object S390x : Arch()

    /**
     * SPARC.
     */
    public data object Sparc : Arch()

    /**
     * SPARC64.
     */
    public data object Sparc64 : Arch()

    /**
     * 32-bit Web Assembly.
     */
    public data object Wasm32 : Arch()

    /**
     * 64-bit Web Assembly.
     */
    public data object Wasm64 : Arch()

    /**
     * Unknown architecture.
     */
    public data class Unknown(
        public val arch: String,
    ) : Arch()

    public fun fmt(f: StringBuilder) {
        if (this is Unknown) {
            f.append("Unknown: ")
        }
        f.append(
            when (this) {
                ArmV5 -> "armv5"
                ArmV6 -> "armv6"
                ArmV7 -> "armv7"
                Arm64 -> "arm64"
                I386 -> "i386"
                I586 -> "i586"
                I686 -> "i686"
                Mips -> "mips"
                MipsEl -> "mipsel"
                Mips64 -> "mips64"
                Mips64El -> "mips64el"
                PowerPc -> "powerpc"
                PowerPc64 -> "powerpc64"
                PowerPc64Le -> "powerpc64le"
                Riscv32 -> "riscv32"
                Riscv64 -> "riscv64"
                S390x -> "s390x"
                Sparc -> "sparc"
                Sparc64 -> "sparc64"
                Wasm32 -> "wasm32"
                Wasm64 -> "wasm64"
                X64 -> "x86_64"
                is Unknown -> arch
            },
        )
    }

    public fun debugFmt(f: StringBuilder) {
        when (this) {
            ArmV5 -> DebugTuple(f, "ArmV5").finish()
            ArmV6 -> DebugTuple(f, "ArmV6").finish()
            ArmV7 -> DebugTuple(f, "ArmV7").finish()
            Arm64 -> DebugTuple(f, "Arm64").finish()
            I386 -> DebugTuple(f, "I386").finish()
            I586 -> DebugTuple(f, "I586").finish()
            I686 -> DebugTuple(f, "I686").finish()
            X64 -> DebugTuple(f, "X64").finish()
            Mips -> DebugTuple(f, "Mips").finish()
            MipsEl -> DebugTuple(f, "MipsEl").finish()
            Mips64 -> DebugTuple(f, "Mips64").finish()
            Mips64El -> DebugTuple(f, "Mips64El").finish()
            PowerPc -> DebugTuple(f, "PowerPc").finish()
            PowerPc64 -> DebugTuple(f, "PowerPc64").finish()
            PowerPc64Le -> DebugTuple(f, "PowerPc64Le").finish()
            Riscv32 -> DebugTuple(f, "Riscv32").finish()
            Riscv64 -> DebugTuple(f, "Riscv64").finish()
            S390x -> DebugTuple(f, "S390x").finish()
            Sparc -> DebugTuple(f, "Sparc").finish()
            Sparc64 -> DebugTuple(f, "Sparc64").finish()
            Wasm32 -> DebugTuple(f, "Wasm32").finish()
            Wasm64 -> DebugTuple(f, "Wasm64").finish()
            is Unknown -> DebugTuple(f, "Unknown").fieldWith { appendDebugString(it, arch) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    public fun clone(): Arch = if (this is Unknown) copy() else this

    final override fun toString(): String = buildString { fmt(this) }

    /**
     * Get the width of this architecture.
     */
    public fun width(): WidthResult =
        when (this) {
            ArmV5,
            ArmV6,
            ArmV7,
            I386,
            I586,
            I686,
            Mips,
            MipsEl,
            PowerPc,
            Riscv32,
            Sparc,
            Wasm32,
            -> WidthResult.ok(Width.Bits32)

            Arm64,
            Mips64,
            Mips64El,
            PowerPc64,
            PowerPc64Le,
            Riscv64,
            S390x,
            Sparc64,
            Wasm64,
            X64,
            -> WidthResult.ok(Width.Bits64)

            is Unknown ->
                WidthResult.err(
                    WhoamiError.new(
                        ErrorKind.InvalidData,
                        "Tried getting width of unknown arch ($arch)",
                    ),
                )
        }
}

/**
 * Classification of I/O and system query errors returned by fallible whoami operations.
 */
public enum class ErrorKind {
    /**
     * An entity or system record was not found.
     */
    NotFound,

    /**
     * The operation lacked the necessary privileges to complete.
     */
    PermissionDenied,

    /**
     * Data read from the system was not valid for the operation.
     */
    InvalidData,

    /**
     * This operation is unsupported on the current platform.
     */
    Unsupported,

    /**
     * Any other I/O error not part of the specific categories above.
     */
    Other,
    ;

    public fun fmt(f: StringBuilder) {
        f.append(
            when (this) {
                NotFound -> "entity not found"
                PermissionDenied -> "permission denied"
                InvalidData -> "invalid data"
                Unsupported -> "unsupported"
                Other -> "other error"
            },
        )
    }

    public fun debugFmt(f: StringBuilder) {
        DebugTuple(f, name).finish()
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun toString(): String = buildString { fmt(this) }
}

/**
 * Concrete value error returned by fallible whoami operations without exposing `Throwable`
 * subclasses across Swift Export boundaries.
 */
public class WhoamiError internal constructor(
    public val kind: ErrorKind,
    public val message: String,
    public val rawOsError: Int? = null,
) {
    public fun kind(): ErrorKind = kind

    public fun rawOsError(): Int? = rawOsError

    public fun fmt(f: StringBuilder) {
        if (message.isNotEmpty()) {
            f.append(message)
        } else {
            kind.fmt(f)
        }
    }

    public fun debugFmt(f: StringBuilder) {
        val debug = DebugStruct(f, "Error")
        debug.fieldWith("kind") { kind.debugFmt(it) }
        debug.fieldWith("message") { appendDebugString(it, message) }
        if (rawOsError != null) {
            debug.field("code", rawOsError)
        }
        debug.finish()
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WhoamiError) return false
        return kind == other.kind && message == other.message && rawOsError == other.rawOsError
    }

    override fun hashCode(): Int {
        var result = kind.hashCode()
        result = 31 * result + message.hashCode()
        result = 31 * result + (rawOsError ?: 0)
        return result
    }

    override fun toString(): String = buildString { fmt(this) }

    public companion object {
        public fun new(
            kind: ErrorKind,
            message: String,
        ): WhoamiError = WhoamiError(kind = kind, message = message, rawOsError = null)

        public fun from(kind: ErrorKind): WhoamiError =
            WhoamiError(kind = kind, message = kind.toString(), rawOsError = null)

        public fun fromRawOsError(code: Int): WhoamiError {
            val mappedKind =
                when (code) {
                    2 -> ErrorKind.NotFound
                    13 -> ErrorKind.PermissionDenied
                    22 -> ErrorKind.InvalidData
                    38, 45, 95 -> ErrorKind.Unsupported
                    else -> ErrorKind.Other
                }
            return WhoamiError(
                kind = mappedKind,
                message = "os error $code",
                rawOsError = code,
            )
        }
    }
}

internal class WhoamiException(
    message: String,
) : IllegalStateException(message)

/**
 * Concrete outcome of [Arch.width].
 */
public class WidthResult internal constructor(
    public val value: Width?,
    public val error: WhoamiError?,
) {
    init {
        require((value == null) != (error == null)) {
            "WidthResult must carry exactly one of value or error"
        }
    }

    public val isSuccess: Boolean
        get() = error == null

    public val isFailure: Boolean
        get() = error != null

    public fun isOk(): Boolean = error == null

    public fun isErr(): Boolean = error != null

    public fun getOrNull(): Width? = value

    public fun errorOrNull(): WhoamiError? = error

    public fun getOrThrow(): Width {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException(err.toString())
    }

    public fun unwrap(): Width = getOrThrow()

    public fun expect(message: String): Width {
        val current = value
        if (current != null) return current
        val err = checkNotNull(error)
        throw WhoamiException("$message: $err")
    }

    public fun unwrapErr(): WhoamiError =
        error ?: throw WhoamiException("called unwrapErr on a successful WidthResult: $value")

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
        if (other !is WidthResult) return false
        return value == other.value && error == other.error
    }

    override fun hashCode(): Int = 31 * (value?.hashCode() ?: 0) + (error?.hashCode() ?: 0)

    override fun toString(): String = debugString()

    public companion object {
        public fun ok(value: Width): WidthResult = WidthResult(value = value, error = null)

        public fun err(error: WhoamiError): WidthResult = WidthResult(value = null, error = error)

        internal fun fromRust(result: WhoamiRustResult<Width>): WidthResult =
            when (result) {
                is RustResult.Ok -> ok(result.value)
                is RustResult.Err -> err(result.error)
            }
    }
}

internal fun appendDebugString(
    out: StringBuilder,
    value: String,
) {
    out.append('"')
    for (ch in value) {
        when (ch) {
            '\\' -> out.append("\\\\")
            '"' -> out.append("\\\"")
            '\n' -> out.append("\\n")
            '\r' -> out.append("\\r")
            '\t' -> out.append("\\t")
            else -> out.append(ch)
        }
    }
    out.append('"')
}
