# Usage Examples - SharedPreferencesManager & Login System

## Basic Usage Examples

### 1. Check if User is Logged In

```kotlin
if (SharedPreferencesManager.isLoggedIn()) {
    // User is logged in, show main content
    Log.d("Auth", "User is logged in")
} else {
    // User is not logged in, show login screen
    startActivity(Intent(this, LoginActivity::class.java))
}
```

### 2. Get Current User Information

```kotlin
// Get user data
val userId = SharedPreferencesManager.getUserId()
val email = SharedPreferencesManager.getUserEmail()
val name = SharedPreferencesManager.getUserName()
val phone = SharedPreferencesManager.getUserPhone()
val loginType = SharedPreferencesManager.getLoginType()

Log.d("UserInfo", "Name: $name, Email: $email, Phone: $phone")
```

### 3. Save User After Gmail Login

```kotlin
// Called after successful Firebase authentication with Gmail
val user = FirebaseAuth.getInstance().currentUser

if (user != null) {
    SharedPreferencesManager.saveLoginData(
        userId = user.uid,
        email = user.email ?: "",
        name = user.displayName ?: "User",
        phone = user.phoneNumber ?: "",
        loginType = "gmail",
        profilePicUrl = user.photoUrl?.toString() ?: ""
    )
    
    // Navigate to main activity
    startActivity(Intent(this, UsersMainActivity::class.java))
    finish()
}
```

### 4. Save User After Phone Login

```kotlin
// Called after successful phone OTP verification
SharedPreferencesManager.saveLoginData(
    userId = firebaseUID, // From Firebase after OTP verification
    email = "", // Phone login might not have email
    name = "User",
    phone = phoneNumber,
    loginType = "phone",
    profilePicUrl = ""
)

// Navigate to main activity
startActivity(Intent(this, UsersMainActivity::class.java))
finish()
```

### 5. Logout User

```kotlin
// In ProfileFragment or any logout trigger
binding.llLogOut.setOnClickListener {
    // Clear all login data
    SharedPreferencesManager.clearLoginData()
    
    // Sign out from Firebase
    FirebaseAuth.getInstance().signOut()
    
    // Navigate to login
    startActivity(Intent(this, LoginActivity::class.java))
    requireActivity().finish()
}
```

### 6. Display User Profile Information

```kotlin
// In a profile display screen
val profileName = SharedPreferencesManager.getUserName() ?: "Guest"
val profileEmail = SharedPreferencesManager.getUserEmail() ?: "No email"
val profilePic = SharedPreferencesManager.getProfilePicUrl()

binding.tvUserName.text = profileName
binding.tvUserEmail.text = profileEmail

// Load profile picture if available
if (!profilePic.isNullOrEmpty()) {
    Glide.with(this)
        .load(profilePic)
        .into(binding.ivProfilePic)
}
```

### 7. Get All Login Data at Once

```kotlin
// Get complete login data as a map
val loginData = SharedPreferencesManager.getLoginData()

val allData = """
    Logged In: ${loginData["isLoggedIn"]}
    User ID: ${loginData["userId"]}
    Email: ${loginData["email"]}
    Name: ${loginData["name"]}
    Phone: ${loginData["phone"]}
    Login Type: ${loginData["loginType"]}
""".trimIndent()

Log.d("LoginData", allData)
```

### 8. Check Login Type for Different Handling

```kotlin
// Different handling based on login type
when (SharedPreferencesManager.getLoginType()) {
    "gmail" -> {
        // Handle Gmail-specific features
        Log.d("LoginType", "User logged in with Gmail")
    }
    "phone" -> {
        // Handle Phone-specific features
        Log.d("LoginType", "User logged in with Phone")
    }
}
```

---

## Advanced Usage Examples

### 1. Updating User Data After Profile Changes

```kotlin
// If user updates their profile
fun updateUserProfile(newName: String, newProfilePic: String) {
    val currentData = SharedPreferencesManager.getLoginData()
    
    SharedPreferencesManager.saveLoginData(
        userId = currentData["userId"] as String,
        email = currentData["email"] as String,
        name = newName, // Updated
        phone = currentData["phone"] as String? ?: "",
        loginType = currentData["loginType"] as String,
        profilePicUrl = newProfilePic // Updated
    )
}
```

### 2. Conditional Navigation Based on Login Status

```kotlin
// In LauncherActivity or onResume
private fun navigateBasedOnLoginStatus() {
    if (SharedPreferencesManager.isLoggedIn()) {
        val loginType = SharedPreferencesManager.getLoginType()
        
        // Could navigate to different screens based on login type
        if (loginType == "gmail") {
            // Maybe show email verification if needed
        }
        
        startActivity(Intent(this, UsersMainActivity::class.java))
    } else {
        startActivity(Intent(this, LoginActivity::class.java))
    }
    
    finish()
}
```

### 3. Combine with Firebase Database for Cloud Sync

```kotlin
// After successful login, sync user data to Firebase
fun syncUserToFirebase() {
    val userId = SharedPreferencesManager.getUserId() ?: return
    val userData = mapOf(
        "email" to SharedPreferencesManager.getUserEmail(),
        "name" to SharedPreferencesManager.getUserName(),
        "phone" to SharedPreferencesManager.getUserPhone(),
        "loginType" to SharedPreferencesManager.getLoginType(),
        "lastLogin" to System.currentTimeMillis()
    )
    
    FirebaseDatabase.getInstance().reference
        .child("users")
        .child(userId)
        .updateChildren(userData)
}
```

### 4. Session Validation on App Resume

```kotlin
// In MainActivity onResume
override fun onResume() {
    super.onResume()
    
    if (!SharedPreferencesManager.isLoggedIn()) {
        // Session expired or logged out elsewhere
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
```

### 5. Debug Logging Helper

```kotlin
// Debug function to log all stored data
fun debugLogLoginData() {
    Log.d("SharedPrefs", "=== Login Data ===")
    Log.d("SharedPrefs", "Is Logged In: ${SharedPreferencesManager.isLoggedIn()}")
    Log.d("SharedPrefs", "User ID: ${SharedPreferencesManager.getUserId()}")
    Log.d("SharedPrefs", "Email: ${SharedPreferencesManager.getUserEmail()}")
    Log.d("SharedPrefs", "Name: ${SharedPreferencesManager.getUserName()}")
    Log.d("SharedPrefs", "Phone: ${SharedPreferencesManager.getUserPhone()}")
    Log.d("SharedPrefs", "Login Type: ${SharedPreferencesManager.getLoginType()}")
    Log.d("SharedPrefs", "Profile Pic: ${SharedPreferencesManager.getProfilePicUrl()}")
}
```

---

## Fragment Usage Examples

### In ProfileFragment

```kotlin
class ProfileFragment : Fragment() {
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Display user info
        binding.tvUserName.text = SharedPreferencesManager.getUserName()
        binding.tvUserEmail.text = SharedPreferencesManager.getUserEmail()
        
        // Load profile
        loadUserProfile()
        
        // Setup logout
        setupLogout()
    }
    
    private fun loadUserProfile() {
        val profilePicUrl = SharedPreferencesManager.getProfilePicUrl()
        if (!profilePicUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(profilePicUrl)
                .into(binding.ivProfilePic)
        }
    }
    
    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
    
    private fun performLogout() {
        // Clear data
        SharedPreferencesManager.clearLoginData()
        FirebaseAuth.getInstance().signOut()
        
        // Navigate to login
        startActivity(Intent(requireContext(), LoginActivity::class.java))
        requireActivity().finish()
    }
}
```

---

## Error Handling Examples

### Safe Data Retrieval with Defaults

```kotlin
// Safely get user data with defaults
val userName = SharedPreferencesManager.getUserName() ?: "Anonymous User"
val userEmail = SharedPreferencesManager.getUserEmail() ?: "No email provided"

// Use defaults if data is missing
if (userName.isEmpty()) {
    binding.tvName.text = "Update your profile"
} else {
    binding.tvName.text = userName
}
```

### Validation Before Navigation

```kotlin
// Validate login state before proceeding
private fun proceedIfLoggedIn() {
    if (!SharedPreferencesManager.isLoggedIn()) {
        Utils.showToast(this, "Please login first")
        startActivity(Intent(this, LoginActivity::class.java))
        return
    }
    
    // Proceed with protected content
    showMainContent()
}
```

---

## Summary of Common Operations

| Operation | Code |
|-----------|------|
| Check if logged in | `SharedPreferencesManager.isLoggedIn()` |
| Save login data | `SharedPreferencesManager.saveLoginData(...)` |
| Get user email | `SharedPreferencesManager.getUserEmail()` |
| Get user name | `SharedPreferencesManager.getUserName()` |
| Get all data | `SharedPreferencesManager.getLoginData()` |
| Logout user | `SharedPreferencesManager.clearLoginData()` |
| Get login type | `SharedPreferencesManager.getLoginType()` |
| Get profile pic | `SharedPreferencesManager.getProfilePicUrl()` |

---

These examples cover most common use cases for the authentication system!

