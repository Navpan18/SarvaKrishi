# Utility Components - Core Support Systems

## Overview
The utils package contains essential utility classes that provide cross-cutting functionality throughout the CropCare application, including localization support, weather integration, logging, and input preprocessing for AI models.

## 🛠️ Core Utility Components

### 1. LocaleHelper (`LocaleHelper.kt`)
**Purpose**: Runtime language switching and localization management

**Key Features:**
- Dynamic language switching without app restart
- Persistent language preference storage
- Context wrapping for consistent localization
- Support for multiple languages (English, Hindi)

**Implementation:**
```kotlin
object LocaleHelper {
    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"

    fun setLocale(context: Context, language: String): Context {
        persist(context, language)
        return updateResourcesLegacy(context, language)
    }

    fun applyLocale(context: Context): Context {
        val language = getPersistedData(context, Locale.getDefault().language)
        return updateResourcesLegacy(context, language)
    }

    private fun persist(context: Context, language: String) {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = preferences.edit()
        editor.putString(SELECTED_LANGUAGE, language)
        editor.apply()
    }

    private fun updateResourcesLegacy(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val resources = context.resources
        val configuration = resources.configuration
        configuration.locale = locale
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}
```

**Usage Across Activities:**
```kotlin
override fun attachBaseContext(newBase: Context?) {
    val context = newBase?.let { LocaleHelper.applyLocale(it) }
    super.attachBaseContext(context)
}
```

### 2. WeatherUtils (`WeatherUtils.kt`)
**Purpose**: Weather data fetching and integration utilities

**Key Features:**
- GPS-based location services
- OpenWeatherMap API integration
- Asynchronous weather data fetching
- Error handling for network and location issues

**Implementation:**
```kotlin
object WeatherUtils {
    private const val API_KEY = "a22cc9a8ad83aef57490e2dfa6c41385"

    fun fetchWeather(activity: Activity, weatherTextView: TextView) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity)

        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, 
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 101)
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
```

### 3. Utils (`Utils.kt`)
**Purpose**: General utility functions for date formatting and common operations

**Key Features:**
- Date formatting with localization
- String manipulation utilities
- Common validation functions
- Resource management helpers

**Implementation:**
```kotlin
@Singleton
class Utils @Inject constructor() {
    
    fun getFormattedDate(context: Context): String {
        val dateFormat = DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault())
        return dateFormat.format(Date())
    }

    fun formatDateForDisplay(timestamp: Long, context: Context): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun capitalizeWords(input: String): String {
        return input.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }
}
```

### 4. SarvaLogger (`SarvaLogger.kt`)
**Purpose**: Centralized logging system with tagged messages

**Key Features:**
- Consistent logging format across the app
- Debug and production log levels
- Tagged messages for better filtering
- Performance monitoring support

**Implementation:**
```kotlin
object SarvaLogger {
    private const val TAG = "SarvaApp"

    fun logWithTag(tag: String = TAG, message: String, level: LogLevel = LogLevel.DEBUG) {
        when (level) {
            LogLevel.DEBUG -> Log.d(tag, message)
            LogLevel.INFO -> Log.i(tag, message)
            LogLevel.WARNING -> Log.w(tag, message)
            LogLevel.ERROR -> Log.e(tag, message)
        }
    }

    fun logError(tag: String = TAG, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(tag, message, throwable)
        } else {
            Log.e(tag, message)
        }
    }

    fun logModelOperation(operation: String, cropName: String, success: Boolean) {
        val status = if (success) "SUCCESS" else "FAILED"
        logWithTag("ModelOps", "$operation for $cropName: $status", LogLevel.INFO)
    }

    enum class LogLevel {
        DEBUG, INFO, WARNING, ERROR
    }
}
```

## 🖼️ Input Processing Components

### 1. InputPreprocessor (`InputPreprocessor.kt`)
**Purpose**: Image preprocessing for TensorFlow Lite model inference

**Key Features:**
- Image normalization and scaling
- ByteBuffer conversion for model input
- Pixel value normalization to [0,1] range
- Memory-efficient processing

**Implementation:**
```kotlin
@Singleton
class InputPreprocessor @Inject constructor() {

    fun normaliseInputBitmap(bitmap: Bitmap): ByteBuffer {
        val scaledBitmap = Bitmap.createScaledBitmap(
            bitmap, 
            ProcessingConstants.IMAGE_SIZE_IN_PX, 
            ProcessingConstants.IMAGE_SIZE_IN_PX, 
            true
        )

        val byteBuffer = ByteBuffer.allocateDirect(
            ProcessingConstants.IMAGE_SIZE_IN_PX * 
            ProcessingConstants.IMAGE_SIZE_IN_PX * 
            ProcessingConstants.NUMBER_OF_CHANNEL_PER_PIXEL * 4
        )
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(ProcessingConstants.IMAGE_SIZE_IN_PX * ProcessingConstants.IMAGE_SIZE_IN_PX)
        scaledBitmap.getPixels(
            intValues, 0, scaledBitmap.width, 0, 0, 
            scaledBitmap.width, scaledBitmap.height
        )

        var pixel = 0
        for (i in 0 until ProcessingConstants.IMAGE_SIZE_IN_PX) {
            for (j in 0 until ProcessingConstants.IMAGE_SIZE_IN_PX) {
                val pixelValue = intValues[pixel++]
                
                // Normalize to [0,1] range
                byteBuffer.putFloat(((pixelValue shr 16 and 0xFF) / 255.0f)) // Red
                byteBuffer.putFloat(((pixelValue shr 8 and 0xFF) / 255.0f))  // Green
                byteBuffer.putFloat(((pixelValue and 0xFF) / 255.0f))        // Blue
            }
        }

        return byteBuffer
    }

    fun preprocessImageToArray(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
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
}
```

### 2. ProcessingConstants (`ProcessingConstants.kt`)
**Purpose**: Constants for image processing and model configuration

**Key Features:**
- Centralized configuration constants
- Model input/output dimensions
- Image processing parameters
- Type-safe constant definitions

**Implementation:**
```kotlin
object ProcessingConstants {
    const val IMAGE_SIZE_IN_PX = 224
    const val NUMBER_OF_CHANNEL_PER_PIXEL = 3
    const val MODEL_INPUT_SIZE = IMAGE_SIZE_IN_PX * IMAGE_SIZE_IN_PX * NUMBER_OF_CHANNEL_PER_PIXEL
    
    // Normalization constants
    const val PIXEL_NORMALIZATION_FACTOR = 255.0f
    const val MIN_PIXEL_VALUE = 0.0f
    const val MAX_PIXEL_VALUE = 1.0f
    
    // Model configuration
    const val DEFAULT_MODEL_OUTPUT_SIZE = 39
    const val CONFIDENCE_THRESHOLD = 0.5f
    
    // File extensions
    const val TFLITE_MODEL_EXTENSION = ".tflite"
    const val IMAGE_EXTENSION_JPG = ".jpg"
    const val IMAGE_EXTENSION_PNG = ".png"
}
```

## 📱 Application-Level Components

### 1. SarvaApp (`SarvaApp.kt`)
**Purpose**: Application class with Dagger Hilt integration

**Key Features:**
- Dependency injection setup
- Application-level initialization
- Global configuration
- Lifecycle management

**Implementation:**
```kotlin
@HiltAndroidApp
class SarvaApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize global configurations
        initializeLogging()
        setupCrashReporting()
        configureNetworking()
    }

    private fun initializeLogging() {
        if (BuildConfig.DEBUG) {
            SarvaLogger.logWithTag("SarvaApp", "Debug mode enabled", SarvaLogger.LogLevel.INFO)
        }
    }

    private fun setupCrashReporting() {
        // Setup crash reporting service
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            SarvaLogger.logError("UncaughtException", 
                "Uncaught exception in thread ${thread.name}", exception)
        }
    }

    private fun configureNetworking() {
        // Configure network settings, timeouts, etc.
        SarvaLogger.logWithTag("SarvaApp", "Network configuration completed", SarvaLogger.LogLevel.INFO)
    }
}
```

### 2. HomeActivity (`HomeActivity.kt`)
**Purpose**: Main activity container with bottom navigation

**Key Features:**
- Bottom navigation setup
- Fragment management
- User session handling
- Deep linking support

**Navigation Setup:**
```kotlin
@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {
    
    override fun attachBaseContext(newBase: Context?) {
        val context = newBase?.let { LocaleHelper.applyLocale(it) }
        super.attachBaseContext(context)
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check user authentication
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.navigation_home, R.id.navigation_profile)
        )
        
        navView.setupWithNavController(navController)
    }
}
```

## 🔧 Configuration and Constants

### Build Configuration
```kotlin
// In build.gradle.kts
android {
    namespace = "com.reinvent.sarva"
    compileSdk = 35
    
    defaultConfig {
        applicationId = "com.reinvent.sarva"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    
    buildFeatures {
        viewBinding = true
        mlModelBinding = true
    }
}
```

### Dependency Injection Configuration
```kotlin
// Hilt modules for utility injection
@Module
@InstallIn(SingletonComponent::class)
object UtilityModule {
    
    @Provides
    @Singleton
    fun provideUtils(): Utils = Utils()
    
    @Provides
    @Singleton
    fun provideInputPreprocessor(): InputPreprocessor = InputPreprocessor()
}
```

## 🌍 Localization System

### Resource Structure
```
res/
├── values/
│   ├── strings.xml          # English strings
│   ├── colors.xml           # Color definitions
│   └── dimens.xml           # Dimension values
├── values-hi/
│   └── strings.xml          # Hindi strings
└── values-night/
    └── colors.xml           # Dark theme colors
```

### Dynamic Language Switching
```kotlin
// Usage in activities
private fun switchLanguage() {
    val currentLang = Locale.getDefault().language
    val newLang = if (currentLang == "en") "hi" else "en"
    
    LocaleHelper.setLocale(this, newLang)
    recreate() // Restart activity with new locale
}
```

## 📊 Performance Monitoring

### Memory Management
```kotlin
object MemoryUtils {
    fun logMemoryUsage(tag: String) {
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        val maxMemory = runtime.maxMemory()
        
        SarvaLogger.logWithTag(tag, 
            "Memory usage: ${formatBytes(usedMemory)}/${formatBytes(maxMemory)}")
    }
    
    private fun formatBytes(bytes: Long): String {
        val mb = bytes / (1024 * 1024)
        return "${mb}MB"
    }
}
```

### Network Monitoring
```kotlin
object NetworkUtils {
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
            networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnectedOrConnecting == true
        }
    }
}
```

## 🧪 Testing Utilities

### Test Helpers
```kotlin
object TestUtils {
    fun createMockBitmap(width: Int = 224, height: Int = 224): Bitmap {
        return Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
    }
    
    fun createMockWeatherResponse(): String {
        return """
            {
                "main": {"temp": 25.5},
                "weather": [{"description": "sunny"}]
            }
        """.trimIndent()
    }
}
```

### Mock Data Providers
```kotlin
object MockDataProvider {
    fun getMockCropsList(): List<String> {
        return listOf("Apple", "Rice", "Tomato", "Potato")
    }
    
    fun getMockDiseaseInfo(): DiseaseInfo {
        return DiseaseInfo(
            key = "test_disease",
            plantName = "Test Plant",
            botanicalName = "Test Botanical",
            diseaseDesc = DiseaseDesc(
                diseaseName = "Test Disease",
                symptoms = "Test symptoms",
                diseaseCauses = "Test causes"
            ),
            diseaseRemedyList = emptyList()
        )
    }
}
```

## 🔒 Security Utilities

### Input Validation
```kotlin
object ValidationUtils {
    fun sanitizeInput(input: String): String {
        return input.trim()
            .replace(Regex("[<>\"'%;()&+]"), "")
            .take(100)
    }
    
    fun isValidImageFile(fileName: String): Boolean {
        val validExtensions = listOf(".jpg", ".jpeg", ".png", ".bmp")
        return validExtensions.any { fileName.lowercase().endsWith(it) }
    }
}
```

## 📈 Analytics Integration

### Event Tracking
```kotlin
object AnalyticsUtils {
    fun trackEvent(event: String, parameters: Map<String, Any>) {
        SarvaLogger.logWithTag("Analytics", "Event: $event, Params: $parameters")
        // Integration with analytics SDK
    }
    
    fun trackScreenView(screenName: String) {
        trackEvent("screen_view", mapOf("screen_name" to screenName))
    }
    
    fun trackUserAction(action: String, target: String) {
        trackEvent("user_action", mapOf(
            "action" to action,
            "target" to target,
            "timestamp" to System.currentTimeMillis()
        ))
    }
}
```

---
*Comprehensive utility system supporting all app functionality* ⚙️