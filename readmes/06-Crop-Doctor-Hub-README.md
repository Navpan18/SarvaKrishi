# Crop Doctor Components - Disease Diagnosis Hub

## Overview
The cropdoctor package serves as the central hub for disease diagnosis, connecting farmers with their selected crops and routing them to appropriate prediction interfaces (offline or online) based on model availability and network connectivity.

## 🩺 Core Components

### 1. CropDoctorActivity (`CropDoctorActivity.kt`)
**Purpose**: Main interface for crop-specific disease diagnosis selection

**Key Features:**
- Display user's selected crops for diagnosis
- Smart routing to prediction interfaces
- Model availability checking
- Network connectivity assessment
- Empty state handling for users with no crops
- Integration with crop management system

**User Workflow:**
```
Access Crop Doctor → View My Crops → Select Crop → Check Model/Network → Route to Prediction Interface
```

**Smart Routing Logic:**
```
Crop Selection → Model Available? → Network Available? → Route Decision
     ↓               ↓                    ↓
     ↓         Yes → Offline Prediction   ↓
     ↓         No → Network Check         ↓
     ↓              ↓                     ↓
     ↓         Yes → Online Prediction    ↓
     ↓         No → Show Error Message    ↓
```

### 2. CropDoctorAdapter (`CropDoctorAdapter.kt`)
**Purpose**: RecyclerView adapter for displaying available crops for diagnosis

**Key Features:**
- Efficient ViewHolder pattern
- Click handling for crop selection
- Dynamic UI updates based on crop availability
- Localized crop names display

## 🔄 Core Functionality Implementation

### Crop Loading and Display
```kotlin
class CropDoctorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCropDoctorBinding
    private lateinit var cropDoctorAdapter: CropDoctorAdapter
    private val myCrops: MutableList<String> = mutableListOf()
    
    private val cropsNeedingModels = setOf(
        "Apple", "Cherry", "Corn", "Grape", "Peach",
        "Potato", "Rice", "Strawberry", "Tomato", "Pepperbell"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCropDoctorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadMyCrops()
        setupRecyclerView()
        updateUI()
    }

    private fun loadMyCrops() {
        val sharedPreferences = getSharedPreferences("SarvaPrefs", Context.MODE_PRIVATE)
        val savedCrops = sharedPreferences.getStringSet("selected_crops", emptySet()) ?: emptySet()
        myCrops.clear()
        myCrops.addAll(savedCrops)
    }
}
```

### Smart Prediction Routing
```kotlin
private fun handleCropSelection(selectedCrop: String) {
    when {
        // Check if crop needs AI model
        cropsNeedingModels.contains(selectedCrop) -> {
            if (isModelDownloaded(selectedCrop)) {
                // Model available - use offline prediction
                launchOfflinePrediction(selectedCrop)
            } else if (isNetworkAvailable()) {
                // No model but network available - use online prediction
                launchOnlinePrediction(selectedCrop)
            } else {
                // No model and no network - show error
                showNoModelNoNetworkError(selectedCrop)
            }
        }
        // Crops without dedicated models always use online prediction
        else -> {
            if (isNetworkAvailable()) {
                launchOnlinePrediction(selectedCrop)
            } else {
                showNetworkRequiredError(selectedCrop)
            }
        }
    }
}
```

### Model Availability Checking
```kotlin
private fun isModelDownloaded(cropName: String): Boolean {
    val modelFile = File(getExternalFilesDir("models"), "$cropName.tflite")
    return modelFile.exists() && modelFile.length() > 0
}

private fun getModelStatus(cropName: String): String {
    return when {
        !cropsNeedingModels.contains(cropName) -> "Online Only"
        isModelDownloaded(cropName) -> "Offline Ready"
        else -> "Download Required"
    }
}
```

### Network Connectivity Assessment
```kotlin
private fun isNetworkAvailable(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
        networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    } else {
        val networkInfo = connectivityManager.activeNetworkInfo
        networkInfo?.isConnectedOrConnecting == true
    }
}
```

## 🎯 Prediction Interface Routing

### Offline Prediction Launch
```kotlin
private fun launchOfflinePrediction(cropName: String) {
    val intent = when (cropName) {
        "Rice" -> Intent(this, RiceOfflinePredictionActivity::class.java)
        else -> Intent(this, OfflinePredictionActivity::class.java)
    }
    intent.putExtra("crop_name", cropName)
    startActivity(intent)
    
    Toast.makeText(this, getString(R.string.using_offline_model), Toast.LENGTH_SHORT).show()
}
```

### Online Prediction Launch
```kotlin
private fun launchOnlinePrediction(cropName: String) {
    val intent = when (cropName) {
        "Rice" -> Intent(this, RiceOnlinePredictionActivity::class.java)
        else -> Intent(this, OnlinePredictionActivity::class.java)
    }
    intent.putExtra("crop_name", cropName)
    startActivity(intent)
    
    Toast.makeText(this, getString(R.string.using_online_service), Toast.LENGTH_SHORT).show()
}
```

### Error Handling and User Guidance
```kotlin
private fun showNoModelNoNetworkError(cropName: String) {
    AlertDialog.Builder(this)
        .setTitle(getString(R.string.diagnosis_unavailable))
        .setMessage(getString(R.string.no_model_no_network_message, cropName))
        .setPositiveButton(getString(R.string.download_model)) { _, _ ->
            navigateToModelDownload(cropName)
        }
        .setNegativeButton(getString(R.string.try_later), null)
        .show()
}

private fun showNetworkRequiredError(cropName: String) {
    AlertDialog.Builder(this)
        .setTitle(getString(R.string.network_required))
        .setMessage(getString(R.string.network_required_message, cropName))
        .setPositiveButton(getString(R.string.check_connection)) { _, _ ->
            if (isNetworkAvailable()) {
                launchOnlinePrediction(cropName)
            }
        }
        .setNegativeButton(getString(R.string.cancel), null)
        .show()
}
```

## 📱 User Interface Implementation

### Layout Structure
```xml
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Title -->
    <TextView android:id="@+id/crop_doctor_title"
        android:text="@string/select_crop_for_diagnosis"
        android:textSize="22sp"
        android:textStyle="bold" />
    
    <!-- Crops RecyclerView -->
    <androidx.recyclerview.widget.RecyclerView 
        android:id="@+id/cropsRecyclerView"
        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
    
    <!-- Empty State Message -->
    <TextView android:id="@+id/emptyMessage"
        android:text="@string/no_crops_available_message"
        android:visibility="gone" />
    
    <!-- Back Button -->
    <Button android:id="@+id/backButton"
        android:text="@string/back" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### RecyclerView Adapter Implementation
```kotlin
class CropDoctorAdapter(
    private val crops: List<String>,
    private val onCropClick: (String) -> Unit
) : RecyclerView.Adapter<CropDoctorAdapter.CropViewHolder>() {

    class CropViewHolder(val binding: ItemCropDoctorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CropViewHolder {
        val binding = ItemCropDoctorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CropViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CropViewHolder, position: Int) {
        val crop = crops[position]
        holder.binding.apply {
            cropName.text = getLocalizedCropName(root.context, crop)
            cropStatus.text = getModelStatus(crop)
            
            // Set status indicator color
            val statusColor = when (getModelStatus(crop)) {
                "Offline Ready" -> ContextCompat.getColor(root.context, R.color.green)
                "Download Required" -> ContextCompat.getColor(root.context, R.color.orange)
                else -> ContextCompat.getColor(root.context, R.color.blue)
            }
            cropStatus.setTextColor(statusColor)
            
            root.setOnClickListener { onCropClick(crop) }
        }
    }

    override fun getItemCount() = crops.size
}
```

### Empty State Management
```kotlin
private fun updateUI() {
    if (myCrops.isEmpty()) {
        binding.cropsRecyclerView.visibility = View.GONE
        binding.emptyMessage.visibility = View.VISIBLE
        binding.emptyMessage.text = getString(R.string.no_crops_for_diagnosis)
        
        // Show button to navigate to crop selection
        binding.addCropsButton.visibility = View.VISIBLE
        binding.addCropsButton.setOnClickListener {
            startActivity(Intent(this, AllCropsActivity::class.java))
            finish()
        }
    } else {
        binding.cropsRecyclerView.visibility = View.VISIBLE
        binding.emptyMessage.visibility = View.GONE
        binding.addCropsButton.visibility = View.GONE
        
        cropDoctorAdapter.notifyDataSetChanged()
    }
}
```

## 🔄 Integration with Other Components

### Navigation from Home Fragment
```kotlin
// In HomeFragment.kt
binding.cropDoctorButton.setOnClickListener {
    startActivity(Intent(requireContext(), CropDoctorActivity::class.java))
}
```

### Integration with Crop Management
```kotlin
private fun navigateToModelDownload(cropName: String) {
    val intent = Intent(this, AllCropsActivity::class.java)
    intent.putExtra("highlight_crop", cropName)
    intent.putExtra("show_download_prompt", true)
    startActivity(intent)
}

override fun onResume() {
    super.onResume()
    // Refresh crops list when returning from other activities
    loadMyCrops()
    updateUI()
}
```

## 🎨 Status Indicators and Visual Feedback

### Model Status Visual Indicators
```kotlin
private fun setStatusIndicator(view: View, crop: String) {
    val statusIndicator = view.findViewById<ImageView>(R.id.status_indicator)
    val statusText = view.findViewById<TextView>(R.id.crop_status)
    
    when {
        !cropsNeedingModels.contains(crop) -> {
            statusIndicator.setImageResource(R.drawable.ic_cloud)
            statusIndicator.setColorFilter(ContextCompat.getColor(this, R.color.blue))
            statusText.text = getString(R.string.online_only)
        }
        isModelDownloaded(crop) -> {
            statusIndicator.setImageResource(R.drawable.ic_offline)
            statusIndicator.setColorFilter(ContextCompat.getColor(this, R.color.green))
            statusText.text = getString(R.string.offline_ready)
        }
        else -> {
            statusIndicator.setImageResource(R.drawable.ic_download)
            statusIndicator.setColorFilter(ContextCompat.getColor(this, R.color.orange))
            statusText.text = getString(R.string.download_required)
        }
    }
}
```

### Loading States
```kotlin
private fun showLoadingState(show: Boolean) {
    binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    binding.cropsRecyclerView.alpha = if (show) 0.5f else 1.0f
    binding.backButton.isEnabled = !show
}
```

## 🌐 Localization Support

### Multi-language String Resources
```xml
<!-- strings.xml -->
<string name="select_crop_for_diagnosis">Select Crop for Diagnosis</string>
<string name="no_crops_for_diagnosis">No crops available for diagnosis. Add crops first!</string>
<string name="offline_ready">Offline Ready</string>
<string name="download_required">Download Required</string>
<string name="online_only">Online Only</string>
<string name="using_offline_model">Using offline AI model</string>
<string name="using_online_service">Using online diagnosis service</string>
<string name="diagnosis_unavailable">Diagnosis Unavailable</string>
<string name="network_required">Network Required</string>

<!-- strings-hi.xml -->
<string name="select_crop_for_diagnosis">निदान के लिए फसल चुनें</string>
<string name="no_crops_for_diagnosis">निदान के लिए कोई फसल उपलब्ध नहीं। पहले फसल जोड़ें!</string>
<string name="offline_ready">ऑफलाइन तैयार</string>
<string name="download_required">डाउनलोड आवश्यक</string>
<string name="online_only">केवल ऑनलाइन</string>
<string name="using_offline_model">ऑफलाइन AI मॉडल का उपयोग कर रहे हैं</string>
<string name="using_online_service">ऑनलाइन निदान सेवा का उपयोग कर रहे हैं</string>
```

## 📊 Analytics and Tracking

### Usage Analytics
```kotlin
private fun trackDiagnosisStart(cropName: String, method: String) {
    Log.d("CropDoctorAnalytics", "Diagnosis started - Crop: $cropName, Method: $method")
    
    val params = Bundle().apply {
        putString("crop_name", cropName)
        putString("diagnosis_method", method) // "offline" or "online"
        putString("model_available", isModelDownloaded(cropName).toString())
        putString("network_available", isNetworkAvailable().toString())
    }
    
    // Integration with analytics SDK
    // firebaseAnalytics.logEvent("diagnosis_started", params)
}

private fun trackCropDoctorAccess() {
    Log.d("CropDoctorAnalytics", "Crop Doctor accessed - Available crops: ${myCrops.size}")
    
    val params = Bundle().apply {
        putInt("available_crops_count", myCrops.size)
        putStringArray("available_crops", myCrops.toTypedArray())
    }
    
    // firebaseAnalytics.logEvent("crop_doctor_accessed", params)
}
```

## 🔒 Error Handling and Edge Cases

### Comprehensive Error Handling
```kotlin
private fun handleCropSelectionError(cropName: String, error: Exception) {
    Log.e("CropDoctorError", "Error handling crop selection: $cropName", error)
    
    AlertDialog.Builder(this)
        .setTitle(getString(R.string.error_occurred))
        .setMessage(getString(R.string.crop_selection_error_message))
        .setPositiveButton(getString(R.string.retry)) { _, _ ->
            handleCropSelection(cropName)
        }
        .setNegativeButton(getString(R.string.cancel), null)
        .show()
}

private fun validateCropAvailability(cropName: String): Boolean {
    return myCrops.contains(cropName) && cropName.isNotBlank()
}
```

### Permission and State Checking
```kotlin
private fun checkRequiredPermissions(): Boolean {
    val cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
    val storagePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
    
    return cameraPermission == PackageManager.PERMISSION_GRANTED && 
           storagePermission == PackageManager.PERMISSION_GRANTED
}
```

## 🚀 Performance Optimization

### Efficient Data Loading
```kotlin
private fun loadCropsAsync() {
    lifecycleScope.launch {
        withContext(Dispatchers.IO) {
            val crops = loadMyCropsFromStorage()
            withContext(Dispatchers.Main) {
                myCrops.clear()
                myCrops.addAll(crops)
                updateUI()
            }
        }
    }
}

private fun preloadModelStatus() {
    // Cache model status to avoid repeated file system checks
    val modelStatusCache = mutableMapOf<String, Boolean>()
    myCrops.forEach { crop ->
        modelStatusCache[crop] = isModelDownloaded(crop)
    }
}
```

## 🧪 Testing Strategy

### Unit Testing
```kotlin
@Test
fun isModelDownloaded_existingModel_returnsTrue() {
    // Mock file system
    // Test model availability checking
}

@Test
fun handleCropSelection_offlineModelAvailable_launchesOfflinePrediction() {
    // Test routing logic for offline prediction
}

@Test
fun handleCropSelection_noModelNoNetwork_showsError() {
    // Test error handling for unavailable diagnosis
}
```

### UI Testing
```kotlin
@Test
fun cropDoctorActivity_emptyCropsList_showsEmptyState() {
    // Test empty state UI
}

@Test
fun cropSelection_validCrop_navigatesToPrediction() {
    // Test navigation flow
}
```

---
*Smart crop disease diagnosis routing system* 🩺