// port-lint: tests desktop_env.rs
package io.github.kotlinmania.whoami

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopEnvTest {
    @Test
    fun displayAndDebugNamesMatchUpstream() {
        assertEquals("Gnome", DesktopEnv.Gnome.toString())
        assertEquals("Windows", DesktopEnv.Windows.toString())
        assertEquals("LXDE", DesktopEnv.Lxde.toString())
        assertEquals("Openbox", DesktopEnv.Openbox.toString())
        assertEquals("Mate", DesktopEnv.Mate.toString())
        assertEquals("XFCE", DesktopEnv.Xfce.toString())
        assertEquals("KDE", DesktopEnv.Kde.toString())
        assertEquals("Cinnamon", DesktopEnv.Cinnamon.toString())
        assertEquals("I3", DesktopEnv.I3.toString())
        assertEquals("Aqua", DesktopEnv.Aqua.toString())
        assertEquals("IOS", DesktopEnv.Ios.toString())
        assertEquals("Android", DesktopEnv.Android.toString())
        assertEquals("Web Browser", DesktopEnv.WebBrowser.toString())
        assertEquals("Console", DesktopEnv.Console.toString())
        assertEquals("Ubuntu", DesktopEnv.Ubuntu.toString())
        assertEquals("Ermine", DesktopEnv.Ermine.toString())
        assertEquals("Orbital", DesktopEnv.Orbital.toString())
        assertEquals("Unknown: custom", DesktopEnv.Unknown("custom").toString())

        assertEquals("WebBrowser", DesktopEnv.WebBrowser.debugString())
        assertEquals("Unknown(\"sway\")", DesktopEnv.Unknown("sway").debugString())
        assertEquals(DesktopEnv.Unknown("sway"), DesktopEnv.Unknown("sway").clone())
    }

    @Test
    fun desktopEnvironmentFamiliesMatchUpstream() {
        val gtkEnvs =
            listOf(
                DesktopEnv.Gnome,
                DesktopEnv.Ubuntu,
                DesktopEnv.Cinnamon,
                DesktopEnv.Lxde,
                DesktopEnv.Mate,
                DesktopEnv.Xfce,
            )
        for (env in gtkEnvs) {
            assertTrue(env.isGtk())
            assertFalse(env.isKde())
        }

        val nonGtkEnvs =
            listOf(
                DesktopEnv.Windows,
                DesktopEnv.Openbox,
                DesktopEnv.Kde,
                DesktopEnv.I3,
                DesktopEnv.Aqua,
                DesktopEnv.Ios,
                DesktopEnv.Android,
                DesktopEnv.WebBrowser,
                DesktopEnv.Console,
                DesktopEnv.Ermine,
                DesktopEnv.Orbital,
                DesktopEnv.Unknown("GNOME"),
            )
        for (env in nonGtkEnvs) {
            assertFalse(env.isGtk())
        }

        assertTrue(DesktopEnv.Kde.isKde())
        assertFalse(DesktopEnv.Gnome.isKde())
        assertFalse(DesktopEnv.Unknown("KDE").isKde())
    }
}
