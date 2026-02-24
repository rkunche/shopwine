package com.example.blinkit.activity

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.example.blinkit.R
import com.example.blinkit.databinding.ActivityLoginBinding
import com.example.blinkit.utils.SharedPreferencesManager
import com.example.blinkit.utils.Utils
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var firebaseAuth: FirebaseAuth
    private val RC_SIGN_IN = 100

    private val TAG = "LoginActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance()

        // Configure Google Sign-In
        configureGoogleSignIn()

        // Set up click listeners
        setupClickListeners()
    }

    private fun configureGoogleSignIn() {
        try {
            val webClientId = getString(R.string.default_web_client_id)

            // Check if Web Client ID is properly configured
            if (webClientId == "YOUR_WEB_CLIENT_ID_HERE" || webClientId.isEmpty() ||
                webClientId.contains("YOUR_WEB_CLIENT_ID")) {
                Log.e(TAG, "❌ Web Client ID not configured!")
                Log.e(TAG, "Current value: $webClientId")
                Log.e(TAG, "\n📋 Steps to fix:")
                Log.e(TAG, "1. Go to Firebase Console: https://console.firebase.google.com/")
                Log.e(TAG, "2. Select your Firebase project")
                Log.e(TAG, "3. Go to: Authentication → Sign-in method → Google → Web Client ID")
                Log.e(TAG, "4. Copy the Web Client ID (should end with .apps.googleusercontent.com)")
                Log.e(TAG, "5. Update app/src/main/res/values/strings.xml with the ID")
                Log.e(TAG, "6. Rebuild the app")
                Log.e(TAG, "\n⚠️ Also verify:")
                Log.e(TAG, "- Your app's SHA-1 fingerprint is registered in Firebase")
                Log.e(TAG, "- google-services.json matches your Firebase project")

                Utils.showToast(this, "❌ Google Sign-In not configured!\n\nPlease check logs for fix instructions")
                binding.btnGmailLogin.isEnabled = false
                binding.btnGmailLogin.alpha = 0.5f
                return
            }

            Log.d(TAG, "📱 Configuring Google Sign-In with Web Client ID")
            Log.d(TAG, "Web Client ID: ${webClientId.take(30)}... (truncated)")

            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .requestProfile()
                .build()

            googleSignInClient = GoogleSignIn.getClient(this, gso)
            Log.d(TAG, "✅ Google Sign-In configured successfully")
            binding.btnGmailLogin.isEnabled = true
            binding.btnGmailLogin.alpha = 1f

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error configuring Google Sign-In", e)
            Log.e(TAG, "Exception: ${e.message}")
            Log.e(TAG, "Stack trace:", e)
            Utils.showToast(this, "Failed to configure Google Sign-In: ${e.message}")
            binding.btnGmailLogin.isEnabled = false
            binding.btnGmailLogin.alpha = 0.5f
        }
    }

    private fun setupClickListeners() {
        // Gmail Sign-In Button
        binding.btnGmailLogin.setOnClickListener {
            signInWithGoogle()
        }
    }

    private fun signInWithGoogle() {
        try {
            if (!::googleSignInClient.isInitialized) {
                Log.e(TAG, "❌ GoogleSignInClient is not initialized!")
                Utils.showToast(this, "Google Sign-In is not properly configured. Please restart the app.")
                return
            }

            Log.d(TAG, "📱 Starting Google Sign-In flow...")
            Utils.showDialog(this, "Opening Google Sign-In...")
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_SIGN_IN)

        } catch (e: Exception) {
            Utils.hideDialog()
            Log.e(TAG, "❌ Error starting Google Sign-In", e)
            Log.e(TAG, "Error message: ${e.message}")
            Log.e(TAG, "Stack trace:", e)
            Utils.showToast(this, "Failed to start Google Sign-In: ${e.message}")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                if (account != null) {
                    Log.d(TAG, "✅ Google Sign-In successful")
                    Log.d(TAG, "Account email: ${account.email}")
                    Log.d(TAG, "Account name: ${account.displayName}")
                    firebaseAuthWithGoogle(account.idToken!!)
                } else {
                    Utils.hideDialog()
                    Log.w(TAG, "⚠️ Google account is null")
                    Utils.showToast(this, "Sign in was cancelled")
                }
            } catch (e: ApiException) {
                Utils.hideDialog()
                Log.e(TAG, "❌ Google Sign-In failed with error code: ${e.statusCode}", e)

                val errorMessage = when (e.statusCode) {
                    12500 -> "SHA-1 fingerprint not registered in Firebase. Register your app's SHA-1 in Firebase Console."
                    10 -> "Project configuration error. Check if Web Client ID matches your Firebase project."
                    else -> "Google Sign-In failed: ${e.message}"
                }

                Log.e(TAG, "Error details: $errorMessage")
                Utils.showToast(this, errorMessage)
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        try {
            Log.d(TAG, "🔐 Authenticating with Firebase...")
            val credential = GoogleAuthProvider.getCredential(idToken, null)

            firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this) { task ->
                    Utils.hideDialog()
                    if (task.isSuccessful) {
                        // Sign in success
                        val user = firebaseAuth.currentUser
                        if (user != null) {
                            Log.d(TAG, "✅ Firebase authentication successful!")
                            Log.d(TAG, "User ID: ${user.uid}")
                            Log.d(TAG, "User email: ${user.email}")

                            // Save login data to SharedPreferences
                            SharedPreferencesManager.saveLoginData(
                                userId = user.uid,
                                email = user.email ?: "",
                                name = user.displayName ?: "User",
                                phone = user.phoneNumber ?: "",
                                loginType = "gmail",
                                profilePicUrl = user.photoUrl?.toString() ?: ""
                            )

                            Log.d(TAG, "💾 User data saved to SharedPreferences")
                            Utils.showToast(this, "✅ Sign in successful!")

                            // Navigate to UsersMainActivity
                            navigateToMainActivity()
                        }
                    } else {
                        // Sign in failed
                        val exception = task.exception
                        Log.e(TAG, "❌ Firebase authentication failed", exception)
                        Log.e(TAG, "Error message: ${exception?.message}")

                        val errorMessage = when {
                            exception?.message?.contains("INVALID_CREDENTIAL") == true ->
                                "Invalid credentials. Please try again."
                            exception?.message?.contains("USER_DISABLED") == true ->
                                "This account has been disabled."
                            exception?.message?.contains("OPERATION_NOT_ALLOWED") == true ->
                                "Google Sign-In is not enabled in Firebase."
                            else -> "Authentication failed: ${exception?.message}"
                        }

                        Utils.showToast(this, errorMessage)
                    }
                }
        } catch (e: Exception) {
            Utils.hideDialog()
            Log.e(TAG, "❌ Exception during Firebase authentication", e)
            Utils.showToast(this, "An error occurred: ${e.message}")
        }
    }

    private fun navigateToMainActivity() {
        // Check if user details are already completed
        if (SharedPreferencesManager.areDetailsCompleted()) {
            // Second time or returning user - go directly to main activity
            startActivity(Intent(this, UsersMainActivity::class.java))
        } else {
            // First time user - go to user details activity
            startActivity(Intent(this, UserDetailsActivity::class.java))
        }
        finish()
    }
}

