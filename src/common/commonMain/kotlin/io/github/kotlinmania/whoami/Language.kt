// port-lint: source language.rs
package io.github.kotlinmania.whoami

import io.github.kotlinmania.rustlang.core.fmt.DebugTuple

/**
 * Country code for a [Language] dialect.
 *
 * Uses ISO 3166-1 alpha-2.
 */
public enum class Country {
    // Note: V2: use integer bytes for country codes, with null bytes for unused positions.
    // Note: Add aliases up to 3-4 letters, but hidden.

    /**
     * Any dialect.
     */
    AnyCountry,

    /**
     * `US`: United States of America.
     */
    Us,
    ;

    public fun fmt(f: StringBuilder) {
        f.append(
            when (this) {
                AnyCountry -> "**"
                Us -> "US"
            },
        )
    }

    public fun debugFmt(f: StringBuilder) {
        val label =
            when (this) {
                AnyCountry -> "Any"
                Us -> "Us"
            }
        DebugTuple(f, label).finish()
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    override fun toString(): String = buildString { fmt(this) }
}

/**
 * A spoken language.
 *
 * Use [toString] to convert to a string of a two-letter lowercase language code
 * followed by a slash and uppercase country code, for example `en/US`.
 *
 * Language codes are defined in ISO 639, and country codes are defined in ISO 3166.
 */
public sealed class Language {
    /**
     * Custom language code.
     */
    public data class Custom(
        public val code: String,
    ) : Language()

    /**
     * `en`: English.
     */
    public data class En(
        public val country: Country,
    ) : Language()

    /**
     * `es`: Spanish.
     */
    public data class Es(
        public val country: Country,
    ) : Language()

    /**
     * Retrieve the country code for this language dialect.
     */
    public fun country(): Country =
        when (this) {
            is Custom -> Country.AnyCountry
            is En -> country
            is Es -> country
        }

    public fun fmt(f: StringBuilder) {
        when (this) {
            is Custom -> f.append(code)
            is En -> {
                if (country != Country.AnyCountry) {
                    f.append("en/")
                    country.fmt(f)
                } else {
                    f.append("en")
                }
            }
            is Es -> {
                if (country != Country.AnyCountry) {
                    f.append("es/")
                    country.fmt(f)
                } else {
                    f.append("es")
                }
            }
        }
    }

    public fun debugFmt(f: StringBuilder) {
        when (this) {
            is Custom -> DebugTuple(f, "Custom").fieldWith { appendDebugString(it, code) }.finish()
            is En -> DebugTuple(f, "En").fieldWith { country.debugFmt(it) }.finish()
            is Es -> DebugTuple(f, "Es").fieldWith { country.debugFmt(it) }.finish()
        }
    }

    public fun debugString(): String = buildString { debugFmt(this) }

    public fun clone(): Language =
        when (this) {
            is Custom -> copy()
            is En -> copy()
            is Es -> copy()
        }

    final override fun toString(): String = buildString { fmt(this) }
}
