package com.example.blinkit.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.blinkit.databinding.ActivityLauncherBinding
import com.example.blinkit.utils.SharedPreferencesManager

class LauncherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLauncherBinding
    var temproriitem
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize SharedPreferences
        SharedPreferencesManager.initialize(this)

        binding = ActivityLauncherBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if user is already logged in
        if (SharedPreferencesManager.isLoggedIn()) {
            // User is logged in, check if details are completed
            if (SharedPreferencesManager.areDetailsCompleted()) {
                // Details completed, navigate to UsersMainActivity
                navigateToMainActivity()
            } else {
                // Details not completed, navigate to UserDetailsActivity
                navigateToUserDetailsActivity()
            }
        } else {
            // User is not logged in, navigate to LoginActivity
            navigateToLoginActivity()
        }
    }

    private fun navigateToMainActivity() {
        startActivity(Intent(this, UsersMainActivity::class.java))
        finish()
    }

    private fun navigateToUserDetailsActivity() {
        startActivity(Intent(this, UserDetailsActivity::class.java))
        finish()
    }

    private fun navigateToLoginActivity() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}

