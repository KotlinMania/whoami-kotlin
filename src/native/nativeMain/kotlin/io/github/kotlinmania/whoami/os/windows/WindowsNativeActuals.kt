@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsCallRtlGetVersion
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsDistroExternFreeLibrary
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsDistroExternGetProcAddress
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsDistroExternLoadLibraryExW
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsGetComputerNameExW
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsGetNativeSystemInfo
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsGetUserNameExW
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsGetUserNameW
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsGetUserPreferredUILanguages
import io.github.kotlinmania.whoami.os.windows.cinterop.whoamiOsWindowsLastError
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toLong

internal actual fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar =
    whoamiOsWindowsGetUserNameExW(
        a.toInt(),
        b.rawAddress.toCPointer<ByteVar>(),
        c.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt =
    whoamiOsWindowsGetUserNameW(
        a.rawAddress.toCPointer<ByteVar>(),
        b.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt =
    whoamiOsWindowsGetUserPreferredUILanguages(
        dwFlags,
        pulNumLanguages.rawAddress.toCPointer<ByteVar>(),
        pwszLanguagesBuffer.rawAddress.toCPointer<ByteVar>(),
        pcchLanguagesBuffer.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun getNativeSystemInfo(systemInfo: MutPtr) {
    whoamiOsWindowsGetNativeSystemInfo(systemInfo.rawAddress.toCPointer<ByteVar>())
}

internal actual fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt =
    whoamiOsWindowsGetComputerNameExW(
        a.toInt(),
        b.rawAddress.toCPointer<ByteVar>(),
        c.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr =
    MutPtr(
        whoamiOsWindowsDistroExternLoadLibraryExW(
            filename.rawAddress.toCPointer<ByteVar>(),
            hfile.rawAddress.toCPointer<ByteVar>(),
            dwflags,
        )?.toLong() ?: 0L,
    )

internal actual fun distroExternFreeLibrary(hmodule: MutPtr): Int =
    whoamiOsWindowsDistroExternFreeLibrary(hmodule.rawAddress.toCPointer<ByteVar>())

internal actual fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr =
    MutPtr(
        whoamiOsWindowsDistroExternGetProcAddress(
            hmodule.rawAddress.toCPointer<ByteVar>(),
            procname.rawAddress.toCPointer<ByteVar>(),
        )?.toLong() ?: 0L,
    )

internal actual fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt =
    whoamiOsWindowsCallRtlGetVersion(
        fnPtr.rawAddress.toCPointer<ByteVar>(),
        versionPtr.rawAddress.toCPointer<ByteVar>(),
    )

internal actual fun windowsLastError(): Int = whoamiOsWindowsLastError()
