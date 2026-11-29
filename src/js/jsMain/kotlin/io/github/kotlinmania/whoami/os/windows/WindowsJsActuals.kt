@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private val osWindowsNapiAddon: dynamic =
    js(
        "(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_whoami !== 'undefined') return globalThis.__km_napi_whoami; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/whoami-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['whoami_native.node', 'build/node-ffi/whoami_native.node', 'build/node-ffi/release/whoami_native.node', 'build/node-ffi/debug/whoami_native.node', 'src/js/node-whoami/build/Release/whoami_native.node', 'src/js/node-whoami/build/Debug/whoami_native.node', 'src/js/node-whoami/dist/build/Release/whoami_native.node', 'src/js/node-whoami/dist/build/Debug/whoami_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = null; return null; })()",
    )

internal actual fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar =
    if (osWindowsNapiAddon != null) {
        (
            osWindowsNapiAddon.whoamiOsWindowsGetUserNameExW(
                a.toInt(),
                b.rawAddress.toString(),
                c.rawAddress.toString(),
            ) as Int
        ).toUByte()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt =
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsGetUserNameW(a.rawAddress.toString(), b.rawAddress.toString()) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt =
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsGetUserPreferredUILanguages(
            dwFlags.toString(),
            pulNumLanguages.rawAddress.toString(),
            pwszLanguagesBuffer.rawAddress.toString(),
            pcchLanguagesBuffer.rawAddress.toString(),
        ) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun getNativeSystemInfo(systemInfo: MutPtr) {
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsGetNativeSystemInfo(systemInfo.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt =
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsGetComputerNameExW(
            a.toInt(),
            b.rawAddress.toString(),
            c.rawAddress.toString(),
        ) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr =
    if (osWindowsNapiAddon != null) {
        MutPtr(
            (
                osWindowsNapiAddon.whoamiOsWindowsDistroExternLoadLibraryExW(
                    filename.rawAddress.toString(),
                    hfile.rawAddress.toString(),
                    dwflags.toString(),
                ) as String
            ).toLong(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternFreeLibrary(hmodule: MutPtr): Int =
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsDistroExternFreeLibrary(hmodule.rawAddress.toString()) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr =
    if (osWindowsNapiAddon != null) {
        MutPtr(
            (
                osWindowsNapiAddon.whoamiOsWindowsDistroExternGetProcAddress(
                    hmodule.rawAddress.toString(),
                    procname.rawAddress.toString(),
                ) as String
            ).toLong(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt =
    if (osWindowsNapiAddon != null) {
        (
            osWindowsNapiAddon.whoamiOsWindowsCallRtlGetVersion(
                fnPtr.rawAddress.toString(),
                versionPtr.rawAddress.toString(),
            ) as Int
        ).toUInt()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun windowsLastError(): Int =
    if (osWindowsNapiAddon != null) {
        osWindowsNapiAddon.whoamiOsWindowsLastError() as Int
    } else {
        38
    }
