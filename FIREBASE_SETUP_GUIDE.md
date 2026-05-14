# 🔥 Firebase Setup Guide for Surya-Shakti

## Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click "Add project"
3. Name it: SuryaShakti
4. Enable Google Analytics → Continue

## Step 2: Add Android App to Firebase
1. In Firebase Console → click Android icon
2. Android package name: `com.suryashakti`
3. App nickname: Surya-Shakti
4. Click "Register app"
5. Download `google-services.json`
6. REPLACE the placeholder `app/google-services.json` with your downloaded file

## Step 3: Enable Authentication
1. Firebase Console → Authentication → Get started
2. Enable "Email/Password" provider
3. Enable "Google" provider
   - Set your project's support email
   - For Google Sign-In, copy the Web client ID from OAuth section

## Step 4: Create Firestore Database
1. Firebase Console → Firestore Database → Create database
2. Start in Production mode → Next
3. Choose nearest region (e.g., asia-south1 for India)
4. Set rules:
```
rules_version = '2';
service cloud.firestore.firebase.com {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

## Step 5: Enable FCM (Push Notifications)
1. Firebase Console → Cloud Messaging (already enabled by default)
2. No extra steps needed for basic notifications

## Step 6: Add SHA-1 Fingerprint (for Google Sign-In)
Run in terminal:
```
cd android
./gradlew signingReport
```
Copy the SHA-1 and add it in:
Firebase Console → Project Settings → Your App → Add fingerprint

## ✅ That's it! The app will work offline (Room DB) and sync to Firebase when connected.

## App Architecture:
```
Android App
    ↓
Room Database (Always — Offline Storage)
    ↓
Firebase (When connected — Cloud Sync + Auth)
```
