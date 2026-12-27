package com.remindo.app.features.weather.data.provider

import android.content.Context
import com.remindo.app.BuildConfig
import com.remindo.app.domain.weather.model.DetailedWeather
import com.remindo.app.domain.weather.model.HourlyWeatherSlot
import com.remindo.app.domain.weather.provider.WeatherProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Direct WeatherAPI adapter. It uses one forecast.json request for current,
 * daily and hourly data and caches the raw response locally on this device.
 *
 * The API key is injected at build time from WEATHER_API_KEY; it is never
 * committed to source control. Because this is a mobile client, a determined
 * user can still extract a build-time key from the APK.
 */
class WeatherApiProvider(context: Context) : WeatherProvider {
    private val preferences = context.applicationContext.getSharedPreferences(
        CACHE_PREFERENCES,
        Context.MODE_PRIVATE
    )

    override suspend fun getDetailedWeather(city: String, language: String): DetailedWeather =
        withContext(Dispatchers.IO) {
            val normalizedCity = city.trim()
            require(normalizedCity.isNotEmpty()) { "Enter a city to load weather." }
            val normalizedLanguage = language.trim().lowercase(Locale.ROOT)
                .takeIf { LANGUAGE_CODE.matches(it) } ?: "en"

            requestMutex.withLock {
                val cacheKey = cacheKey(normalizedCity, normalizedLanguage)
                val cached = readCache(cacheKey)
                val now = System.currentTimeMillis()

                if (cached != null && now - cached.fetchedAt in 0..CACHE_TTL_MILLIS) {
                    return@withLock parseForecast(cached.payload)
                }

                try {
                    val response = requestForecast(normalizedCity, normalizedLanguage)
                    writeCache(cacheKey, response, now)
                    parseForecast(response)
                } catch (error: IOException) {
                    // Network outages may use a bounded stale response; invalid
                    // API credentials and provider errors are not silently hidden.
                    if (cached != null && now - cached.fetchedAt in 0..STALE_CACHE_LIMIT_MILLIS) {
                        parseForecast(cached.payload)
                    } else {
                        throw error
                    }
                }
            }
        }

    private fun requestForecast(city: String, language: String): String {
        val apiKey = BuildConfig.WEATHER_API_KEY.trim()
        check(apiKey.isNotEmpty()) {
            "WeatherAPI key is not configured. Add WEATHER_API_KEY to GitHub Actions secrets and rebuild."
        }

        val query = buildString {
            append("key=").append(encode(apiKey))
            append("&q=").append(encode(city))
            append("&days=1&aqi=no&alerts=no")
            append("&lang=").append(encode(language))
        }
        val connection = (URL("$BASE_URL/forecast.json?$query").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Remindo-Android")
        }

        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                }.getOrNull().orEmpty().ifBlank { "Weather service returned HTTP $status." }
                throw IllegalStateException(message)
            }
            // Validate the response before caching it.
            JSONObject(body).getJSONObject("forecast")
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun parseForecast(raw: String): DetailedWeather {
        val root = JSONObject(raw)
        val location = root.getJSONObject("location")
        val current = root.getJSONObject("current")
        val currentCondition = current.getJSONObject("condition")
        val firstDay = root.getJSONObject("forecast")
            .getJSONArray("forecastday")
            .getJSONObject(0)
        val day = firstDay.getJSONObject("day")
        val astronomy = firstDay.getJSONObject("astro")
        val hours = firstDay.getJSONArray("hour")
        val currentEpoch = current.optLong("last_updated_epoch", System.currentTimeMillis() / 1000L)

        val hourlySlots = buildList {
            for (index in 0 until hours.length()) {
                val hour = hours.getJSONObject(index)
                if (hour.optLong("time_epoch") < currentEpoch) continue
                val time = hour.optString("time").substringAfter(" ", hour.optString("time"))
                add(
                    HourlyWeatherSlot(
                        timeLabel = time,
                        kind = "weather",
                        temperatureC = hour.optDouble("temp_c").roundToInt(),
                        isNight = hour.optInt("is_day", 1) == 0
                    )
                )
                if (size == MAX_HOURLY_SLOTS) break
            }
        }

        val nextConditions = hourlySlots.mapNotNull { slot ->
            slot.timeLabel.takeIf { slot.temperatureC != null }?.let { "$it ${slot.temperatureC}°" }
        }.joinToString(", ")

        return DetailedWeather(
            city = location.optString("name", ""),
            country = location.optString("country", ""),
            temperatureC = current.optDouble("temp_c").roundToInt(),
            feelsLikeC = current.optDouble("feelslike_c").roundToInt(),
            condition = currentCondition.optString("text", "Conditions unavailable"),
            highC = day.optDouble("maxtemp_c").roundToInt(),
            lowC = day.optDouble("mintemp_c").roundToInt(),
            humidityPercent = current.optInt("humidity"),
            windKmh = current.optDouble("wind_kph").roundToInt(),
            rainChancePercent = day.optInt("daily_chance_of_rain"),
            sunrise = astronomy.optString("sunrise", "Unavailable"),
            sunset = astronomy.optString("sunset", "Unavailable"),
            hourlySummary = nextConditions.ifBlank { "Hourly forecast unavailable" },
            hourlySlots = hourlySlots
        )
    }

    private fun readCache(key: String): CachedResponse? {
        val json = preferences.getString(key, null) ?: return null
        return runCatching {
            val cached = JSONObject(json)
            CachedResponse(
                fetchedAt = cached.getLong("fetched_at"),
                payload = cached.getString("payload")
            )
        }.getOrNull()
    }

    private fun writeCache(key: String, payload: String, fetchedAt: Long) {
        preferences.edit()
            .putString(
                key,
                JSONObject()
                    .put("fetched_at", fetchedAt)
                    .put("payload", payload)
                    .toString()
            )
            .apply()
    }

    private fun cacheKey(city: String, language: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("${city.lowercase(Locale.ROOT)}|$language".toByteArray(Charsets.UTF_8))
        return "forecast_" + bytes.joinToString("") { "%02x".format(it) }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private data class CachedResponse(val fetchedAt: Long, val payload: String)

    companion object {
        private const val BASE_URL = "https://api.weatherapi.com/v1"
        private const val CACHE_PREFERENCES = "remindo_weather_api_cache"
        private const val CACHE_TTL_MILLIS = 15 * 60 * 1000L
        private const val STALE_CACHE_LIMIT_MILLIS = 6 * 60 * 60 * 1000L
        private const val CONNECT_TIMEOUT_MILLIS = 10_000
        private const val READ_TIMEOUT_MILLIS = 12_000
        private const val MAX_HOURLY_SLOTS = 8
        private val LANGUAGE_CODE = Regex("[a-z]{2,3}")
        private val requestMutex = Mutex()
    }
}
