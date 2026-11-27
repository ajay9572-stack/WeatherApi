package com.example.weatherapi

import com.example.weatherapi.models.*
import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class WeatherTest {
    @Test fun convertsEveryTemperatureFromCelsiusWithoutChangingSource() {
        assertEquals("32°", temperature(0.0, true))
        assertEquals("212°", temperature(100.0, true))
        assertEquals("-40°", temperature(-40.0, true))
        assertEquals("23°", temperature(22.8, false))
        assertEquals("—", temperature(null, true))
    }

    @Test fun coversWmoWeatherCodesAndNight() {
        assertEquals("Clear night", condition(0, false))
        assertEquals("Freezing rain", condition(67))
        assertEquals("Snow showers", condition(86))
        assertEquals("Thunderstorms", condition(99))
        assertEquals("Unavailable", condition(-1))
    }

    @Test fun wrapsCompassBearingsAtNorth() {
        assertEquals("N", windDirection(359.0))
        assertEquals("N", windDirection(360.0))
        assertEquals("W", windDirection(-90.0))
        assertEquals("SE", windDirection(135.0))
    }

    @Test fun selectsLocalHourInHalfHourTimezoneAndBoundsForecast() {
        val weather = Gson().fromJson(javaClass.getResource("/forecast.json")!!.readText(), WeatherResponse::class.java)
        weather.validate()
        val indices = hourlyIndices(weather)
        assertEquals(12, indices.size)
        assertTrue(weather.hourly.time[indices.first()] <= weather.current.time)
        assertTrue(weather.hourly.time[indices.first() + 1] > weather.current.time)
        val last = weather.copy(current = weather.current.copy(time = weather.hourly.time.last() + 1))
        assertEquals(listOf(weather.hourly.time.lastIndex), hourlyIndices(last))
        assertEquals(7, weather.daily.time.size)
        assertEquals(22.8, weather.current.temperature!!, 0.01)
        assertEquals(76, weather.current.humidity)
    }

    @Test fun rejectsPartialPayloadBeforeItReachesTheScreen() {
        val weather = Gson().fromJson(javaClass.getResource("/forecast.json")!!.readText(), WeatherResponse::class.java)
        assertTrue(runCatching { weather.copy(current = weather.current.copy(temperature = null)).validate() }.isFailure)
        assertTrue(runCatching { weather.copy(hourly = weather.hourly.copy(code = emptyList())).validate() }.isFailure)
        assertTrue(runCatching { weather.copy(daily = weather.daily.copy(time = emptyList())).validate() }.isFailure)
    }
}
