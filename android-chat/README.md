# Cuddly Chat for Android

A native Kotlin + Jetpack Compose chat client scaffold with a Material 3 interface, Firestore real-time message stream, anonymous Firebase sign-in, and Firebase Cloud Messaging notification handling.

## Requirements

- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- A Firebase project (for online chat and push notifications)

## Open and build

1. Open the `android-chat/` folder in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on an Android 7.0+ device or emulator.

The app opens in local preview mode without Firebase. Messages typed in preview are kept in memory only.

## Connect Firebase

1. Create a project in the [Firebase console](https://console.firebase.google.com/).
2. Register an Android app with package name `com.arafat.cuddlychat`.
3. Download `google-services.json` into `app/`. Do not commit production credentials to a public repository.
4. Add the Google Services Gradle plugin to the root plugins block and apply it in `app/build.gradle.kts`:
   - Root: `id("com.google.gms.google-services") version "4.4.2" apply false`
   - App: `id("com.google.gms.google-services")`
5. Enable **Authentication → Anonymous** and **Cloud Firestore** in Firebase.
6. Add `android:name=".CuddlyChatApplication"` to the `<application>` element in the manifest.
7. Rebuild and install.

### Firestore layout

- `rooms/general/messages/{messageId}`: `senderId`, `senderName`, `text`, `createdAt`
- `users/{uid}`: `fcmToken`

Use authenticated-only Firestore rules and validate message length on the server. Example development rules (not suitable for production):

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /rooms/{roomId}/messages/{messageId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null
        && request.resource.data.senderId == request.auth.uid
        && request.resource.data.text is string
        && request.resource.data.text.size() > 0
        && request.resource.data.text.size() <= 4000;
    }
    match /users/{uid} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

## Push notifications

The Firebase Messaging service receives FCM notifications and displays Android notifications. The app stores each signed-in user's FCM token under `users/{uid}`.

**Sending push notifications requires trusted server-side code** (for example, a Firebase Cloud Function triggered when a new message is created). Never place Firebase service-account credentials in the Android app. Configure notification permission on Android 13+ and test on a physical device.

## Current scope

- One general room, real-time Firestore updates when Firebase is configured.
- Anonymous sign-in for development.
- Local preview mode when Firebase is not configured.
- FCM notification receiver and token registration hook.
- No production user directory, private conversations, media upload, end-to-end encryption, or server-side notification sender yet.
