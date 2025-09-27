package com.reinvent.sarva.ui.crops

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.reinvent.sarva.R
import com.reinvent.sarva.databinding.ActivityAllCropsBinding
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.*
fun getLocalizedCropName(context: Context, cropKey: String): String {
    val res = context.resources
    val pkg = context.packageName
    val resourceName = "crop_${cropKey.lowercase()}"  // e.g., crop_apple
    val stringId = res.getIdentifier(resourceName, "string", pkg)
    return if (stringId != 0) res.getString(stringId) else cropKey
}

class AllCropsActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context?) {
        val context = newBase?.let { com.reinvent.sarva.utils.LocaleHelper.applyLocale(it) }
        super.attachBaseContext(context)
    }

    private lateinit var binding: ActivityAllCropsBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var allCropsAdapter: AllCropsAdapter

    private val cropsList = listOf(
        "Apple", "Blueberry", "Cherry", "Corn", "Grape", "Orange", "Peach",
        "Pepperbell", "Potato", "Raspberry", "Rice", "Soybean", "Squash", "Strawberry", "Tomato"
    )

    private val cropsNeedingModels = setOf(
        "Apple", "Cherry", "Corn", "Grape", "Peach",
        "Potato", "Rice", "Strawberry", "Tomato", "Pepperbell"
    )


    private val myCrops: MutableSet<String> = mutableSetOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllCropsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadMyCrops()

        val languageCode = Locale.getDefault().language // e.g., "hi" or "en"

        allCropsAdapter = AllCropsAdapter(
            cropsList,
            myCrops,
            languageCode
        ) { selectedCrop ->
            handleCropSelection(selectedCrop)
        }

        binding.cropsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cropsRecyclerView.adapter = allCropsAdapter

        progressDialog = ProgressDialog(this).apply {
            setTitle(getString(R.string.download_title))
            setMessage(getString(R.string.downloading_model))
            setCancelable(false)
        }
        binding.viewMyCropsButton.text = getString(R.string.view_my_crops)

        binding.viewMyCropsButton.setOnClickListener {
            startActivity(Intent(this, MyCropsActivity::class.java))
        }

    }

    override fun onResume() {
        super.onResume()
        loadMyCrops()
        allCropsAdapter.notifyDataSetChanged()
    }

    private fun loadMyCrops() {
        val sharedPreferences = getSharedPreferences("SarvaPrefs", Context.MODE_PRIVATE)
        myCrops.clear()
        myCrops.addAll(sharedPreferences.getStringSet("myCropsList", emptySet()) ?: emptySet())
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun handleCropSelection(cropName: String) {
        val localizedName = getLocalizedCropName(this, cropName)

        if (myCrops.contains(cropName)) {

            Toast.makeText(this, getString(R.string.already_added, cropName), Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.title_add_crop, localizedName))
            .setMessage(getString(R.string.msg_add_crop, localizedName))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                myCrops.add(cropName)
                saveMyCrops()
                binding.cropsRecyclerView.adapter?.notifyDataSetChanged()

                if (cropsNeedingModels.contains(cropName)) {
                    confirmModelDownload(cropName)
                } else {
                    showFakeDownloadMessage(cropName)
                }
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()

    }

    private fun confirmModelDownload(cropName: String) {

        val localizedName = getLocalizedCropName(this, cropName)
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.title_download_model))
            .setMessage(getString(R.string.msg_download_model, localizedName))
            .setPositiveButton(getString(R.string.yes)) { _, _ -> downloadModel(cropName) }
            .setNegativeButton(getString(R.string.no)) { _, _ ->
                Toast.makeText(this, getString(R.string.crop_added_without_model, localizedName), Toast.LENGTH_SHORT).show()
            }
            .show()

    }

    private fun showFakeDownloadMessage(cropName: String) {

        val localizedName = getLocalizedCropName(this, cropName)
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.crop_added_success))
            .setMessage(getString(R.string.crop_added_message, localizedName))
            .setPositiveButton("OK") { _, _ ->
                Toast.makeText(this, "$cropName added", Toast.LENGTH_SHORT).show()
            }
            .show()

    }

    private fun downloadModel(cropName: String) {
        val modelUrl = "https://navpan2-download-model.hf.space/download/${cropName}"
        val fileName = "${cropName.lowercase()}.tflite"
        val assetsDir = getExternalFilesDir("models")

        progressDialog.show()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val filePath = saveModelFromUrl(modelUrl, assetsDir, fileName)
                withContext(Dispatchers.Main) {
                    progressDialog.dismiss()
                    Toast.makeText(this@AllCropsActivity, getString(R.string.model_download_success, filePath), Toast.LENGTH_LONG).show()

                    Log.d("ModelDownload", "Model saved at: $filePath")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressDialog.dismiss()
                    Toast.makeText(this@AllCropsActivity, getString(R.string.model_download_fail), Toast.LENGTH_SHORT).show()
                    Log.e("ModelDownload", "Error: ${e.message}")
                }
            }
        }
    }

    private fun saveModelFromUrl(url: String, assetsDir: File?, fileName: String): String {
        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()

        if (!response.isSuccessful) throw Exception("Failed to download file: ${response.code}")

        val inputStream: InputStream? = response.body?.byteStream()
        val file = File(assetsDir, fileName)

        inputStream?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }

        return file.absolutePath
    }

    private fun saveMyCrops() {
        val sharedPreferences = getSharedPreferences("SarvaPrefs", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putStringSet("myCropsList", myCrops)
            .apply()
    }
}
