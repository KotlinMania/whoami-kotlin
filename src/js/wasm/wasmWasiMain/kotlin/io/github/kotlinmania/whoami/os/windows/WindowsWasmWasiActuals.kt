@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

internal actual fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsGetUserNameExW")

internal actual fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsGetUserNameW")

internal actual fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsGetUserPreferredUILanguages")

internal actual fun getNativeSystemInfo(systemInfo: MutPtr): Unit = throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsGetNativeSystemInfo")

internal actual fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsGetComputerNameExW")

internal actual fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsDistroExternLoadLibraryExW")

internal actual fun distroExternFreeLibrary(hmodule: MutPtr): Int =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsDistroExternFreeLibrary")

internal actual fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsDistroExternGetProcAddress")

internal actual fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt =
    throw UnsupportedOperationException("WasmWasi FFI is not available for whoamiOsWindowsCallRtlGetVersion")

internal actual fun windowsLastError(): Int = 38
