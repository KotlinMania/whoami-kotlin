package io.github.kotlinmania.whoami.os

import io.github.kotlinmania.whoami.ErrorKind
import io.github.kotlinmania.whoami.WhoamiError
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal actual fun platformTargetOs(): Target =
    WasiOs(
        readEnvVar = { name ->
            if (name == "LANG") {
                RustResult.Ok("en_US.UTF-8")
            } else {
                RustResult.Err(WhoamiError.new(ErrorKind.NotFound, "environment variable not found: $name"))
            }
        },
        pointerWidthBits = 32,
    )
