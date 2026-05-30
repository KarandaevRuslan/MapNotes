package com.mapnotes.core.network

import java.util.concurrent.TimeUnit

/**
 * Configuration for HTTP clients used by remote data sources.
 *
 * @param connectTimeoutSeconds Maximum time allowed to establish a connection.
 * @param readTimeoutSeconds Maximum time allowed to read data from a server.
 * @param writeTimeoutSeconds Maximum time allowed to write data to a server.
 * @param enableLogging Whether HTTP logging should be enabled.
 */
data class HttpClientConfig(
  val connectTimeoutSeconds: Long = DefaultTimeoutSeconds,
  val readTimeoutSeconds: Long = DefaultTimeoutSeconds,
  val writeTimeoutSeconds: Long = DefaultTimeoutSeconds,
  val enableLogging: Boolean = false
) {
  companion object {
    const val DefaultTimeoutSeconds = 10L
  }
}

/**
 * Converts seconds to a [TimeUnit.SECONDS] pair used by OkHttp builders.
 */
internal val TimeoutUnit: TimeUnit = TimeUnit.SECONDS