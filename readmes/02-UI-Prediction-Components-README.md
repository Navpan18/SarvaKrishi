# UI Prediction Components - Disease Detection Interface

## Overview
The prediction package contains UI components that handle both offline (local TensorFlow Lite) and online (API-based) disease detection workflows. These components provide the user interface for image capture, processing, and result display.

## 🖥️ Core Components

### 1. OfflinePredictionActivity (`OfflinePredictionActivity.kt`)
**Purpose**: Handles local disease detection using TensorFlow Lite models

**Key Features:**
- Local TensorFlow Lite model inference
- Image preprocessing and normalization
- Crop-specific model loading
- Multi-language disease information
- Static disease database fallback

**User Workflow:**
```
Select Crop → Capture/Select Image → Preprocess → AI Prediction → Display Results → Treatment Recommendations
```

**Technical Workflow:**
1. **Model Initialization**:
   ```kotlin
   sarvaAIModel.initModel(applicationContext, selectedCrop)
   diseaseClassifier.initialize(interpreter, selectedCrop)
   ```

2. **Image Processing**:
   ```kotlin
   val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
   val input = Array(1) { Array(224) { Array(224) { FloatArray(3) } } }
   // Normalize pixels to [0,1] range
   ```

3. **Prediction Execution**:
   ```kotlin
   interpreter.run(input, output)
   val predictedIndex = output[0].indices.maxByOrNull { output[0][it] }
   val predictedClass = diseaseClasses[predictedIndex]
   ```

### 2. OnlinePredictionActivity (`OnlinePredictionActivity.kt`)
**Purpose**: Handles cloud-based disease detection via API calls

**Key Features:**
- REST API integration for disease detection
- Image upload with multipart form data
- Real-time API response parsing
- Comprehensive disease information retrieval
- Network connectivity handling

**API Integration Workflow:**
```
Image Capture → Upload to API → Parse JSON Response → Extract Disease Info → Display Results
```

**API Request Structure:**
```kotlin
val requestBody = MultipartBody.Builder()
    .setType(MultipartBody.FORM)
    .addFormDataPart("file", file.name, file.asRequestBody("image/*".toMediaTypeOrNull()))
    .build()

val request = Request.Builder()
    .url(API_ENDPOINT)
    .post(requestBody)
    .build()
```

**Response Parsing:**
```kotlin
val diseaseInfo = DiseaseInfo(
    key = jsonObject.optString("plantName", "N/A"),
    plantName = jsonObject.optString("plantName", "Unknown Plant"),
    botanicalName = jsonObject.optString("botanicalName", "TBD"),
    diseaseDesc = DiseaseDesc(
        diseaseName = diseaseDescJson.optString("diseaseName", "Unknown Disease"),
        symptoms = diseaseDescJson.optString("symptoms", "TBD"),
        diseaseCauses = diseaseDescJson.optString("diseaseCauses", "TBD")
    ),
    diseaseRemedyList = // Parse remedy array
)
```

### 3. Rice-Specific Prediction Activities
**Purpose**: Specialized prediction interfaces for rice crop diseases

#### RiceOfflinePredictionActivity
- Dedicated rice disease classification
- Static disease database with detailed information
- Specialized treatment recommendations for rice diseases

#### RiceOnlinePredictionActivity
- API-based rice disease detection
- Rice-specific API endpoints
- Comprehensive rice disease database

## 🔧 Technical Implementation

### Image Processing Pipeline
```kotlin
// Image preprocessing steps
private fun preprocessImage(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
    val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
    val input = Array(1) { Array(224) { Array(224) { FloatArray(3) } } }
    
    for (x in 0 until 224) {
        for (y in 0 until 224) {
            val pixel = scaledBitmap.getPixel(x, y)
            input[0][x][y][0] = ((pixel shr 16 and 0xFF) / 255.0f) // Red
            input[0][x][y][1] = ((pixel shr 8 and 0xFF) / 255.0f)  // Green
            input[0][x][y][2] = ((pixel and 0xFF) / 255.0f)        // Blue
        }
    }
    return input
}
```

### Disease Information Structure
```kotlin
data class DiseaseInfo(
    val key: String,
    val plantName: String,
    val plantName_hi: String,           // Hindi localization
    val botanicalName: String,
    val botanicalName_hi: String,
    val diseaseDesc: DiseaseDesc,
    val diseaseRemedyList: List<DiseaseRemedy>
)

data class DiseaseDesc(
    val diseaseName: String,
    val diseaseName_hi: String,
    val symptoms: String,
    val symptoms_hi: String,
    val diseaseCauses: String,
    val diseaseCauses_hi: String
)

data class DiseaseRemedy(
    val title: String,
    val title_hi: String,
    val diseaseRemedyShortDesc: String,
    val diseaseRemedyShortDesc_hi: String,
    val diseaseRemedy: String,
    val diseaseRemedy_hi: String
)
```

## 📱 User Interface Features

### Image Capture Options
- **Camera Capture**: Direct camera integration with intent
- **Gallery Selection**: Image picker from device gallery
- **Image Cropping**: Integration with CropImage library for optimal preprocessing

### Result Display
```kotlin
private fun displayDiseaseDetails(diseaseInfo: DiseaseInfo) {
    val result = """
        🌱 Plant Name: ${getLocalizedField(diseaseInfo.toFieldMap(), "plantName", this)}
        🔬 Botanical Name: ${getLocalizedField(diseaseInfo.toFieldMap(), "botanicalName", this)}
        
        ⚠️ Disease: ${getLocalizedField(diseaseInfo.toFieldMap(), "diseaseName", this)}
        🤒 Symptoms: ${getLocalizedField(diseaseInfo.toFieldMap(), "symptoms", this)}
        🦠 Causes: ${getLocalizedField(diseaseInfo.toFieldMap(), "diseaseCauses", this)}
        
        💊 Remedies:
        ${diseaseInfo.diseaseRemedyList.joinToString("\n\n") { remedy ->
            "• ${getLocalizedRemedyField("title")}\n   - ${getLocalizedRemedyField("diseaseRemedyShortDesc")}\n   - ${getLocalizedRemedyField("diseaseRemedy")}"
        }}
    """.trimIndent()
    
    binding.predictionResult.text = result
    binding.predictionResult.visibility = TextView.VISIBLE
}
```

## 🌐 API Integration

### Endpoint Configuration
```kotlin
// Crop-specific API endpoints
private fun getApiEndpoint(cropName: String, language: String): String {
    return when (cropName.lowercase()) {
        "rice" -> "https://navpan2-sarva-ai-back.hf.space/rice_predict?lang=$language"
        else -> "https://navpan2-sarva-ai-back.hf.space/kotlinback/$cropName?lang=$language"
    }
}
```

### Network Error Handling
```kotlin
client.newCall(request).enqueue(object : Callback {
    override fun onFailure(call: Call, e: IOException) {
        runOnUiThread {
            binding.predictionResult.text = "${getString(R.string.api_call_failed)} ${e.message}"
            binding.predictionResult.visibility = TextView.VISIBLE
        }
    }
    
    override fun onResponse(call: Call, response: Response) {
        // Handle successful response
        val responseBody = response.body?.string()
        responseBody?.let { parseAndDisplayResults(it) }
    }
})
```

## 🎯 Disease Database

### Static Disease Information
The app includes a comprehensive static disease database for offline functionality:

```kotlin
private val staticDiseaseData = mapOf(
    "Strawberry___healthy" to DiseaseInfo(
        key = "Strawberry___healthy",
        plantName = "Strawberry",
        plantName_hi = "स्ट्रॉबेरी",
        botanicalName = "Fragaria × ananassa",
        botanicalName_hi = "फ्रैगेरिया × अनानासा",
        diseaseDesc = DiseaseDesc(
            diseaseName = "Healthy",
            diseaseName_hi = "स्वस्थ",
            symptoms = "No disease symptoms observed",
            symptoms_hi = "कोई रोग के लक्षण नहीं दिखे",
            diseaseCauses = "Plant is healthy",
            diseaseCauses_hi = "पौधा स्वस्थ है"
        ),
        diseaseRemedyList = listOf(
            DiseaseRemedy(
                title = "Maintain Plant Health",
                title_hi = "पौधे का स्वास्थ्य बनाए रखें",
                diseaseRemedyShortDesc = "Continue regular care",
                diseaseRemedyShortDesc_hi = "नियमित देखभाल जारी रखें",
                diseaseRemedy = "Keep providing adequate water, nutrients, and sunlight",
                diseaseRemedy_hi = "पर्याप्त पानी, पोषक तत्व और धूप प्रदान करते रहें"
            )
        )
    )
    // ... 39+ disease entries
)
```

### Crop-Disease Mapping
```kotlin
private val plantDiseaseDict = mapOf(
    "Apple" to listOf("Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy"),
    "Rice" to listOf("Rice___Bacterial_leaf_blight", "Rice___Brown_spot", "Rice___Leaf_smut", "Rice___healthy"),
    "Tomato" to listOf("Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight", "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot", "Tomato___Spider_mites", "Tomato___Target_Spot", "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"),
    // ... other crops
)
```

## 🔄 Offline/Online Fallback Strategy

### Internet Connectivity Check
```kotlin
private fun isInternetAvailable(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
```

### Smart Fallback Logic
```kotlin
private fun fetchDiseaseDetails(className: String) {
    if (!isInternetAvailable()) {
        showStaticDiseaseInfo(className)  // Use local database
        return
    }
    
    // Try API call first
    callDiseaseAPI(className) { success ->
        if (!success) {
            showStaticDiseaseInfo(className)  // Fallback to local
        }
    }
}
```

## 🌍 Localization Support

### Multi-language Implementation
```kotlin
fun getLocalizedField(
    fieldMap: Map<String, String>,
    baseField: String,
    context: Context
): String {
    val langCode = context.resources.configuration.locales[0].language
    val localizedKey = "${baseField}_${langCode}"  // e.g., title_hi, title_mr
    
    return fieldMap[localizedKey]?.takeIf { it.isNotBlank() } 
        ?: fieldMap[baseField].orEmpty()
}
```

## 🎨 UI/UX Features

### Loading States
- Progress indicators during model loading
- Image processing feedback
- API call status updates

### Error Handling
- Model loading failures
- Network connectivity issues
- Invalid image format handling
- API timeout management

### User Feedback
- Toast messages for user actions
- Detailed error descriptions
- Success confirmation messages

## 🚀 Performance Optimization

### Image Processing
- Efficient bitmap scaling and normalization
- Memory management for large images
- Background thread processing

### Model Loading
- Lazy model initialization
- Cached model instances
- Efficient memory usage

### API Optimization
- Request timeout configuration
- Response caching strategies
- Retry mechanism for failed requests

---
*Seamless disease detection with hybrid offline/online approach* 🔬