package com.example.weatherapp

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import android.widget.SearchView
import com.example.weatherapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        // Default city
        fetchWeatherData("Kahuta")

        setupSearchView()
    }

    private fun setupSearchView() {
        val searchView = binding.searchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    fetchWeatherData(it)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return true
            }
        })
    }

    private fun fetchWeatherData(cityName: String) {

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiInterface::class.java)

        val call = apiService.getWeatherData(
            city = cityName,
            apiKey = "f4fb7778636cb4d554de010778b36114",
            units = "metric"
        )

        call.enqueue(object : Callback<WeatherApp> {

            override fun onResponse(
                call: Call<WeatherApp>,
                response: Response<WeatherApp>
            ) {
                val body = response.body()

                if (response.isSuccessful && body != null) {

                    val temperature = body.main.temp
                    val maxTemp = body.main.temp_max
                    val minTemp = body.main.temp_min
                    val humidity = body.main.humidity
                    val windSpeed = body.wind.speed
                    val seaLevel = body.main.pressure
                    val sunRise = body.sys.sunrise
                    val sunSet = body.sys.sunset
                    val condition = body.weather.firstOrNull()?.main ?: "Unknown"

                    binding.temp.text = "$temperature°C"
                    binding.weather.text = condition
                    binding.maxTemp.text = "Max Temp: $maxTemp°C"
                    binding.minTemp.text = "Min Temp: $minTemp°C"
                    binding.humidity.text = "$humidity%"
                    binding.windSpeed.text = "$windSpeed m/s"
                    binding.sunRise.text = "$sunRise"
                    binding.sunSet.text = "$sunSet"
                    binding.Sea.text = "$seaLevel hPa"
                    binding.Condition.text = condition
                    binding.day.text = dayName(System.currentTimeMillis())
                    binding.date.text = currentDate()
                    binding.cityName.text = cityName

                    changeImagesAccordingToWeatherCondition(condition)
                }
            }

            override fun onFailure(call: Call<WeatherApp>, t: Throwable) {
                Log.e("WeatherError", "onFailure: ${t.message}")
            }
        })
    }

    private fun unixToTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }

    private fun currentDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun dayName(timestamp: Long): String {
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    private fun changeImagesAccordingToWeatherCondition(condition: String) {

        when (condition) {

            "Haze" -> {
                binding.root.setBackgroundResource(R.drawable.colud_background)
                binding.lottieAnimationView.setAnimation(R.raw.cloud)
            }

            "Clear" -> {
                binding.root.setBackgroundResource(R.drawable.sunny_background)
                binding.lottieAnimationView.setAnimation(R.raw.sun)
            }

            "Rain" -> {
                binding.root.setBackgroundResource(R.drawable.rain_background)
                binding.lottieAnimationView.setAnimation(R.raw.rain)
            }

            else -> {
                binding.root.setBackgroundResource(R.drawable.colud_background)
                binding.lottieAnimationView.setAnimation(R.raw.cloud)
            }
        }

        binding.lottieAnimationView.playAnimation()
    }
}
