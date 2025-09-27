# Crops Management Components - Crop Selection and Model Management

## Overview
The crops package handles crop selection, personal crop management, and dynamic TensorFlow Lite model downloading. This system allows farmers to select their crops and manages the associated AI models for disease detection.

## 🌱 Core Components

### 1. AllCropsActivity (`AllCropsActivity.kt`)
**Purpose**: Main crop selection interface with model management

**Key Features:**
- Display all 15 supported crops
- Crop selection with persistent storage
- Dynamic TensorFlow Lite model downloading
- Progress tracking for model downloads
- Localized crop names
- Model download progress indicators

**Supported Crops:**
```kotlin
private val cropsList = listOf(
    "Apple", "Blueberry", "Cherry", "Corn", "Grape", "Orange", "Peach",
    "Pepperbell", "Potato", "Raspberry", "Rice", "Soybean", "Squash", "Strawberry", "Tomato"
)

// Crops requiring dedicated AI models
private val cropsNeedingModels = setOf(
    "Apple", "Cherry", "Corn", "Grape", "Peach",
    "Potato", "Rice", "Strawberry", "Tomato", "Pepperbell"
)
```

**User Workflow:**
```
View All Crops → Select Crops → Download Models → Save to My Crops → Access Crop Doctor
```

### 2. MyCropsActivity (`MyCropsActivity.kt`)
**Purpose**: Personal crop management and removal interface

**Key Features:**
- Display user's selected crops
- Crop removal with confirmation dialogs
- Empty state handling
- Model cleanup when crops are removed
- Back navigation to previous screens

**Data Persistence:**
```kotlin
private fun loadMyCrops() {
    val sharedPreferences = getSharedPreferences("SarvaPrefs", Context.MODE_PRIVATE)
    val savedCrops = sharedPreferences.getStringSet("selected_crops", emptySet()) ?: emptySet()
    myCrops.clear()
    myCrops.addAll(savedCrops)
}

private fun saveMyCrops() {
    val sharedPreferences = getSharedPreferences("SarvaPrefs", Context.MODE_PRIVATE)
    sharedPreferences.edit()
        .putStringSet("selected_crops", myCrops.toSet())
        .apply()
}
```

### 3. AllCropsAdapter (`AllCropsAdapter.kt`)
**Purpose**: RecyclerView adapter for crop selection interface

**Key Features:**
- Efficient ViewHolder pattern
- Click handling for crop selection
- Model download progress tracking
- Dynamic UI updates based on selection state

### 4. MyCropsAdapter (`MyCropsAdapter.kt`)
**Purpose**: RecyclerView adapter for personal crop management

**Key Features:**
- Display selected crops
- Remove functionality with confirmation
- Empty state management

### 5. CropsAdapter (`CropsAdapter.kt`)
**Purpose**: Generic adapter for crop display components

## 🔄 Model Management System

### Dynamic Model Downloading
```kotlin
private fun downloadModelForCrop(cropName: String) {
    val modelUrl = "https://github.com/YourRepo/models/$cropName.tflite"
    val fileName = "$cropName.tflite"
    val assetsDir = getExternalFilesDir("models")

    progressDialog.show()

    CoroutineScope(Dispatchers.IO).launch {
        try {
            val filePath = saveModelFromUrl(modelUrl, assetsDir, fileName)
            withContext(Dispatchers.Main) {
                progressDialog.dismiss()
                Toast.makeText(this@AllCropsActivity, 
                    getString(R.string.model_download_success, filePath), 
                    Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                progressDialog.dismiss()
                Toast.makeText(this@AllCropsActivity, 
                    getString(R.string.model_download_fail), 
                    Toast.LENGTH_SHORT).show()
            }
        }
    }
}
```

### Model Storage Structure
```
External Files Directory/
└── models/
    ├── Apple.tflite
    ├── Rice.tflite
    ├── Tomato.tflite
    ├── Potato.tflite
    └── ... (other crop models)
```

### HTTP Model Download Implementation
```kotlin
private fun saveModelFromUrl(url: String, assetsDir: File?, fileName: String): String {
    val client = OkHttpClient()
    val request = Request.Builder().url(url).build()
    
    client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            throw IOException("Failed to download model: ${response.code}")
        }
        
        val file = File(assetsDir, fileName)
        response.body?.byteStream()?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        
        return file.absolutePath
    }
}
```

## 🎯 Crop Selection Workflow

### Selection Process
1. **View All Crops**: Display complete crop list with localized names
2. **Model Check**: Verify if crop requires AI model download
3. **Model Download**: Download TensorFlow Lite model if needed
4. **Save Selection**: Persist crop selection in SharedPreferences
5. **Navigate**: Access My Crops or Crop Doctor features

### Model Requirement Logic
```kotlin
private fun handleCropSelection(cropName: String) {
    if (cropsNeedingModels.contains(cropName)) {
        // Show model download dialog
        AlertDialog.Builder(this)
            .setTitle("Download Required")
            .setMessage("This crop requires downloading an AI model (${getModelSizeMB(cropName)}MB). Continue?")
            .setPositiveButton("Download") { _, _ ->
                downloadModelForCrop(cropName)
                addCropToMyList(cropName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    } else {
        // Direct addition for crops without models
        addCropToMyList(cropName)
    }
}
```

## 📱 User Interface Components

### All Crops Layout Structure
```xml
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Title -->
    <TextView android:id="@+id/all_crops_title" 
        android:text="Select Crops" />
    
    <!-- Crops RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView 
        android:id="@+id/cropsRecyclerView"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
    
    <!-- View My Crops Button -->
    <Button android:id="@+id/viewMyCropsButton"
        android:text="View My Crops" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### My Crops Layout Structure
```xml
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Title -->
    <TextView android:id="@+id/my_crops_title" 
        android:text="My Crops" />
    
    <!-- Crops RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView 
        android:id="@+id/cropsRecyclerView" />
    
    <!-- Empty State Message -->
    <TextView android:id="@+id/emptyMessage"
        android:text="No crops added yet."
        android:visibility="gone" />
    
    <!-- Back Button -->
    <Button android:id="@+id/backButton"
        android:text="Back" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### Crop Item Layout
```xml
<androidx.cardview.widget.CardView>
    <LinearLayout android:orientation="horizontal">
        
        <!-- Crop Image -->
        <ImageView android:id="@+id/crop_image"
            android:src="@drawable/crop_placeholder" />
        
        <!-- Crop Information -->
        <LinearLayout android:orientation="vertical">
            <TextView android:id="@+id/crop_name" />
            <TextView android:id="@+id/crop_status" />
            <ProgressBar android:id="@+id/download_progress"
                android:visibility="gone" />
        </LinearLayout>
        
        <!-- Action Button -->
        <Button android:id="@+id/action_button" />
        
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

## 🌐 Localization System

### Crop Name Localization
```kotlin
fun getLocalizedCropName(context: Context, cropKey: String): String {
    val res = context.resources
    val pkg = context.packageName
    val resourceName = "crop_${cropKey.lowercase()}"  // e.g., crop_apple
    val stringId = res.getIdentifier(resourceName, "string", pkg)
    
    return if (stringId != 0) res.getString(stringId) else cropKey
}
```

### String Resources Structure
```xml
<!-- strings.xml -->
<string name="crop_apple">Apple</string>
<string name="crop_rice">Rice</string>
<string name="crop_tomato">Tomato</string>
<string name="crop_potato">Potato</string>
<!-- ... other crops -->

<!-- strings-hi.xml -->
<string name="crop_apple">सेब</string>
<string name="crop_rice">चावल</string>
<string name="crop_tomato">टमाटर</string>
<string name="crop_potato">आलू</string>
<!-- ... other crops -->
```

## 🗄️ Data Persistence

### SharedPreferences Implementation
```kotlin
companion object {
    private const val PREFS_NAME = "SarvaPrefs"
    private const val KEY_SELECTED_CROPS = "selected_crops"
}

// Save crops
private fun saveCropsToPreferences(crops: Set<String>) {
    val sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    sharedPreferences.edit()
        .putStringSet(KEY_SELECTED_CROPS, crops)
        .apply()
}

// Load crops
private fun loadCropsFromPreferences(): Set<String> {
    val sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return sharedPreferences.getStringSet(KEY_SELECTED_CROPS, emptySet()) ?: emptySet()
}
```

### Model File Management
```kotlin
private fun isModelDownloaded(cropName: String): Boolean {
    val modelFile = File(getExternalFilesDir("models"), "$cropName.tflite")
    return modelFile.exists() && modelFile.length() > 0
}

private fun deleteModelFile(cropName: String) {
    val modelFile = File(getExternalFilesDir("models"), "$cropName.tflite")
    if (modelFile.exists()) {
        modelFile.delete()
    }
}
```

## 🎨 UI State Management

### Empty State Handling
```kotlin
private fun updateUI() {
    if (myCrops.isEmpty()) {
        binding.cropsRecyclerView.visibility = View.GONE
        binding.emptyMessage.visibility = View.VISIBLE
        binding.emptyMessage.text = getString(R.string.no_crops_message)
    } else {
        binding.cropsRecyclerView.visibility = View.VISIBLE
        binding.emptyMessage.visibility = View.GONE
    }
}
```

### Progress Indicators
```kotlin
private fun showDownloadProgress(cropName: String) {
    // Update adapter to show progress bar
    val position = cropsList.indexOf(cropName)
    if (position != -1) {
        adapter.notifyItemChanged(position)
    }
}

private fun hideDownloadProgress(cropName: String) {
    // Update adapter to hide progress bar
    val position = cropsList.indexOf(cropName)
    if (position != -1) {
        adapter.notifyItemChanged(position)
    }
}
```

## 🔒 Error Handling

### Network Error Handling
```kotlin
private fun handleDownloadError(cropName: String, error: String) {
    runOnUiThread {
        AlertDialog.Builder(this)
            .setTitle("Download Failed")
            .setMessage("Failed to download model for $cropName: $error")
            .setPositiveButton("Retry") { _, _ ->
                downloadModelForCrop(cropName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
```

### Storage Error Handling
```kotlin
private fun checkStoragePermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}
```

## 🔄 Integration with Other Components

### Navigation to Crop Doctor
```kotlin
// From MyCropsActivity or AllCropsActivity
binding.cropDoctorButton.setOnClickListener {
    val intent = Intent(this, CropDoctorActivity::class.java)
    startActivity(intent)
}
```

### Model Integration with Prediction
```kotlin
// When crop is selected for disease detection
private fun launchPredictionActivity(cropName: String) {
    val intent = if (isModelDownloaded(cropName)) {
        Intent(this, OfflinePredictionActivity::class.java)
    } else {
        Intent(this, OnlinePredictionActivity::class.java)
    }
    intent.putExtra("crop_name", cropName)
    startActivity(intent)
}
```

## 📊 Analytics and Monitoring

### Usage Tracking
```kotlin
private fun trackCropSelection(cropName: String) {
    Log.d("CropAnalytics", "Crop selected: $cropName")
    // Integration with analytics SDK
}

private fun trackModelDownload(cropName: String, success: Boolean) {
    Log.d("ModelAnalytics", "Model download for $cropName: ${if (success) "Success" else "Failed"}")
    // Integration with analytics SDK
}
```

## 🚀 Performance Optimization

### Efficient RecyclerView
```kotlin
class AllCropsAdapter(
    private val crops: List<String>,
    private val onCropClick: (String) -> Unit
) : RecyclerView.Adapter<AllCropsAdapter.CropViewHolder>() {
    
    class CropViewHolder(val binding: ItemCropBinding) : RecyclerView.ViewHolder(binding.root)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CropViewHolder {
        val binding = ItemCropBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CropViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CropViewHolder, position: Int) {
        val crop = crops[position]
        holder.binding.apply {
            cropName.text = getLocalizedCropName(root.context, crop)
            root.setOnClickListener { onCropClick(crop) }
        }
    }
    
    override fun getItemCount() = crops.size
}
```

### Memory Management
```kotlin
override fun onDestroy() {
    super.onDestroy()
    // Cancel any ongoing downloads
    downloadJobs.forEach { it.cancel() }
    downloadJobs.clear()
}
```

---
*Comprehensive crop selection and model management system* 🌾