// port-lint: source os/unix.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.unix

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.isNull
import io.github.kotlinmania.rustlang.core.ptr.constptr.offset
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8
import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.os.Target
import io.github.kotlinmania.whoami.os.errEmptyRecord
import io.github.kotlinmania.whoami.os.errMissingRecord
import io.github.kotlinmania.whoami.os.errNullRecord
import io.github.kotlinmania.whoami.os.unixLang
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private const val CF_STRING_ENCODING_UTF8: UInt = 0x0800_0100u

internal open class PassWd internal constructor(
    pwNameCtorArg: ConstPtr,
    pwPasswdCtorArg: ConstPtr,
    internal var pwUid: UInt,
    internal var pwGid: UInt,
    pwGecosCtorArg: ConstPtr,
    pwDirCtorArg: ConstPtr,
    pwShellCtorArg: ConstPtr,
) {
    internal var pwName: ConstPtr = pwNameCtorArg
    internal var pwPasswd: ConstPtr = pwPasswdCtorArg
    internal var pwGecos: ConstPtr = pwGecosCtorArg
    internal var pwDir: ConstPtr = pwDirCtorArg
    internal var pwShell: ConstPtr = pwShellCtorArg

    internal companion object {
        fun typeLayout(): TypeLayout<PassWd> =
            object : TypeLayout<PassWd> {
                private val isDarwinOrBsd: Boolean
                    get() {
                        val kind = unixHostKind()
                        return kind in 2..5 || kind == 8
                    }

                override val alignBytes: Long = 8L
                override val sizeBytes: Long = 128L

                override fun readNative(addr: Long): PassWd {
                    val gecosOffset = if (isDarwinOrBsd) 40L else 24L
                    val dirOffset = if (isDarwinOrBsd) 48L else 32L
                    val shellOffset = if (isDarwinOrBsd) 56L else 40L
                    return PassWd(
                        PrimitiveLayouts.constPtrLayout(64).readNative(addr),
                        PrimitiveLayouts.constPtrLayout(64).readNative(addr + 8L),
                        PrimitiveLayouts.U32.readNative(addr + 16L),
                        PrimitiveLayouts.U32.readNative(addr + 20L),
                        PrimitiveLayouts.constPtrLayout(64).readNative(addr + gecosOffset),
                        PrimitiveLayouts.constPtrLayout(64).readNative(addr + dirOffset),
                        PrimitiveLayouts.constPtrLayout(64).readNative(addr + shellOffset),
                    )
                }

                override fun writeNative(
                    addr: Long,
                    value: PassWd,
                ) {
                    val gecosOffset = if (isDarwinOrBsd) 40L else 24L
                    val dirOffset = if (isDarwinOrBsd) 48L else 32L
                    val shellOffset = if (isDarwinOrBsd) 56L else 40L
                    PrimitiveLayouts.constPtrLayout(64).writeNative(addr, value.pwName)
                    PrimitiveLayouts.constPtrLayout(64).writeNative(addr + 8L, value.pwPasswd)
                    PrimitiveLayouts.U32.writeNative(addr + 16L, value.pwUid)
                    PrimitiveLayouts.U32.writeNative(addr + 20L, value.pwGid)
                    PrimitiveLayouts.constPtrLayout(64).writeNative(addr + gecosOffset, value.pwGecos)
                    PrimitiveLayouts.constPtrLayout(64).writeNative(addr + dirOffset, value.pwDir)
                    PrimitiveLayouts.constPtrLayout(64).writeNative(addr + shellOffset, value.pwShell)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): PassWd {
                    val gecosOffset = if (isDarwinOrBsd) 40 else 24
                    val dirOffset = if (isDarwinOrBsd) 48 else 32
                    val shellOffset = if (isDarwinOrBsd) 56 else 40
                    return PassWd(
                        PrimitiveLayouts.constPtrLayout(64).readBytes(buf, offset),
                        PrimitiveLayouts.constPtrLayout(64).readBytes(buf, offset + 8),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 16),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 20),
                        PrimitiveLayouts.constPtrLayout(64).readBytes(buf, offset + gecosOffset),
                        PrimitiveLayouts.constPtrLayout(64).readBytes(buf, offset + dirOffset),
                        PrimitiveLayouts.constPtrLayout(64).readBytes(buf, offset + shellOffset),
                    )
                }

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: PassWd,
                ) {
                    val gecosOffset = if (isDarwinOrBsd) 40 else 24
                    val dirOffset = if (isDarwinOrBsd) 48 else 32
                    val shellOffset = if (isDarwinOrBsd) 56 else 40
                    PrimitiveLayouts.constPtrLayout(64).writeBytes(buf, offset, value.pwName)
                    PrimitiveLayouts.constPtrLayout(64).writeBytes(buf, offset + 8, value.pwPasswd)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 16, value.pwUid)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 20, value.pwGid)
                    PrimitiveLayouts.constPtrLayout(64).writeBytes(buf, offset + gecosOffset, value.pwGecos)
                    PrimitiveLayouts.constPtrLayout(64).writeBytes(buf, offset + dirOffset, value.pwDir)
                    PrimitiveLayouts.constPtrLayout(64).writeBytes(buf, offset + shellOffset, value.pwShell)
                }
            }
    }
}

internal expect fun getpwuidR(
    uid: UInt,
    pwd: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    result: MutPtr,
): Int

internal expect fun geteuid(): UInt

internal expect fun gethostname(
    name: MutPtr,
    len: ULong,
): Int

internal expect fun cFStringGetCString(
    theString: MutPtr,
    buffer: MutPtr,
    bufferSize: CLong,
    encoding: UInt,
): CUchar

internal expect fun cFStringGetLength(theString: MutPtr): CLong

internal expect fun cFStringGetMaximumSizeForEncoding(
    length: CLong,
    encoding: UInt,
): CLong

internal expect fun cFRelease(cf: ConstPtr)

internal expect fun sCDynamicStoreCopyComputerName(
    store: MutPtr,
    encoding: MutPtr,
): MutPtr

internal expect fun unameExternUname(buf1: MutPtr): CInt

internal expect fun unixLastErrno(): Int

internal expect fun unixGetenv(name: ConstPtr): ConstPtr

internal expect fun unixReadFile(
    path: ConstPtr,
    buf: MutPtr,
    cap: ULong,
): Long

internal expect fun unixHostKind(): Int

internal expect fun webWindowUserAgent(): String?

internal expect fun webWindowHostname(): String?

internal expect fun webWindowLanguages(): String?

internal sealed class Name {
    data object User : Name()

    data object Real : Name()
}

private inline fun <R> withZeroedBuffer(
    size: Long,
    align: Long = 8L,
    block: (MutPtr) -> R,
): R {
    val allocSize = maxOf(1L, size)
    val addr = kmAllocZeroed(allocSize, align)
    try {
        return block(MutPtr(addr))
    } finally {
        kmDealloc(addr, allocSize, align)
    }
}

private inline fun <R> withCStringPtr(
    text: String,
    block: (ConstPtr) -> R,
): R {
    val utf8 = text.encodeToByteArray()
    return withZeroedBuffer(utf8.size.toLong() + 1L, 1L) { buf ->
        val base = buf.rawAddress
        for (index in utf8.indices) {
            PrimitiveLayouts.U8.writeNative(base + index.toLong(), utf8[index].toUByte())
        }
        block(ConstPtr(base))
    }
}

private fun readBytesAt(
    ptr: ConstPtr,
    length: Int,
): ByteArray {
    if (length <= 0 || ptr.isNull()) return ByteArray(0)
    val base = ptr.rawAddress
    return ByteArray(length) { index ->
        PrimitiveLayouts.U8.readNative(base + index.toLong()).toByte()
    }
}

internal fun strlen(cs: ConstPtr): Int {
    if (cs.isNull()) return 0
    var len = 0
    var cur = cs
    while (PrimitiveLayouts.U8.readNative(cur.rawAddress) != 0u.toUByte()) {
        len += 1
        cur = cur.offset(1, PrimitiveLayouts.U8)
    }
    return len
}

internal fun strlenGecos(cs: ConstPtr): Int {
    if (cs.isNull()) return 0
    var len = 0
    var cur = cs
    while (true) {
        val b = PrimitiveLayouts.U8.readNative(cur.rawAddress)
        if (b == 0u.toUByte() || b == ','.code.toUByte()) {
            break
        }
        len += 1
        cur = cur.offset(1, PrimitiveLayouts.U8)
    }
    return len
}

internal fun osFromCstringGecos(string: ConstPtr): WhoamiRustResult<OsString> {
    if (string.isNull()) {
        return RustResult.Err(errNullRecord())
    }
    val length = strlenGecos(string)
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(readBytesAt(string, length)))
}

internal fun osFromCstring(string: ConstPtr): WhoamiRustResult<OsString> {
    if (string.isNull()) {
        return RustResult.Err(errNullRecord())
    }
    val length = strlen(string)
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(readBytesAt(string, length)))
}

internal fun osFromCStringGecosBytes(bytes: ByteArray): WhoamiRustResult<OsString> {
    var length = 0
    while (length < bytes.size && bytes[length] != 0.toByte() && bytes[length] != ','.code.toByte()) {
        length++
    }
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(bytes.copyOf(length)))
}

internal fun osFromCStringBytes(bytes: ByteArray): WhoamiRustResult<OsString> {
    var length = 0
    while (length < bytes.size && bytes[length] != 0.toByte()) {
        length++
    }
    if (length == 0) {
        return RustResult.Err(errEmptyRecord())
    }
    return RustResult.Ok(OsString.fromBytes(bytes.copyOf(length)))
}

internal fun osFromCfstring(string: MutPtr): OsString {
    if (string.isNull()) {
        return OsString.from("")
    }
    val len = cFStringGetLength(string)
    val capacity = cFStringGetMaximumSizeForEncoding(len, CF_STRING_ENCODING_UTF8) + 1L
    if (capacity <= 0L) {
        cFRelease(ConstPtr(string.rawAddress))
        return OsString.from("")
    }
    return withZeroedBuffer(capacity, 1L) { outPtr ->
        try {
            if (cFStringGetCString(string, outPtr, capacity, CF_STRING_ENCODING_UTF8) != 0u.toUByte()) {
                val actualLen = strlen(ConstPtr(outPtr.rawAddress))
                OsString.fromBytes(readBytesAt(ConstPtr(outPtr.rawAddress), actualLen))
            } else {
                OsString.from("")
            }
        } finally {
            cFRelease(ConstPtr(string.rawAddress))
        }
    }
}

internal fun getpwuid(name: Name): WhoamiRustResult<OsString> {
    val bufSize = 16_384L
    return withZeroedBuffer(PassWd.typeLayout().sizeBytes, 8L) { pwdPtr ->
        withZeroedBuffer(bufSize, 8L) { strBufPtr ->
            withZeroedBuffer(8L, 8L) { resultSlotPtr ->
                val ret = getpwuidR(geteuid(), pwdPtr, strBufPtr, bufSize.toULong(), resultSlotPtr)
                if (ret != 0) {
                    return@withZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(ret))
                }
                val resolvedPtr = PrimitiveLayouts.constPtrLayout(64).readNative(resultSlotPtr.rawAddress)
                if (resolvedPtr.isNull()) {
                    return@withZeroedBuffer RustResult.Err(errNullRecord())
                }
                val record = PassWd.typeLayout().readNative(resolvedPtr.rawAddress)
                if (name == Name.Real) {
                    osFromCstringGecos(record.pwGecos)
                } else {
                    osFromCstring(record.pwName)
                }
            }
        }
    }
}

internal fun readUnixEnvVarOs(name: String): OsString? =
    withCStringPtr(name) { cName ->
        val valPtr = unixGetenv(cName)
        if (valPtr.isNull()) {
            null
        } else {
            val len = strlen(valPtr)
            OsString.fromBytes(readBytesAt(valPtr, len))
        }
    }

internal fun readUnixEnvVar(name: String): WhoamiRustResult<String> {
    val raw = readUnixEnvVarOs(name) ?: return RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable not found"))
    return raw.intoString().toRust()
}

internal fun readUnixFileBytes(path: String): WhoamiRustResult<ByteArray> =
    withCStringPtr(path) { cPath ->
        val cap = 65_536L
        withZeroedBuffer(cap, 8L) { bufPtr ->
            val readCount = unixReadFile(cPath, bufPtr, cap.toULong())
            if (readCount < 0L) {
                RustResult.Err(WhoamiError.fromRawOsError(unixLastErrno()))
            } else {
                RustResult.Ok(readBytesAt(ConstPtr(bufPtr.rawAddress), readCount.toInt()))
            }
        }
    }

internal fun readUnixFileToString(path: String): WhoamiRustResult<String> =
    readUnixFileBytes(path).andThen { bytes ->
        val unsigned = List(bytes.size) { idx -> bytes[idx].toUByte() }
        when (val decoded = fromUtf8(unsigned)) {
            is RustResult.Ok -> RustResult.Ok(decoded.value)
            is RustResult.Err -> RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "stream did not contain valid UTF-8"))
        }
    }

internal fun distroXml(data: String): WhoamiRustResult<String> {
    var productName: String? = null
    var userVisibleVersion: String? = null
    val start = data.indexOf("<dict>")
    if (start >= 0) {
        val end = data.indexOf("</dict>", startIndex = start)
        if (end > start) {
            var setProductName = false
            var setUserVisibleVersion = false
            val body = data.substring(start + "<dict>".length, end)
            for (rawLine in body.lines()) {
                val line = rawLine.trim()
                if (line.startsWith("<key>")) {
                    val key = line.removePrefix("<key>").removeSuffix("</key>")
                    when (key) {
                        "ProductName" -> setProductName = true
                        "ProductUserVisibleVersion" -> setUserVisibleVersion = true
                        "ProductVersion" -> {
                            if (userVisibleVersion == null) {
                                setUserVisibleVersion = true
                            }
                        }
                    }
                } else if (line.startsWith("<string>")) {
                    val value = line.removePrefix("<string>").removeSuffix("</string>")
                    if (setProductName) {
                        productName = value
                        setProductName = false
                    } else if (setUserVisibleVersion) {
                        userVisibleVersion = value
                        setUserVisibleVersion = false
                    }
                }
            }
        }
    }
    return if (productName != null) {
        if (userVisibleVersion != null) {
            RustResult.Ok("$productName $userVisibleVersion")
        } else {
            RustResult.Ok(productName)
        }
    } else if (userVisibleVersion != null) {
        RustResult.Ok("Mac OS (Unknown) $userVisibleVersion")
    } else {
        RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "Parsing failed"))
    }
}

internal fun parseOsReleaseDistro(program: ByteArray): WhoamiRustResult<String> {
    val distroText = program.decodeToString()
    val parseErr = { WhoamiError.new(ErrorKind.InvalidData, "Parsing failed") }
    var fallback: String? = null
    for (line in distroText.split('\n')) {
        val eqIdx = line.indexOf('=')
        if (eqIdx < 0) {
            if (line.isEmpty()) continue
            continue
        }
        val key = line.substring(0, eqIdx)
        val rawVal = line.substring(eqIdx + 1)
        when (key) {
            "PRETTY_NAME" -> return RustResult.Ok(rawVal.trim('"'))
            "NAME" -> fallback = rawVal.trim('"')
        }
    }
    return if (fallback != null) {
        RustResult.Ok(fallback)
    } else {
        RustResult.Err(parseErr())
    }
}

internal fun parseMachineInfoPrettyHostname(machineInfo: ByteArray): WhoamiRustResult<OsString> {
    var start = 0
    while (start <= machineInfo.size) {
        var lineEnd = start
        while (lineEnd < machineInfo.size && machineInfo[lineEnd] != '\n'.code.toByte()) {
            lineEnd++
        }
        val lineLen = lineEnd - start
        if (lineLen > 0) {
            var eqPos = start
            while (eqPos < lineEnd && machineInfo[eqPos] != '='.code.toByte()) {
                eqPos++
            }
            val keyBytes = machineInfo.copyOfRange(start, eqPos)
            if (keyBytes.contentEquals("PRETTY_HOSTNAME".encodeToByteArray())) {
                if (eqPos >= lineEnd) {
                    return RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "parsing failed"))
                }
                var valSlice = machineInfo.copyOfRange(eqPos + 1, lineEnd)
                if (valSlice.size >= 2 && valSlice.first() == '"'.code.toByte() && valSlice.last() == '"'.code.toByte()) {
                    valSlice = valSlice.copyOfRange(1, valSlice.size - 1)
                }
                val unescaped = ByteArray(valSlice.size)
                var outIdx = 0
                var idx = 0
                while (idx < valSlice.size) {
                    val b = valSlice[idx]
                    if (b == '\\'.code.toByte()) {
                        if (idx + 1 >= valSlice.size) {
                            return RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "parsing failed"))
                        }
                        val next = valSlice[idx + 1]
                        val mapped: Byte =
                            when (next) {
                                '\\'.code.toByte() -> '\\'.code.toByte()
                                't'.code.toByte() -> '\t'.code.toByte()
                                'r'.code.toByte() -> '\r'.code.toByte()
                                'n'.code.toByte() -> '\n'.code.toByte()
                                '\''.code.toByte() -> '\''.code.toByte()
                                '"'.code.toByte() -> '"'.code.toByte()
                                else -> return RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "parsing failed"))
                            }
                        unescaped[outIdx++] = mapped
                        idx += 2
                    } else {
                        unescaped[outIdx++] = b
                        idx += 1
                    }
                }
                return RustResult.Ok(OsString.fromBytes(unescaped.copyOf(outIdx)))
            }
        }
        start = lineEnd + 1
    }
    return RustResult.Err(errMissingRecord())
}

internal fun parseUnixDesktopEnv(desktopSession: OsString?): DesktopEnv {
    if (desktopSession == null) {
        return DesktopEnv.Unknown("Unknown")
    }
    val env = desktopSession.toStringLossy()
    return when {
        env.equals("AQUA", ignoreCase = true) -> DesktopEnv.Aqua
        env.equals("GNOME", ignoreCase = true) -> DesktopEnv.Gnome
        env.equals("LXDE", ignoreCase = true) -> DesktopEnv.Lxde
        env.equals("OPENBOX", ignoreCase = true) -> DesktopEnv.Openbox
        env.equals("I3", ignoreCase = true) -> DesktopEnv.I3
        env.equals("UBUNTU", ignoreCase = true) -> DesktopEnv.Ubuntu
        env.equals("PLASMA5", ignoreCase = true) -> DesktopEnv.Kde
        else -> DesktopEnv.Unknown(env)
    }
}

internal fun parseUnameArch(archStr: String): Arch =
    when (archStr) {
        "aarch64", "arm64", "aarch64_be", "armv8b", "armv8l" -> Arch.Arm64
        "armv5" -> Arch.ArmV5
        "armv6", "arm" -> Arch.ArmV6
        "armv7" -> Arch.ArmV7
        "i386" -> Arch.I386
        "i586" -> Arch.I586
        "i686", "i686-AT386" -> Arch.I686
        "mips" -> Arch.Mips
        "mipsel" -> Arch.MipsEl
        "mips64" -> Arch.Mips64
        "mips64el" -> Arch.Mips64El
        "powerpc", "ppc", "ppcle" -> Arch.PowerPc
        "powerpc64", "ppc64" -> Arch.PowerPc64
        "powerpc64le", "ppc64le" -> Arch.PowerPc64Le
        "riscv32" -> Arch.Riscv32
        "riscv64" -> Arch.Riscv64
        "s390x" -> Arch.S390x
        "sparc" -> Arch.Sparc
        "sparc64" -> Arch.Sparc64
        "x86_64", "amd64" -> Arch.X64
        else -> Arch.Unknown(archStr)
    }

internal open class UtsName(
    internal var sysname: UByteArray = UByteArray(256),
    internal var nodename: UByteArray = UByteArray(256),
    internal var release: UByteArray = UByteArray(256),
    internal var version: UByteArray = UByteArray(256),
    internal var machine: UByteArray = UByteArray(256),
) {
    internal companion object {
        fun typeLayout(): TypeLayout<UtsName> =
            object : TypeLayout<UtsName> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 1536L

                override fun readNative(addr: Long): UtsName =
                    UtsName(
                        PrimitiveArrayLayouts.uByteArray(256).readNative(addr),
                        PrimitiveArrayLayouts.uByteArray(256).readNative(addr + 256L),
                        PrimitiveArrayLayouts.uByteArray(256).readNative(addr + 512L),
                        PrimitiveArrayLayouts.uByteArray(256).readNative(addr + 768L),
                        PrimitiveArrayLayouts.uByteArray(256).readNative(addr + 1024L),
                    )

                override fun writeNative(
                    addr: Long,
                    value: UtsName,
                ) {
                    PrimitiveArrayLayouts.uByteArray(256).writeNative(addr, value.sysname)
                    PrimitiveArrayLayouts.uByteArray(256).writeNative(addr + 256L, value.nodename)
                    PrimitiveArrayLayouts.uByteArray(256).writeNative(addr + 512L, value.release)
                    PrimitiveArrayLayouts.uByteArray(256).writeNative(addr + 768L, value.version)
                    PrimitiveArrayLayouts.uByteArray(256).writeNative(addr + 1024L, value.machine)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): UtsName =
                    UtsName(
                        PrimitiveArrayLayouts.uByteArray(256).readBytes(buf, offset),
                        PrimitiveArrayLayouts.uByteArray(256).readBytes(buf, offset + 256),
                        PrimitiveArrayLayouts.uByteArray(256).readBytes(buf, offset + 512),
                        PrimitiveArrayLayouts.uByteArray(256).readBytes(buf, offset + 768),
                        PrimitiveArrayLayouts.uByteArray(256).readBytes(buf, offset + 1024),
                    )

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: UtsName,
                ) {
                    PrimitiveArrayLayouts.uByteArray(256).writeBytes(buf, offset, value.sysname)
                    PrimitiveArrayLayouts.uByteArray(256).writeBytes(buf, offset + 256, value.nodename)
                    PrimitiveArrayLayouts.uByteArray(256).writeBytes(buf, offset + 512, value.release)
                    PrimitiveArrayLayouts.uByteArray(256).writeBytes(buf, offset + 768, value.version)
                    PrimitiveArrayLayouts.uByteArray(256).writeBytes(buf, offset + 1024, value.machine)
                }
            }

        fun default(): UtsName = UtsName()
    }
}

internal fun uname(buf: MutPtr): CInt = unameExternUname(buf)

private fun readUnameMachineAndRelease(): WhoamiRustResult<Pair<String, String>> =
    withZeroedBuffer(UtsName.typeLayout().sizeBytes, 8L) { bufPtr ->
        if (uname(bufPtr) == -1) {
            return@withZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(unixLastErrno()))
        }
        val base = bufPtr.rawAddress
        val sysNameLen = strlen(ConstPtr(base))
        val sysName = readBytesAt(ConstPtr(base), sysNameLen).decodeToString()
        val fieldStride =
            when {
                sysName == "Darwin" || sysName == "FreeBSD" || unixHostKind() in 2..5 -> 256L
                sysName == "SunOS" || unixHostKind() == 9 -> 257L
                else -> 65L
            }
        val releasePtr = ConstPtr(base + fieldStride * 2L)
        val machinePtr = ConstPtr(base + fieldStride * 4L)
        val releaseStr = readBytesAt(releasePtr, strlen(releasePtr)).decodeToString()
        val machineStr = readBytesAt(machinePtr, strlen(machinePtr)).decodeToString()
        RustResult.Ok(Pair(machineStr, releaseStr))
    }

internal class UnixOs(
    private val hostKind: Int = unixHostKind(),
) : Target {
    override fun langs(): WhoamiRustResult<String> = unixLang(::readUnixEnvVar)

    override fun realname(): WhoamiRustResult<OsString> = getpwuid(Name.Real)

    override fun username(): WhoamiRustResult<OsString> = getpwuid(Name.User)

    override fun devicename(): WhoamiRustResult<OsString> {
        if (hostKind == 2) {
            val out = osFromCfstring(sCDynamicStoreCopyComputerName(MutPtr(0L), MutPtr(0L)))
            return if (out.isEmpty()) {
                RustResult.Err(errEmptyRecord())
            } else {
                RustResult.Ok(out)
            }
        }
        if (hostKind in 3..6) {
            return hostname().map(OsString::from)
        }
        if (hostKind == 9) {
            return RustResult.Err(WhoamiError.from(ErrorKind.Unsupported))
        }
        return readUnixFileBytes("/etc/machine-info").andThen(::parseMachineInfoPrettyHostname)
    }

    override fun hostname(): WhoamiRustResult<String> =
        withZeroedBuffer(256L, 1L) { bufPtr ->
            if (gethostname(bufPtr, 255uL) == -1) {
                return@withZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(unixLastErrno()))
            }
            val len = strlen(ConstPtr(bufPtr.rawAddress))
            val bytes = readBytesAt(ConstPtr(bufPtr.rawAddress), len)
            val unsigned = List(bytes.size) { idx -> bytes[idx].toUByte() }
            when (val decoded = fromUtf8(unsigned)) {
                is RustResult.Ok -> RustResult.Ok(decoded.value)
                is RustResult.Err ->
                    RustResult.Err(WhoamiError.new(ErrorKind.InvalidData, "Hostname not valid UTF-8"))
            }
        }

    override fun distro(): WhoamiRustResult<String> {
        if (hostKind in 2..5) {
            val server = readUnixFileToString("/System/Library/CoreServices/ServerVersion.plist")
            if (server is RustResult.Ok) {
                return distroXml(server.value)
            }
            val system = readUnixFileToString("/System/Library/CoreServices/SystemVersion.plist")
            if (system is RustResult.Ok) {
                return distroXml(system.value)
            }
            return RustResult.Err(errMissingRecord())
        }
        if (hostKind == 6) {
            return readUnameMachineAndRelease().map { pair ->
                val release = pair.second
                if (release.isNotEmpty()) "Android ($release)" else "Android"
            }
        }
        return readUnixFileBytes("/etc/os-release").andThen(::parseOsReleaseDistro)
    }

    override fun desktopEnv(): DesktopEnv =
        when (hostKind) {
            2 -> DesktopEnv.Aqua
            6 -> DesktopEnv.Android
            3, 4, 5 -> DesktopEnv.Unknown("Unknown")
            else -> parseUnixDesktopEnv(readUnixEnvVarOs("DESKTOP_SESSION"))
        }

    override fun platform(): Platform =
        when (hostKind) {
            2 -> Platform.MacOS
            3 -> Platform.Unknown("iOS")
            4 -> Platform.Unknown("tvOS")
            5 -> Platform.Unknown("watchOS")
            6 -> Platform.Android
            8 -> Platform.Bsd
            9 -> Platform.Illumos
            else -> Platform.Linux
        }

    override fun arch(): WhoamiRustResult<Arch> =
        readUnameMachineAndRelease().map { pair -> parseUnameArch(pair.first) }
}

internal fun Os.langs(): WhoamiRustResult<String> = UnixOs().langs()

internal fun Os.realname(): WhoamiRustResult<OsString> = UnixOs().realname()

internal fun Os.username(): WhoamiRustResult<OsString> = UnixOs().username()

internal fun Os.devicename(): WhoamiRustResult<OsString> = UnixOs().devicename()

internal fun Os.hostname(): WhoamiRustResult<String> = UnixOs().hostname()

internal fun Os.distro(): WhoamiRustResult<String> = UnixOs().distro()

internal fun Os.desktopEnv(): DesktopEnv = UnixOs().desktopEnv()

internal fun Os.platform(): Platform = UnixOs().platform()

internal fun Os.arch(): WhoamiRustResult<Arch> = UnixOs().arch()
