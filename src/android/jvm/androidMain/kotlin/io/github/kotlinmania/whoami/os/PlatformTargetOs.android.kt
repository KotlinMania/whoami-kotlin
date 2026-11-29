package io.github.kotlinmania.whoami.os

import android.os.Build
import io.github.kotlinmania.whoami.Arch
import io.github.kotlinmania.whoami.DesktopEnv
import io.github.kotlinmania.whoami.OsString
import io.github.kotlinmania.whoami.Platform
import io.github.kotlinmania.whoami.WhoamiRustResult
import java.util.Locale
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

private object AndroidTargetOs : Target {
    override fun langs(): WhoamiRustResult<String> {
        val tag = Locale.getDefault().toLanguageTag().takeIf { it.isNotEmpty() && it != "und" } ?: "en-US"
        return RustResult.Ok(tag)
    }

    override fun realname(): WhoamiRustResult<OsString> = username()

    override fun username(): WhoamiRustResult<OsString> {
        val user =
            System.getProperty("user.name")?.takeIf { it.isNotEmpty() }
                ?: System.getenv("USER")?.takeIf { it.isNotEmpty() }
                ?: "anonymous"
        return RustResult.Ok(OsString.from(user))
    }

    override fun devicename(): WhoamiRustResult<OsString> {
        val model = Build.MODEL?.takeIf { it.isNotEmpty() } ?: "Unknown"
        return RustResult.Ok(OsString.from(model))
    }

    override fun hostname(): WhoamiRustResult<String> {
        val host = Build.DEVICE?.takeIf { it.isNotEmpty() } ?: "localhost"
        return RustResult.Ok(host)
    }

    override fun distro(): WhoamiRustResult<String> {
        val release = Build.VERSION.RELEASE?.takeIf { it.isNotEmpty() }
        return RustResult.Ok(if (release != null) "Android $release" else "Android")
    }

    override fun desktopEnv(): DesktopEnv = DesktopEnv.Android

    override fun platform(): Platform = Platform.Android

    override fun arch(): WhoamiRustResult<Arch> {
        val primaryAbi = Build.SUPPORTED_ABIS?.firstOrNull().orEmpty()
        val mapped =
            when (primaryAbi) {
                "arm64-v8a" -> Arch.Arm64
                "armeabi-v7a" -> Arch.ArmV7
                "armeabi" -> Arch.ArmV6
                "x86_64" -> Arch.X64
                "x86" -> Arch.I686
                "riscv64" -> Arch.Riscv64
                else -> parseUnameArch(System.getProperty("os.arch") ?: "arm64")
            }
        return RustResult.Ok(mapped)
    }
}

internal actual fun platformTargetOs(): Target = AndroidTargetOs
