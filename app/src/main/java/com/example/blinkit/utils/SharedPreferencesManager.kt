package com.example.blinkit.utils

import android.content.Context
import android.content.SharedPreferences

object SharedPreferencesManager {
    private lateinit var sharedPreferences: SharedPreferences
    private const val PREFS_NAME = "blinkit_login_prefs"

    // Keys
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_LOGIN_TYPE = "login_type" // "gmail" or "phone"
    private const val KEY_PROFILE_PIC_URL = "profile_pic_url"
    private const val KEY_DETAILS_COMPLETED = "details_completed"
    private const val KEY_AADHAR_IMAGE_PATH = "aadhar_image_path"
    private const val KEY_AADHAR_PHONE = "aadhar_phone"

    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Save user login data
    fun saveLoginData(
        userId: String,
        email: String,
        name: String,
        phone: String = "",
        loginType: String,
        profilePicUrl: String = ""
    ) {
        with(sharedPreferences.edit()) {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_ID, userId)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_PHONE, phone)
            putString(KEY_LOGIN_TYPE, loginType)
            putString(KEY_PROFILE_PIC_URL, profilePicUrl)
            apply()
        }
    }

    // Check if user is logged in
    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // Get user ID
    fun getUserId(): String? {
        return sharedPreferences.getString(KEY_USER_ID, null)
    }

    // Get user email
    fun getUserEmail(): String? {
        return sharedPreferences.getString(KEY_USER_EMAIL, null)
    }

    // Get user name
    fun getUserName(): String? {
        return sharedPreferences.getString(KEY_USER_NAME, null)
    }

    // Get user phone
    fun getUserPhone(): String? {
        return sharedPreferences.getString(KEY_USER_PHONE, null)
    }

    // Get login type
    fun getLoginType(): String? {
        return sharedPreferences.getString(KEY_LOGIN_TYPE, null)
    }

    // Get profile picture URL
    fun getProfilePicUrl(): String? {
        return sharedPreferences.getString(KEY_PROFILE_PIC_URL, null)
    }

    // Save Aadhar details
    fun saveAadharDetails(aadharImagePath: String, phone: String) {
        with(sharedPreferences.edit()) {
            putBoolean(KEY_DETAILS_COMPLETED, true)
            putString(KEY_AADHAR_IMAGE_PATH, aadharImagePath)
            putString(KEY_AADHAR_PHONE, phone)
            apply()
        }
    }

    // Check if details are completed
    fun areDetailsCompleted(): Boolean {
        return sharedPreferences.getBoolean(KEY_DETAILS_COMPLETED, false)
    }

    // Get Aadhar image path
    fun getAadharImagePath(): String? {
        return sharedPreferences.getString(KEY_AADHAR_IMAGE_PATH, null)
    }

    // Get Aadhar phone
    fun getAadharPhone(): String? {
        return sharedPreferences.getString(KEY_AADHAR_PHONE, null)
    }

    // Clear login data (logout)
    fun clearLoginData() {
        with(sharedPreferences.edit()) {
            clear()
            apply()
        }
    }

    // Get all login data as a map
    fun getLoginData(): Map<String, Any?> {
        return mapOf(
            "isLoggedIn" to isLoggedIn(),
            "userId" to getUserId(),
            "email" to getUserEmail(),
            "name" to getUserName(),
            "phone" to getUserPhone(),
            "loginType" to getLoginType(),
            "profilePicUrl" to getProfilePicUrl()
        )
    }
}

