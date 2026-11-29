// port-lint: tests arch.rs
package io.github.kotlinmania.whoami

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ArchTest {
    @Test
    fun displayNamesMatchUpstreamForAllVariants() {
        assertEquals("32 bits", Width.Bits32.toString())
        assertEquals("64 bits", Width.Bits64.toString())

        assertEquals("armv5", Arch.ArmV5.toString())
        assertEquals("armv6", Arch.ArmV6.toString())
        assertEquals("armv7", Arch.ArmV7.toString())
        assertEquals("arm64", Arch.Arm64.toString())
        assertEquals("i386", Arch.I386.toString())
        assertEquals("i586", Arch.I586.toString())
        assertEquals("i686", Arch.I686.toString())
        assertEquals("x86_64", Arch.X64.toString())
        assertEquals("mips", Arch.Mips.toString())
        assertEquals("mipsel", Arch.MipsEl.toString())
        assertEquals("mips64", Arch.Mips64.toString())
        assertEquals("mips64el", Arch.Mips64El.toString())
        assertEquals("powerpc", Arch.PowerPc.toString())
        assertEquals("powerpc64", Arch.PowerPc64.toString())
        assertEquals("powerpc64le", Arch.PowerPc64Le.toString())
        assertEquals("riscv32", Arch.Riscv32.toString())
        assertEquals("riscv64", Arch.Riscv64.toString())
        assertEquals("s390x", Arch.S390x.toString())
        assertEquals("sparc", Arch.Sparc.toString())
        assertEquals("sparc64", Arch.Sparc64.toString())
        assertEquals("wasm32", Arch.Wasm32.toString())
        assertEquals("wasm64", Arch.Wasm64.toString())
        assertEquals("Unknown: mystery", Arch.Unknown("mystery").toString())
    }

    @Test
    fun debugFormattingAndCloneMatchUpstream() {
        assertEquals("Bits32", Width.Bits32.debugString())
        assertEquals("Bits64", Width.Bits64.debugString())

        assertEquals("Arm64", Arch.Arm64.debugString())
        assertEquals("X64", Arch.X64.debugString())
        assertEquals("Unknown(\"vax\")", Arch.Unknown("vax").debugString())
        assertEquals(Arch.Arm64, Arch.Arm64.clone())
        assertEquals(Arch.Unknown("vax"), Arch.Unknown("vax").clone())
    }

    @Test
    fun widthsMatchUpstreamGroups() {
        val bits32Archs =
            listOf(
                Arch.ArmV5,
                Arch.ArmV6,
                Arch.ArmV7,
                Arch.I386,
                Arch.I586,
                Arch.I686,
                Arch.Mips,
                Arch.MipsEl,
                Arch.PowerPc,
                Arch.Riscv32,
                Arch.Sparc,
                Arch.Wasm32,
            )
        for (archItem in bits32Archs) {
            val res = archItem.width()
            assertTrue(res.isSuccess)
            assertTrue(res.isOk())
            assertFalse(res.isFailure)
            assertEquals(Width.Bits32, res.getOrThrow())
            assertEquals(Width.Bits32, res.unwrap())
            assertNull(res.errorOrNull())
        }

        val bits64Archs =
            listOf(
                Arch.Arm64,
                Arch.Mips64,
                Arch.Mips64El,
                Arch.PowerPc64,
                Arch.PowerPc64Le,
                Arch.Riscv64,
                Arch.S390x,
                Arch.Sparc64,
                Arch.Wasm64,
                Arch.X64,
            )
        for (archItem in bits64Archs) {
            val res = archItem.width()
            assertTrue(res.isSuccess)
            assertEquals(Width.Bits64, res.getOrThrow())
        }

        val unknownWidth = Arch.Unknown("mystery").width()
        assertTrue(unknownWidth.isFailure)
        assertTrue(unknownWidth.isErr())
        assertNull(unknownWidth.getOrNull())
        assertEquals(ErrorKind.InvalidData, unknownWidth.unwrapErr().kind())
        assertEquals("Tried getting width of unknown arch (mystery)", unknownWidth.unwrapErr().message)
        assertFailsWith<IllegalStateException> { unknownWidth.getOrThrow() }
    }
}
