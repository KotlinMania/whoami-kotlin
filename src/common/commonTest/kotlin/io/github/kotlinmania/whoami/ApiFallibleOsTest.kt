// port-lint: tests api.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.whoami.os.ComputerNameFormat
import io.github.kotlinmania.whoami.os.DakuOs
import io.github.kotlinmania.whoami.os.ERR_MORE_DATA
import io.github.kotlinmania.whoami.os.ExtendedNameFormat
import io.github.kotlinmania.whoami.os.FallbackOs
import io.github.kotlinmania.whoami.os.RedoxOs
import io.github.kotlinmania.whoami.os.UnixOs
import io.github.kotlinmania.whoami.os.UnixPasswdField
import io.github.kotlinmania.whoami.os.UnixSystemAccess
import io.github.kotlinmania.whoami.os.WasiOs
import io.github.kotlinmania.whoami.os.WebOs
import io.github.kotlinmania.whoami.os.WindowsArchInfo
import io.github.kotlinmania.whoami.os.WindowsOs
import io.github.kotlinmania.whoami.os.WindowsOsVersion
import io.github.kotlinmania.whoami.os.WindowsSystemAccess
import io.github.kotlinmania.whoami.os.distroXml
import io.github.kotlinmania.whoami.os.envLookupFromMap
import io.github.kotlinmania.whoami.os.formatWindowsDistro
import io.github.kotlinmania.whoami.os.osFromCStringBytes
import io.github.kotlinmania.whoami.os.osFromCStringGecosBytes
import io.github.kotlinmania.whoami.os.parseBrowserDeviceName
import io.github.kotlinmania.whoami.os.parseBrowserDistro
import io.github.kotlinmania.whoami.os.parseBrowserPlatform
import io.github.kotlinmania.whoami.os.parseDesktopSession
import io.github.kotlinmania.whoami.os.parseIllumosNodename
import io.github.kotlinmania.whoami.os.parseMachineInfoPrettyHostname
import io.github.kotlinmania.whoami.os.parseOsReleaseDistro
import io.github.kotlinmania.whoami.os.parsePreferredUiLanguagesBuffer
import io.github.kotlinmania.whoami.os.parseUnameArch
import io.github.kotlinmania.whoami.os.parseWindowsArch
import io.github.kotlinmania.whoami.os.unixLang
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

class ApiFallibleOsTest {
    @Test
    fun liveHostApiAndFallibleFunctionsReturnConsistentNonEmptyValues() {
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

        val fallibleAccount =
            io.github.kotlinmania.whoami.fallible
                .account()
        if (fallibleAccount.isSuccess) {
            assertEquals(
                fallibleAccount.unwrap(),
                io.github.kotlinmania.whoami.fallible
                    .accountOs()
                    .unwrap()
                    .toString(),
            )
        }

        val fallibleHost =
            io.github.kotlinmania.whoami.fallible
                .hostname()
        if (fallibleHost.isSuccess) {
            assertEquals(fallibleHost.unwrap().lowercase(), host)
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
                envLookupFromMap(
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
                envLookupFromMap(
                    mapOf(
                        "LC_ALL" to "C",
                        "LANGUAGE" to "fr_FR:en_US",
                        "LANG" to "en_US.UTF-8",
                    ),
                ),
            )
        assertEquals(RustResult.Ok("C"), cLocaleDisablesLanguage)

        val emptyRejected = unixLang(envLookupFromMap(mapOf("LANG" to "")))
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
            RustResult.Ok(OsString.from("omni-host")),
            parseIllumosNodename("omni-host\nextra\n".encodeToByteArray()),
        )

        assertEquals(
            RustResult.Ok(OsString.from("Sydney Renee")),
            osFromCStringGecosBytes("Sydney Renee,Room 42,555-0100\u0000".encodeToByteArray()),
        )
        assertTrue(osFromCStringGecosBytes(",Room 42".encodeToByteArray()).isErr())
        assertTrue(osFromCStringBytes(null).isErr())

        assertEquals(DesktopEnv.Aqua, parseDesktopSession("aqua"))
        assertEquals(DesktopEnv.Gnome, parseDesktopSession("GNOME"))
        assertEquals(DesktopEnv.Kde, parseDesktopSession("plasma5"))
        assertEquals(DesktopEnv.Unknown("Unknown"), parseDesktopSession(null))
        assertEquals(Arch.Arm64, parseUnameArch("aarch64"))
        assertEquals(Arch.X64, parseUnameArch("amd64"))
        assertEquals(Arch.Riscv64, parseUnameArch("riscv64"))
        assertEquals(Arch.Unknown("alpha"), parseUnameArch("alpha"))

        val fakeUnix =
            UnixOs(
                object : UnixSystemAccess {
                    override val targetPlatform: Platform = Platform.Linux
                    override val isMacOs: Boolean = false
                    override val isIllumos: Boolean = false

                    override fun readEnvVar(name: String): WhoamiRustResult<String> =
                        envLookupFromMap(mapOf("LANG" to "en_US.UTF-8"))(name)

                    override fun readEnvVarOs(name: String): OsString? =
                        if (name == "DESKTOP_SESSION") OsString.from("ubuntu") else null

                    override fun readPasswdField(field: UnixPasswdField): WhoamiRustResult<OsString> =
                        if (field == UnixPasswdField.Real) {
                            RustResult.Ok(OsString.from("Iris Witness"))
                        } else {
                            RustResult.Ok(OsString.from("iris"))
                        }

                    override fun readHostname(): WhoamiRustResult<String> = RustResult.Ok("witness-box")

                    override fun readUnameMachine(): WhoamiRustResult<String> = RustResult.Ok("x86_64")

                    override fun readMacComputerName(): WhoamiRustResult<OsString> =
                        RustResult.Ok(OsString.from(""))

                    override fun readFileBytes(path: String): WhoamiRustResult<ByteArray> =
                        when (path) {
                            "/etc/machine-info" -> RustResult.Ok("PRETTY_HOSTNAME=\"Witness Box\"\n".encodeToByteArray())
                            "/etc/os-release" -> RustResult.Ok("PRETTY_NAME=\"Fedora Linux 42\"\n".encodeToByteArray())
                            else -> RustResult.Err(WhoamiError.new(ErrorKind.NotFound, path))
                        }
                },
            )
        assertEquals(RustResult.Ok(OsString.from("iris")), fakeUnix.account())
        assertEquals(RustResult.Ok(OsString.from("Witness Box")), fakeUnix.devicename())
        assertEquals(RustResult.Ok("Fedora Linux 42"), fakeUnix.distro())
        assertEquals(DesktopEnv.Ubuntu, fakeUnix.desktopEnv())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.X64), fakeUnix.arch())
    }

    @Test
    fun windowsParsersAndTargetMatchUpstream() {
        assertEquals(0xEA, ERR_MORE_DATA)
        assertEquals("Windows 10.0.22631 (Workstation)", formatWindowsDistro(10u, 0u, 22631u, 1u))
        assertEquals("Windows 10.0.20348 (Server)", formatWindowsDistro(10u, 0u, 20348u, 3u))

        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.I686), parseWindowsArch(0u, 586u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.ArmV6), parseWindowsArch(5u, 0u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Unknown("IA64")), parseWindowsArch(6u, 2200u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.X64), parseWindowsArch(9u, 8664u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Arm64), parseWindowsArch(12u, 0u))
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.I386), parseWindowsArch(0xFFFFu, 386u))
        assertTrue(parseWindowsArch(0xFFFFu, 9999u).isErr())
        assertTrue(parseWindowsArch(77u, 9999u).isErr())

        val langBuf =
            "en-US\u0000es-ES\u0000\u0000"
                .map { it.code.toShort() }
                .toShortArray()
        assertEquals("en-US;es-ES", parsePreferredUiLanguagesBuffer(langBuf))

        val winOs =
            WindowsOs(
                object : WindowsSystemAccess {
                    override fun readPreferredUiLanguages(): WhoamiRustResult<ShortArray> = RustResult.Ok(langBuf)

                    override fun readUserName(): WhoamiRustResult<OsString> = RustResult.Ok(OsString.from("sydney"))

                    override fun readExtendedUserName(format: ExtendedNameFormat): WhoamiRustResult<OsString> =
                        when (format) {
                            ExtendedNameFormat.Display -> RustResult.Ok(OsString.from("Sydney Renee"))
                            ExtendedNameFormat.UserPrincipal ->
                                RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "no domain"))
                            else -> RustResult.Ok(OsString.from("sydney"))
                        }

                    override fun readComputerName(format: ComputerNameFormat): WhoamiRustResult<OsString> =
                        if (format == ComputerNameFormat.PhysicalDnsHostname) {
                            RustResult.Ok(OsString.from("solace-pc"))
                        } else {
                            RustResult.Ok(OsString.from("Solace-Desktop"))
                        }

                    override fun readRtlOsVersion(): WhoamiRustResult<WindowsOsVersion> =
                        RustResult.Ok(WindowsOsVersion(10u, 0u, 22631u, 1u))

                    override fun readNativeSystemArch(): WhoamiRustResult<WindowsArchInfo> =
                        RustResult.Ok(WindowsArchInfo(12u, 0u))
                },
            )
        assertEquals(RustResult.Ok("en-US;es-ES"), winOs.langs())
        assertEquals(RustResult.Ok(OsString.from("Sydney Renee")), winOs.realname())
        assertEquals(RustResult.Ok(OsString.from("sydney")), winOs.account())
        assertEquals(RustResult.Ok("solace-pc"), winOs.hostname())
        assertEquals(RustResult.Ok("Windows 10.0.22631 (Workstation)"), winOs.distro())
        assertEquals(DesktopEnv.Windows, winOs.desktopEnv())
        assertEquals(Platform.Windows, winOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Arm64), winOs.arch())
    }

    @Test
    fun webRedoxWasiDakuAndFallbackTargetsMatchUpstream() {
        val chromeMacUa =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        assertEquals(OsString.from("Chrome 131.0.0.0"), parseBrowserDeviceName(chromeMacUa))
        assertEquals(RustResult.Ok("Mac OS X 10.15.7"), parseBrowserDistro(chromeMacUa))
        assertEquals(Platform.MacOS, parseBrowserPlatform(chromeMacUa))

        val edgeWinUa =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0"
        assertEquals(OsString.from("Edge 131.0.0.0"), parseBrowserDeviceName(edgeWinUa))
        assertEquals(RustResult.Ok("Windows 10"), parseBrowserDistro(edgeWinUa))
        assertEquals(Platform.Windows, parseBrowserPlatform(edgeWinUa))

        val gnomeWebUa =
            "Mozilla/5.0 (X11; Ubuntu; Linux x86_64) AppleWebKit/605.1.15 " +
                "(KHTML, like Gecko) Version/17.0 Safari/605.1.15"
        assertEquals(OsString.from("GNOME Web"), parseBrowserDeviceName(gnomeWebUa))
        assertEquals(RustResult.Ok("Ubuntu"), parseBrowserDistro(gnomeWebUa))
        assertEquals(Platform.Linux, parseBrowserPlatform(gnomeWebUa))

        val webOs =
            WebOs(
                hasWindow = { true },
                readNavigatorLanguages = { listOf("en-US", "fr-FR") },
                readUserAgent = { chromeMacUa },
                readDocumentDomain = { "kotlinmania.github.io" },
                pointerWidthBits = 32,
            )
        assertEquals(RustResult.Ok("en-US;fr-FR"), webOs.langs())
        assertEquals(RustResult.Ok("kotlinmania.github.io"), webOs.hostname())
        assertEquals(DesktopEnv.WebBrowser, webOs.desktopEnv())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm32), webOs.arch())

        val redoxOs =
            RedoxOs(
                readEnvVar = envLookupFromMap(mapOf("LANG" to "en_US.UTF-8")),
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

        val wasiOs = WasiOs(readEnvVar = envLookupFromMap(mapOf("LANG" to "en_US.UTF-8", "USER" to "wasiuser")))
        assertEquals(RustResult.Ok(OsString.from("wasiuser")), wasiOs.username())
        assertEquals(Platform.Unknown("WASI"), wasiOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm32), wasiOs.arch())

        val dakuOs = DakuOs(pointerWidthBits = 64)
        assertEquals(RustResult.Ok("Emulated"), dakuOs.distro())
        assertEquals(Platform.Unknown("Daku"), dakuOs.platform())
        assertEquals<WhoamiRustResult<Arch>>(RustResult.Ok(Arch.Wasm64), dakuOs.arch())

        val fallbackFreeBsd = FallbackOs(targetOsName = "freebsd", pointerWidthBits = 64)
        assertEquals(Platform.Bsd, fallbackFreeBsd.platform())
        assertEquals(RustResult.Ok("Unknown BSD"), fallbackFreeBsd.distro())
        assertFalse(FallbackOs(targetOsName = "unknown", pointerWidthBits = 16).arch().isOk())
    }
}
