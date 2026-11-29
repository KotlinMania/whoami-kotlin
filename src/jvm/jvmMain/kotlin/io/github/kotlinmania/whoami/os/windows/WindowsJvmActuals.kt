@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object OsWindowsJniBridge {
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
        val stream = OsWindowsJniBridge::class.java.classLoader?.getResourceAsStream(resourcePath)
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
    external fun whoamiOsWindowsGetUserNameExW(
        nameFormat: Int,
        lpNameBuffer: Long,
        nSize: Long,
    ): Byte

    @JvmStatic
    external fun whoamiOsWindowsGetUserNameW(
        a: Long,
        b: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsWindowsGetUserPreferredUILanguages(
        dwFlags: Long,
        pulNumLanguages: Long,
        pwszLanguagesBuffer: Long,
        pcchLanguagesBuffer: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsWindowsGetNativeSystemInfo(systemInfo: Long)

    @JvmStatic
    external fun whoamiOsWindowsGetComputerNameExW(
        nameType: Int,
        lpBuffer: Long,
        nSize: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsWindowsDistroExternLoadLibraryExW(
        filename: Long,
        hfile: Long,
        dwflags: Long,
    ): Long

    @JvmStatic
    external fun whoamiOsWindowsDistroExternFreeLibrary(hmodule: Long): Int

    @JvmStatic
    external fun whoamiOsWindowsDistroExternGetProcAddress(
        hmodule: Long,
        procname: Long,
    ): Long

    @JvmStatic
    external fun whoamiOsWindowsCallRtlGetVersion(
        fnPtr: Long,
        versionPtr: Long,
    ): Int

    @JvmStatic
    external fun whoamiOsWindowsLastError(): Int
}

internal actual fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar =
    OsWindowsJniBridge.whoamiOsWindowsGetUserNameExW(a.toInt(), b.rawAddress, c.rawAddress).toUByte()

internal actual fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt = OsWindowsJniBridge.whoamiOsWindowsGetUserNameW(a.rawAddress, b.rawAddress)

internal actual fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt =
    OsWindowsJniBridge.whoamiOsWindowsGetUserPreferredUILanguages(
        dwFlags.toLong(),
        pulNumLanguages.rawAddress,
        pwszLanguagesBuffer.rawAddress,
        pcchLanguagesBuffer.rawAddress,
    )

internal actual fun getNativeSystemInfo(systemInfo: MutPtr) {
    OsWindowsJniBridge.whoamiOsWindowsGetNativeSystemInfo(systemInfo.rawAddress)
}

internal actual fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt = OsWindowsJniBridge.whoamiOsWindowsGetComputerNameExW(a.toInt(), b.rawAddress, c.rawAddress)

internal actual fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr =
    MutPtr(
        OsWindowsJniBridge.whoamiOsWindowsDistroExternLoadLibraryExW(
            filename.rawAddress,
            hfile.rawAddress,
            dwflags.toLong(),
        ),
    )

internal actual fun distroExternFreeLibrary(hmodule: MutPtr): Int =
    OsWindowsJniBridge.whoamiOsWindowsDistroExternFreeLibrary(hmodule.rawAddress)

internal actual fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr =
    MutPtr(OsWindowsJniBridge.whoamiOsWindowsDistroExternGetProcAddress(hmodule.rawAddress, procname.rawAddress))

internal actual fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt = OsWindowsJniBridge.whoamiOsWindowsCallRtlGetVersion(fnPtr.rawAddress, versionPtr.rawAddress).toUInt()

internal actual fun windowsLastError(): Int = OsWindowsJniBridge.whoamiOsWindowsLastError()
