@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun(
    "() => { if (typeof globalThis.__km_napi_whoami !== 'undefined') return globalThis.__km_napi_whoami !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_whoami = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_whoami = null; return false; } try { globalThis.__km_napi_whoami = req('@kotlinmania/whoami-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['whoami_native.node', 'build/node-ffi/whoami_native.node', 'build/node-ffi/release/whoami_native.node', 'build/node-ffi/debug/whoami_native.node', 'src/js/node-whoami/build/Release/whoami_native.node', 'src/js/node-whoami/build/Debug/whoami_native.node', 'src/js/node-whoami/dist/build/Release/whoami_native.node', 'src/js/node-whoami/dist/build/Debug/whoami_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_whoami = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_whoami = null; return false; }",
)
private external fun initOsWindowsNapiAddon(): Boolean

private val osWindowsNapiAvailable: Boolean = initOsWindowsNapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_whoami.whoamiOsWindowsGetUserNameExW(p0, p1, p2)")
private external fun wasmWhoamiOsWindowsGetUserNameExW(
    p0: Int,
    p1: String,
    p2: String,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsWindowsGetUserNameW(p0, p1)")
private external fun wasmWhoamiOsWindowsGetUserNameW(
    p0: String,
    p1: String,
): Int

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_whoami.whoamiOsWindowsGetUserPreferredUILanguages(p0, p1, p2, p3)")
private external fun wasmWhoamiOsWindowsGetUserPreferredUILanguages(
    p0: String,
    p1: String,
    p2: String,
    p3: String,
): Int

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsWindowsGetNativeSystemInfo(p0)")
private external fun wasmWhoamiOsWindowsGetNativeSystemInfo(p0: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_whoami.whoamiOsWindowsGetComputerNameExW(p0, p1, p2)")
private external fun wasmWhoamiOsWindowsGetComputerNameExW(
    p0: Int,
    p1: String,
    p2: String,
): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_whoami.whoamiOsWindowsDistroExternLoadLibraryExW(p0, p1, p2)")
private external fun wasmWhoamiOsWindowsDistroExternLoadLibraryExW(
    p0: String,
    p1: String,
    p2: String,
): String

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsWindowsDistroExternFreeLibrary(p0)")
private external fun wasmWhoamiOsWindowsDistroExternFreeLibrary(p0: String): Int

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsWindowsDistroExternGetProcAddress(p0, p1)")
private external fun wasmWhoamiOsWindowsDistroExternGetProcAddress(
    p0: String,
    p1: String,
): String

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsWindowsCallRtlGetVersion(p0, p1)")
private external fun wasmWhoamiOsWindowsCallRtlGetVersion(
    p0: String,
    p1: String,
): Int

@JsFun("() => globalThis.__km_napi_whoami.whoamiOsWindowsLastError()")
private external fun wasmWhoamiOsWindowsLastError(): Int

internal actual fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsGetUserNameExW(a.toInt(), b.rawAddress.toString(), c.rawAddress.toString()).toUByte()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsGetUserNameW(a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsGetUserPreferredUILanguages(
            dwFlags.toString(),
            pulNumLanguages.rawAddress.toString(),
            pwszLanguagesBuffer.rawAddress.toString(),
            pcchLanguagesBuffer.rawAddress.toString(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getNativeSystemInfo(systemInfo: MutPtr) {
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsGetNativeSystemInfo(systemInfo.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsGetComputerNameExW(a.toInt(), b.rawAddress.toString(), c.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr =
    if (osWindowsNapiAvailable) {
        MutPtr(
            wasmWhoamiOsWindowsDistroExternLoadLibraryExW(
                filename.rawAddress.toString(),
                hfile.rawAddress.toString(),
                dwflags.toString(),
            ).toLong(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternFreeLibrary(hmodule: MutPtr): Int =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsDistroExternFreeLibrary(hmodule.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr =
    if (osWindowsNapiAvailable) {
        MutPtr(
            wasmWhoamiOsWindowsDistroExternGetProcAddress(
                hmodule.rawAddress.toString(),
                procname.rawAddress.toString(),
            ).toLong(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt =
    if (osWindowsNapiAvailable) {
        wasmWhoamiOsWindowsCallRtlGetVersion(fnPtr.rawAddress.toString(), versionPtr.rawAddress.toString()).toUInt()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun windowsLastError(): Int =
    if (osWindowsNapiAvailable) wasmWhoamiOsWindowsLastError() else 38
