// port-lint: source platform.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.fmt.DebugTuple

/**
 * The underlying platform for a system.
 */
public sealed class Platform {
    public data object Linux : Platform()

    public data object Bsd : Platform()

    public data object Windows : Platform()

    // Note: Non-standard casing; rename to Mac rather than MacOs in whoami 2.0.0.
    public data object MacOS : Platform()

    public data object Illumos : Platform()

    public data object Ios : Platform()

    public data object Android : Platform()

    // Note: Separate for different Nintendo consoles in whoami 2.0.0; currently only used for 3DS.
    public data object Nintendo : Platform()

    // Note: Currently unused, remove in whoami 2.0.0.
    public data object Xbox : Platform()

    public data object PlayStation : Platform()

    public data object Fuchsia : Platform()

    public data object Redox : Platform()

    public data object Hurd : Platform()

    public data class Unknown(
        public val platform: String,
    ) : Platform()

    public fun fmt(f: StringBuilder) {
        if (this is Unknown) {
            f.append("Unknown: ")
        }
        f.append(
            when (this) {
                Linux -> "Linux"
                Bsd -> "BSD"
                Windows -> "Windows"
                MacOS -> "Mac OS"
                Illumos -> "illumos"
                Ios -> "iOS"
                Android -> "Android"
                Nintendo -> "Nintendo"
                Xbox -> "XBox"
                PlayStation -> "PlayStation"
                Fuchsia -> "Fuchsia"
                Redox -> "Redox"
                Hurd -> "GNU Hurd"
                is Unknown -> platform
            },
        )
    }

    public fun debugFmt(f: StringBuilder) {
        when (this) {
            Linux -> DebugTuple(f, "Linux").finish()
            Bsd -> DebugTuple(f, "Bsd").finish()
            Windows -> DebugTuple(f, "Windows").finish()
            MacOS -> DebugTuple(f, "MacOS").finish()
            Illumos -> DebugTuple(f, "Illumos").finish()
            Ios -> DebugTuple(f, "Ios").finish()
            Android -> DebugTuple(f, "Android").finish()
            Nintendo -> DebugTuple(f, "Nintendo").finish()
            Xbox -> DebugTuple(f, "Xbox").finish()
            PlayStation -> DebugTuple(f, "PlayStation").finish()
            Fuchsia -> DebugTuple(f, "Fuchsia").finish()
            Redox -> DebugTuple(f, "Redox").finish()
            Hurd -> DebugTuple(f, "Hurd").finish()
            is Unknown -> DebugTuple(f, "Unknown").fieldWith { appendDebugString(it, platform) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    public fun clone(): Platform = if (this is Unknown) copy() else this

    final override fun toString(): String = buildString { fmt(this) }
}
