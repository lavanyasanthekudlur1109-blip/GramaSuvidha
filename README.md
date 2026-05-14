# Grama-Suvidha Portal

Grama-Suvidha is a transparency-focused Android project tracker for village-level infrastructure work. It lets citizens view government-funded works, check completion progress, inspect budget and deadlines, submit simple feedback, report issues, and switch between English and Kannada.

## Features

- Project list with budget, expected completion date, progress, and status.
- Detailed project view with before/after visual panels.
- Offline viewing through cached mock API data stored in app preferences.
- Progress bars directly reflect the percentage field in the mock API.
- Citizen feedback with 1-5 star rating and report issue workflow.
- English/Kannada UI toggle.
- Local GenAI-style insight generator that summarizes each project and suggests citizen actions without requiring a network key.

## Mock API Structure

The app reads `app/src/main/assets/projects.json` on first launch and caches that JSON locally for offline access.

```json
{
  "projects": [
    {
      "id": "road-001",
      "titleEn": "Main Road Repair",
      "titleKn": "ಮುಖ್ಯ ರಸ್ತೆ ದುರಸ್ತಿ",
      "budget": 1250000,
      "completionDate": "2026-08-20",
      "statusEn": "Work in progress",
      "statusKn": "ಕೆಲಸ ಪ್ರಗತಿಯಲ್ಲಿದೆ",
      "progress": 58,
      "contractor": "Sri Lakshmi Infra Works",
      "updatesEn": ["Drainage work completed"],
      "updatesKn": ["ಚರಂಡಿ ಕೆಲಸ ಪೂರ್ಣಗೊಂಡಿದೆ"]
    }
  ]
}
```

## Open in Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on an emulator or Android device.

This workspace does not currently expose an Android SDK or Gradle command, so local command-line build verification may require installing Android Studio or setting `ANDROID_HOME`.
