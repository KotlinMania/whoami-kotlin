@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private val osUnixNapiAddon: dynamic =
    js(
        "(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_whoami !== 'undefined') return globalThis.__km_napi_whoami; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/whoami-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['whoami_native.node', 'build/node-ffi/whoami_native.node', 'build/node-ffi/release/whoami_native.node', 'build/node-ffi/debug/whoami_native.node', 'src/js/node-whoami/build/Release/whoami_native.node', 'src/js/node-whoami/build/Debug/whoami_native.node', 'src/js/node-whoami/dist/build/Release/whoami_native.node', 'src/js/node-whoami/dist/build/Debug/whoami_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_whoami = null; return null; })()",
    )

private fun isKmCoreNapiActive(): Boolean =
    js("Boolean(typeof globalThis !== 'undefined' && globalThis.kmCoreNapiV2 != null)") as Boolean

internal actual fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int =
    if (osUnixNapiAddon != null) {
        osUnixNapiAddon.whoamiOsUnixGetpwuidR(
            uid.toInt(),
            pwd.rawAddress.toString(),
            buf.rawAddress.toString(),
            buflen.toString(),
            result.rawAddress.toString(),
        ) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun geteuid(): UInt =
    if (osUnixNapiAddon != null) {
        (osUnixNapiAddon.whoamiOsUnixGeteuid() as Int).toUInt()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun gethostname(
    name: MutPtr,
    len: ULong,
): Int =
    if (osUnixNapiAddon != null) {
        osUnixNapiAddon.whoamiOsUnixGethostname(name.rawAddress.toString(), len.toString()) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar =
    if (osUnixNapiAddon != null) {
        (
            osUnixNapiAddon.whoamiOsUnixCFStringGetCString(
                theString.rawAddress.toString(),
                buffer.rawAddress.toString(),
                bufferSize.toString(),
                encoding.toInt(),
            ) as Int
        ).toUByte()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetLength(theString: MutPtr): CLong =
    if (osUnixNapiAddon != null) {
        (osUnixNapiAddon.whoamiOsUnixCFStringGetLength(theString.rawAddress.toString()) as String).toLong()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong =
    if (osUnixNapiAddon != null) {
        (
            osUnixNapiAddon.whoamiOsUnixCFStringGetMaximumSizeForEncoding(
                length.toString(),
                encoding.toInt(),
            ) as String
        ).toLong()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFRelease(cf: ConstPtr) {
    if (osUnixNapiAddon != null) {
        osUnixNapiAddon.whoamiOsUnixCFRelease(cf.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr =
    if (osUnixNapiAddon != null) {
        MutPtr(
            (
                osUnixNapiAddon.whoamiOsUnixSCDynamicStoreCopyComputerName(
                    store.rawAddress.toString(),
                    encoding.rawAddress.toString(),
                ) as String
            ).toLong(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun unameExternUname(buf1: MutPtr): CInt =
    if (osUnixNapiAddon != null) {
        osUnixNapiAddon.whoamiOsUnixUnameExternUname(buf1.rawAddress.toString()) as Int
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun unixLastErrno(): Int =
    if (osUnixNapiAddon != null) {
        osUnixNapiAddon.whoamiOsUnixLastErrno() as Int
    } else {
        38
    }

internal actual fun unixGetenv(name: ConstPtr): ConstPtr =
    if (osUnixNapiAddon != null) {
        ConstPtr((osUnixNapiAddon.whoamiOsUnixGetenv(name.rawAddress.toString()) as String).toLong())
    } else {
        ConstPtr(0L)
    }

internal actual fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long =
    if (osUnixNapiAddon != null) {
        (
            osUnixNapiAddon.whoamiOsUnixReadFile(
                path.rawAddress.toString(),
                buf.rawAddress.toString(),
                cap.toString(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun unixHostKind(): Int =
    if (osUnixNapiAddon != null && isKmCoreNapiActive()) {
        osUnixNapiAddon.whoamiOsUnixHostKind() as Int
    } else {
        10
    }

internal actual fun webWindowUserAgent(): String? =
    js("(typeof window !== 'undefined' && window.navigator && typeof window.navigator.userAgent === 'string') ? window.navigator.userAgent : null") as String?

internal actual fun webWindowHostname(): String? =
    js("(typeof window !== 'undefined' && window.document && window.document.location && typeof window.document.location.hostname === 'string') ? window.document.location.hostname : null") as String?

internal actual fun webWindowLanguages(): String? =
    js("(typeof window !== 'undefined' && window.navigator && Array.isArray(window.navigator.languages)) ? window.navigator.languages.join(';') : null") as String?
