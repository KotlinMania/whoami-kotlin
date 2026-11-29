@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringGetCString
import platform.CoreFoundation.CFStringGetLength
import platform.CoreFoundation.CFStringGetMaximumSizeForEncoding
import platform.CoreFoundation.kCFStringEncodingUTF8
import platform.SystemConfiguration.SCDynamicStoreCopyComputerName
import platform.posix.errno
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fread
import platform.posix.getenv
import platform.posix.geteuid
import platform.posix.gethostname
import platform.posix.getpwuid_r
import platform.posix.passwd
import platform.posix.strlen
import platform.posix.uname
import platform.posix.utsname
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private object MacosUnixAccess : UnixSystemAccess {
    override val targetPlatform: Platform = Platform.MacOS
    override val isMacOs: Boolean = true
    override val isIllumos: Boolean = false

    override fun readEnvVar(name: String): WhoamiRustResult<String> {
        val ptr = getenv(name) ?: return RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "not present"))
        return RustResult.Ok(ptr.toKString())
    }

    override fun readEnvVarOs(name: String): OsString? {
        val ptr = getenv(name) ?: return null
        val len = strlen(ptr).toInt()
        return if (len == 0) OsString.from("") else OsString.fromBytes(ptr.readBytes(len))
    }

    override fun readPasswdField(field: UnixPasswdField): WhoamiRustResult<OsString> =
        memScoped {
            val bufSize = 16_384
            val buffer = allocArray<ByteVar>(bufSize)
            val pwd = alloc<passwd>()
            val pwdResult = alloc<CPointerVar<passwd>>()
            val ret = getpwuid_r(geteuid(), pwd.ptr, buffer, bufSize.convert(), pwdResult.ptr)
            if (ret != 0) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(ret))
            }
            if (pwdResult.value == null) {
                return@memScoped RustResult.Err(errNullRecord())
            }
            val targetPtr: CPointer<ByteVar>? =
                if (field == UnixPasswdField.Real) pwd.pw_gecos else pwd.pw_name
            if (targetPtr == null) {
                return@memScoped RustResult.Err(errNullRecord())
            }
            val rawLen = strlen(targetPtr).toInt()
            val bytes = if (rawLen == 0) ByteArray(0) else targetPtr.readBytes(rawLen)
            if (field == UnixPasswdField.Real) {
                osFromCStringGecosBytes(bytes)
            } else {
                osFromCStringBytes(bytes)
            }
        }

    override fun readHostname(): WhoamiRustResult<String> =
        memScoped {
            val buf = allocArray<ByteVar>(256)
            if (gethostname(buf, 255.convert()) == -1) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(errno))
            }
            val len = strlen(buf).toInt()
            val raw = if (len == 0) ByteArray(0) else buf.readBytes(len)
            stringFromUtf8Hostname(raw)
        }

    override fun readUnameMachine(): WhoamiRustResult<String> =
        memScoped {
            val uts = alloc<utsname>()
            if (uname(uts.ptr) == -1) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(errno))
            }
            RustResult.Ok(uts.machine.toKString())
        }

    override fun readMacComputerName(): WhoamiRustResult<OsString> =
        memScoped {
            val cfName = SCDynamicStoreCopyComputerName(null, null) ?: return@memScoped RustResult.Ok(OsString.from(""))
            try {
                val len = CFStringGetLength(cfName)
                val cap = CFStringGetMaximumSizeForEncoding(len, kCFStringEncodingUTF8) + 1L
                val buf = allocArray<ByteVar>(cap.toInt())
                val ok = CFStringGetCString(cfName, buf, cap, kCFStringEncodingUTF8)
                if (ok) {
                    val cLen = strlen(buf).toInt()
                    RustResult.Ok(if (cLen == 0) OsString.from("") else OsString.fromBytes(buf.readBytes(cLen)))
                } else {
                    RustResult.Ok(OsString.from(""))
                }
            } finally {
                CFRelease(cfName)
            }
        }

    override fun readFileBytes(path: String): WhoamiRustResult<ByteArray> {
        val fp = fopen(path, "rb") ?: return RustResult.Err(WhoamiError.fromRawOsError(errno))
        try {
            val chunks = ArrayList<ByteArray>()
            var total = 0
            val chunkBuf = ByteArray(4096)
            while (true) {
                val n =
                    chunkBuf.usePinned { pinned ->
                        fread(pinned.addressOf(0), 1.convert(), chunkBuf.size.convert(), fp).toInt()
                    }
                if (n <= 0) break
                chunks.add(chunkBuf.copyOf(n))
                total += n
            }
            val combined = ByteArray(total)
            var offset = 0
            for (chunk in chunks) {
                chunk.copyInto(combined, offset)
                offset += chunk.size
            }
            return RustResult.Ok(combined)
        } finally {
            fclose(fp)
        }
    }
}

private fun stringFromUtf8Hostname(bytes: ByteArray): WhoamiRustResult<String> =
    when (val converted = OsString.fromBytes(bytes).intoString().toRust()) {
        is RustResult.Ok -> converted
        is RustResult.Err ->
            RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "Hostname not valid UTF-8"))
    }

internal actual fun platformTargetOs(): Target = UnixOs(MacosUnixAccess)
