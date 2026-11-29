@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object OsWindowsJniBridge {
    init {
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
