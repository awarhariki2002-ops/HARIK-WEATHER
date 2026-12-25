package com.harik.weather

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.widget.*
import android.view.Gravity
import android.graphics.Color
import android.content.Context
import android.location.LocationListener
import android.os.Build
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection
import kotlin.concurrent.thread
import java.util.Locale

class MainActivity : Activity() {
    private var language = "en"
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var temp: TextView
    private lateinit var details: TextView
    private lateinit var forecast: TextView
    private lateinit var place: EditText

    private val words = mapOf(
        "en" to listOf("HARIK WEATHER", "Enter a city or use GPS", "Get weather", "Use my location", "Loading weather…", "Could not load weather. Check internet and city name.", "7-DAY FORECAST", "Feels like", "Humidity", "Wind"),
        "ku" to listOf("HARIK WEATHER", "ناوی شار بنووسە یان GPS بەکاربهێنە", "کەشوهەوا پیشان بدە", "شوێنی من بەکاربهێنە", "کەشوهەوا بار دەکرێت…", "نەتوانرا کەشوهەوا بهێنرێت. ئینتەرنێت و ناوی شار بپشکنە.", "پێشبینی ٧ ڕۆژ", "هەستپێکراو", "شێ", "با"),
        "ar" to listOf("HARIK WEATHER", "اكتب اسم المدينة أو استخدم GPS", "اعرض الطقس", "استخدم موقعي", "جارٍ تحميل الطقس…", "تعذر تحميل الطقس. تحقق من الإنترنت واسم المدينة.", "توقعات 7 أيام", "المحسوسة", "الرطوبة", "الرياح")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun t(i: Int) = words[language]!![i]

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 34, 28, 24)
            setBackgroundColor(Color.rgb(9, 23, 48))
            layoutDirection = if (language == "en") LinearLayout.LAYOUT_DIRECTION_LTR else LinearLayout.LAYOUT_DIRECTION_RTL
        }
        val title = TextView(this).apply {
            text = t(0); textSize = 25f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(0, 4, 0, 18); typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(title)
        val langs = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        listOf("KU" to "ku", "عربي" to "ar", "EN" to "en").forEach { (label, code) ->
            val b = Button(this).apply { text = label; setOnClickListener { language = code; buildUi() } }
            langs.addView(b)
        }
        root.addView(langs)
        place = EditText(this).apply {
            hint = t(1); setSingleLine(true); textSize = 16f
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
        }
        root.addView(place)
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val search = Button(this).apply { text = t(2); setOnClickListener {
            val city = place.text.toString().trim()
            if (city.isNotEmpty()) loadByCity(city) else showMessage(t(1))
        } }
        val gps = Button(this).apply { text = t(3); setOnClickListener { useGps() } }
        actions.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(gps, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(actions)
        status = TextView(this).apply { text = ""; textSize = 15f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; setPadding(0, 18, 0, 8) }
        temp = TextView(this).apply { text = "—°"; textSize = 64f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(0, 18, 0, 4) }
        details = TextView(this).apply { textSize = 17f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(0, 8, 0, 18) }
        forecast = TextView(this).apply { textSize = 15f; setTextColor(Color.WHITE); setPadding(0, 14, 0, 0) }
        root.addView(status); root.addView(temp); root.addView(details); root.addView(forecast)
        setContentView(root)
    }

    private fun showMessage(message: String) { runOnUiThread { status.text = message } }

    private fun loadByCity(city: String) {
        showMessage(t(4))
        thread {
            try {
                val geo = getJson("https://geocoding-api.open-meteo.com/v1/search?name=${java.net.URLEncoder.encode(city, "UTF-8")}&count=1&language=en&format=json")
                val results = geo.optJSONArray("results") ?: throw Exception()
                if (results.length() == 0) throw Exception()
                val item = results.getJSONObject(0)
                val name = item.optString("name", city)
                loadWeather(item.getDouble("latitude"), item.getDouble("longitude"), name)
            } catch (_: Exception) { showMessage(t(5)) }
        }
    }

    private fun useGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 44)
            return
        }
        showMessage(t(4))
        try {
            val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc != null) loadWeather(loc.latitude, loc.longitude, "My location")
            else showMessage("Location unavailable. Turn on GPS or search by city.")
        } catch (_: Exception) { showMessage("Location unavailable. Search by city instead.") }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 44 && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) useGps()
    }

    private fun getJson(address: String): JSONObject {
        val c = URL(address).openConnection() as HttpURLConnection
        c.connectTimeout = 12000; c.readTimeout = 12000
        return try { JSONObject(c.inputStream.bufferedReader().use { it.readText() }) } finally { c.disconnect() }
    }

    private fun loadWeather(lat: Double, lon: Double, name: String) {
        try {
            val data = getJson("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=7")
            val current = data.getJSONObject("current")
            val daily = data.getJSONObject("daily")
            val c = current.getDouble("temperature_2m").toInt()
            val feels = current.getDouble("apparent_temperature").toInt()
            val humidity = current.getInt("relative_humidity_2m")
            val wind = current.getDouble("wind_speed_10m").toInt()
            val dates = daily.getJSONArray("time")
            val max = daily.getJSONArray("temperature_2m_max")
            val min = daily.getJSONArray("temperature_2m_min")
            val lines = StringBuilder("${t(6)}\n")
            for (i in 0 until dates.length()) {
                lines.append("${dates.getString(i)}   ${max.getDouble(i).toInt()}° / ${min.getDouble(i).toInt()}°\n")
            }
            runOnUiThread {
                status.text = name
                temp.text = "$c°"
                details.text = "${t(7)}: $feels°    ${t(8)}: $humidity%    ${t(9)}: $wind km/h"
                forecast.text = lines.toString()
            }
        } catch (_: Exception) { showMessage(t(5)) }
    }
}
