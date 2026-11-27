package com.example.weatherapi

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.weatherapi.uis.MainActivity2
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherUiTest {
    @Test fun startupUnitsRecreationAndEmptySearch() {
        val preferences = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("weather", 0)
        val original = preferences.getBoolean("fahrenheit", false)
        preferences.edit().putBoolean("fahrenheit", false).commit()
        try {
            ActivityScenario.launch(MainActivity2::class.java).use { screen ->
                onView(withText("ATMOS")).check(matches(isDisplayed()))
                onView(withId(R.id.unitButton)).check(matches(withText("°C / °F"))).perform(click())
                onView(withId(R.id.unitButton)).check(matches(withText("°F / °C")))
                screen.recreate()
                onView(withId(R.id.unitButton)).check(matches(withText("°F / °C")))
                onView(withId(R.id.searchButton)).perform(click())
                onView(withId(R.id.message)).check(matches(withText("Enter a city name with 2–80 characters.")))
            }
        } finally { preferences.edit().putBoolean("fahrenheit", original).commit() }
    }
}
