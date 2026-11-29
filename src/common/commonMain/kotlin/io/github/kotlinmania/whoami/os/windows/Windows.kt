// port-lint: source os/windows.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami.os.windows

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUshort
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.isNull
import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.os.Os
import io.github.kotlinmania.whoami.os.Target
import io.github.kotlinmania.whoami.os.errMissingRecord
import io.github.kotlinmania.whoami.stringFromOs
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal open class OsVersionInfoEx(
    internal var osVersionInfoSize: UInt = 284u,
    internal var majorVersion: UInt = 0u,
    internal var minorVersion: UInt = 0u,
    internal var buildNumber: UInt = 0u,
    internal var platformId: UInt = 0u,
    internal var szCsdVersion: UShortArray = UShortArray(128),
    internal var servicePackMajor: CUshort = 0u,
    internal var servicePackMinor: CUshort = 0u,
    internal var suiteMask: CUshort = 0u,
    internal var productType: CUchar = 0u,
    internal var reserved: CUchar = 0u,
) {
    internal companion object {
        fun typeLayout(): TypeLayout<OsVersionInfoEx> =
            object : TypeLayout<OsVersionInfoEx> {
                override val alignBytes: Long = 4L
                override val sizeBytes: Long = 284L

                override fun readNative(addr: Long): OsVersionInfoEx =
                    OsVersionInfoEx(
                        PrimitiveLayouts.U32.readNative(addr),
                        PrimitiveLayouts.U32.readNative(addr + 4L),
                        PrimitiveLayouts.U32.readNative(addr + 8L),
                        PrimitiveLayouts.U32.readNative(addr + 12L),
                        PrimitiveLayouts.U32.readNative(addr + 16L),
                        PrimitiveArrayLayouts.uShortArray(128).readNative(addr + 20L),
                        PrimitiveLayouts.U16.readNative(addr + 276L),
                        PrimitiveLayouts.U16.readNative(addr + 278L),
                        PrimitiveLayouts.U16.readNative(addr + 280L),
                        PrimitiveLayouts.U8.readNative(addr + 282L),
                        PrimitiveLayouts.U8.readNative(addr + 283L),
                    )

                override fun writeNative(
                    addr: Long,
                    value: OsVersionInfoEx,
                ) {
                    PrimitiveLayouts.U32.writeNative(addr, value.osVersionInfoSize)
                    PrimitiveLayouts.U32.writeNative(addr + 4L, value.majorVersion)
                    PrimitiveLayouts.U32.writeNative(addr + 8L, value.minorVersion)
                    PrimitiveLayouts.U32.writeNative(addr + 12L, value.buildNumber)
                    PrimitiveLayouts.U32.writeNative(addr + 16L, value.platformId)
                    PrimitiveArrayLayouts.uShortArray(128).writeNative(addr + 20L, value.szCsdVersion)
                    PrimitiveLayouts.U16.writeNative(addr + 276L, value.servicePackMajor)
                    PrimitiveLayouts.U16.writeNative(addr + 278L, value.servicePackMinor)
                    PrimitiveLayouts.U16.writeNative(addr + 280L, value.suiteMask)
                    PrimitiveLayouts.U8.writeNative(addr + 282L, value.productType)
                    PrimitiveLayouts.U8.writeNative(addr + 283L, value.reserved)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): OsVersionInfoEx =
                    OsVersionInfoEx(
                        PrimitiveLayouts.U32.readBytes(buf, offset),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 4),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 8),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 12),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 16),
                        PrimitiveArrayLayouts.uShortArray(128).readBytes(buf, offset + 20),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 276),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 278),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 280),
                        PrimitiveLayouts.U8.readBytes(buf, offset + 282),
                        PrimitiveLayouts.U8.readBytes(buf, offset + 283),
                    )

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: OsVersionInfoEx,
                ) {
                    PrimitiveLayouts.U32.writeBytes(buf, offset, value.osVersionInfoSize)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 4, value.majorVersion)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 8, value.minorVersion)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 12, value.buildNumber)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 16, value.platformId)
                    PrimitiveArrayLayouts.uShortArray(128).writeBytes(buf, offset + 20, value.szCsdVersion)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 276, value.servicePackMajor)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 278, value.servicePackMinor)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 280, value.suiteMask)
                    PrimitiveLayouts.U8.writeBytes(buf, offset + 282, value.productType)
                    PrimitiveLayouts.U8.writeBytes(buf, offset + 283, value.reserved)
                }
            }
    }
}

internal open class SystemInfo internal constructor(
    internal var processorArchitecture: CUshort,
    internal var reserved: CUshort,
    internal var dwPageSize: UInt,
    minimumApplicationAddressCtorArg: MutPtr,
    maximumApplicationAddressCtorArg: MutPtr,
    internal var activeProcessorMask: ULong,
    internal var numberOfProcessors: UInt,
    internal var processorType: UInt,
    internal var allocationGranularity: UInt,
    internal var processorLevel: CUshort,
    internal var processorRevision: CUshort,
) {
    internal var minimumApplicationAddress: MutPtr = minimumApplicationAddressCtorArg
    internal var maximumApplicationAddress: MutPtr = maximumApplicationAddressCtorArg

    internal companion object {
        fun typeLayout(): TypeLayout<SystemInfo> =
            object : TypeLayout<SystemInfo> {
                override val alignBytes: Long = 8L
                override val sizeBytes: Long = 48L

                override fun readNative(addr: Long): SystemInfo =
                    SystemInfo(
                        PrimitiveLayouts.U16.readNative(addr),
                        PrimitiveLayouts.U16.readNative(addr + 2L),
                        PrimitiveLayouts.U32.readNative(addr + 4L),
                        PrimitiveLayouts.mutPtrLayout(64).readNative(addr + 8L),
                        PrimitiveLayouts.mutPtrLayout(64).readNative(addr + 16L),
                        PrimitiveLayouts.U64.readNative(addr + 24L),
                        PrimitiveLayouts.U32.readNative(addr + 32L),
                        PrimitiveLayouts.U32.readNative(addr + 36L),
                        PrimitiveLayouts.U32.readNative(addr + 40L),
                        PrimitiveLayouts.U16.readNative(addr + 44L),
                        PrimitiveLayouts.U16.readNative(addr + 46L),
                    )

                override fun writeNative(
                    addr: Long,
                    value: SystemInfo,
                ) {
                    PrimitiveLayouts.U16.writeNative(addr, value.processorArchitecture)
                    PrimitiveLayouts.U16.writeNative(addr + 2L, value.reserved)
                    PrimitiveLayouts.U32.writeNative(addr + 4L, value.dwPageSize)
                    PrimitiveLayouts.mutPtrLayout(64).writeNative(addr + 8L, value.minimumApplicationAddress)
                    PrimitiveLayouts.mutPtrLayout(64).writeNative(addr + 16L, value.maximumApplicationAddress)
                    PrimitiveLayouts.U64.writeNative(addr + 24L, value.activeProcessorMask)
                    PrimitiveLayouts.U32.writeNative(addr + 32L, value.numberOfProcessors)
                    PrimitiveLayouts.U32.writeNative(addr + 36L, value.processorType)
                    PrimitiveLayouts.U32.writeNative(addr + 40L, value.allocationGranularity)
                    PrimitiveLayouts.U16.writeNative(addr + 44L, value.processorLevel)
                    PrimitiveLayouts.U16.writeNative(addr + 46L, value.processorRevision)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): SystemInfo =
                    SystemInfo(
                        PrimitiveLayouts.U16.readBytes(buf, offset),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 2),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 4),
                        PrimitiveLayouts.mutPtrLayout(64).readBytes(buf, offset + 8),
                        PrimitiveLayouts.mutPtrLayout(64).readBytes(buf, offset + 16),
                        PrimitiveLayouts.U64.readBytes(buf, offset + 24),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 32),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 36),
                        PrimitiveLayouts.U32.readBytes(buf, offset + 40),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 44),
                        PrimitiveLayouts.U16.readBytes(buf, offset + 46),
                    )

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: SystemInfo,
                ) {
                    PrimitiveLayouts.U16.writeBytes(buf, offset, value.processorArchitecture)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 2, value.reserved)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 4, value.dwPageSize)
                    PrimitiveLayouts.mutPtrLayout(64).writeBytes(buf, offset + 8, value.minimumApplicationAddress)
                    PrimitiveLayouts.mutPtrLayout(64).writeBytes(buf, offset + 16, value.maximumApplicationAddress)
                    PrimitiveLayouts.U64.writeBytes(buf, offset + 24, value.activeProcessorMask)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 32, value.numberOfProcessors)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 36, value.processorType)
                    PrimitiveLayouts.U32.writeBytes(buf, offset + 40, value.allocationGranularity)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 44, value.processorLevel)
                    PrimitiveLayouts.U16.writeBytes(buf, offset + 46, value.processorRevision)
                }
            }
    }
}

internal sealed class ExtendedNameFormat(
    internal val value: Int,
) {
    data object Unknown : ExtendedNameFormat(0)

    data object FullyQualifiedDN : ExtendedNameFormat(1)

    data object SamCompatible : ExtendedNameFormat(2)

    data object Display : ExtendedNameFormat(3)

    data object UniqueId : ExtendedNameFormat(6)

    data object Canonical : ExtendedNameFormat(7)

    data object UserPrincipal : ExtendedNameFormat(8)

    data object CanonicalEx : ExtendedNameFormat(9)

    data object ServicePrincipal : ExtendedNameFormat(10)

    data object DnsDomain : ExtendedNameFormat(12)

    data object GivenName : ExtendedNameFormat(13)

    data object Surname : ExtendedNameFormat(14)

    fun toInt(): Int = value
}

internal sealed class ComputerNameFormat(
    private val discriminant: Int,
) {
    data object NetBIOS : ComputerNameFormat(0)

    data object DnsHostname : ComputerNameFormat(1)

    data object DnsDomain : ComputerNameFormat(2)

    data object DnsFullyQualified : ComputerNameFormat(3)

    data object PhysicalNetBIOS : ComputerNameFormat(4)

    data object PhysicalDnsHostname : ComputerNameFormat(5)

    data object PhysicalDnsDomain : ComputerNameFormat(6)

    data object PhysicalDnsFullyQualified : ComputerNameFormat(7)

    data object Max : ComputerNameFormat(8)

    fun toInt(): Int = discriminant
}

internal const val ERR_MORE_DATA: Int = 0xEA
internal const val ERR_INSUFFICIENT_BUFFER: Int = 0x7A
internal const val ERR_NONE_MAPPED: Int = 0x534

internal expect fun getUserNameExW(
    a: ExtendedNameFormat,
    b: MutPtr,
    c: MutPtr,
): CUchar

internal expect fun getUserNameW(
    a: MutPtr,
    b: MutPtr,
): CInt

internal expect fun getUserPreferredUILanguages(
    dwFlags: CUlong,
    pulNumLanguages: MutPtr,
    pwszLanguagesBuffer: MutPtr,
    pcchLanguagesBuffer: MutPtr,
): CInt

internal expect fun getNativeSystemInfo(systemInfo: MutPtr)

internal expect fun getComputerNameExW(
    a: ComputerNameFormat,
    b: MutPtr,
    c: MutPtr,
): CInt

internal expect fun distroExternLoadLibraryExW(
    filename: ConstPtr,
    hfile: MutPtr,
    dwflags: CUlong,
): MutPtr

internal expect fun distroExternFreeLibrary(hmodule: MutPtr): Int

internal expect fun distroExternGetProcAddress(
    hmodule: MutPtr,
    procname: ConstPtr,
): MutPtr

internal expect fun callRtlGetVersion(
    fnPtr: MutPtr,
    versionPtr: MutPtr,
): UInt

internal expect fun windowsLastError(): Int

private inline fun <R> withWinZeroedBuffer(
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

private fun readWideShorts(
    ptr: MutPtr,
    count: Int,
): ShortArray {
    if (count <= 0 || ptr.isNull()) return ShortArray(0)
    val base = ptr.rawAddress
    return ShortArray(count) { idx ->
        PrimitiveLayouts.U16.readNative(base + idx.toLong() * 2L).toShort()
    }
}

internal fun formatWindowsDistro(
    majorVersion: UInt,
    minorVersion: UInt,
    buildNumber: UInt,
    productType: UByte,
): String {
    val product =
        when (productType.toInt()) {
            1 -> "Workstation"
            2 -> "Domain Controller"
            3 -> "Server"
            else -> "Unknown"
        }
    return "Windows $majorVersion.$minorVersion.$buildNumber ($product)"
}

internal fun parseWindowsProcessorType(processorType: UInt): RustResult<Arch, UInt> =
    when (processorType) {
        386u -> RustResult.Ok(Arch.I386)
        486u -> RustResult.Ok(Arch.Unknown("I486"))
        586u -> RustResult.Ok(Arch.I586)
        2200u -> RustResult.Ok(Arch.Unknown("IA64"))
        8664u -> RustResult.Ok(Arch.X64)
        else -> RustResult.Err(processorType)
    }

internal fun parseWindowsArch(
    processorArchitecture: UShort,
    processorType: UInt,
): WhoamiRustResult<Arch> =
    when (processorArchitecture.toInt()) {
        0 -> RustResult.Ok(Arch.I686)
        5 -> RustResult.Ok(Arch.ArmV6)
        6 -> RustResult.Ok(Arch.Unknown("IA64"))
        9 -> RustResult.Ok(Arch.X64)
        12 -> RustResult.Ok(Arch.Arm64)
        0xFFFF ->
            parseWindowsProcessorType(processorType).mapErr { code ->
                WhoamiError.new(ErrorKind.InvalidData, "Unknown arch: $code")
            }
        else ->
            parseWindowsProcessorType(processorType).mapErr { code ->
                WhoamiError.new(ErrorKind.InvalidData, "Invalid arch: $processorArchitecture/$code")
            }
    }

internal fun parsePreferredUiLanguagesBuffer(buffer: ShortArray): String {
    val trimmedLen =
        when {
            buffer.size >= 2 &&
                buffer[buffer.size - 1] == 0.toShort() &&
                buffer[buffer.size - 2] == 0.toShort() -> buffer.size - 2
            buffer.isNotEmpty() && buffer[buffer.size - 1] == 0.toShort() -> buffer.size - 1
            else -> buffer.size
        }
    if (trimmedLen <= 0) {
        return ""
    }
    val decoded = OsString.fromWide(buffer.copyOf(trimmedLen)).toStringLossy()
    return decoded.split('\u0000').joinToString(";")
}

internal fun username(): WhoamiRustResult<OsString> =
    withWinZeroedBuffer(4L, 4L) { sizePtr ->
        PrimitiveLayouts.U32.writeNative(sizePtr.rawAddress, 0u)
        val initial = getUserNameW(MutPtr(0L), sizePtr)
        if (initial != 0) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        val err = windowsLastError()
        if (err != ERR_INSUFFICIENT_BUFFER) {
            return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(err))
        }
        val cap = PrimitiveLayouts.U32.readNative(sizePtr.rawAddress).toInt()
        if (cap <= 0) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        withWinZeroedBuffer(cap.toLong() * 2L, 2L) { bufPtr ->
            if (getUserNameW(bufPtr, sizePtr) == 0) {
                return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
            }
            val written = PrimitiveLayouts.U32.readNative(sizePtr.rawAddress).toInt()
            val charLen = (written - 1).coerceIn(0, cap)
            RustResult.Ok(OsString.fromWide(readWideShorts(bufPtr, charLen)))
        }
    }

internal fun extendedName(format: ExtendedNameFormat): WhoamiRustResult<OsString> =
    withWinZeroedBuffer(4L, 4L) { sizePtr ->
        PrimitiveLayouts.U32.writeNative(sizePtr.rawAddress, 0u)
        val initial = getUserNameExW(format, MutPtr(0L), sizePtr)
        if (initial != 0u.toUByte()) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        val lastErr = windowsLastError()
        if (lastErr == ERR_NONE_MAPPED) {
            return@withWinZeroedBuffer RustResult.Err(errMissingRecord())
        }
        if (lastErr != ERR_MORE_DATA) {
            return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(lastErr))
        }
        val cap = PrimitiveLayouts.U32.readNative(sizePtr.rawAddress).toInt()
        if (cap <= 0) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        withWinZeroedBuffer(cap.toLong() * 2L, 2L) { bufPtr ->
            if (getUserNameExW(format, bufPtr, sizePtr) == 0u.toUByte()) {
                return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
            }
            val nameLen =
                PrimitiveLayouts.U32
                    .readNative(sizePtr.rawAddress)
                    .toInt()
                    .coerceIn(0, cap)
            RustResult.Ok(OsString.fromWide(readWideShorts(bufPtr, nameLen)))
        }
    }

private fun queryComputerName(format: ComputerNameFormat): WhoamiRustResult<OsString> =
    withWinZeroedBuffer(4L, 4L) { sizePtr ->
        PrimitiveLayouts.U32.writeNative(sizePtr.rawAddress, 0u)
        if (getComputerNameExW(format, MutPtr(0L), sizePtr) != 0) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        val err = windowsLastError()
        if (err != ERR_MORE_DATA) {
            return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(err))
        }
        val cap = PrimitiveLayouts.U32.readNative(sizePtr.rawAddress).toInt()
        if (cap <= 0) {
            return@withWinZeroedBuffer RustResult.Ok(OsString.from(""))
        }
        withWinZeroedBuffer(cap.toLong() * 2L, 2L) { bufPtr ->
            if (getComputerNameExW(format, bufPtr, sizePtr) == 0) {
                return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
            }
            val len =
                PrimitiveLayouts.U32
                    .readNative(sizePtr.rawAddress)
                    .toInt()
                    .coerceIn(0, cap)
            RustResult.Ok(OsString.fromWide(readWideShorts(bufPtr, len)))
        }
    }

internal object WindowsOs : Target {
    override fun langs(): WhoamiRustResult<String> =
        withWinZeroedBuffer(4L, 4L) { numLangsPtr ->
            withWinZeroedBuffer(4L, 4L) { bufSizePtr ->
                if (getUserPreferredUILanguages(0x08uL, numLangsPtr, MutPtr(0L), bufSizePtr) == 0) {
                    return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
                }
                val cap = PrimitiveLayouts.U32.readNative(bufSizePtr.rawAddress).toInt()
                if (cap <= 0) {
                    return@withWinZeroedBuffer RustResult.Ok("")
                }
                withWinZeroedBuffer(cap.toLong() * 2L, 2L) { bufPtr ->
                    if (getUserPreferredUILanguages(0x08uL, numLangsPtr, bufPtr, bufSizePtr) == 0) {
                        return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
                    }
                    val actualLen =
                        PrimitiveLayouts.U32
                            .readNative(bufSizePtr.rawAddress)
                            .toInt()
                            .coerceIn(0, cap)
                    RustResult.Ok(parsePreferredUiLanguagesBuffer(readWideShorts(bufPtr, actualLen)))
                }
            }
        }

    override fun realname(): WhoamiRustResult<OsString> = extendedName(ExtendedNameFormat.Display)

    override fun username(): WhoamiRustResult<OsString> =
        io.github.kotlinmania.whoami.os.windows
            .username()

    override fun devicename(): WhoamiRustResult<OsString> = queryComputerName(ComputerNameFormat.DnsHostname)

    override fun hostname(): WhoamiRustResult<String> =
        queryComputerName(ComputerNameFormat.PhysicalDnsHostname).andThen { os ->
            stringFromOs(os).toRust()
        }

    override fun distro(): WhoamiRustResult<String> {
        val dllChars = "ntdll.dll"
        val procBytes = "RtlGetVersion".encodeToByteArray()
        return withWinZeroedBuffer((dllChars.length + 1).toLong() * 2L, 2L) { dllPtr ->
            for (idx in dllChars.indices) {
                PrimitiveLayouts.U16.writeNative(dllPtr.rawAddress + idx.toLong() * 2L, dllChars[idx].code.toUShort())
            }
            val inst = distroExternLoadLibraryExW(ConstPtr(dllPtr.rawAddress), MutPtr(0L), 0x0000_0800uL)
            if (inst.isNull()) {
                return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
            }
            try {
                withWinZeroedBuffer(procBytes.size.toLong() + 1L, 1L) { procPtr ->
                    for (idx in procBytes.indices) {
                        PrimitiveLayouts.U8.writeNative(procPtr.rawAddress + idx.toLong(), procBytes[idx].toUByte())
                    }
                    val func = distroExternGetProcAddress(inst, ConstPtr(procPtr.rawAddress))
                    if (func.isNull()) {
                        return@withWinZeroedBuffer RustResult.Err(WhoamiError.fromRawOsError(windowsLastError()))
                    }
                    val layout = OsVersionInfoEx.typeLayout()
                    withWinZeroedBuffer(layout.sizeBytes, layout.alignBytes) { verPtr ->
                        PrimitiveLayouts.U32.writeNative(verPtr.rawAddress, layout.sizeBytes.toUInt())
                        callRtlGetVersion(func, verPtr)
                        val info = layout.readNative(verPtr.rawAddress)
                        RustResult.Ok(
                            formatWindowsDistro(
                                info.majorVersion,
                                info.minorVersion,
                                info.buildNumber,
                                info.productType,
                            ),
                        )
                    }
                }
            } finally {
                distroExternFreeLibrary(inst)
            }
        }
    }

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Windows

    override fun platform(): Platform = Platform.Windows

    override fun arch(): WhoamiRustResult<Arch> {
        val layout = SystemInfo.typeLayout()
        return withWinZeroedBuffer(layout.sizeBytes, layout.alignBytes) { sysPtr ->
            getNativeSystemInfo(sysPtr)
            val info = layout.readNative(sysPtr.rawAddress)
            parseWindowsArch(info.processorArchitecture, info.processorType)
        }
    }

    override fun account(): WhoamiRustResult<OsString> =
        when (val ext = extendedName(ExtendedNameFormat.UserPrincipal)) {
            is RustResult.Ok -> ext
            is RustResult.Err -> {
                if (ext.error.kind() == ErrorKind.NotFound) {
                    username()
                } else {
                    ext
                }
            }
        }
}

internal fun Os.langs(): WhoamiRustResult<String> = WindowsOs.langs()

internal fun Os.realname(): WhoamiRustResult<OsString> = WindowsOs.realname()

internal fun Os.username(): WhoamiRustResult<OsString> = WindowsOs.username()

internal fun Os.devicename(): WhoamiRustResult<OsString> = WindowsOs.devicename()

internal fun Os.hostname(): WhoamiRustResult<String> = WindowsOs.hostname()

internal fun Os.distro(): WhoamiRustResult<String> = WindowsOs.distro()

internal fun Os.desktopEnv(): DesktopEnv = WindowsOs.desktopEnv()

internal fun Os.platform(): Platform = WindowsOs.platform()

internal fun Os.arch(): WhoamiRustResult<Arch> = WindowsOs.arch()

internal fun Os.account(): WhoamiRustResult<OsString> = WindowsOs.account()
