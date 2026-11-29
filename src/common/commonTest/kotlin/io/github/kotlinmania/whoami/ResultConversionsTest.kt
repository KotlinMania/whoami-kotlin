// port-lint: tests conversions.rs
package io.github.kotlinmania.whoami

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ResultConversionsTest {
    @Test
    fun osStringValidAndInvalidUtf8Conversions() {
        val valid = OsString.from("sydney")
        assertEquals(6, valid.len())
        assertFalse(valid.isEmpty())
        assertTrue(valid.isNotEmpty())
        assertEquals("sydney", valid.toStringLossy())
        assertEquals("OsString(\"sydney\")", valid.debugString())
        assertEquals(valid, valid.clone())

        val converted = stringFromOs(valid)
        assertTrue(converted.isSuccess)
        assertEquals("sydney", converted.getOrThrow())
        assertEquals("Ok(\"sydney\")", converted.debugString())

        val invalidBytes = byteArrayOf(0x66, 0x6F, 0xFF.toByte(), 0x6F)
        val nonUtf8 = OsString.fromBytes(invalidBytes)
        assertContentEquals(invalidBytes, nonUtf8.asBytes())
        assertContentEquals(invalidBytes, nonUtf8.intoVec())

        val intoResult = nonUtf8.intoString()
        assertTrue(intoResult.isFailure)
        assertEquals(ErrorKind.InvalidData, intoResult.unwrapErr().kind())

        val convResult = stringFromOs(nonUtf8)
        assertTrue(convResult.isFailure)
        assertEquals(ErrorKind.InvalidData, convResult.unwrapErr().kind())
        assertFailsWith<IllegalStateException> { convResult.expect("utf8 required") }
    }

    @Test
    fun osStringFromWideHandlesSurrogatePairsAndUnpairedSurrogates() {
        val pairUnits = shortArrayOf(0x0041, 0xD83D.toShort(), 0xDE00.toShort(), 0x0042)
        val decodedPair = OsString.fromWide(pairUnits)
        assertEquals("A\uD83D\uDE00B", decodedPair.intoString().getOrThrow())

        val loneHighUnits = shortArrayOf(0x0041, 0xD800.toShort(), 0x0042)
        assertEquals("A\uFFFDB", OsString.fromWide(loneHighUnits).toStringLossy())

        val loneLowUnits = shortArrayOf(0xDC00.toShort(), 0x005A)
        assertEquals("\uFFFDZ", OsString.fromWide(loneLowUnits).toStringLossy())
    }

    @Test
    fun whoamiErrorAndOutcomeWrappersFormatAndCompareCleanly() {
        val rawNotFound = WhoamiError.fromRawOsError(2)
        assertEquals(ErrorKind.NotFound, rawNotFound.kind())
        assertEquals(2, rawNotFound.rawOsError())
        assertTrue(rawNotFound.debugString().contains("NotFound"))
        assertTrue(rawNotFound.debugString().contains("code: 2"))

        val permErr = WhoamiError.from(ErrorKind.PermissionDenied)
        assertEquals("permission denied", permErr.toString())

        val osOk = OsStringResult.ok(OsString.from("host"))
        assertEquals("host", osOk.unwrap().toString())
        assertFailsWith<IllegalStateException> { osOk.unwrapErr() }

        val langOk = LanguageListResult.ok(listOf(Language.En(Country.Us), Language.Custom("fr/FR")))
        assertEquals(2, langOk.unwrap().size)
        assertEquals("Ok([En(Us), Custom(\"fr/FR\")])", langOk.debugString())
    }
}
