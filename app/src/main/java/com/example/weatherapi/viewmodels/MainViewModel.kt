package com.example.weatherapi.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherapi.WeatherRepository
import com.example.weatherapi.models.Place
import com.example.weatherapi.models.SavedWeather
import com.example.weatherapi.models.validate
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class WeatherState(
    val saved: SavedWeather? = null,
    val loading: Boolean = false,
    val offline: Boolean = false,
    val error: String? = null,
    val matches: List<Place> = emptyList()
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val preferences = app.getSharedPreferences("weather", 0)
    private val gson = Gson()
    private val repository = WeatherRepository()
    private var request: Job? = null
    val state = MutableLiveData(WeatherState(saved = readSaved()))
    var fahrenheit = preferences.getBoolean("fahrenheit", false)
        private set

    init { refresh() }

    private fun readSaved(): SavedWeather? = runCatching {
        gson.fromJson(preferences.getString("forecast", null), SavedWeather::class.java)?.also {
            it.weather.validate()
        }
    }.getOrNull()

    fun refresh() = load(state.value?.saved?.place ?: Place.suggestions.first())

    fun toggleUnit() {
        fahrenheit = !fahrenheit
        preferences.edit().putBoolean("fahrenheit", fahrenheit).apply()
        state.value = state.value?.copy()
    }

    fun dismissMatches() { state.value = state.value?.copy(matches = emptyList()) }

    fun search(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.length !in 2..80) {
            request?.cancel()
            state.value = state.value?.copy(loading = false, matches = emptyList(), error = "Enter a city name with 2–80 characters.")
            return
        }
        request?.cancel()
        request = viewModelScope.launch {
            state.value = state.value?.copy(loading = true, error = null, matches = emptyList())
            try {
                val matches = repository.search(query)
                if (matches.size == 1) {
                    updateForecast(matches.first())
                } else {
                    state.value = state.value?.copy(loading = false, matches = matches,
                        error = if (matches.isEmpty()) "No cities found for “$query”. Try another name." else null)
                }
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) {
                state.value = state.value?.copy(loading = false, error = "City search couldn’t connect. Check your connection and try again.")
            }
        }
    }

    fun load(place: Place) {
        request?.cancel()
        request = viewModelScope.launch {
            state.value = state.value?.copy(loading = true, error = null, matches = emptyList())
            try { updateForecast(place)
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) {
                state.value = state.value?.copy(loading = false, offline = true,
                    error = "Couldn’t update ${place.name}. Check your connection and retry.")
            }
        }
    }

    private suspend fun updateForecast(place: Place) {
        val saved = repository.load(place)
        preferences.edit().putString("forecast", gson.toJson(saved)).apply()
        state.value = WeatherState(saved = saved)
    }
}
