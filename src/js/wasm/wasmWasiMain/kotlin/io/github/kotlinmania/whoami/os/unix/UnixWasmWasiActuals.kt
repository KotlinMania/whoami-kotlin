@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

internal actual fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixGetpwuidR")

internal actual fun geteuid(): UInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixGeteuid")

internal actual fun gethostname(
    name: MutPtr,
    len: ULong,
): Int =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixGethostname")

internal actual fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixCFStringGetCString")

internal actual fun cFStringGetLength(theString: MutPtr): CLong =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixCFStringGetLength")

internal actual fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixCFStringGetMaximumSizeForEncoding")

internal actual fun cFRelease(cf: ConstPtr): Unit = throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixCFRelease")

internal actual fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixSCDynamicStoreCopyComputerName")

internal actual fun unameExternUname(buf1: MutPtr): CInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsUnixUnameExternUname")

internal actual fun unixLastErrno(): Int = 38

internal actual fun unixGetenv(name: ConstPtr): ConstPtr = ConstPtr(0L)

internal actual fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long = -1L

internal actual fun unixHostKind(): Int = 11

internal actual fun webWindowUserAgent(): String? = null

internal actual fun webWindowHostname(): String? = null

internal actual fun webWindowLanguages(): String? = null
