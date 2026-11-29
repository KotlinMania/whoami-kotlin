#if canImport(Testing)
import Testing
import Whoami

@Suite("Whoami Module Smoke Tests")
struct WhoamiModuleSmokeTests {
    @Test("Whoami swift module imported cleanly")
    func testSwiftModuleLoads() throws {
        #expect(Arch.Arm64.shared.toString() == "arm64")
    }
}
#elseif canImport(XCTest)
import XCTest
import Whoami

final class WhoamiModuleSmokeTests: XCTestCase {
    func testSwiftModuleLoads() throws {
        XCTAssertTrue(Arch.Arm64.shared.toString() == "arm64")
    }
}
#endif
