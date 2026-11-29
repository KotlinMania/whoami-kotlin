@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.whoami.os

@JsFun("() => { return typeof window !== 'undefined' && window !== null; }")
private external fun wasmHasBrowserWindow(): Boolean

@JsFun(
    "() => { if (typeof window === 'undefined' || !window.navigator || !window.navigator.languages) return ''; return Array.prototype.slice.call(window.navigator.languages).map(String).join(';'); }",
)
private external fun wasmBrowserLanguagesJoined(): String

@JsFun(
    "() => { if (typeof window === 'undefined' || !window.navigator || typeof window.navigator.userAgent !== 'string') return null; return window.navigator.userAgent; }",
)
private external fun wasmBrowserUserAgent(): String?

@JsFun(
    "() => { if (typeof window === 'undefined' || !window.document || !window.document.location || typeof window.document.location.hostname !== 'string') return null; return window.document.location.hostname; }",
)
private external fun wasmBrowserDomain(): String?

internal actual fun platformTargetOs(): Target =
    if (wasmHasBrowserWindow()) {
        WebOs(
            hasWindow = ::wasmHasBrowserWindow,
            readNavigatorLanguages = {
                val joined = wasmBrowserLanguagesJoined()
                if (joined.isEmpty()) emptyList() else joined.split(';')
            },
            readUserAgent = ::wasmBrowserUserAgent,
            readDocumentDomain = ::wasmBrowserDomain,
            pointerWidthBits = 32,
        )
    } else {
        FallbackOs(targetOsName = "unknown", pointerWidthBits = 32)
    }
