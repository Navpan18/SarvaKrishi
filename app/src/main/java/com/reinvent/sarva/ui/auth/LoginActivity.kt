package com.reinvent.sarva.ui.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.reinvent.sarva.HomeActivity
import com.reinvent.sarva.R
import com.reinvent.sarva.utils.LocaleHelper
import java.util.*

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var signupButton: Button
    private lateinit var languageToggleButton: Button
    private lateinit var progressBar: ProgressBar

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Toast.makeText(this, getString(R.string.permission_granted), Toast.LENGTH_SHORT).show()
                navigateToHome()
            } else {
                Toast.makeText(this, getString(R.string.permission_denied), Toast.LENGTH_LONG).show()
                navigateToHome()
            }
        }

    override fun attachBaseContext(newBase: android.content.Context?) {
        val context = newBase?.let { LocaleHelper.applyLocale(it) }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        emailEditText = findViewById(R.id.email_edit_text)
        passwordEditText = findViewById(R.id.password_edit_text)
        loginButton = findViewById(R.id.login_button)
        signupButton = findViewById(R.id.signup_button)
        languageToggleButton = findViewById(R.id.languageToggleButton)
        progressBar = findViewById(R.id.progress_bar)

        emailEditText.hint = getString(R.string.email_hint)
        passwordEditText.hint = getString(R.string.password_hint)
        loginButton.text = getString(R.string.login)
        signupButton.text = getString(R.string.signup)
        languageToggleButton.text = getString(R.string.language)

        loginButton.setOnClickListener { loginUser() }
        signupButton.setOnClickListener { signUpUser() }

        languageToggleButton.setOnClickListener {
            val currentLang = Locale.getDefault().language
            val newLang = if (currentLang == "en") "hi" else "en"
            LocaleHelper.setLocale(this, newLang)
            recreate()
        }
    }

    private fun loginUser() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.email_hint) + " & " + getString(R.string.password_hint), Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = ProgressBar.VISIBLE
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            progressBar.visibility = ProgressBar.GONE
            if (task.isSuccessful) {
                Toast.makeText(this, getString(R.string.login), Toast.LENGTH_SHORT).show()
                requestCameraPermission()
            } else {
                Toast.makeText(this, getString(R.string.login) + " failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun signUpUser() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || password.length < 6) {
            Toast.makeText(this, getString(R.string.email_hint) + " / " + getString(R.string.password_hint), Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = ProgressBar.VISIBLE
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            progressBar.visibility = ProgressBar.GONE
            if (task.isSuccessful) {
                Toast.makeText(this, getString(R.string.signup), Toast.LENGTH_SHORT).show()
                requestCameraPermission()
            } else {
                Toast.makeText(this, getString(R.string.signup) + " failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            navigateToHome()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
