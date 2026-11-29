// port-lint: source os/windows.rs
package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import io.github.kotlinmania.whoami.stringFromOsRust
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal enum class ExtendedNameFormat(
    val rawCode: Int,
) {
    Unknown(0),
    FullyQualifiedDN(1),
    SamCompatible(2),
    Display(3),
    UniqueId(6),
    Canonical(7),
    UserPrincipal(8),
    CanonicalEx(9),
    ServicePrincipal(10),
    DnsDomain(12),
    GivenName(13),
    Surname(14),
}

internal enum class ComputerNameFormat(
    val rawCode: Int,
) {
    NetBIOS(0),
    DnsHostname(1),
    DnsDomain(2),
    DnsFullyQualified(3),
    PhysicalNetBIOS(4),
    PhysicalDnsHostname(5),
    PhysicalDnsDomain(6),
    PhysicalDnsFullyQualified(7),
    Max(8),
}

internal const val ERR_MORE_DATA: Int = 0xEA
internal const val ERR_INSUFFICIENT_BUFFER: Int = 0x7A
internal const val ERR_NONE_MAPPED: Int = 0x534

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

private fun parseWindowsProcessorType(processorType: UInt): RustResult<Arch, UInt> =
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

internal interface WindowsSystemAccess {
    fun readPreferredUiLanguages(): WhoamiRustResult<ShortArray>

    fun readUserName(): WhoamiRustResult<OsString>

    fun readExtendedUserName(format: ExtendedNameFormat): WhoamiRustResult<OsString>

    fun readComputerName(format: ComputerNameFormat): WhoamiRustResult<OsString>

    fun readRtlOsVersion(): WhoamiRustResult<WindowsOsVersion>

    fun readNativeSystemArch(): WhoamiRustResult<WindowsArchInfo>
}

internal data class WindowsOsVersion(
    val majorVersion: UInt,
    val minorVersion: UInt,
    val buildNumber: UInt,
    val productType: UByte,
)

internal data class WindowsArchInfo(
    val processorArchitecture: UShort,
    val processorType: UInt,
)

/**
 * Windows operating system target implementation.
 */
internal class WindowsOs(
    private val sys: WindowsSystemAccess,
) : Target {
    override fun langs(): WhoamiRustResult<String> =
        sys.readPreferredUiLanguages().map(::parsePreferredUiLanguagesBuffer)

    override fun realname(): WhoamiRustResult<OsString> =
        sys.readExtendedUserName(ExtendedNameFormat.Display)

    override fun username(): WhoamiRustResult<OsString> = sys.readUserName()

    override fun devicename(): WhoamiRustResult<OsString> =
        sys.readComputerName(ComputerNameFormat.DnsHostname)

    override fun hostname(): WhoamiRustResult<String> =
        sys.readComputerName(ComputerNameFormat.PhysicalDnsHostname).andThen(::stringFromOsRust)

    override fun distro(): WhoamiRustResult<String> =
        sys.readRtlOsVersion().map { ver ->
            formatWindowsDistro(
                majorVersion = ver.majorVersion,
                minorVersion = ver.minorVersion,
                buildNumber = ver.buildNumber,
                productType = ver.productType,
            )
        }

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Windows

    override fun platform(): Platform = Platform.Windows

    override fun arch(): WhoamiRustResult<Arch> =
        sys.readNativeSystemArch().andThen { info ->
            parseWindowsArch(info.processorArchitecture, info.processorType)
        }

    override fun account(): WhoamiRustResult<OsString> =
        when (val principal = sys.readExtendedUserName(ExtendedNameFormat.UserPrincipal)) {
            is RustResult.Ok -> principal
            is RustResult.Err -> {
                if (principal.error.kind == ErrorKind.NotFound) {
                    username()
                } else {
                    principal
                }
            }
        }
}
