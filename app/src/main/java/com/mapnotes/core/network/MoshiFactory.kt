package com.mapnotes.core.network

import com.squareup.moshi.Moshi

/**
 * Creates Moshi instances used by Retrofit converters.
 *
 * Moshi codegen is expected. DTO classes should use
 * `@JsonClass(generateAdapter = true)`.
 */
object MoshiFactory {

  /**
   * Creates a default [Moshi] instance.
   */
  fun create(): Moshi {
    return Moshi.Builder().build()
  }
}