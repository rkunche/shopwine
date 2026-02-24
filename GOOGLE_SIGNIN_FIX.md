# 🔧 Google Sign-In Configuration Fix

## Problem Analysis

The Google Sign-In is failing because of a **project mismatch**:

- **Current google-services.json**: Project ID = `blinkit-8f3bc`
- **Web Client ID in strings.xml**: Project ID = `winee-fd90b` (based on the web client ID)

These two Firebase projects don't match, causing authentication failures.

---

## Root Cause

Your `strings.xml` contains a web client ID from a different Firebase project than your `google-services.json`. This mismatch prevents Google Sign-In from working properly.

---

## Solution: Three Steps to Fix

### Step 1: Generate SHA-1 Fingerprint

You need to register your app's SHA-1 fingerprint with Firebase.

**In Android Studio:**
1. Open the "Gradle" panel on the right side
2. Navigate to: `app` → `Tasks` → `android` → `signingReport`
3. Double-click `signingReport` to run it
4. Look for the SHA1 value in the output (looks like: `AA:BB:CC:DD:...`)

**Or in Terminal:**
```bash
cd /Users/raju/Documents/windcart/winee
./gradlew signingReport
```

Keep this SHA-1 value handy - you'll need it in Step 2.

---

### Step 2: Update Firebase Console

**Choose ONE of these options:**

#### Option A: Use Existing Firebase Project (Recommended if already set up)

If you want to use your existing Firebase project `blinkit-8f3bc`:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project: **blinkit-8f3bc**
3. Go to: **Authentication** → **Sign-in method** → **Google**
4. Find the **Web Client ID** and copy it
5. In your project, update `app/src/main/res/values/strings.xml`:

```xml
<string name="default_web_client_id">YOUR_WEB_CLIENT_ID_HERE</string>
```

6. Register your app's SHA-1:
   - In Firebase Console: **Project Settings** → **Your Apps** → Select your Android app
   - Click **Add Fingerprint**
   - Paste the SHA-1 value from Step 1

#### Option B: Start Fresh with winee Project

If you want to migrate to the `winee-fd90b` project:

1. Download the `google-services.json` from Firebase Console for `winee-fd90b`
2. Replace: `app/google-services.json` with the new file
3. Keep the web client ID in `strings.xml` as is
4. Register your app's SHA-1 in the winee Firebase project

---

### Step 3: Sync & Build

After updating `strings.xml` or `google-services.json`:

1. In Android Studio: **File** → **Sync Now**
2. Wait for sync to complete
3. Clean build: **Build** → **Clean Project**
4. Rebuild: **Build** → **Rebuild Project**

---

## Verification Checklist

Before testing, verify:

- ✅ `strings.xml` has a valid `default_web_client_id`
- ✅ `google-services.json` exists in `app/` directory
- ✅ Your app's SHA-1 is registered in Firebase Console
- ✅ Google Sign-In is enabled in Firebase Authentication
- ✅ Project IDs match (google-services.json ↔ Web Client ID project)
- ✅ Build is synced and compiled successfully

---

## Testing Google Sign-In

After applying the fix:

1. Run the app: **Run** → **Run 'app'**
2. Tap the **"Sign in with Google"** button
3. Expected behavior:
   - Google account selector appears
   - After selection, Firebase authentication succeeds
   - User data is saved to SharedPreferences
   - App navigates to UserDetailsActivity (first login) or UsersMainActivity (returning user)

---

## Common Errors & Solutions

| Error | Solution |
|-------|----------|
| "Web Client ID not configured" | strings.xml is missing or has placeholder text |
| "12500" error code | SHA-1 fingerprint not registered in Firebase |
| "10" error code | Project ID mismatch between google-services.json and web client ID |
| "Sign in cancelled" | User closed the Google account selector |
| "Authentication failed" | Firebase project permissions issue |

---

## Additional Configuration Files

Make sure these are properly configured:

**1. AndroidManifest.xml** - Has these permissions:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

**2. build.gradle.kts (app level)** - Has these dependencies:
```kotlin
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.android.gms:play-services-auth:20.7.0")
implementation("com.google.firebase:firebase-bom:32.7.1")
```

**3. build.gradle.kts (project level)** - Has:
```kotlin
id("com.google.gms.google-services") version "4.4.0" apply false
```

---

## Quick Reference

- **Firebase Console**: https://console.firebase.google.com/
- **Android Developers Help**: https://developers.google.com/identity/sign-in/android
- **Firebase Auth Docs**: https://firebase.google.com/docs/auth/android/start

---

## Still Having Issues?

If Google Sign-In still doesn't work after these steps:

1. Check **Logcat** for error messages (View → Tool Windows → Logcat)
2. Look for error codes like "12500", "10", etc.
3. Verify Firebase project is correctly selected in Firebase Console
4. Ensure internet connection is available on test device
5. Try clearing app cache: Settings → Apps → Winee → Clear Cache

