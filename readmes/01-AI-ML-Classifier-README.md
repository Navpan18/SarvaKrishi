# AI/ML Classifier Components - Disease Detection System

## Overview
The classifier package contains the core AI/ML components responsible for plant disease detection using TensorFlow Lite models. This system supports both offline (local) and online (API-based) prediction capabilities.

## 🧠 Core Components

### 1. SarvaAIModel (`SarvaAIModel.kt`)
**Purpose**: Manages TensorFlow Lite model lifecycle, downloading, and initialization

**Key Features:**
- Dynamic model downloading from Firebase ML
- Local model fallback mechanism
- Crop-specific model loading
- Model interpreter management

**Workflow:**
```
Initialize Model → Download from Firebase → Load Local Fallback → Create Interpreter → Ready for Prediction
```

**Key Methods:**
- `initModel(context: Context, cropName: String)`: Initializes model for specific crop
- `loadLocalModel(context: Context, cropName: String)`: Loads local TensorFlow Lite model
- `initInterpreterWithLocalModel(context: Context)`: Creates interpreter from local model

### 2. DiseaseClassifier (`DiseaseClassifier.kt`)
**Purpose**: Handles image preprocessing and disease prediction logic

**Key Features:**
- Image preprocessing and normalization
- TensorFlow Lite model inference
- Class label mapping for different crops
- Probability-based prediction results

**Workflow:**
```
Input Bitmap → Preprocess Image → Run Inference → Extract Predictions → Map to Class Labels → Return Results
```

**Key Methods:**
- `initialize(interpreter: Interpreter, cropName: String)`: Sets up classifier for specific crop
- `processCapturedImage(inputBitmap: Bitmap)`: Main prediction method
- `runInference(interpreter: Interpreter, inputBuffer: ByteBuffer)`: Executes model inference

## 🔧 Technical Implementation

### Model Architecture
- **Input Format**: 224x224 RGB images (normalized to 0-1 range)
- **Model Type**: TensorFlow Lite quantized models
- **Output**: Probability distribution over disease classes
- **Supported Formats**: `.tflite` files

### Crop-Specific Models
```kotlin
// Model naming convention
val modelPath = "${cropName}.tflite"

// Supported crops with dedicated models
val cropsWithModels = setOf(
    "Apple", "Cherry", "Corn", "Grape", "Peach",
    "Potato", "Rice", "Strawberry", "Tomato", "Pepperbell"
)
```

### Disease Classification Pipeline

#### 1. Image Preprocessing
```kotlin
// Image normalization process
val inputBuffer = ByteBuffer.allocateDirect(
    IMAGE_SIZE_IN_PX * IMAGE_SIZE_IN_PX * NUMBER_OF_CHANNEL_PER_PIXEL * 4
)

// Normalize pixel values to [0,1] range
val normalizedPixel = pixelValue / 255.0f
```

#### 2. Model Inference
```kotlin
// TensorFlow Lite inference
val outputArray = Array(1) { FloatArray(classLabels.size) }
interpreter.run(inputBuffer, outputArray)

// Extract prediction
val maxIndex = outputArray[0].indices.maxByOrNull { outputArray[0][it] }
val confidence = outputArray[0][maxIndex]
```

#### 3. Result Processing
```kotlin
// Map prediction to disease class
val predictedClass = classLabels.getOrNull(maxIndex) ?: "Unknown"
val result = "Predicted class: $predictedClass with probability: $confidence"
```

## 🎯 Disease Classes by Crop

### Apple (10 classes)
- Apple Scab, Black Rot, Cedar Apple Rust, Healthy

### Rice (4 classes)
- Blight, Brown Spots, Leaf Blast, Healthy

### Tomato (10 classes)
- Early Blight, Late Blight, Leaf Mold, Septoria Leaf Spot, Bacterial Spot, etc.

### Potato (3 classes)
- Early Blight, Late Blight, Healthy

### Corn (4 classes)
- Cercospora Leaf Spot, Common Rust, Northern Leaf Blight, Healthy

## 🔄 Model Management

### Firebase ML Integration
```kotlin
val conditions = CustomModelDownloadConditions.Builder()
    .requireWifi()
    .build()

FirebaseModelDownloader.getInstance()
    .getModel(selectedModelName, DownloadType.LOCAL_MODEL_UPDATE_IN_BACKGROUND, conditions)
    .addOnSuccessListener { model ->
        // Model downloaded successfully
        val modelFile = model.file
        _modelInterpreter.postValue(Interpreter(modelFile))
    }
```

### Local Model Fallback
```kotlin
private fun loadLocalModel(context: Context, cropName: String): File {
    val modelFileName = "$cropName.tflite"
    val modelFile = File(context.filesDir, modelFileName)
    
    if (!modelFile.exists()) {
        // Copy from assets
        context.assets.open(modelFileName).use { input ->
            modelFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
    return modelFile
}
```

## 📊 Performance Optimization

### Model Size Management
- Quantized models (< 10MB each)
- On-demand model downloading
- Efficient memory usage with ByteBuffer

### Inference Speed
- Average inference time: 100-300ms
- Optimized for mobile CPUs
- Support for GPU acceleration where available

### Error Handling
```kotlin
try {
    interpreter.run(inputBuffer, outputArray)
} catch (e: Exception) {
    Log.e("DiseaseClassifier", "Inference failed: ${e.message}")
    return "Error: Model inference failed"
}
```

## 🔍 Debugging and Logging

### Model Loading Logs
```kotlin
SarvaLogger.logWithTag(message = "Model Downloaded Successfully: $selectedModelName")
SarvaLogger.logWithTag(message = "Failed to download the model: ${ex.message}")
```

### Prediction Logs
```kotlin
Log.d("DiseaseClassifier", "Model initialized for $cropName with ${classLabels.size} classes")
Log.d("DiseaseClassifier", "Predicted class: $predictedClass with probability: ${outputArray[maxIndex]}")
```

## 🧪 Testing and Validation

### Unit Testing
- Model loading verification
- Inference accuracy testing
- Error handling validation

### Integration Testing
- End-to-end prediction pipeline
- Multi-crop model switching
- Performance benchmarking

## 🔧 Configuration Options

### Model Parameters
```kotlin
companion object {
    private const val DEFAULT_MODEL_NAME = "plant_disease_detector"
    private const val DEFAULT_MODEL_OUTPUT_SIZE = 39
    private const val IMAGE_SIZE_IN_PX = 224
    private const val NUMBER_OF_CHANNEL_PER_PIXEL = 3
}
```

### Crop-Specific Configuration
```kotlin
private fun getClassLabelsForCrop(cropName: String): List<String> {
    return when (cropName.lowercase()) {
        "apple" -> listOf("Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy")
        "rice" -> listOf("Rice___Bacterial_leaf_blight", "Rice___Brown_spot", "Rice___Leaf_smut", "Rice___healthy")
        // ... other crops
        else -> emptyList()
    }
}
```

## 🚀 Future Enhancements

### Planned Features
- Model quantization for even smaller file sizes
- Edge TPU support for faster inference
- Ensemble predictions for improved accuracy
- Real-time inference optimization

### Model Updates
- Continuous learning from user feedback
- Seasonal model updates
- Regional disease variant support
- Integration with agricultural research data

---
*Powered by TensorFlow Lite and Firebase ML* 🤖