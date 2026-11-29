// port-lint: tests api.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.whoami.os.TargetOs
import io.github.kotlinmania.whoami.os.daku.DakuOs
import io.github.kotlinmania.whoami.os.redox.RedoxOs
import io.github.kotlinmania.whoami.os.unix.distroXml
import io.github.kotlinmania.whoami.os.unix.osFromCStringBytes
import io.github.kotlinmania.whoami.os.unix.osFromCStringGecosBytes
import io.github.kotlinmania.whoami.os.unix.parseMachineInfoPrettyHostname
import io.github.kotlinmania.whoami.os.unix.parseOsReleaseDistro
import io.github.kotlinmania.whoami.os.unix.parseUnameArch
import io.github.kotlinmania.whoami.os.unix.parseUnixDesktopEnv
import io.github.kotlinmania.whoami.os.unix.unixHostKind
import io.github.kotlinmania.whoami.os.unixLang
import io.github.kotlinmania.whoami.os.wasi.WasiOs
import io.github.kotlinmania.whoami.os.web.WebOs
import io.github.kotlinmania.whoami.os.web.parseWebDevicename
import io.github.kotlinmania.whoami.os.web.parseWebDistro
import io.github.kotlinmania.whoami.os.web.parseWebPlatform
import io.github.kotlinmania.whoami.os.windows.ComputerNameFormat
import io.github.kotlinmania.whoami.os.windows.ERR_INSUFFICIENT_BUFFER
import io.github.kotlinmania.whoami.os.windows.ERR_MORE_DATA
import io.github.kotlinmania.whoami.os.windows.ERR_NONE_MAPPED
import io.github.kotlinmania.whoami.os.windows.ExtendedNameFormat
import io.github.kotlinmania.whoami.os.windows.OsVersionInfoEx
import io.github.kotlinmania.whoami.os.windows.SystemInfo
import io.github.kotlinmania.whoami.os.windows.formatWindowsDistro
import io.github.kotlinmania.whoami.os.windows.parsePreferredUiLanguagesBuffer
import io.github.kotlinmania.whoami.os.windows.parseWindowsArch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private fun mapEnvLookup(vars: Map<String, String>): (String) -> WhoamiRustResult<String> =
    { key ->
        val found = vars[key]
        if (found != null) {
            RustResult.Ok(found)
        } else {
            RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "missing $key"))
        }
    }

class ApiFallibleOsTest {
    @Test
    fun liveHostApiAndRealNativeCBindingsReturnConsistentNonEmptyValues() {
        val currentArch = arch()
        assertTrue(currentArch.toString().isNotEmpty())

        val currentPlatform = platform()
        assertTrue(currentPlatform.toString().isNotEmpty())

        val currentDesktop = desktopEnv()
        assertTrue(currentDesktop.toString().isNotEmpty())

        val user = username()
        assertTrue(user.isNotEmpty())
        assertEquals(user, usernameOs().toString())

        val real = realname()
        assertTrue(real.isNotEmpty())
        assertEquals(real, realnameOs().toString())

        val device = devicename()
        assertTrue(device.isNotEmpty())
        assertEquals(device, devicenameOs().toString())

        val host = hostname()
        assertTrue(host.isNotEmpty())
        assertEquals(host, host.lowercase())
        assertEquals(host, hostnameOs().toString())

        val dist = distro()
        assertTrue(dist.isNotEmpty())
        assertEquals(dist, distroOs().toString())

        val languageCodes = lang()
        assertTrue(languageCodes.isNotEmpty())

        val hostKind = unixHostKind()
        if (hostKind == 2 || hostKind == 7) {
            val fallibleUser =
                io.github.kotlinmania.whoami.fallible
                    .username()
            assertTrue(fallibleUser.isSuccess, "Expected real C getpwuid_r username to succeed: $fallibleUser")
            assertTrue(fallibleUser.unwrap().isNotEmpty())
            assertEquals(fallibleUser.unwrap(), user)

            val fallibleHost =
                io.github.kotlinmania.whoami.fallible
                    .hostname()
            assertTrue(fallibleHost.isSuccess, "Expected real C gethostname to succeed: $fallibleHost")
            assertEquals(fallibleHost.unwrap().lowercase(), host)

            val fallibleDistro =
                io.github.kotlinmania.whoami.fallible
                    .distro()
            assertTrue(fallibleDistro.isSuccess, "Expected real C distro read to succeed: $fallibleDistro")
            assertTrue(fallibleDistro.unwrap().isNotEmpty())

            if (hostKind == 2) {
                assertEquals(Platform.MacOS, currentPlatform)
                assertEquals(DesktopEnv.Aqua, currentDesktop)
                assertTrue(fallibleDistro.unwrap().contains("macOS") || fallibleDistro.unwrap().contains("Mac OS"))
                val fallibleDevice =
                    io.github.kotlinmania.whoami.fallible
                        .devicename()
                assertTrue(
                    fallibleDevice.isSuccess,
                    "Expected SCDynamicStoreCopyComputerName + CFStringGetCString to succeed on macOS: $fallibleDevice",
                )
                assertTrue(fallibleDevice.unwrap().isNotEmpty())
            }
        }
    }

    @Test
    fun languagePreferenceAndGettextLocalePrecedenceMatchUpstream() {
        val parsed = parseLanguagePreferences("en_US.UTF-8:es-MX.UTF-8:C:fr_FR")
        assertEquals(
            listOf(
                Language.Custom("en/US"),
                Language.Custom("es/MX"),
                Language.Custom("fr/FR"),
            ),
            parsed,
        )
        assertEquals(
            listOf(Language.Custom("en/US"), Language.Custom("de/DE")),
            parseLanguagePreferences("en-US;de-DE"),
        )

        val languageWins =
            unixLang(
                mapEnvLookup(
                    mapOf(
                        "LC_ALL" to "en_US.UTF-8",
                        "LANGUAGE" to "fr_FR:en_US",
                        "LANG" to "de_DE.UTF-8",
                    ),
                ),
            )
        assertEquals(RustResult.Ok("fr_FR:en_US"), languageWins)

        val cLocaleDisablesLanguage =
            unixLang(
                mapEnvLookup(
                    mapOf(
                        "LC_ALL" to "C",
                        "LANGUAGE" to "fr_FR:en_US",
                        "LANG" to "en_US.UTF-8",
                    ),
                ),
            )
        assertEquals(RustResult.Ok("C"), cLocaleDisablesLanguage)

        val emptyRejected = unixLang(mapEnvLookup(mapOf("LANG" to "")))
        assertTrue(emptyRejected.isErr())
        assertEquals(ErrorKind.NotFound, emptyRejected.unwrapErr().kind())
    }

    @Test
    fun unixParsersMatchUpstreamPlistOsReleaseMachineInfoAndGecos() {
        val macPlist =
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <plist version="1.0">
            <dict>
                <key>ProductName</key>
                <string>macOS</string>
                <key>ProductUserVisibleVersion</key>
                <string>15.4</string>
                <key>ProductVersion</key>
                <string>15.4.1</string>
            </dict>
            </plist>
            """.trimIndent()
        assertEquals(RustResult.Ok("macOS 15.4"), distroXml(macPlist))

        val versionOnlyPlist =
            """
            <dict>
                <key>ProductVersion</key>
                <string>14.2</string>
            </dict>
            """.trimIndent()
        assertEquals(RustResult.Ok("Mac OS (Unknown) 14.2"), distroXml(versionOnlyPlist))
        assertTrue(distroXml("<dict></dict>").isErr())

        val osRelease =
            """
            NAME="Ubuntu"
            PRETTY_NAME="Ubuntu 24.04.2 LTS"
            """.trimIndent().encodeToByteArray()
        assertEquals(RustResult.Ok("Ubuntu 24.04.2 LTS"), parseOsReleaseDistro(osRelease))
        assertEquals(
            RustResult.Ok("Alpine Linux"),
            parseOsReleaseDistro("NAME=\"Alpine Linux\"\nID=alpine".encodeToByteArray()),
        )

        val machineInfo = "ICON_NAME=computer\nPRETTY_HOSTNAME=\"Sydney\\'s\\tMac\\\"Pro\\\\\"\n".encodeToByteArray()
        assertEquals(
            RustResult.Ok(OsString.from("Sydney's\tMac\"Pro\\")),
            parseMachineInfoPrettyHostname(machineInfo),
        )
        assertTrue(parseMachineInfoPrettyHostname("PRETTY_HOSTNAME=\"bad\\xescape\"".encodeToByteArray()).isErr())

        assertEquals(
            RustResult.Ok(OsString.from("Sydney Renee")),
            osFromCStringGecosBytes("Sydney Renee,Room 42,555-0100\u0000".encodeToByteArray()),
        )
        assertTrue(osFromCStringGecosBytes(",Room 42".encodeToByteArray()).isErr())
        assertTrue(osFromCStringBytes(ByteArray(0)).isErr())

        assertEquals(DesktopEnv.Aqua, parseUnixDesktopEnv(OsString.from("aqua")))
        assertEquals(DesktopEnv.Gnome, parseUnixDesktopEnv(OsString.from("GNOME")))
        assertEquals(DesktopEnv.Kde, parseUnixDesktopEnv(OsString.from("plasma5")))
        assertEquals(DesktopEnv.Unknown("Unknown"), parseUnixDesktopEnv(null))
        assertEquals(Arch.Arm64, parseUnameArch("aarch64"))
        assertEquals(Arch.X64, parseUnameArch("amd64"))
        assertEquals(Arch.Riscv64, parseUnameArch("riscv64"))
        assertEquals(Arch.Unknown("alpha"), parseUnameArch("alpha"))
    }

    @Test
    fun windowsLayoutsAndParsersMatchWin32Llp64AbiAndUpstream() {
        assertEquals(0xEA, ERR_MORE_DATA)
        assertEquals(0x7A, ERR_INSUFFICIENT_BUFFER)
        assertEquals(0x534, ERR_NONE_MAPPED)
        assertEquals(3, ExtendedNameFormat.Display.toInt())
        assertEquals(8, ExtendedNameFormat.UserPrincipal.toInt())
        assertEquals(1, ComputerNameFormat.DnsHostname.toInt())
        assertEquals(5, ComputerNameFormat.PhysicalDnsHostname.toInt())

        val verLayout = OsVersionInfoEx.typeLayout()
        assertEquals(284L, verLayout.sizeBytes)
        val verBytes = ByteArray(284)
        verLayout.writeBytes(
            verBytes,
            0,
            OsVersionInfoEx(
                osVersionInfoSize = 284u,
                majorVersion = 10u,
                minorVersion = 0u,
                buildNumber = 22631u,
                productType = 1u,
            ),
        )
        val roundtripVer = verLayout.readBytes(verBytes, 0)
        assertEquals(
            "Windows 10.0.22631 (Workstation)",
            formatWindowsDistro(
                roundtripVer.majorVersion,
                roundtripVer.minorVersion,
                roundtripVer.buildNumber,
                roundtripVer.productType,
            ),
        )
        assertEquals("Windows 10.0.20348 (Server)", formatWindowsDistro(10u, 0u, 20348u, 3u))

        val sysLayout = SystemInfo.typeLayout()
        assertEquals(48L, sysLayout.sizeBytes)
        val sysBytes = ByteArray(48)
        sysLayout.writeBytes(
            sysBytes,
            0,
            SystemInfo(
                processorArchitecture = 12u,
                reserved = 0u,
                dwPageSize = 4096u,
                minimumApplicationAddressCtorArg = MutPtr(0x10000L),
                maximumApplicationAddressCtorArg = MutPtr(0x7FFF_FFFF_0000L),
                activeProcessorMask = 0xFFuL,
                numberOfProcessors = 8u,
                processorType = 0u,
                allocationGranularity = 65536u,
                processorLevel = 8u,
                processorRevision = 0u,
            ),
        )
        val roundtripSys = sysLayout.readBytes(sysBytes, 0)
        assertEquals<WhoamiRustResult<Arch>>(
            RustResult.Ok(Arch.Arm64),
            parseWindowsArch(roundtripSys.processorArchitecture, roundtripSys.processorType),
        )

        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.I686), parseWindowsArch(0u, 586u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.ArmV6), parseWindowsArch(5u, 0u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Unknown("IA64")), parseWindowsArch(6u, 2200u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.X64), parseWindowsArch(9u, 8664u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.I386), parseWindowsArch(0xFFFFu, 386u))
        assertTrue(parseWindowsArch(0xFFFFu, 9999u).isErr())
        assertTrue(parseWindowsArch(77u, 9999u).isErr())

        val langBuf =
            "en-US\u0000es-ES\u0000\u0000"
                .map { it.code.toShort() }
                .toShortArray()
        assertEquals("en-US;es-ES", parsePreferredUiLanguagesBuffer(langBuf))
    }

    @Test
    fun webRedoxWasiDakuAndTargetFallbackMatchUpstream() {
        val chromeMacUa =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        assertEquals(OsString.from("Chrome 131.0.0.0"), parseWebDevicename(chromeMacUa))
        assertEquals(RustResult.Ok("Mac OS X 10.15.7"), parseWebDistro(chromeMacUa))
        assertEquals(Platform.MacOS, parseWebPlatform(chromeMacUa))

        val edgeWinUa =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0"
        assertEquals(OsString.from("Edge 131.0.0.0"), parseWebDevicename(edgeWinUa))
        assertEquals(RustResult.Ok("Windows 10"), parseWebDistro(edgeWinUa))
        assertEquals(Platform.Windows, parseWebPlatform(edgeWinUa))

        val gnomeWebUa =
            "Mozilla/5.0 (X11; Ubuntu; Linux x86_64) AppleWebKit/605.1.15 " +
                "(KHTML, like Gecko) Version/17.0 Safari/605.1.15"
        assertEquals(OsString.from("GNOME Web"), parseWebDevicename(gnomeWebUa))
        assertEquals(RustResult.Ok("Ubuntu"), parseWebDistro(gnomeWebUa))
        assertEquals(Platform.Linux, parseWebPlatform(gnomeWebUa))

        val webOs =
            WebOs(
                userAgentProvider = { chromeMacUa },
                documentDomainProvider = { "kotlinmania.github.io" },
                languagesProvider = { "en-US;fr-FR" },
                isWasm64 = false,
            )
        assertEquals(RustResult.Ok("en-US;fr-FR"), webOs.langs())
        assertEquals(RustResult.Ok("kotlinmania.github.io"), webOs.hostname())
        assertEquals(DesktopEnv.WebBrowser, webOs.desktopEnv())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm32), webOs.arch())

        val redoxOs =
            RedoxOs(
                readEnvVar = mapEnvLookup(mapOf("LANG" to "en_US.UTF-8")),
                readTextFile = { path ->
                    when (path) {
                        "/etc/passwd" -> RustResult.Ok("root;0;0;Root\nuser;1000;1000;Redox User;/home/user;/bin/ion")
                        "sys:uname" -> RustResult.Ok("Redox\nredox-box\n0.9.0\n1\nx86_64")
                        "/etc/hostname" -> RustResult.Ok("redox-box\n")
                        "/etc/os-release" -> RustResult.Ok("PRETTY_NAME=\"Redox OS 0.9\"\n")
                        else -> RustResult.Err(WhoamiError.new(ErrorKind.NotFound, path))
                    }
                },
                readEffectiveUid = { RustResult.Ok(1000uL) },
                readEffectiveGid = { RustResult.Ok(1000uL) },
            )
        assertEquals(RustResult.Ok(OsString.from("user")), redoxOs.username())
        assertEquals(RustResult.Ok(OsString.from("Redox User")), redoxOs.realname())
        assertEquals(RustResult.Ok("Redox OS 0.9"), redoxOs.distro())
        assertEquals(DesktopEnv.Orbital, redoxOs.desktopEnv())
        assertEquals(Platform.Redox, redoxOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Unknown("x86_64")), redoxOs.arch())

        val wasiOs = WasiOs(readEnvVar = mapEnvLookup(mapOf("LANG" to "en_US.UTF-8", "USER" to "wasiuser")))
        assertEquals(RustResult.Ok(OsString.from("wasiuser")), wasiOs.username())
        assertEquals(Platform.Unknown("WASI"), wasiOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm32), wasiOs.arch())

        val dakuOs = DakuOs(isWasm64 = true)
        assertEquals(RustResult.Ok("Emulated"), dakuOs.distro())
        assertEquals(Platform.Unknown("Daku"), dakuOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm64), dakuOs.arch())

        val targetBsd = TargetOs(hostKind = 8, pointerWidthBits = 64)
        assertEquals(Platform.Bsd, targetBsd.platform())
        assertEquals(RustResult.Ok("Unknown BSD"), targetBsd.distro())
        assertFalse(TargetOs(hostKind = 0, pointerWidthBits = 16).arch().isOk())
    }
}
