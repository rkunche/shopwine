# 🔍 Google Sign-In Troubleshooting & Debugging Guide

## Quick Diagnostics

When Google Sign-In fails on button click, follow these steps:

### 1. Check Logcat for Error Messages

- In Android Studio: **View** → **Tool Windows** → **Logcat**
- Run the app and click the "Sign in with Google" button
- Look for messages starting with `LoginActivity:`

### 2. Identify Your Error

Find the error code in the logs and match it below:

| Error | Cause | Solution |
|-------|-------|----------|
| `12500` | SHA-1 fingerprint not registered | Register your app's SHA-1 in Firebase Console |
| `10` | Project configuration mismatch | Verify Web Client ID matches Firebase project in google-services.json |
| `INVALID_CREDENTIAL` | Bad credentials | Check Web Client ID format and project match |
| `OPERATION_NOT_ALLOWED` | Google Sign-In disabled in Firebase | Enable it in Firebase → Authentication → Sign-in Methods → Google |
| `USER_DISABLED` | Account is disabled | Use a different Google account |
| `Sign in cancelled` | User closed dialog | Normal - user just didn't complete sign-in |

---

## Step-by-Step Firebase Configuration

### Step 1: Get Your App's SHA-1 Fingerprint

**Method A: Using Android Studio**
1. Open Android Studio
2. On the right sidebar, click **Gradle**
3. Navigate: `app` → `Tasks` → `android` → `signingReport`
4. Double-click `signingReport`
5. Look at the output - find the **SHA1** value
6. Copy it (format: `AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD`)

**Method B: Using Terminal**
```bash
cd /Users/raju/Documents/windcart/winee
./gradlew signingReport | grep "SHA1:"
```

### Step 2: Verify Your Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Find your project (likely `blinkit-8f3bc` based on google-services.json)
3. Go to **Project Settings** (gear icon, top-left)
4. Click on your Android app under "Your apps"
5. Check if SHA-1 fingerprint is listed:
   - If **NOT listed**: Click "Add Fingerprint" and paste the SHA-1 from Step 1
   - If **listed**: Your fingerprint is registered ✅

### Step 3: Get/Verify Web Client ID

1. In Firebase Console, go to: **Authentication** → **Sign-in method** → **Google**
2. Find the **Web Client ID** (long string ending with `.apps.googleusercontent.com`)
3. Verify it matches what's in your `app/src/main/res/values/strings.xml`:

```xml
<string name="default_web_client_id">YOUR_WEB_CLIENT_ID_FROM_FIREBASE</string>
```

### Step 4: Verify google-services.json Project

Open `app/google-services.json` and check:

```json
{
  "project_info": {
    "project_id": "YOUR_PROJECT_ID",  // Should match Firebase project
    ...
  }
}
```

The `project_id` in google-services.json should match your Firebase project.

### Step 5: Rebuild and Test

1. Make sure `strings.xml` and `google-services.json` are correct
2. In Android Studio: **File** → **Sync Now** (wait for sync to finish)
3. **Build** → **Clean Project**
4. **Build** → **Rebuild Project**
5. Run the app: **Run** → **Run 'app'** (on emulator or device)

---

## Common Configuration Mistakes

### ❌ Mistake 1: Web Client ID from Wrong Project

**Problem**: Your Web Client ID is from one Firebase project, but google-services.json is from another.

**Fix**: Either:
- Use the Web Client ID that matches your project in google-services.json, OR
- Download a new google-services.json from the project your Web Client ID belongs to

### ❌ Mistake 2: SHA-1 Not Registered

**Problem**: You added the Web Client ID but didn't register your app's SHA-1 fingerprint.

**Fix**:
1. Get your SHA-1 (see "Step 1" above)
2. In Firebase Console: **Project Settings** → Select your app → **Add Fingerprint**
3. Paste and save

### ❌ Mistake 3: Google Sign-In Not Enabled

**Problem**: You configured the ID but didn't enable Google Sign-In in Firebase.

**Fix**:
1. Firebase Console → **Authentication** → **Sign-in method**
2. Find **Google** 
3. If it shows a toggle - make sure it's **ON** (should be blue)
4. Save changes

### ❌ Mistake 4: Internet Not Enabled

**Problem**: Your test device/emulator has no internet connection.

**Fix**:
- If using emulator: Make sure it has network access configured
- If using physical device: Connect to WiFi or mobile data
- Check: Open a browser on device and visit google.com to confirm internet

---

## Testing the Complete Flow

Once configured, test like this:

1. **App starts** → LauncherActivity checks login status
2. **User not logged in** → Shows LoginActivity
3. **User clicks "Sign in with Google"** → Google account selector appears
4. **User selects account** → Might ask for permission
5. **After selection** → Firebase authenticates
6. **Success** → Shows UserDetailsActivity (first time) or UsersMainActivity (returning user)

---

## Reading Error Logs

After clicking the "Sign in with Google" button, check **Logcat**:

**Good flow** (looks like this):
```
D/LoginActivity: 📱 Configuring Google Sign-In with Web Client ID
D/LoginActivity: ✅ Google Sign-In configured successfully
D/LoginActivity: 📱 Starting Google Sign-In flow...
D/LoginActivity: ✅ Google Sign-In successful
D/LoginActivity: Account email: user@gmail.com
D/LoginActivity: 🔐 Authenticating with Firebase...
D/LoginActivity: ✅ Firebase authentication successful!
```

**Bad flow** (error example):
```
E/LoginActivity: ❌ Web Client ID not configured!
E/LoginActivity: Current value: 850955731499-6j20rkguc4ma10aeov12p31q2mcuean9.apps.googleusercontent.com
E/LoginActivity: Error code: 12500
```

---

## Still Having Issues?

### Try these debugging steps:

1. **Clear app cache**:
   - Settings → Apps → Winee → Storage → Clear Cache
   - Uninstall app, rebuild and reinstall

2. **Check internet connection**:
   - Open Chrome on your test device
   - Visit google.com to confirm internet works

3. **Try different Google account**:
   - Remove current Google account from device settings
   - Add a new Google account
   - Try signing in again

4. **Check Firebase Console**:
   - Visit [Firebase Console](https://console.firebase.google.com/)
   - Make sure Google Sign-In is enabled (blue toggle)
   - Verify your SHA-1 is registered

5. **Look for typos**:
   - Copy-paste Web Client ID from Firebase again to strings.xml
   - Make sure there are no extra spaces or characters

6. **Contact Firebase Support**:
   - If all above steps done, there might be a Firebase account issue
   - Create a new project and try again

---

## What Each Log Message Means

| Log Message | Meaning |
|-------------|---------|
| `📱 Configuring Google Sign-In` | App is setting up Google Sign-In |
| `✅ Google Sign-In configured successfully` | Configuration successful, button is now enabled |
| `❌ Web Client ID not configured` | strings.xml has missing/invalid Web Client ID |
| `📱 Starting Google Sign-In flow` | User clicked button, opening Google account selector |
| `✅ Google Sign-In successful` | User selected account, got credentials from Google |
| `🔐 Authenticating with Firebase` | Sending Google credentials to Firebase for auth |
| `✅ Firebase authentication successful` | Firebase verified credentials, user logged in |
| `❌ Google Sign-In failed with error code` | Google returned error (check error code) |
| `❌ Firebase authentication failed` | Firebase rejected the credentials |
| `💾 User data saved` | User info saved to SharedPreferences |

---

## Quick Reference Links

- **Firebase Console**: https://console.firebase.google.com/
- **Google Cloud Console**: https://console.cloud.google.com/
- **Android Developers - Sign In**: https://developers.google.com/identity/sign-in/android/start
- **Firebase Auth Docs**: https://firebase.google.com/docs/auth/android/start
- **Google Sign-In Error Codes**: https://developers.google.com/android/reference/com/google/android/gms/common/api/CommonStatusCodes

