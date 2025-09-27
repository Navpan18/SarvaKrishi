package com.reinvent.sarva.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.firebase.auth.FirebaseAuth
import com.reinvent.sarva.R
import com.reinvent.sarva.Utils
import com.reinvent.sarva.databinding.FragmentHomeBinding
import com.reinvent.sarva.ui.cropdoctor.CropDoctorActivity
import com.reinvent.sarva.ui.crops.AllCropsActivity
import com.reinvent.sarva.ui.crops.MyCropsActivity
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var utils: Utils

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root = binding.root

        val user = FirebaseAuth.getInstance().currentUser
        val userName = user?.email?.substringBefore("@") ?: getString(R.string.hello_farmer_default)
        binding.farmerName.text = getString(R.string.hello_farmer_with_name, userName)
        binding.todayDate.text = utils.getFormattedDate(requireContext())

        setupChart()
        fetchWeatherOnStartup()
        setupClickListeners()

        return root
    }

    private fun setupClickListeners() {
        binding.cropDoctorButton.setOnClickListener {
            if (checkCameraPermission()) {
                startActivity(Intent(requireContext(), CropDoctorActivity::class.java))
            } else {
                requestPermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            }
        }

        binding.allCropsButton.setOnClickListener {
            startActivity(Intent(requireContext(), AllCropsActivity::class.java))
        }

        binding.myCropButton.setOnClickListener {
            startActivity(Intent(requireContext(), MyCropsActivity::class.java))
        }
    }

    private fun setupChart() {
        val entries = listOf(
            Entry(0f, 26f),
            Entry(1f, 27.5f),
            Entry(2f, 28f),
            Entry(3f, 26.8f),
            Entry(4f, 29f)
        )

        val chart = binding.lineChart
        val dataSet = LineDataSet(entries, "")
        dataSet.color = ContextCompat.getColor(requireContext(), R.color.teal_700)
        dataSet.setDrawCircles(true)
        dataSet.setDrawValues(false)
        dataSet.circleRadius = 4f
        dataSet.lineWidth = 2f

        chart.data = LineData(dataSet)
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.setPinchZoom(true)
        chart.setDrawGridBackground(false)
        chart.axisRight.isEnabled = false
        chart.legend.isEnabled = false

        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "Day ${value.toInt() + 1}"
                }
            }
        }

        chart.axisLeft.setDrawGridLines(true)
        chart.invalidate()
    }

    private fun fetchWeatherOnStartup() {
        binding.weatherLoader.visibility = View.VISIBLE
        val locationManager = requireActivity().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
            return
        }

        locationManager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, object : LocationListener {
            override fun onLocationChanged(location: Location) {
                fetchWeather(location.latitude, location.longitude)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }, null)
    }

    @SuppressLint("SetTextI18n")
    private fun fetchWeather(lat: Double, lon: Double) {
        val lang = Locale.getDefault().language
        val apiKey = "a22cc9a8ad83aef57490e2dfa6c41385"
        val url = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$apiKey&units=metric&lang=$lang"

        OkHttpClient().newCall(Request.Builder().url(url).build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    binding.weatherLoader.visibility = View.GONE
                    Toast.makeText(requireContext(), "Failed to fetch weather", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.let { body ->
                    val json = JSONObject(body.string())
                    val temp = json.getJSONObject("main").getDouble("temp")
                    val desc = json.getJSONArray("weather").getJSONObject(0).getString("description")

                    val tempLabel = getString(R.string.temperature_label)
                    val descLabel = getString(R.string.description_label)
                    val display = "$tempLabel: $temp°C\n$descLabel: $desc"

                    requireActivity().runOnUiThread {
                        binding.weatherText.text = display
                        binding.weatherLoader.visibility = View.GONE
                    }
                }
            }
        })
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.all { it.value }
            val message = if (allGranted) getString(R.string.permission_granted) else getString(R.string.permission_denied)
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
