# Authentication Components - User Management and Security

## Overview
The authentication package handles user registration, login, session management, and language preferences using Firebase Authentication. This system provides secure access control and personalized user experiences.

## 🔐 Core Components

### 1. LoginActivity (`LoginActivity.kt`)
**Purpose**: Primary authentication interface with login and registration functionality

**Key Features:**
- Firebase email/password authentication
- User registration and login flows
- Runtime language switching
- Permission request handling
- Session management
- Input validation and error handling

**User Interface Elements:**
```
┌─────────────────────────────────┐
│ Welcome Message                 │
├─────────────────────────────────┤
│ Email Input Field               │
│ Password Input Field            │
├─────────────────────────────────┤
│ Login Button                    │
│ Sign Up Button                  │
│ Language Toggle Button          │
├─────────────────────────────────┤
│ Progress Indicator              │
└─────────────────────────────────┘
```

**Authentication Flow:**
```
Launch App → Check Existing Session → Login/Register → Permission Requests → Navigate to Home
```

### 2. AuthActivity (`AuthActivity.kt`)
**Purpose**: Alternative authentication interface with simplified flow

**Key Features:**
- Streamlined authentication process
- Automatic session detection
- Direct navigation to main app
- Localization support

## 🔥 Firebase Authentication Integration

### Firebase Setup and Configuration
```kotlin
class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        auth = FirebaseAuth.getInstance()
        
        // Check existing authentication
        val currentUser = auth.currentUser
        if (currentUser != null) {
            navigateToHome()
            return
        }
        
        setupUI()
    }
}
```

### User Registration Process
```kotlin
private fun signUpUser() {
    val email = emailEditText.text.toString().trim()
    val password = passwordEditText.text.toString().trim()
    
    if (!validateInput(email, password)) return
    
    showProgressBar(true)
    
    auth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(this) { task ->
            showProgressBar(false)
            if (task.isSuccessful) {
                Toast.makeText(this, getString(R.string.registration_successful), Toast.LENGTH_SHORT).show()
                navigateToHome()
            } else {
                handleAuthError(task.exception)
            }
        }
}
```

### User Login Process
```kotlin
private fun loginUser() {
    val email = emailEditText.text.toString().trim()
    val password = passwordEditText.text.toString().trim()
    
    if (!validateInput(email, password)) return
    
    showProgressBar(true)
    
    auth.signInWithEmailAndPassword(email, password)
        .addOnCompleteListener(this) { task ->
            showProgressBar(false)
            if (task.isSuccessful) {
                Toast.makeText(this, getString(R.string.login_successful), Toast.LENGTH_SHORT).show()
                requestPermissionsAndNavigate()
            } else {
                handleAuthError(task.exception)
            }
        }
}
```

### Session Management
```kotlin
private fun checkUserSession() {
    val currentUser = FirebaseAuth.getInstance().currentUser
    if (currentUser != null) {
        // User is logged in
        Log.d("Auth", "User logged in: ${currentUser.email}")
        navigateToHome()
    } else {
        // User is not logged in
        Log.d("Auth", "No user session found")
        showLoginInterface()
    }
}
```

## 📱 User Interface Implementation

### Input Validation
```kotlin
private fun validateInput(email: String, password: String): Boolean {
    if (email.isEmpty()) {
        emailEditText.error = getString(R.string.email_required)
        emailEditText.requestFocus()
        return false
    }
    
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        emailEditText.error = getString(R.string.invalid_email)
        emailEditText.requestFocus()
        return false
    }
    
    if (password.isEmpty()) {
        passwordEditText.error = getString(R.string.password_required)
        passwordEditText.requestFocus()
        return false
    }
    
    if (password.length < 6) {
        passwordEditText.error = getString(R.string.password_too_short)
        passwordEditText.requestFocus()
        return false
    }
    
    return true
}
```

### UI State Management
```kotlin
private fun showProgressBar(show: Boolean) {
    progressBar.visibility = if (show) View.VISIBLE else View.GONE
    loginButton.isEnabled = !show
    signupButton.isEnabled = !show
    emailEditText.isEnabled = !show
    passwordEditText.isEnabled = !show
}

private fun setupUIElements() {
    emailEditText.hint = getString(R.string.email_hint)
    passwordEditText.hint = getString(R.string.password_hint)
    loginButton.text = getString(R.string.login)
    signupButton.text = getString(R.string.sign_up)
    languageToggleButton.text = getString(R.string.language)
}
```

### Error Handling
```kotlin
private fun handleAuthError(exception: Exception?) {
    val errorMessage = when (exception) {
        is FirebaseAuthWeakPasswordException -> getString(R.string.weak_password)
        is FirebaseAuthInvalidCredentialsException -> getString(R.string.invalid_credentials)
        is FirebaseAuthUserCollisionException -> getString(R.string.user_already_exists)
        is FirebaseAuthInvalidUserException -> getString(R.string.user_not_found)
        else -> getString(R.string.authentication_failed)
    }
    
    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    Log.e("AuthError", "Authentication failed", exception)
}
```

## 🌐 Localization and Language Management

### Runtime Language Switching
```kotlin
private fun toggleLanguage() {
    val currentLang = Locale.getDefault().language
    val newLang = if (currentLang == "en") "hi" else "en"
    
    LocaleHelper.setLocale(this, newLang)
    
    // Restart activity to apply language changes
    val intent = intent
    finish()
    startActivity(intent)
}
```

### LocaleHelper Integration
```kotlin
override fun attachBaseContext(newBase: android.content.Context?) {
    val context = newBase?.let { LocaleHelper.applyLocale(it) }
    super.attachBaseContext(context)
}
```

### Language-Specific Resources
```xml
<!-- strings.xml (English) -->
<string name="welcome_message">Welcome to CropCare</string>
<string name="email_hint">Enter your email</string>
<string name="password_hint">Enter your password</string>
<string name="login">Login</string>
<string name="sign_up">Sign Up</string>
<string name="language">हिन्दी</string>

<!-- strings-hi.xml (Hindi) -->
<string name="welcome_message">CropCare में आपका स्वागत है</string>
<string name="email_hint">अपना ईमेल दर्ज करें</string>
<string name="password_hint">अपना पासवर्ड दर्ज करें</string>
<string name="login">लॉगिन</string>
<string name="sign_up">साइन अप</string>
<string name="language">English</string>
```

## 🔑 Permission Management System

### Camera Permission Handling
```kotlin
private val requestPermissionLauncher =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, getString(R.string.permission_granted), Toast.LENGTH_SHORT).show()
            navigateToHome()
        } else {
            Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_LONG).show()
            navigateToHome() // Still allow access but with limited functionality
        }
    }

private fun requestPermissionsAndNavigate() {
    when {
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
            navigateToHome()
        }
        else -> {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}
```

### Multiple Permissions Request
```kotlin
private val requestMultiplePermissions =
    registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        
        when {
            cameraGranted && locationGranted -> {
                Toast.makeText(this, getString(R.string.all_permissions_granted), Toast.LENGTH_SHORT).show()
            }
            cameraGranted -> {
                Toast.makeText(this, getString(R.string.camera_permission_granted), Toast.LENGTH_SHORT).show()
            }
            locationGranted -> {
                Toast.makeText(this, getString(R.string.location_permission_granted), Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(this, getString(R.string.permissions_denied), Toast.LENGTH_LONG).show()
            }
        }
        
        navigateToHome()
    }
```

## 🎨 Layout and Design

### Login Activity Layout Structure
```xml
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Welcome Title -->
    <TextView android:id="@+id/login_title"
        android:text="@string/welcome_message"
        android:textSize="24sp"
        android:textStyle="bold" />
    
    <!-- Email Input -->
    <EditText android:id="@+id/email_edit_text"
        android:hint="@string/email_hint"
        android:inputType="textEmailAddress" />
    
    <!-- Password Input -->
    <EditText android:id="@+id/password_edit_text"
        android:hint="@string/password_hint"
        android:inputType="textPassword" />
    
    <!-- Login Button -->
    <Button android:id="@+id/login_button"
        android:text="@string/login" />
    
    <!-- Sign Up Button -->
    <Button android:id="@+id/signup_button"
        android:text="@string/sign_up" />
    
    <!-- Language Toggle -->
    <Button android:id="@+id/languageToggleButton"
        android:text="@string/language" />
    
    <!-- Progress Indicator -->
    <ProgressBar android:id="@+id/progress_bar"
        android:visibility="gone" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

### Styling and Theming
```xml
<!-- In styles.xml -->
<style name="AuthButton" parent="Widget.MaterialComponents.Button">
    <item name="android:layout_width">match_parent</item>
    <item name="android:layout_height">wrap_content</item>
    <item name="android:layout_margin">8dp</item>
    <item name="android:textAllCaps">false</item>
</style>

<style name="AuthEditText" parent="Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <item name="android:layout_width">match_parent</item>
    <item name="android:layout_height">wrap_content</item>
    <item name="android:layout_margin">8dp</item>
</style>
```

## 🔄 Navigation Flow

### Navigation to Home Activity
```kotlin
private fun navigateToHome() {
    val intent = Intent(this, HomeActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
    finish()
}
```

### Back Navigation Handling
```kotlin
override fun onBackPressed() {
    // Override back button to prevent going back after successful login
    if (FirebaseAuth.getInstance().currentUser != null) {
        // User is logged in, minimize app instead of going back
        moveTaskToBack(true)
    } else {
        super.onBackPressed()
    }
}
```

## 🛡️ Security Considerations

### Input Sanitization
```kotlin
private fun sanitizeInput(input: String): String {
    return input.trim()
        .replace(Regex("[<>\"'%;()&+]"), "") // Remove potentially harmful characters
        .take(100) // Limit length
}
```

### Password Security
```kotlin
private fun isPasswordSecure(password: String): Boolean {
    val hasUpperCase = password.any { it.isUpperCase() }
    val hasLowerCase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    
    return password.length >= 8 && hasUpperCase && hasLowerCase && hasDigit && hasSpecialChar
}
```

### Session Security
```kotlin
private fun handleSessionTimeout() {
    // Implement session timeout logic
    val lastActivity = getSharedPreferences("auth", Context.MODE_PRIVATE)
        .getLong("last_activity", System.currentTimeMillis())
    
    val sessionTimeout = 30 * 60 * 1000L // 30 minutes
    
    if (System.currentTimeMillis() - lastActivity > sessionTimeout) {
        FirebaseAuth.getInstance().signOut()
        navigateToLogin()
    }
}
```

## 📊 Analytics Integration

### Authentication Event Tracking
```kotlin
private fun trackAuthEvent(event: String, success: Boolean) {
    Log.d("AuthAnalytics", "$event: ${if (success) "Success" else "Failed"}")
    
    // Integration with analytics service
    val params = Bundle().apply {
        putString("event_type", event)
        putBoolean("success", success)
        putString("timestamp", System.currentTimeMillis().toString())
    }
    
    // Firebase Analytics or other analytics SDK
    // firebaseAnalytics.logEvent("auth_event", params)
}
```

### User Engagement Metrics
```kotlin
private fun trackUserEngagement() {
    val user = FirebaseAuth.getInstance().currentUser
    user?.let {
        Log.d("UserAnalytics", "User ID: ${it.uid}")
        Log.d("UserAnalytics", "Email: ${it.email}")
        Log.d("UserAnalytics", "Registration: ${it.metadata?.creationTimestamp}")
        Log.d("UserAnalytics", "Last Sign In: ${it.metadata?.lastSignInTimestamp}")
    }
}
```

## 🧪 Testing Strategy

### Unit Testing for Authentication
```kotlin
// Example test cases
@Test
fun validateEmail_validEmail_returnsTrue() {
    val result = validateEmail("test@example.com")
    assertTrue(result)
}

@Test
fun validatePassword_weakPassword_returnsFalse() {
    val result = validatePassword("123")
    assertFalse(result)
}

@Test
fun sanitizeInput_maliciousInput_returnsSafeString() {
    val input = "<script>alert('xss')</script>"
    val result = sanitizeInput(input)
    assertFalse(result.contains("<script>"))
}
```

### Integration Testing
```kotlin
@Test
fun firebaseAuth_validCredentials_returnsSuccess() {
    // Mock Firebase Auth for testing
    // Test login flow with valid credentials
}

@Test
fun languageSwitch_changesLocale_updatesUI() {
    // Test locale changes and UI updates
}
```

## 🔧 Configuration and Setup

### Firebase Configuration
```json
// google-services.json structure
{
  "project_info": {
    "project_id": "cropcare-firebase-project"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "your-app-id",
        "android_client_info": {
          "package_name": "com.reinvent.sarva"
        }
      }
    }
  ]
}
```

### Manifest Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

---
*Secure and user-friendly authentication system* 🔐