// port-lint: source result.rs
package io.github.kotlinmania.whoami

/**
 * This crate's convenience type alias for `Result`s.
 */
internal typealias Result<T> = io.github.kotlinmania.rustlang.core.result.Result<T, WhoamiError>
