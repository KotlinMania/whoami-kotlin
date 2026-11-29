import Testing
import Whoami

@Suite("Whoami Swift Export Tests")
struct WhoamiExportTests {
    @Test func architectureDisplayNamesAndWidths() throws {
        #expect(Arch.Arm64.shared.toString() == "arm64")
        #expect(Arch.X64.shared.toString() == "x86_64")
        #expect(Arch.Unknown(arch: "custom").toString() == "Unknown: custom")

        let arm64Width = Arch.Arm64.shared.width()
        #expect(arm64Width.isSuccess)
        #expect(!arm64Width.isFailure)
        #expect(arm64Width.value == .Bits64)

        let armV7Width = Arch.ArmV7.shared.width()
        #expect(armV7Width.isSuccess)
        #expect(armV7Width.value == .Bits32)

        let unknownWidth = Arch.Unknown(arch: "custom").width()
        #expect(unknownWidth.isFailure)
        #expect(unknownWidth.value == nil)
        let widthErr = try #require(unknownWidth.error)
        #expect(widthErr.kind == .InvalidData)
    }

    @Test func platformAndDesktopEnvironmentBehavior() {
        #expect(Platform.Linux.shared.toString() == "Linux")
        #expect(Platform.MacOS.shared.toString() == "Mac OS")
        #expect(Platform.Unknown(platform: "custom").toString() == "Unknown: custom")

        #expect(DesktopEnv.Gnome.shared.isGtk())
        #expect(DesktopEnv.Ubuntu.shared.isGtk())
        #expect(!DesktopEnv.Kde.shared.isGtk())
        #expect(DesktopEnv.Kde.shared.isKde())
        #expect(DesktopEnv.Aqua.shared.toString() == "Aqua")
    }

    @Test func languageCountryAndDisplay() {
        let english = Language.En(country: .Us)
        #expect(english.toString() == "en/US")
        #expect(english.country == .Us)
        #expect(Language.Es(country: .AnyCountry).toString() == "es")
        let custom = Language.Custom(code: "zz/custom")
        #expect(custom.code == "zz/custom")
        #expect(custom.toString() == "zz/custom")
        #expect(custom.country() == .AnyCountry)
    }

    @Test func countryWidthAndOsStringConversions() throws {
        #expect(Country.AnyCountry.toString() == "**")
        #expect(Country.Us.toString() == "US")
        #expect(Width.Bits32.toString() == "32 bits")
        #expect(Width.Bits64.toString() == "64 bits")

        let osStr = OsString.Companion.shared.from(value: "sydney")
        let converted = Whoami.stringFromOs(string: osStr)
        #expect(converted.isSuccess)
        #expect(try #require(converted.getOrNull()) == "sydney")
    }

    @Test func liveHostQueriesAndFallibleEndpoints() {
        #expect(Whoami.arch().toString() == "arm64")
        #expect(Whoami.platform().toString() == "Mac OS")
        #expect(Whoami.desktopEnv().toString() == "Aqua")
        #expect(!Whoami.username().isEmpty)
        #expect(!Whoami.realname().isEmpty)
        #expect(!Whoami.devicename().isEmpty)
        #expect(!Whoami.hostname().isEmpty)
        #expect(!Whoami.distro().isEmpty)
        #expect(!Whoami.lang().isEmpty)

        let fallibleHost = fallible.hostname()
        #expect(fallibleHost.isSuccess)
        let fallibleUser = fallible.username()
        #expect(fallibleUser.isSuccess)
        let fallibleAccount = fallible.account()
        #expect(fallibleAccount.isSuccess)
        let fallibleDevice = fallible.devicename()
        #expect(fallibleDevice.isSuccess)
        let fallibleDistro = fallible.distro()
        #expect(fallibleDistro.isSuccess)
        let langsOutcome = Whoami.langs()
        #expect(langsOutcome.isSuccess != langsOutcome.isFailure)
    }
}
