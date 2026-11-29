@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object OsUnixJniBridge {
    init {
        loadNativeLibrary()
    }

    private fun loadNativeLibrary() {
        val osRaw = System.getProperty("os.name", "").lowercase()
        val archRaw = System.getProperty("os.arch", "").lowercase()
        val hostPlatform =
            when {
                osRaw.contains("win") -> "windows"
                osRaw.contains("mac") || osRaw.contains("darwin") -> "macos"
                else -> "linux"
            }
        val hostArch =
            when {
                archRaw == "aarch64" || archRaw == "arm64" -> "aarch64"
                archRaw == "amd64" || archRaw == "x86_64" -> "x86_64"
                else -> archRaw
            }
        val libFileName =
            when (hostPlatform) {
                "windows" -> "whoami_jni.dll"
                "macos" -> "libwhoami_jni.dylib"
                else -> "libwhoami_jni.so"
            }
        val pathSep = System.getProperty("path.separator", ":")
        val libPathProp = System.getProperty("java.library.path", "")
        for (dirEntry in libPathProp.split(pathSep)) {
            if (dirEntry.isEmpty()) continue
            val candidate = java.io.File(dirEntry, libFileName)
            if (candidate.isFile) {
                System.load(candidate.absolutePath)
                return
            }
        }
        val resourcePath = "io/github/kotlinmania/whoami/native/$hostPlatform-$hostArch/$libFileName"
        val stream = OsUnixJniBridge::class.java.classLoader?.getResourceAsStream(resourcePath)
        if (stream != null) {
            val suffix = "." + libFileName.substringAfterLast('.')
            val extracted =
                java.nio.file.Files
                    .createTempFile("whoami_jni-", suffix)
                    .toFile()
            extracted.deleteOnExit()
            stream.use { input ->
                extracted.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            System.load(extracted.absolutePath)
            return
        }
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
