@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun(
    "() => { if (typeof globalThis.__km_napi_whoami !== 'undefined') return globalThis.__km_napi_whoami !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_whoami = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_whoami = null; return false; } try { globalThis.__km_napi_whoami = req('@kotlinmania/whoami-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['whoami_native.node', 'build/node-ffi/whoami_native.node', 'build/node-ffi/release/whoami_native.node', 'build/node-ffi/debug/whoami_native.node', 'src/js/node-whoami/build/Release/whoami_native.node', 'src/js/node-whoami/build/Debug/whoami_native.node', 'src/js/node-whoami/dist/build/Release/whoami_native.node', 'src/js/node-whoami/dist/build/Debug/whoami_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_whoami = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_whoami = null; return false; }",
)
private external fun initOsUnixNapiAddon(): Boolean

@JsFun("() => typeof globalThis !== 'undefined' && globalThis.kmCoreNapiV2 != null")
private external fun wasmIsKmCoreNapiActive(): Boolean

private val osUnixNapiAvailable: Boolean = initOsUnixNapiAddon()

@JsFun("(p0, p1, p2, p3, p4) => globalThis.__km_napi_whoami.whoamiOsUnixGetpwuidR(p0, p1, p2, p3, p4)")
private external fun wasmWhoamiOsUnixGetpwuidR(
    p0: Int,
    p1: String,
    p2: String,
    p3: String,
    p4: String,
): Int

@JsFun("() => globalThis.__km_napi_whoami.whoamiOsUnixGeteuid()")
private external fun wasmWhoamiOsUnixGeteuid(): Int

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsUnixGethostname(p0, p1)")
private external fun wasmWhoamiOsUnixGethostname(
    p0: String,
    p1: String,
): Int

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_whoami.whoamiOsUnixCFStringGetCString(p0, p1, p2, p3)")
private external fun wasmWhoamiOsUnixCFStringGetCString(
    p0: String,
    p1: String,
    p2: String,
    p3: Int,
): Int

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsUnixCFStringGetLength(p0)")
private external fun wasmWhoamiOsUnixCFStringGetLength(p0: String): String

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsUnixCFStringGetMaximumSizeForEncoding(p0, p1)")
private external fun wasmWhoamiOsUnixCFStringGetMaximumSizeForEncoding(
    p0: String,
    p1: Int,
): String

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsUnixCFRelease(p0)")
private external fun wasmWhoamiOsUnixCFRelease(p0: String)

@JsFun("(p0, p1) => globalThis.__km_napi_whoami.whoamiOsUnixSCDynamicStoreCopyComputerName(p0, p1)")
private external fun wasmWhoamiOsUnixSCDynamicStoreCopyComputerName(
    p0: String,
    p1: String,
): String

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsUnixUnameExternUname(p0)")
private external fun wasmWhoamiOsUnixUnameExternUname(p0: String): Int

@JsFun("() => globalThis.__km_napi_whoami.whoamiOsUnixLastErrno()")
private external fun wasmWhoamiOsUnixLastErrno(): Int

@JsFun("(p0) => globalThis.__km_napi_whoami.whoamiOsUnixGetenv(p0)")
private external fun wasmWhoamiOsUnixGetenv(p0: String): String

@JsFun("(p0, p1, p2) => globalThis.__km_napi_whoami.whoamiOsUnixReadFile(p0, p1, p2)")
private external fun wasmWhoamiOsUnixReadFile(
    p0: String,
    p1: String,
    p2: String,
): String

@JsFun("() => globalThis.__km_napi_whoami.whoamiOsUnixHostKind()")
private external fun wasmWhoamiOsUnixHostKind(): Int

@JsFun("() => (typeof window !== 'undefined' && window.navigator && typeof window.navigator.userAgent === 'string') ? window.navigator.userAgent : null")
private external fun wasmWebUserAgent(): String?

@JsFun("() => (typeof window !== 'undefined' && window.document && window.document.location && typeof window.document.location.hostname === 'string') ? window.document.location.hostname : null")
private external fun wasmWebHostname(): String?

@JsFun("() => (typeof window !== 'undefined' && window.navigator && Array.isArray(window.navigator.languages)) ? window.navigator.languages.join(';') : null")
private external fun wasmWebLanguages(): String?

internal actual fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixGetpwuidR(
            uid.toInt(),
            pwd.rawAddress.toString(),
            buf.rawAddress.toString(),
            buflen.toString(),
            result.rawAddress.toString(),
        )
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun geteuid(): UInt =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixGeteuid().toUInt()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun gethostname(
    name: MutPtr,
    len: ULong,
): Int =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixGethostname(name.rawAddress.toString(), len.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixCFStringGetCString(
            theString.rawAddress.toString(),
            buffer.rawAddress.toString(),
            bufferSize.toString(),
            encoding.toInt(),
        ).toUByte()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetLength(theString: MutPtr): CLong =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixCFStringGetLength(theString.rawAddress.toString()).toLong()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixCFStringGetMaximumSizeForEncoding(length.toString(), encoding.toInt()).toLong()
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun cFRelease(cf: ConstPtr) {
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixCFRelease(cf.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr =
    if (osUnixNapiAvailable) {
        MutPtr(wasmWhoamiOsUnixSCDynamicStoreCopyComputerName(store.rawAddress.toString(), encoding.rawAddress.toString()).toLong())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun unameExternUname(buf1: MutPtr): CInt =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixUnameExternUname(buf1.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }

internal actual fun unixLastErrno(): Int =
    if (osUnixNapiAvailable) wasmWhoamiOsUnixLastErrno() else 38

internal actual fun unixGetenv(name: ConstPtr): ConstPtr =
    if (osUnixNapiAvailable) ConstPtr(wasmWhoamiOsUnixGetenv(name.rawAddress.toString()).toLong()) else ConstPtr(0L)

internal actual fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long =
    if (osUnixNapiAvailable) {
        wasmWhoamiOsUnixReadFile(path.rawAddress.toString(), buf.rawAddress.toString(), cap.toString()).toLong()
    } else {
        -1L
    }

internal actual fun unixHostKind(): Int =
    if (osUnixNapiAvailable && wasmIsKmCoreNapiActive()) {
        wasmWhoamiOsUnixHostKind()
    } else {
        10
    }

internal actual fun webWindowUserAgent(): String? = wasmWebUserAgent()

internal actual fun webWindowHostname(): String? = wasmWebHostname()

internal actual fun webWindowLanguages(): String? = wasmWebLanguages()
