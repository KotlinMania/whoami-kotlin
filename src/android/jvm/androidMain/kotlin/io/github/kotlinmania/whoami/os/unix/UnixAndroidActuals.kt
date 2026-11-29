@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object OsUnixJniBridge {
    init {
        System.loadLibrary("whoami_jni")
    }

    @JvmStatic
    external fun whoamiOsUnixGetpwuidR(
        uid: Int,
        pwd: Long,
        buf: Long,
        buflen: Long,
        result: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsUnixGeteuid(): Int

    @JvmStatic
    external fun whoamiOsUnixGethostname(
        name: Long,
        len: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsUnixCFStringGetCString(
        theString: Long,
        buffer: Long,
        bufferSize: Long,
        encoding: Int,
    ): Byte

    @JvmStatic
    external fun whoamiOsUnixCFStringGetLength(theString: Long): Long

    @JvmStatic
    external fun whoamiOsUnixCFStringGetMaximumSizeForEncoding(
        length: Long,
        encoding: Int,
    ): Long

    @JvmStatic
    external fun whoamiOsUnixCFRelease(cf: Long)

    @JvmStatic
    external fun whoamiOsUnixSCDynamicStoreCopyComputerName(
        store: Long,
        encoding: Long,
    ): Long

    @JvmStatic
    external fun whoamiOsUnixUnameExternUname(buf1: Long): Int

    @JvmStatic
    external fun whoamiOsUnixLastErrno(): Int

    @JvmStatic
    external fun whoamiOsUnixGetenv(name: Long): Long

    @JvmStatic
    external fun whoamiOsUnixReadFile(
        path: Long,
        buf: Long,
        cap: Long,
    ): Long

    @JvmStatic
    external fun whoamiOsUnixHostKind(): Int
}

internal actual fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int =
    OsUnixJniBridge.whoamiOsUnixGetpwuidR(
        uid.toInt(),
        pwd.rawAddress,
        buf.rawAddress,
        buflen.toLong(),
        result.rawAddress,
    )

internal actual fun geteuid(): UInt = OsUnixJniBridge.whoamiOsUnixGeteuid().toUInt()

internal actual fun gethostname(
    name: MutPtr,
    len: ULong,
): Int = OsUnixJniBridge.whoamiOsUnixGethostname(name.rawAddress, len.toLong())

internal actual fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar =
    OsUnixJniBridge
        .whoamiOsUnixCFStringGetCString(
            theString.rawAddress,
            buffer.rawAddress,
            bufferSize,
            encoding.toInt(),
        ).toUByte()

internal actual fun cFStringGetLength(theString: MutPtr): CLong =
    OsUnixJniBridge.whoamiOsUnixCFStringGetLength(theString.rawAddress)

internal actual fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong = OsUnixJniBridge.whoamiOsUnixCFStringGetMaximumSizeForEncoding(length, encoding.toInt())

internal actual fun cFRelease(cf: ConstPtr) {
    OsUnixJniBridge.whoamiOsUnixCFRelease(cf.rawAddress)
}

internal actual fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr = MutPtr(OsUnixJniBridge.whoamiOsUnixSCDynamicStoreCopyComputerName(store.rawAddress, encoding.rawAddress))

internal actual fun unameExternUname(buf1: MutPtr): CInt =
    OsUnixJniBridge.whoamiOsUnixUnameExternUname(buf1.rawAddress)

internal actual fun unixLastErrno(): Int = OsUnixJniBridge.whoamiOsUnixLastErrno()

internal actual fun unixGetenv(name: ConstPtr): ConstPtr =
    ConstPtr(OsUnixJniBridge.whoamiOsUnixGetenv(name.rawAddress))

internal actual fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long = OsUnixJniBridge.whoamiOsUnixReadFile(path.rawAddress, buf.rawAddress, cap.toLong())

internal actual fun unixHostKind(): Int = OsUnixJniBridge.whoamiOsUnixHostKind()

internal actual fun webWindowUserAgent(): String? = null

internal actual fun webWindowHostname(): String? = null

internal actual fun webWindowLanguages(): String? = null
