package com.mapnotes.network

import com.mapnotes.BuildConfig
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit + OkHttp + Moshi setup.
 * 10-second timeouts prevent the UI from waiting too long on poor networks.
 * Logging is enabled only in DEBUG builds.
 */
object RetrofitClient {

  private const val BASE_URL = "https://api.open-meteo.com/"
  private const val TIMEOUT_SECONDS = 10L

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
      .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
      .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
      .apply {
        if (BuildConfig.DEBUG) {
          val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
          }
          addInterceptor(logger)
        }
      }
      .build()
  }

  // Moshi uses codegen only via KSP, without KotlinJsonAdapterFactory.
  // All DTO classes must have @JsonClass(generateAdapter = true),
  // otherwise Moshi will throw "No JsonAdapter for ..." at runtime.
  private val moshi: Moshi = Moshi.Builder().build()

  val weatherApi: WeatherApi by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(WeatherApi::class.java)
  }
}