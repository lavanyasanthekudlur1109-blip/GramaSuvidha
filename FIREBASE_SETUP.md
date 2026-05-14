# Firebase Setup

The project is Firebase-ready, but it needs your Firebase Android configuration file before it can connect to a real Firebase project.

## 1. Create / Open Firebase Project

Open the Firebase console and add an Android app with this package name:

```text
com.mindmatrix.gramasuvidha
```

## 2. Add Config File

Download `google-services.json` from Firebase and place it here:

```text
app/google-services.json
```

Do not rename it.

## 3. Sync Gradle

After the file is added, Android Studio will enable:

- Google Services Gradle plugin `4.4.4`
- Firebase Android BoM `34.7.0`
- Cloud Firestore
- Firebase Auth dependency

## 4. Firestore Collections Used

The app writes local data first, then tries to sync to Firestore when Firebase is available:

- `citizen_reports`
- `citizen_feedback`

## 5. Suggested Firestore Test Rules

For a classroom demo only, you can temporarily use open test rules. Replace them with secure rules before real use.

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

## Source

Firebase setup follows the official Android setup flow:

https://firebase.google.com/docs/android/setup
