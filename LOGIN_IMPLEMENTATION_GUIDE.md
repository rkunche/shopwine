# Launcher Activity and Login Implementation Guide

## Overview
This document explains the complete login flow implementation for the Blinkit app with Gmail authentication support, persistent login state, and automatic navigation.

---

## Components Created

### 1. **LauncherActivity.kt**
**Purpose:** Entry point of the application that checks login status and routes to appropriate screen.

**Key Features:**
- Checks if user is already logged in via `SharedPreferencesManager`
- If logged in → Navigates to `UsersMainActivity`
- If not logged in → Navigates to `LoginActivity`
- Initializes SharedPreferences on app startup

**Location:** `app/src/main/java/com/example/blinkit/activity/LauncherActivity.kt`

---

### 2. **LoginActivity.kt**
**Purpose:** Handles user authentication with Gmail and Phone login options.

**Key Features:**
- Gmail Sign-In integration using Google Play Services
- Phone-based login option (delegates to `AuthMainActivity`)
- Firebase authentication with Google credentials
- Saves user data to SharedPreferences after successful login
- Loading dialog during authentication process
- Error handling and user feedback via Toast messages

**Key Methods:**
- `configureGoogleSignIn()` - Initializes Google Sign-In client
- `setupClickListeners()` - Sets up button click handlers
- `signInWithGoogle()` - Initiates Google Sign-In flow
- `firebaseAuthWithGoogle()` - Authenticates with Firebase using Google credentials

**Location:** `app/src/main/java/com/example/blinkit/activity/LoginActivity.kt`

---

### 3. **SharedPreferencesManager.kt**
**Purpose:** Centralized management of user login data in SharedPreferences.

**Key Features:**
- Singleton object for consistent access
- Stores: userId, email, name, phone, loginType, profilePicUrl
- Methods for saving, retrieving, and clearing login data

**Key Methods:**
- `initialize(context)` - Initialize the SharedPreferences instance
- `saveLoginData()` - Save user login information
- `isLoggedIn()` - Check if user is logged in
- `getUserId()`, `getUserEmail()`, `getUserName()` - Retrieve user data
- `clearLoginData()` - Clear all login data (logout)
- `getLoginData()` - Get all login data as a map

**Location:** `app/src/main/java/com/example/blinkit/utils/SharedPreferencesManager.kt`

---

### 4. **BlinkitApplication.kt**
**Purpose:** Custom Application class to initialize SharedPreferences at app startup.

**Key Features:**
- Extends Application class
- Initializes SharedPreferencesManager in onCreate()
- Ensures SharedPreferences is ready before any activity starts

**Location:** `app/src/main/java/com/example/blinkit/BlinkitApplication.kt`

---

### 5. **User.kt (Data Model)**
**Purpose:** Data class to represent user information.

**Properties:**
- `userId` - Unique user identifier
- `email` - User's email address
- `name` - User's display name
- `phone` - User's phone number
- `loginType` - Type of login ("gmail" or "phone")
- `profilePicUrl` - URL to user's profile picture
- `lastLoginTime` - Timestamp of last login

**Location:** `app/src/main/java/com/example/blinkit/model/User.kt`

---

## UI Components

### 1. **activity_launcher.xml**
Simple splash screen displayed while checking login status. Shows app icon and name.

**Location:** `app/src/main/res/layout/activity_launcher.xml`

---

### 2. **activity_login.xml**
Login screen with dual authentication options:
- App logo and welcome message
- "Sign in with Google" button (Blue)
- "Sign in with Phone" button (Purple/Yellow)
- Terms and conditions text at bottom
- Divider between options

**Location:** `app/src/main/res/layout/activity_login.xml`

---

### 3. **Button Background Drawables**
- `button_background_gmail.xml` - Blue background for Gmail button (#4285F4)
- `button_background_phone.xml` - Purple background for Phone button (uses @color/yellow which is now purple #7c3aed)

**Location:** `app/src/main/res/drawable/`

---

## Authentication Flow

```
App Launch
    ↓
LauncherActivity (Check SharedPreferences)
    ├─ If Logged In → Navigate to UsersMainActivity
    └─ If Not Logged In → Navigate to LoginActivity
                            ↓
                    User selects login option:
                    ├─ Gmail → Google Sign-In → Firebase Auth → Save to SharedPreferences → UsersMainActivity
                    └─ Phone → AuthMainActivity → Phone OTP → Save to SharedPreferences → UsersMainActivity
```

---

## Database/Storage Details

### SharedPreferences Storage
- **Preference Name:** `blinkit_login_prefs`
- **Storage Keys:**
  - `is_logged_in` - Boolean flag
  - `user_id` - Firebase UID
  - `user_email` - User's email
  - `user_name` - User's display name
  - `user_phone` - User's phone number
  - `login_type` - "gmail" or "phone"
  - `profile_pic_url` - Profile picture URL

**Data Persistence:** SharedPreferences data persists even after app restart, allowing users to remain logged in until they explicitly log out.

---

## Logout Implementation

**Location:** `ProfileFragment.kt` - `onLogOut()` method

**Process:**
1. Show confirmation dialog
2. Call `viewModel.logOutUser()` - Clears Firebase session
3. Call `SharedPreferencesManager.clearLoginData()` - Clears SharedPreferences
4. Navigate to `LoginActivity`
5. Finish current activity

---

## Dependencies Added

To `build.gradle.kts`:
```kotlin
// Google Sign-In (already present in project)
implementation("com.google.android.gms:play-services-auth:20.7.0")
```

---

## Manifest Changes

### Activities Registered:
1. `LauncherActivity` - Set as launcher (MAIN action, LAUNCHER category)
2. `LoginActivity` - Login screen
3. `UsersMainActivity` - Main app screen
4. `AuthMainActivity` - Phone authentication

### Application Class:
```xml
android:name=".BlinkitApplication"
```

### Permissions Added:
- `android.permission.INTERNET` - For Google Sign-In
- `android.permission.ACCESS_NETWORK_STATE` - Network connectivity check

---

## Usage Example

### Checking if User is Logged In:
```kotlin
if (SharedPreferencesManager.isLoggedIn()) {
    val userName = SharedPreferencesManager.getUserName()
    val userEmail = SharedPreferencesManager.getUserEmail()
    // Use user data...
}
```

### Saving Login Data:
```kotlin
SharedPreferencesManager.saveLoginData(
    userId = firebaseUser.uid,
    email = firebaseUser.email ?: "",
    name = firebaseUser.displayName ?: "User",
    phone = firebaseUser.phoneNumber ?: "",
    loginType = "gmail",
    profilePicUrl = firebaseUser.photoUrl?.toString() ?: ""
)
```

### Logging Out:
```kotlin
Utils.logout(context)
// Or directly:
SharedPreferencesManager.clearLoginData()
FirebaseAuth.getInstance().signOut()
```

---

## File Structure

```
app/src/main/
├── java/com/example/blinkit/
│   ├── activity/
│   │   ├── LauncherActivity.kt (NEW)
│   │   ├── LoginActivity.kt (NEW)
│   │   ├── UsersMainActivity.kt (Modified)
│   │   └── ...
│   ├── fragment/
│   │   ├── ProfileFragment.kt (Modified - Added logout)
│   │   └── ...
│   ├── model/
│   │   └── User.kt (NEW)
│   ├── utils/
│   │   ├── SharedPreferencesManager.kt (NEW)
│   │   ├── Utils.kt (Modified - Added logout function)
│   │   └── ...
│   ├── BlinkitApplication.kt (NEW)
│   └── ...
├── res/
│   ├── layout/
│   │   ├── activity_launcher.xml (NEW)
│   │   ├── activity_login.xml (NEW)
│   │   └── ...
│   ├── drawable/
│   │   ├── button_background_gmail.xml (NEW)
│   │   ├── button_background_phone.xml (NEW)
│   │   └── ...
│   └── ...
└── AndroidManifest.xml (Modified)
```

---

## Security Considerations

1. **ID Token Usage:** Google ID tokens are exchanged with Firebase for secure authentication
2. **SharedPreferences:** Stores only non-sensitive data (no passwords stored)
3. **Firebase Rules:** Ensure Firebase Realtime Database rules are properly configured
4. **Token Expiration:** Firebase handles token refresh automatically
5. **HTTPS:** All communication with Firebase and Google is encrypted

---

## Testing the Implementation

1. **First Launch:** App should navigate to LoginActivity
2. **Gmail Login:** Click "Sign in with Google", complete Google Sign-In flow
3. **Data Persistence:** Close app and reopen - should show UsersMainActivity
4. **Logout:** Navigate to Profile Fragment, click Logout, confirm dialog
5. **After Logout:** App should navigate to LoginActivity on next launch

---

## Troubleshooting

### Issue: Google Sign-In not working
- **Solution:** Ensure `google-services.json` is properly configured
- Check that Web Client ID is set in `gso` configuration

### Issue: Users not staying logged in
- **Solution:** Verify BlinkitApplication is registered in AndroidManifest.xml
- Check SharedPreferences initialization

### Issue: Navigation loop between screens
- **Solution:** Ensure `finish()` is called after navigation
- Verify LauncherActivity logic is correct

---

## Future Enhancements

1. Add biometric authentication (fingerprint/face recognition)
2. Implement social login with other providers (Facebook, Apple)
3. Add session timeout for security
4. Implement encrypted SharedPreferences
5. Add user profile update functionality
6. Implement remember device feature

