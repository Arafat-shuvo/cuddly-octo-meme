# Cuddly Chat for Android

A native Kotlin + Jetpack Compose chat client with a Material 3 interface, Firestore real-time message stream, anonymous Firebase sign-in, and Firebase Cloud Messaging notifications.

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
6. The manifest already registers `.CuddlyChatApplication`.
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

## Deploy push notifications

The Android Firebase Messaging service receives notifications and registers each device token at `users/{uid}.fcmToken`. A Cloud Function sends a push to the other registered users whenever a message is added to a room.

1. Install the [Firebase CLI](https://firebase.google.com/docs/cli) and sign in.
2. In the Firebase console, enable the Blaze plan if required for Cloud Functions deployment, and create a Firestore database.
3. From this `android-chat/` directory, install the function dependencies:
   ```bash
   cd functions
   npm install
   cd ..
   ```
4. Deploy the function:
   ```bash
   firebase deploy --only functions --project YOUR_FIREBASE_PROJECT_ID
   ```

Never put service-account credentials in the Android app or commit them to this repository. The function uses the Firebase Admin SDK's managed runtime credentials.

## Current scope

- One general room, real-time Firestore updates when Firebase is configured.
- Anonymous sign-in for development.
- Local preview mode when Firebase is not configured.
- FCM device-token registration, Android notification receiver, and Firestore-triggered push sender.
- No production user directory, private conversations, media upload, or end-to-end encryption yet.
