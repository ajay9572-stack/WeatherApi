package com.example.weatherapi.uis

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.weatherapi.databinding.ActivityMain2Binding
import com.example.weatherapi.models.*
import com.example.weatherapi.viewmodels.MainViewModel
import com.example.weatherapi.viewmodels.WeatherState
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@SuppressLint("SetTextI18n")
class MainActivity2 : AppCompatActivity() {
    private lateinit var binding: ActivityMain2Binding
    private lateinit var model: MainViewModel
    private val ink = Color.rgb(24, 62, 61)
    private val muted = Color.rgb(83, 104, 103)
    private val hero = Color.rgb(25, 65, 64)
    private val line = Color.rgb(217, 223, 216)
    private var rendered: SavedWeather? = null
    private var renderedUnit = false
    private var renderedOffline = false
    private var matchesDialog: androidx.appcompat.app.AlertDialog? = null
    private var restoreScroll = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
        binding = ActivityMain2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        restoreScroll = savedInstanceState?.getInt("scroll") ?: 0
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        model = ViewModelProvider(this)[MainViewModel::class.java]
        styleButton(binding.unitButton, false)
        styleButton(binding.searchButton, true)
        binding.unitButton.setOnClickListener { model.toggleUnit() }
        binding.searchButton.setOnClickListener { search() }
        binding.searchInput.setOnEditorActionListener { _, action, event ->
            if (action == EditorInfo.IME_ACTION_SEARCH ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                search(); true
            } else false
        }
        model.state.observe(this, ::render)
    }

    private fun search() {
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(binding.searchInput.windowToken, 0)
        binding.searchInput.clearFocus()
        model.search(binding.searchInput.text.toString())
    }

    private fun render(state: WeatherState) {
        binding.progress.visibility = if (state.loading) View.VISIBLE else View.GONE
        binding.message.text = state.error.orEmpty()
        binding.message.visibility = if (state.error == null) View.GONE else View.VISIBLE
        binding.unitButton.text = if (model.fahrenheit) "°F / °C" else "°C / °F"
        binding.unitButton.contentDescription = if (model.fahrenheit) "Fahrenheit selected. Switch to Celsius" else "Celsius selected. Switch to Fahrenheit"
        if (binding.cities.childCount == 0) {
            Place.suggestions.forEach { place ->
                binding.cities.addView(button(place.name, false) {
                    binding.searchInput.setText("")
                    model.load(place)
                    binding.scroll.smoothScrollTo(0, 0)
                }.apply {
                    contentDescription = "Show weather in ${place.name}"
                    layoutParams = LinearLayout.LayoutParams(-2, dp(48)).apply { marginEnd = dp(8) }
                })
            }
        }
        if (state.matches.isNotEmpty() && matchesDialog == null) {
            val matches = state.matches
            matchesDialog = MaterialAlertDialogBuilder(this).setTitle("Choose a city")
                .setItems(matches.map { "${it.name}\n${it.subtitle()}" }.toTypedArray()) { _, index ->
                    binding.searchInput.setText("")
                    model.load(matches[index])
                }.setNegativeButton("Cancel") { _, _ -> model.dismissMatches() }
                .setOnDismissListener { matchesDialog = null; model.dismissMatches() }.show()
        }
        val saved = state.saved
        if (saved == null) {
            binding.content.removeAllViews()
            binding.content.addView(column().apply {
                pad(24); background = background(Color.WHITE, 24)
                addView(WeatherGlyph(this@MainActivity2, 2).apply { layoutParams = LinearLayout.LayoutParams(-1, dp(120)) })
                addView(text(if (state.loading) "A clearer picture is on its way." else "Find your forecast.", 24, ink, true))
                addView(text("Search for a city or explore a place above.", 15, muted).apply { top(12) })
                if (!state.loading) addView(button("Try again", true) { model.refresh() }.apply { top(16) })
            }.apply { top(24) })
            return
        }
        if (saved == rendered && renderedUnit == model.fahrenheit && renderedOffline == state.offline) return
        val previousCity = rendered?.place
        val scrollY = if (previousCity != null && previousCity != saved.place) 0 else binding.scroll.scrollY
        binding.content.removeAllViews()
        val weather = saved.weather
        val current = weather.current
        val tz = weather.timezone
        val heading = row().apply { top(22) }
        heading.addView(column().apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            addView(text(saved.place.name, 32, ink, true))
            addView(text(saved.place.subtitle(), 13, muted).apply { top(2) })
        })
        heading.addView(button("↻", false) { model.refresh() }.apply {
            textSize = 25f; contentDescription = "Refresh weather"
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        })
        binding.content.addView(heading)
        val isOld = System.currentTimeMillis() - saved.savedAt > 30 * 60 * 1000
        val status = if (state.offline || isOld) "SAVED FORECAST" else "UPDATED ${format(current.time, "HH:mm", tz)}"
        binding.content.addView(text("${format(current.time, "EEEE, d MMMM", tz)}  ·  $status", 11, muted).apply { top(12) })
        binding.content.addView(heroCard(saved).apply { top(16) })
        if (state.offline || isOld) {
            binding.content.addView(text("Saved ${format(saved.savedAt / 1000, "d MMM, HH:mm", tz)} · Connect and refresh for the latest forecast.", 12, muted).apply { top(12) })
        }
        section("The next 12 hours", "LOCAL TIME")
        val hours = row()
        hourlyIndices(weather).forEachIndexed { offset, i ->
            val selected = offset == 0
            hours.addView(column().apply {
                gravity = Gravity.CENTER; pad(10)
                background = background(if (selected) hero else Color.WHITE, 18)
                layoutParams = LinearLayout.LayoutParams(dp(70), -2).apply { marginEnd = dp(8) }
                val color = if (selected) Color.WHITE else ink
                addView(text(if (selected) "Now" else format(weather.hourly.time[i], "HH:mm", tz), 12, color, selected))
                addView(WeatherGlyph(this@MainActivity2, weather.hourly.code.getOrNull(i) ?: -1,
                    weather.hourly.isDay.getOrNull(i) == 1, if (selected) hero else Color.TRANSPARENT).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(38), dp(42))
                    contentDescription = condition(weather.hourly.code.getOrNull(i) ?: -1, weather.hourly.isDay.getOrNull(i) == 1)
                })
                addView(text(temp(weather.hourly.temperature.getOrNull(i)), 19, color, true))
                addView(text(weather.hourly.rain.getOrNull(i)?.let { "$it%" } ?: "—", 11,
                    if (selected) Color.rgb(201, 221, 211) else muted).apply { top(4); contentDescription = "Rain probability $text" })
            })
        }
        binding.content.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(hours)
        })
        section("The week ahead", "7 DAYS")
        val daily = weather.daily
        val week = column().apply { background = background(Color.WHITE, 20); pad(16) }
        val lowest = daily.low.filterNotNull().minOrNull() ?: 0.0
        val highest = daily.high.filterNotNull().maxOrNull() ?: 1.0
        daily.time.take(7).forEachIndexed { i, time ->
            week.addView(row().apply {
                minimumHeight = dp(56)
                addView(text(if (i == 0) "Today" else format(time, "EEE", tz), 14, ink, i == 0).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(49), -2)
                })
                addView(WeatherGlyph(this@MainActivity2, daily.code.getOrNull(i) ?: -1).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(34), dp(36))
                    contentDescription = condition(daily.code.getOrNull(i) ?: -1)
                })
                addView(text(daily.rain.getOrNull(i)?.let { "$it%" } ?: "—", 11, muted).apply {
                    gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(dp(36), -2)
                    contentDescription = "Rain probability $text"
                })
                addView(text(temp(daily.low.getOrNull(i)), 14, muted).apply {
                    gravity = Gravity.END; layoutParams = LinearLayout.LayoutParams(dp(35), -2)
                })
                addView(TemperatureRange(this@MainActivity2, daily.low.getOrNull(i), daily.high.getOrNull(i), lowest, highest).apply {
                    layoutParams = LinearLayout.LayoutParams(0, dp(16), 1f).apply { marginStart = dp(12); marginEnd = dp(12) }
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                })
                addView(text(temp(daily.high.getOrNull(i)), 14, ink, true).apply {
                    gravity = Gravity.END; layoutParams = LinearLayout.LayoutParams(dp(35), -2)
                })
            })
            if (i < daily.time.take(7).lastIndex) week.addView(View(this).apply {
                setBackgroundColor(line); layoutParams = LinearLayout.LayoutParams(-1, dp(1))
            })
        }
        binding.content.addView(week)
        section("A closer look", "RIGHT NOW")
        val wind = "${current.windSpeed.roundToInt()} km/h"
        val uv = daily.uv.firstOrNull()
        val metrics = listOf(
            Triple("WIND", wind, "From ${windDirection(current.windDirection)}"),
            Triple("HUMIDITY", "${current.humidity}%", "Relative humidity"),
            Triple("UV INDEX", uv?.let { String.format(Locale.US, "%.1f", it) } ?: "—", when {
                uv == null -> "Unavailable"; uv < 3 -> "Low · daily maximum"; uv < 6 -> "Moderate · daily max"; uv < 8 -> "High · daily maximum"; else -> "Very high · daily max"
            }),
            Triple("PRESSURE", "${current.pressure.roundToInt()} hPa", "Surface pressure")
        )
        metrics.chunked(2).forEach { pair ->
            binding.content.addView(row().apply {
                pair.forEachIndexed { i, metric ->
                    addView(column().apply {
                        pad(16); background = background(Color.WHITE, 18)
                        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { if (i == 0) marginEnd = dp(10) }
                        addView(text(metric.first, 10, muted, true).apply { letterSpacing = 0.1f })
                        addView(text(metric.second, 23, ink, true).apply { top(12) })
                        addView(text(metric.third, 11, muted).apply { top(4) })
                    })
                }
            }.apply { top(10) })
        }
        section("Chasing daylight", "SUNRISE & SUNSET")
        binding.content.addView(row().apply {
            pad(20); background = background(Color.rgb(237, 229, 210), 20)
            addView(column().apply {
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                addView(text("↑  SUNRISE", 11, muted, true))
                addView(text(format(daily.sunrise.firstOrNull(), "HH:mm", tz), 25, ink, true).apply { top(10) })
            })
            addView(WeatherGlyph(this@MainActivity2, 0).apply { layoutParams = LinearLayout.LayoutParams(dp(70), dp(70)) })
            addView(column().apply {
                gravity = Gravity.END; layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                addView(text("↓  SUNSET", 11, muted, true))
                addView(text(format(daily.sunset.firstOrNull(), "HH:mm", tz), 25, ink, true).apply { top(10) })
            })
        })
        binding.content.addView(button("Weather by Open-Meteo ↗", false) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/")))
        }.apply { top(24) })
        binding.content.addView(button("Place search by GeoNames ↗", false) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.geonames.org/")))
        }.apply { top(8) })
        binding.content.addView(text("Forecast times are local to ${saved.place.name}.\nModel-based weather · Made for everyday clarity.", 11, muted).apply {
            gravity = Gravity.CENTER; top(8)
        })
        rendered = saved; renderedUnit = model.fahrenheit; renderedOffline = state.offline
        binding.scroll.post {
            binding.scroll.scrollTo(0, if (restoreScroll > 0) restoreScroll else scrollY)
            restoreScroll = 0
        }
    }

    private fun heroCard(saved: SavedWeather): View {
        val w = saved.weather
        val c = w.current
        return column().apply {
            pad(24); background = background(hero, 28)
            val label = text("YOUR WEATHER, AT A GLANCE", 10, Color.rgb(195, 218, 208), true)
            label.letterSpacing = 0.14f; addView(label)
            addView(row().apply {
                addView(column().apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                    addView(text(temp(c.temperature), if (resources.configuration.screenWidthDp < 360) 66 else 80, Color.WHITE).apply {
                        typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                        letterSpacing = -0.06f; includeFontPadding = false; maxLines = 1; top(16)
                    })
                    addView(text(condition(c.code, c.isDay == 1), 20, Color.WHITE, true).apply { top(6) })
                })
                addView(WeatherGlyph(this@MainActivity2, c.code, c.isDay == 1, hero).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(112), dp(128))
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                })
            })
            addView(View(this@MainActivity2).apply {
                setBackgroundColor(Color.rgb(67, 100, 94))
                layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(22); bottomMargin = dp(16) }
            })
            addView(row().apply {
                addView(text("Feels like ${temp(c.feelsLike)}", 12, Color.rgb(213, 230, 220)).apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                addView(text("H ${temp(w.daily.high.firstOrNull())}   L ${temp(w.daily.low.firstOrNull())}", 12, Color.WHITE, true))
            })
        }
    }

    private fun section(title: String, note: String) {
        binding.content.addView(row().apply {
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(26); bottomMargin = dp(14) }
            addView(text(title, 18, ink, true).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
            addView(text(note, 9, muted, true).apply { letterSpacing = 0.1f })
        })
    }

    private fun temp(value: Double?) = temperature(value, model.fahrenheit)
    private fun format(epoch: Long?, pattern: String, zone: String): String = epoch?.let {
        SimpleDateFormat(pattern, Locale.ENGLISH).apply { timeZone = TimeZone.getTimeZone(zone) }.format(Date(it * 1000))
    } ?: "—"
    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        layoutParams = LinearLayout.LayoutParams(-2, -2)
    }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(-1, -2) }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; layoutParams = LinearLayout.LayoutParams(-1, -2) }
    private fun background(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun button(label: String, filled: Boolean, action: () -> Unit) = MaterialButton(this).apply {
        text = label; styleButton(this, filled); setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-2, dp(48))
    }
    private fun styleButton(button: MaterialButton, filled: Boolean) = with(button) {
        isAllCaps = false; textSize = 12f; cornerRadius = dp(14)
        insetTop = 0; insetBottom = 0; minimumWidth = 0; minWidth = 0
        setPadding(dp(14), 0, dp(14), 0)
        backgroundTintList = ColorStateList.valueOf(if (filled) hero else Color.TRANSPARENT)
        setTextColor(if (filled) Color.WHITE else ink)
        strokeColor = ColorStateList.valueOf(line); strokeWidth = if (filled) 0 else dp(1)
    }
    private fun View.top(value: Int) { (layoutParams as? ViewGroup.MarginLayoutParams)?.topMargin = dp(value) }
    private fun View.pad(value: Int) { setPadding(dp(value), dp(value), dp(value), dp(value)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("scroll", binding.scroll.scrollY)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        matchesDialog?.setOnDismissListener(null)
        matchesDialog?.dismiss()
        super.onDestroy()
    }
}
