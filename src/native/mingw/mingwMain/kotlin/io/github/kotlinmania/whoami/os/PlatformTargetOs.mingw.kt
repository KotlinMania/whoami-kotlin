@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.whoami.WhoamiRustResult
import kotlinx.cinterop.CFunction
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.UShortVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.get
import kotlinx.cinterop.invoke
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import kotlinx.cinterop.wcstr
import platform.posix.getenv
import platform.windows.COMPUTER_NAME_FORMAT
import platform.windows.DWORDVar
import platform.windows.FreeLibrary
import platform.windows.GetComputerNameExW
import platform.windows.GetLastError
import platform.windows.GetNativeSystemInfo
import platform.windows.GetProcAddress
import platform.windows.GetUserNameW
import platform.windows.GetUserPreferredUILanguages
import platform.windows.LOAD_LIBRARY_SEARCH_SYSTEM32
import platform.windows.LoadLibraryExW
import platform.windows.MUI_LANGUAGE_NAME
import platform.windows.OSVERSIONINFOEXW
import platform.windows.SYSTEM_INFO
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private typealias RtlGetVersionFn = CFunction<(CPointer<OSVERSIONINFOEXW>) -> UInt>

private object MingwWindowsAccess : WindowsSystemAccess {
    override fun readPreferredUiLanguages(): WhoamiRustResult<ShortArray> =
        memScoped {
            val numLanguages = alloc<DWORDVar>()
            val bufferSize = alloc<DWORDVar>()
            if (GetUserPreferredUILanguages(
                    MUI_LANGUAGE_NAME.convert(),
                    numLanguages.ptr,
                    null,
                    bufferSize.ptr,
                ) == 0
            ) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
            }
            val cap = bufferSize.value.toInt()
            if (cap <= 0) {
                return@memScoped RustResult.Ok(ShortArray(0))
            }
            val buf = allocArray<UShortVar>(cap)
            if (GetUserPreferredUILanguages(
                    MUI_LANGUAGE_NAME.convert(),
                    numLanguages.ptr,
                    buf,
                    bufferSize.ptr,
                ) == 0
            ) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
            }
            val actualLen = bufferSize.value.toInt().coerceIn(0, cap)
            RustResult.Ok(ShortArray(actualLen) { index -> buf[index].toShort() })
        }

    override fun readUserName(): WhoamiRustResult<OsString> =
        memScoped {
            val size = alloc<DWORDVar>()
            size.value = 0u
            GetUserNameW(null, size.ptr)
            val err = GetLastError().toInt()
            if (err != ERR_INSUFFICIENT_BUFFER) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(err))
            }
            val cap = size.value.toInt()
            val buf = allocArray<UShortVar>(cap)
            if (GetUserNameW(buf, size.ptr) == 0) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
            }
            val charLen = (size.value.toInt() - 1).coerceAtLeast(0)
            RustResult.Ok(OsString.fromWide(ShortArray(charLen) { index -> buf[index].toShort() }))
        }

    override fun readExtendedUserName(format: ExtendedNameFormat): WhoamiRustResult<OsString> {
        if (format == ExtendedNameFormat.UserPrincipal) {
            val domain = getenv("USERDNSDOMAIN")?.toKString()?.takeIf { it.isNotEmpty() }
            if (domain != null) {
                return readUserName().map { user ->
                    OsString.from("${user.toStringLossy()}@$domain")
                }
            }
            return RustResult.Err(errMissingRecord())
        }
        return readUserName()
    }

    override fun readComputerName(format: ComputerNameFormat): WhoamiRustResult<OsString> =
        memScoped {
            val winFmt =
                when (format) {
                    ComputerNameFormat.PhysicalDnsHostname ->
                        COMPUTER_NAME_FORMAT.ComputerNamePhysicalDnsHostname
                    else -> COMPUTER_NAME_FORMAT.ComputerNameDnsHostname
                }
            val size = alloc<DWORDVar>()
            size.value = 0u
            GetComputerNameExW(winFmt, null, size.ptr)
            val err = GetLastError().toInt()
            if (err != ERR_MORE_DATA) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(err))
            }
            val cap = size.value.toInt()
            val buf = allocArray<UShortVar>(cap)
            if (GetComputerNameExW(winFmt, buf, size.ptr) == 0) {
                return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
            }
            val len = size.value.toInt().coerceIn(0, cap)
            RustResult.Ok(OsString.fromWide(ShortArray(len) { index -> buf[index].toShort() }))
        }

    override fun readRtlOsVersion(): WhoamiRustResult<WindowsOsVersion> =
        memScoped {
            val ntdll =
                LoadLibraryExW(
                    "ntdll.dll".wcstr.ptr,
                    null,
                    LOAD_LIBRARY_SEARCH_SYSTEM32.convert(),
                ) ?: return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
            try {
                val proc =
                    GetProcAddress(ntdll, "RtlGetVersion")
                        ?: return@memScoped RustResult.Err(WhoamiError.fromRawOsError(GetLastError().toInt()))
                val getVersion: CPointer<RtlGetVersionFn> = proc.reinterpret()
                val version = alloc<OSVERSIONINFOEXW>()
                version.dwOSVersionInfoSize = sizeOf<OSVERSIONINFOEXW>().convert()
                getVersion(version.ptr)
                RustResult.Ok(
                    WindowsOsVersion(
                        majorVersion = version.dwMajorVersion,
                        minorVersion = version.dwMinorVersion,
                        buildNumber = version.dwBuildNumber,
                        productType = version.wProductType,
                    ),
                )
            } finally {
                FreeLibrary(ntdll)
            }
        }

    override fun readNativeSystemArch(): WhoamiRustResult<WindowsArchInfo> =
        memScoped {
            val sysInfo = alloc<SYSTEM_INFO>()
            GetNativeSystemInfo(sysInfo.ptr)
            val archPtr: CPointer<UShortVar> = sysInfo.ptr.reinterpret()
            val procArch: UShort = archPtr[0]
            val procTypePtr: CPointer<UIntVar> =
                sysInfo.dwProcessorType.let {
                    val tmp = alloc<UIntVar>()
                    tmp.value = it
                    tmp.ptr
                }
            RustResult.Ok(
                WindowsArchInfo(
                    processorArchitecture = procArch,
                    processorType = procTypePtr[0],
                ),
            )
        }
}

internal actual fun platformTargetOs(): Target = WindowsOs(MingwWindowsAccess)
