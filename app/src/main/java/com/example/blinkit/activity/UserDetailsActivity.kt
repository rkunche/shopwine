package com.example.blinkit.activity

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.blinkit.R
import com.example.blinkit.utils.SharedPreferencesManager
import com.example.blinkit.utils.Utils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class UserDetailsActivity : AppCompatActivity() {

    private lateinit var tvUserGreeting: TextView
    private lateinit var etPhoneNumber: EditText
    private lateinit var ivAadharPreview: ImageView
    private lateinit var tvImageStatus: TextView
    private lateinit var btnCaptureAadhar: Button
    private lateinit var btnUploadAadhar: Button
    private lateinit var btnSubmit: Button

    private var aadharImagePath: String? = null
    private val PICK_IMAGE_REQUEST = 1
    private val CAMERA_REQUEST = 2

    private val TAG = "UserDetailsActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)

        initializeViews()
        setupUI()
        setupClickListeners()
    }

    private fun initializeViews() {
        tvUserGreeting = findViewById(R.id.tvUserGreeting)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        ivAadharPreview = findViewById(R.id.ivAadharPreview)
        tvImageStatus = findViewById(R.id.tvImageStatus)
        btnCaptureAadhar = findViewById(R.id.btnCaptureAadhar)
        btnUploadAadhar = findViewById(R.id.btnUploadAadhar)
        btnSubmit = findViewById(R.id.btnSubmit)
    }

    private fun setupUI() {
        // Set user name from saved data
        val userName = SharedPreferencesManager.getUserName() ?: "User"
        tvUserGreeting.text = "Hi $userName, Complete your profile"
    }

    private fun setupClickListeners() {
        // Camera button to capture Aadhar photo
        btnCaptureAadhar.setOnClickListener {
            openCamera()
        }

        // Upload button to pick from gallery
        btnUploadAadhar.setOnClickListener {
            openGallery()
        }

        // Submit button
        btnSubmit.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (cameraIntent.resolveActivity(packageManager) != null) {
            startActivityForResult(cameraIntent, CAMERA_REQUEST)
        } else {
            Utils.showToast(this, "Camera not available")
        }
    }

    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                CAMERA_REQUEST -> {
                    @Suppress("DEPRECATION")
                    val bitmap = data?.getParcelableExtra<Bitmap>("data")
                    if (bitmap != null) {
                        aadharImagePath = saveBitmapToFile(bitmap)
                        displayAadharImage(aadharImagePath)
                        btnSubmit.isEnabled = true
                        btnSubmit.alpha = 1f
                    }
                }
                PICK_IMAGE_REQUEST -> {
                    val selectedImageUri: Uri? = data?.data
                    if (selectedImageUri != null) {
                        aadharImagePath = selectedImageUri.toString()
                        displayAadharImage(aadharImagePath)
                        btnSubmit.isEnabled = true
                        btnSubmit.alpha = 1f
                    }
                }
            }
        }
    }

    private fun saveBitmapToFile(bitmap: Bitmap): String {
        return try {
            val file = File(filesDir, "aadhar_${System.currentTimeMillis()}.jpg")
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            fos.close()
            file.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "Error saving bitmap: ${e.message}")
            null
        } ?: ""
    }

    private fun displayAadharImage(imagePath: String?) {
        if (imagePath != null && imagePath.isNotEmpty()) {
            try {
                Glide.with(this)
                    .load(imagePath)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(ivAadharPreview)

                tvImageStatus.text = "Image selected ✓"
                tvImageStatus.setTextColor(resources.getColor(R.color.green, theme))
            } catch (e: Exception) {
                Log.e(TAG, "Error loading image: ${e.message}")
            }
        }
    }

    private fun validateAndSubmit() {
        val phoneNumber = etPhoneNumber.text.toString().trim()

        // Validate phone number
        if (phoneNumber.isEmpty()) {
            Utils.showToast(this, "Please enter phone number")
            return
        }

        if (!isValidPhoneNumber(phoneNumber)) {
            Utils.showToast(this, "Please enter valid 10 digit phone number")
            return
        }

        // Validate Aadhar image
        if (aadharImagePath.isNullOrEmpty()) {
            Utils.showToast(this, "Please capture or upload Aadhar photo")
            return
        }

        // Save details
        saveUserDetails(phoneNumber)
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        return phoneNumber.length == 10 && phoneNumber.all { it.isDigit() }
    }

    private fun saveUserDetails(phoneNumber: String) {
        Utils.showDialog(this, "Saving your details...")

        try {
            // Get current user data from SharedPreferences
            val userId = SharedPreferencesManager.getUserId() ?: ""
            val email = SharedPreferencesManager.getUserEmail() ?: ""
            val name = SharedPreferencesManager.getUserName() ?: "User"
            val loginType = SharedPreferencesManager.getLoginType() ?: "gmail"
            val profilePicUrl = SharedPreferencesManager.getProfilePicUrl() ?: ""

            // Update phone number and mark details as completed
            SharedPreferencesManager.saveLoginData(
                userId = userId,
                email = email,
                name = name,
                phone = phoneNumber,
                loginType = loginType,
                profilePicUrl = profilePicUrl
            )

            // Save Aadhar path
            SharedPreferencesManager.saveAadharDetails(aadharImagePath!!, phoneNumber)

            Log.d(TAG, "User details saved successfully")
            Utils.hideDialog()
            Utils.showToast(this, "Profile completed successfully!")

            // Navigate to UsersMainActivity
            startActivity(Intent(this, UsersMainActivity::class.java))
            finish()
        } catch (e: Exception) {
            Utils.hideDialog()
            Log.e(TAG, "Error saving details: ${e.message}")
            Utils.showToast(this, "Error saving details: ${e.message}")
        }
    }
}

