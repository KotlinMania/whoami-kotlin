// port-lint: tests platform.rs
package io.github.kotlinmania.whoami

import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformLanguageTest {
    @Test
    fun platformDisplayAndDebugNamesMatchUpstream() {
        assertEquals("Linux", Platform.Linux.toString())
        assertEquals("BSD", Platform.Bsd.toString())
        assertEquals("Windows", Platform.Windows.toString())
        assertEquals("Mac OS", Platform.MacOS.toString())
        assertEquals("illumos", Platform.Illumos.toString())
        assertEquals("iOS", Platform.Ios.toString())
        assertEquals("Android", Platform.Android.toString())
        assertEquals("Nintendo", Platform.Nintendo.toString())
        assertEquals("XBox", Platform.Xbox.toString())
        assertEquals("PlayStation", Platform.PlayStation.toString())
        assertEquals("Fuchsia", Platform.Fuchsia.toString())
        assertEquals("Redox", Platform.Redox.toString())
        assertEquals("GNU Hurd", Platform.Hurd.toString())
        assertEquals("Unknown: custom", Platform.Unknown("custom").toString())

        assertEquals("MacOS", Platform.MacOS.debugString())
        assertEquals("Unknown(\"custom\")", Platform.Unknown("custom").debugString())
        assertEquals(Platform.Unknown("custom"), Platform.Unknown("custom").clone())
    }

    @Test
    fun languageDisplayAndDebugNamesMatchUpstream() {
        assertEquals("**", Country.AnyCountry.toString())
        assertEquals("US", Country.Us.toString())
        assertEquals("Any", Country.AnyCountry.debugString())
        assertEquals("Us", Country.Us.debugString())

        assertEquals("en", Language.En(Country.AnyCountry).toString())
        assertEquals("en/US", Language.En(Country.Us).toString())
        assertEquals("es", Language.Es(Country.AnyCountry).toString())
        assertEquals("es/US", Language.Es(Country.Us).toString())
        assertEquals("zz/custom", Language.Custom("zz/custom").toString())

        assertEquals("En(Any)", Language.En(Country.AnyCountry).debugString())
        assertEquals("En(Us)", Language.En(Country.Us).debugString())
        assertEquals("Es(Us)", Language.Es(Country.Us).debugString())
        assertEquals("Custom(\"zz/custom\")", Language.Custom("zz/custom").debugString())

        assertEquals(Country.AnyCountry, Language.Custom("zz/custom").country())
        assertEquals(Country.Us, Language.En(Country.Us).country())
        assertEquals(Country.Us, Language.Es(Country.Us).country())
        assertEquals(Language.En(Country.Us), Language.En(Country.Us).clone())
    }
}
