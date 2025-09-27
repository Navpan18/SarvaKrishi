package com.reinvent.sarva.utils

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object WeatherUtils {

    private const val API_KEY = "a22cc9a8ad83aef57490e2dfa6c41385"

    fun fetchWeather(activity: Activity, weatherTextView: TextView) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity)

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                val lat = it.latitude
                val lon = it.longitude
                fetchWeatherFromApi(lat, lon, weatherTextView)
            }
        }
    }

    private fun fetchWeatherFromApi(lat: Double, lon: Double, weatherTextView: TextView) {
        val url = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&units=metric&appid=$API_KEY"

        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()

        Thread {
            try {
                client.newCall(request).execute().use { response ->
                    val data = response.body?.string()
                    val json = JSONObject(data!!)
                    val temp = json.getJSONObject("main").getDouble("temp")
                    val weather = json.getJSONArray("weather").getJSONObject(0).getString("description")

                    weatherTextView.post {
                        weatherTextView.text = "$temp°C, $weather"
                    }
                }
            } catch (e: Exception) {
                Log.e("WeatherUtils", "Error: ${e.message}")
            }
        }.start()
    }
}
