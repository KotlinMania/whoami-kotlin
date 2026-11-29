@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixCFRelease
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixCFStringGetCString
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixCFStringGetLength
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixCFStringGetMaximumSizeForEncoding
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixGetenv
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixGeteuid
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixGethostname
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixGetpwuidR
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixHostKind
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixLastErrno
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixReadFile
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixSCDynamicStoreCopyComputerName
import io.github.kotlinmania.whoami.os.unix.cinterop.whoamiOsUnixUnameExternUname
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toLong

internal actual fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int =
    whoamiOsUnixGetpwuidR(
        uid,
        pwd.rawAddress.toCPointer<ByteVar>(),
        buf.rawAddress.toCPointer<ByteVar>(),
        buflen,
        result.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun geteuid(): UInt = whoamiOsUnixGeteuid()

internal actual fun gethostname(
    name: MutPtr,
    len: ULong,
): Int = whoamiOsUnixGethostname(name.rawAddress.toCPointer<ByteVar>(), len)

internal actual fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar =
    whoamiOsUnixCFStringGetCString(
        theString.rawAddress.toCPointer<ByteVar>(),
        buffer.rawAddress.toCPointer<ByteVar>(),
        bufferSize,
        encoding,
    )

internal actual fun cFStringGetLength(theString: MutPtr): CLong =
    whoamiOsUnixCFStringGetLength(theString.rawAddress.toCPointer<ByteVar>())

internal actual fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong = whoamiOsUnixCFStringGetMaximumSizeForEncoding(length, encoding)

internal actual fun cFRelease(cf: ConstPtr) {
    whoamiOsUnixCFRelease(cf.rawAddress.toCPointer<ByteVar>())
}

internal actual fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr =
    MutPtr(
        whoamiOsUnixSCDynamicStoreCopyComputerName(
            store.rawAddress.toCPointer<ByteVar>(),
            encoding.rawAddress.toCPointer<ByteVar>(),
        )?.toLong() ?: 0L,
    )

internal actual fun unameExternUname(buf1: MutPtr): CInt =
    whoamiOsUnixUnameExternUname(buf1.rawAddress.toCPointer<ByteVar>())

internal actual fun unixLastErrno(): Int = whoamiOsUnixLastErrno()

internal actual fun unixGetenv(name: ConstPtr): ConstPtr =
    ConstPtr(whoamiOsUnixGetenv(name.rawAddress.toCPointer<ByteVar>())?.toLong() ?: 0L)

internal actual fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long =
    whoamiOsUnixReadFile(
        path.rawAddress.toCPointer<ByteVar>(),
        buf.rawAddress.toCPointer<ByteVar>(),
        cap,
    )

internal actual fun unixHostKind(): Int = whoamiOsUnixHostKind()

internal actual fun webWindowUserAgent(): String? = null

internal actual fun webWindowHostname(): String? = null

internal actual fun webWindowLanguages(): String? = null
