# Complete File Structure & Code Overview

## 📂 Updated Project Structure

```
winee/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/blinkit/
│   │       │   ├── activity/
│   │       │   │   ├── LauncherActivity.kt ✨ NEW
│   │       │   │   ├── LoginActivity.kt ✨ NEW
│   │       │   │   ├── UsersMainActivity.kt (existing)
│   │       │   │   ├── AuthMainActivity.kt (existing)
│   │       │   │   └── OrderPlacedActivity.kt (existing)
│   │       │   │
│   │       │   ├── fragment/
│   │       │   │   ├── ProfileFragment.kt 🔄 MODIFIED
│   │       │   │   ├── HomeFragment.kt (existing)
│   │       │   │   ├── CategoryFragment.kt (existing)
│   │       │   │   ├── OrdersFragment.kt (existing)
│   │       │   │   ├── OrderDetailFragment.kt (existing)
│   │       │   │   └── SearchFragment.kt (existing)
│   │       │   │
│   │       │   ├── model/
│   │       │   │   └── User.kt ✨ NEW
│   │       │   │
│   │       │   ├── utils/
│   │       │   │   ├── SharedPreferencesManager.kt ✨ NEW
│   │       │   │   ├── Utils.kt 🔄 MODIFIED
│   │       │   │   ├── Constants.kt (existing)
│   │       │   │   ├── NotificationService.kt (existing)
│   │       │   │   ├── CartListener.kt (existing)
│   │       │   │   └── FilteringProducts.kt (existing)
│   │       │   │
│   │       │   ├── BlinkitApplication.kt ✨ NEW
│   │       │   ├── ... (other existing classes)
│   │       │   │
│   │       │   └── auth/
│   │       │       └── SignInFragment.kt (existing)
│   │       │
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_launcher.xml ✨ NEW
│   │       │   │   ├── activity_login.xml ✨ NEW
│   │       │   │   ├── activity_users.xml (existing)
│   │       │   │   ├── activity_main.xml (existing)
│   │       │   │   ├── fragment_profile.xml (existing)
│   │       │   │   └── ... (other existing layouts)
│   │       │   │
│   │       │   ├── drawable/
│   │       │   │   ├── button_background_gmail.xml ✨ NEW
│   │       │   │   ├── button_background_phone.xml ✨ NEW
│   │       │   │   ├── app_icon.xml (existing)
│   │       │   │   └── ... (other existing drawables)
│   │       │   │
│   │       │   └── values/
│   │       │       ├── colors.xml 🔄 MODIFIED (yellow → purple)
│   │       │       └── strings.xml (existing)
│   │       │
│   │       └── AndroidManifest.xml 🔄 MODIFIED
│   │
│   ├── build.gradle.kts 🔄 MODIFIED
│   └── google-services.json (existing - needed for Gmail auth)
│
├── build.gradle.kts (existing)
├── settings.gradle.kts (existing)
├── gradle.properties (existing)
│
├── LOGIN_IMPLEMENTATION_GUIDE.md ✨ NEW
├── QUICK_START_GUIDE.md ✨ NEW
├── USAGE_EXAMPLES.md ✨ NEW
├── IMPLEMENTATION_SUMMARY.md ✨ NEW
└── README.md (existing)

Legend:
✨ NEW - File created
🔄 MODIFIED - File updated
(existing) - No changes made
```

---

## 📄 File Descriptions

### Core Authentication Files

#### 1. LauncherActivity.kt
```kotlin
Location: app/src/main/java/com/example/blinkit/activity/LauncherActivity.kt
Purpose: Entry point - checks login status and routes accordingly
Key Functions:
  - onCreate()
  - navigateToMainActivity()
  - navigateToLoginActivity()
Size: ~25 lines
```

#### 2. LoginActivity.kt
```kotlin
Location: app/src/main/java/com/example/blinkit/activity/LoginActivity.kt
Purpose: Login screen with Gmail and Phone options
Key Functions:
  - configureGoogleSignIn()
  - setupClickListeners()
  - signInWithGoogle()
  - firebaseAuthWithGoogle()
  - navigateToMainActivity()
Size: ~125 lines
```

#### 3. SharedPreferencesManager.kt
```kotlin
Location: app/src/main/java/com/example/blinkit/utils/SharedPreferencesManager.kt
Purpose: Manages persistent login data storage
Key Functions:
  - initialize()
  - saveLoginData()
  - isLoggedIn()
  - getUserId(), getUserEmail(), getUserName(), etc.
  - clearLoginData()
  - getLoginData()
Size: ~80 lines
```

#### 4. BlinkitApplication.kt
```kotlin
Location: app/src/main/java/com/example/blinkit/BlinkitApplication.kt
Purpose: Custom Application class for app-wide initialization
Key Functions:
  - onCreate()
Size: ~10 lines
```

#### 5. User.kt
```kotlin
Location: app/src/main/java/com/example/blinkit/model/User.kt
Purpose: Data model for user information
Properties:
  - userId: String
  - email: String
  - name: String
  - phone: String
  - loginType: String
  - profilePicUrl: String
  - lastLoginTime: Long
Size: ~10 lines
```

### Layout Files

#### 1. activity_launcher.xml
```xml
Location: app/src/main/res/layout/activity_launcher.xml
Purpose: Splash screen while checking login status
Components:
  - ImageView (App icon)
  - TextView (App name)
Size: ~20 lines
```

#### 2. activity_login.xml
```xml
Location: app/src/main/res/layout/activity_login.xml
Purpose: Login screen with authentication options
Components:
  - ImageView (App logo)
  - TextViews (Welcome message)
  - Button (Gmail Login - Blue #4285F4)
  - Button (Phone Login - Purple #7c3aed)
  - Divider (OR separator)
  - TextView (Terms and conditions)
Size: ~80 lines
```

### Drawable Resources

#### 1. button_background_gmail.xml
```xml
Location: app/src/main/res/drawable/button_background_gmail.xml
Purpose: Blue button background for Gmail login
Color: #4285F4 (Google Blue)
Shape: Rounded rectangle (8dp radius)
```

#### 2. button_background_phone.xml
```xml
Location: app/src/main/res/drawable/button_background_phone.xml
Purpose: Purple button background for Phone login
Color: Uses @color/yellow (now purple #7c3aed)
Shape: Rounded rectangle (8dp radius)
```

### Modified Files

#### 1. AndroidManifest.xml
```xml
Changes:
- Added permissions:
  <uses-permission android:name="android.permission.INTERNET" />
  <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

- Set BlinkitApplication as application class:
  android:name=".BlinkitApplication"

- Added LauncherActivity as launcher:
  <intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LAUNCHER" />
  </intent-filter>

- Registered LoginActivity
- Registered BlinkitApplication
```

#### 2. ProfileFragment.kt
```kotlin
Changes:
- Updated imports to use LoginActivity and SharedPreferencesManager
- Modified onLogOut() function to:
  - Call SharedPreferencesManager.clearLoginData()
  - Navigate to LoginActivity instead of AuthMainActivity
```

#### 3. Utils.kt
```kotlin
Changes:
- Added logout() function:
  fun logout(context: Context) {
    FirebaseAuth.getInstance().signOut()
    SharedPreferencesManager.clearLoginData()
  }
```

#### 4. build.gradle.kts
```kotlin
Changes:
- Added dependency:
  implementation("com.google.android.gms:play-services-auth:20.7.0")
```

#### 5. colors.xml (both values and values-night)
```xml
Changes:
- Yellow color changed from #ffbe0b to #7c3aed (Purple)
  Affects: yellow, diyaFlame, diyaBorder, diya colors
```

---

## 🔗 File Dependencies

```
LauncherActivity.kt
├── depends on: SharedPreferencesManager.kt
├── depends on: UsersMainActivity.kt
└── depends on: LoginActivity.kt

LoginActivity.kt
├── depends on: SharedPreferencesManager.kt
├── depends on: Utils.kt
├── depends on: FirebaseAuth
├── depends on: GoogleSignInClient
└── depends on: UsersMainActivity.kt

SharedPreferencesManager.kt
├── depends on: Android Context
└── depends on: SharedPreferences

BlinkitApplication.kt
├── depends on: SharedPreferencesManager.kt
└── extends: Application

ProfileFragment.kt
├── depends on: SharedPreferencesManager.kt
├── depends on: LoginActivity.kt
└── depends on: Utils.kt

User.kt
└── No dependencies (data model)
```

---

## 📝 Code Statistics

| Category | Count | Lines |
|----------|-------|-------|
| New Kotlin Files | 4 | ~250 |
| New XML Layout Files | 2 | ~100 |
| New XML Drawable Files | 2 | ~15 |
| New Documentation Files | 4 | ~600 |
| Modified Files | 5 | +50 |
| **Total Files Changed** | **9** | **~1,015** |

---

## 🔑 Key Constants

### SharedPreferences
- **Preference Name:** `blinkit_login_prefs`
- **Keys:**
  - `is_logged_in` (Boolean)
  - `user_id` (String)
  - `user_email` (String)
  - `user_name` (String)
  - `user_phone` (String)
  - `login_type` (String)
  - `profile_pic_url` (String)

### Colors
- **Gmail Button:** #4285F4 (Google Blue)
- **Phone Button:** #7c3aed (Purple)
- **Primary Color:** @color/yellow (Purple #7c3aed)

### Intent Filters
- **LauncherActivity:** MAIN + LAUNCHER

---

## 🚀 Entry Points

### 1. App Launch
```
LauncherActivity.onCreate()
└─ Checks SharedPreferencesManager.isLoggedIn()
   ├─ If true → navigateToMainActivity() → UsersMainActivity
   └─ If false → navigateToLoginActivity() → LoginActivity
```

### 2. Gmail Login
```
LoginActivity.signInWithGoogle()
└─ GoogleSignInClient.signInIntent()
   └─ onActivityResult() → firebaseAuthWithGoogle()
      └─ FirebaseAuth.signInWithCredential()
         └─ SharedPreferencesManager.saveLoginData()
            └─ navigateToMainActivity() → UsersMainActivity
```

### 3. Phone Login
```
LoginActivity.setupClickListeners()
└─ btnPhoneLogin.setOnClickListener()
   └─ Intent to AuthMainActivity
```

### 4. Logout
```
ProfileFragment.onLogOut()
└─ AlertDialog confirmation
   └─ viewModel.logOutUser()
      └─ SharedPreferencesManager.clearLoginData()
         └─ FirebaseAuth.getInstance().signOut()
            └─ Intent to LoginActivity
```

---

## 📊 Data Flow

### Login Data Flow
```
User Input
    ↓
LoginActivity.firebaseAuthWithGoogle()
    ↓
FirebaseAuth.signInWithCredential()
    ↓
User object received from Firebase
    ↓
SharedPreferencesManager.saveLoginData()
    ↓
SharedPreferences Storage
├─ user_id = user.uid
├─ user_email = user.email
├─ user_name = user.displayName
├─ user_phone = user.phoneNumber
├─ login_type = "gmail"
└─ profile_pic_url = user.photoUrl
    ↓
Navigate to UsersMainActivity
```

### Logout Data Flow
```
User clicks Logout
    ↓
ProfileFragment.onLogOut()
    ↓
Confirmation Dialog
    ↓
viewModel.logOutUser() + SharedPreferencesManager.clearLoginData()
    ↓
SharedPreferences cleared
    ↓
FirebaseAuth.signOut()
    ↓
Navigate to LoginActivity
```

---

## ✅ Validation Checklist

- [x] All files created in correct locations
- [x] All file dependencies resolved
- [x] Manifest properly configured
- [x] Permissions added
- [x] BlinkitApplication registered
- [x] LauncherActivity set as launcher
- [x] Layout files properly formatted
- [x] Drawable resources created
- [x] Color changes applied
- [x] Documentation complete
- [ ] Project builds successfully
- [ ] Tests pass on device

---

## 🎓 Learning Resources

For developers maintaining this code:

1. **Firebase Authentication**
   - https://firebase.google.com/docs/auth

2. **Google Sign-In**
   - https://developers.google.com/identity/sign-in/android

3. **SharedPreferences**
   - https://developer.android.com/training/data-storage/shared-preferences

4. **Android Navigation**
   - https://developer.android.com/guide/navigation

---

**Generated:** February 24, 2026  
**Project:** Blinkit (Winee)  
**Version:** 1.0  
**Status:** Ready for Build & Test

---

