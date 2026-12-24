# Cuddly Chat for Android

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Status](https://img.shields.io/badge/Status-Development-orange)

**Cuddly Chat** is a native Android messaging application built with Kotlin, Jetpack Compose, Material 3, and Firebase. The project provides a clean chat interface, a Firestore-backed general room, and a server-side push notification workflow using Firebase Cloud Messaging.

> **Development status:** This is an initial working scaffold, not a production-ready messenger. It currently supports one general room. Private chats, account screens, media sharing, and end-to-end encryption are not implemented.

---

## Table of contents

- [Highlights](#highlights)
- [Screens and user experience](#screens-and-user-experience)
- [Technology stack](#technology-stack)
- [Project structure](#project-structure)
- [Requirements](#requirements)
- [Run locally](#run-locally)
- [Configure Firebase](#configure-firebase)
- [Firestore data model](#firestore-data-model)
- [Firestore security rules](#firestore-security-rules)
- [Real-time messaging lifecycle](#real-time-messaging-lifecycle)
- [Configure push notifications](#configure-push-notifications)
- [Build and troubleshooting](#build-and-troubleshooting)
- [Privacy and security](#privacy-and-security)
- [Known limitations](#known-limitations)
- [Development roadmap](#development-roadmap)
- [Contributing](#contributing)

## Highlights

### Chat interface

- Native Android application written in Kotlin.
- Declarative interface built with Jetpack Compose.
- Material 3 color system and components.
- Conversation header and general-room status.
- Distinct incoming and outgoing message bubbles.
- Sender labels and message timestamps.
- Message composer with a send action.
- Scrollable conversation history.

### Local preview mode

The application can launch without a Firebase configuration. In preview mode, sample messages are displayed and newly typed messages are added to an in-memory list. This mode is useful for reviewing the interface, but messages are not saved to a server or retained after the app process is restarted.

### Firebase-backed chat

After Firebase is configured, the application:
- Signs in with Firebase Anonymous Authentication.
- Listens to the general room's Firestore message collection.
- Updates the conversation as new documents arrive.
- Writes messages with a sender ID, sender name, text, and server-compatible timestamp.

### Push notifications

- Retrieves the device's Firebase Cloud Messaging token.
- Registers the token in the user's Firestore document.
- Receives FCM messages through a dedicated Android service.
- Displays notifications using Android notification APIs.
- Uses a Cloud Function to notify other registered devices when a room message is created.

## Screens and user experience

The current implementation contains one main conversation screen.

| UI area | Purpose |
|---|---|
| Top app bar | Shows the Cuddly Chat identity and connection status |
| Conversation header | Identifies the general room |
| Message list | Displays incoming and outgoing messages |
| Message bubble | Shows message content, sender, and time |
| Composer | Allows the user to type and send a message |
| System notification | Displays incoming FCM notification content |

The interface is designed as a starting point. A full inbox, contact list, user profile, and conversation settings can be added in later iterations.

## Technology stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI framework | Jetpack Compose |
| Design system | Material 3 |
| Activity integration | AndroidX Activity Compose |
| State handling | Kotlin StateFlow |
| Lifecycle | AndroidX Lifecycle ViewModel |
| Authentication | Firebase Authentication |
| Realtime database | Cloud Firestore |
| Push notification delivery | Firebase Cloud Messaging |
| Android notification rendering | AndroidX Core |
| Serverless event handler | Firebase Cloud Functions |
| Server runtime | Node.js 20 |
| Server SDK | Firebase Admin SDK |

## Project structure

```text
android-chat/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           └── java/com/arafat/cuddlychat/
│               ├── MainActivity.kt
│               ├── ChatViewModel.kt
│               ├── AppContextHolder.kt
│               └── ChatFirebaseMessagingService.kt
├── functions/
│   ├── index.js
│   └── package.json
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── firebase.json
└── README.md
```

### Main source files

- **`MainActivity.kt`** — Android entry point, notification permission request, Compose application, chat layout, and message bubbles.
- **`ChatViewModel.kt`** — Chat state, Firebase initialization, anonymous authentication, Firestore message listener, and message sending.
- **`AppContextHolder.kt`** — Application context holder used by the Firebase initialization check.
- **`ChatFirebaseMessagingService.kt`** — FCM token callback and incoming push notification display.
- **`functions/index.js`** — Firestore-triggered notification sender using the Firebase Admin SDK.

## Requirements

- Android Studio Ladybug or newer.
- JDK 17.
- Android SDK Platform 35.
- An emulator or physical device running Android 7.0 (API 24) or newer.
- Internet access for dependency downloads and Firebase communication.
- A Firebase project for online chat and push notifications.

The Gradle project uses Android Gradle Plugin 8.7.3 and Kotlin 2.0.21. Use a compatible Gradle 8.9 installation through Android Studio's Gradle tooling.

## Run locally

### 1. Clone the repository

```bash
git clone https://github.com/Arafat-shuvo/cuddly-octo-meme.git
cd cuddly-octo-meme/android-chat
```

### 2. Open in Android Studio

Open the `android-chat/` directory as the Android Studio project. Allow Gradle sync to finish and install the required SDK components if prompted.

### 3. Run the application

Select the `app` run configuration, choose an emulator or connected device, and press **Run**.

Without Firebase configuration, the app should use its local preview mode. Online messages and remote notifications will not work until Firebase is configured.

## Configure Firebase

### 1. Create a Firebase project

Open the [Firebase Console](https://console.firebase.google.com/) and create a project.

### 2. Register the Android application

Register an Android app using this exact package name:

```text
com.arafat.cuddlychat
```

Download the generated `google-services.json` file and place it here:

```text
android-chat/app/google-services.json
```

Do not commit this file to a public repository. It is excluded by the Android project's `.gitignore`.

### 3. Add the Google Services Gradle plugin

In `android-chat/build.gradle.kts`, add the plugin to the existing plugins block:

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}
```

In `android-chat/app/build.gradle.kts`, apply it:

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}
```

Keep the existing dependencies and Android configuration in those files.

### 4. Enable Firebase services

In Firebase Console:

1. Open **Authentication → Sign-in method**.
2. Enable **Anonymous** authentication.
3. Create a **Cloud Firestore** database.
4. Choose the appropriate database region for your application.
5. Ensure Firebase Cloud Messaging is available for the project.

The manifest already declares `CuddlyChatApplication` as the application class. Rebuild the app after adding the Firebase configuration and Gradle plugin.

## Firestore data model

The current implementation uses the following collection layout:

```text
rooms/
└── general/
    └── messages/
        └── {messageId}/
            ├── senderId: string
            ├── senderName: string
            ├── text: string
            └── createdAt: timestamp

users/
└── {uid}/
    └── fcmToken: string
```

### Message fields

| Field | Type | Description |
|---|---|---|
| `senderId` | String | Firebase UID of the sender |
| `senderName` | String | Display name shown in the conversation |
| `text` | String | Message body |
| `createdAt` | Timestamp | Message creation time |

### User fields

| Field | Type | Description |
|---|---|---|
| `fcmToken` | String | Device token used for push notification delivery |

A user may have multiple devices in a future version. The current starter stores a single token field per user document, so a later multi-device implementation should use a token subcollection or another explicit device-registration model.

## Firestore security rules

The following rules are a basic development example for authenticated users. Review and adapt them before deployment. In particular, production rules should validate every field and prevent users from changing another user's identity.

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
        && request.resource.data.text.size() <= 4000
        && request.resource.data.senderName is string
        && request.resource.data.createdAt is timestamp;
    }

    match /users/{uid} {
      allow read, write: if request.auth != null
        && request.auth.uid == uid;
    }
  }
}
```

These rules permit any authenticated user to read the general room. That is appropriate only for a public development room. Private conversations require membership-aware authorization rules.

## Real-time messaging lifecycle

1. The app initializes Firebase if a valid Firebase configuration is present.
2. Firebase Authentication signs the user in anonymously when no current user exists.
3. The ViewModel subscribes to `rooms/general/messages`, ordered by `createdAt`.
4. Firestore snapshot updates are mapped into the app's chat message model.
5. The Compose UI observes the message state and redraws when it changes.
6. When the user sends a message, the client writes a new Firestore document.
7. Other connected clients receive the change through their snapshot listeners.

When Firebase is unavailable, the app falls back to local preview behavior.

## Configure push notifications

Push delivery needs both the Android receiver and a trusted server-side sender. The project includes both pieces.

### Android client

The `ChatFirebaseMessagingService`:
- Handles FCM token updates.
- Receives incoming notification messages.
- Creates the `chat_messages` notification channel on Android 8.0+.
- Displays a notification with the message title and body.
- Opens the main activity when the notification is tapped.

Android 13 and newer require notification permission. The app requests `POST_NOTIFICATIONS` at runtime.

### Cloud Function

The function in `functions/index.js` listens for new documents at:

```text
rooms/{roomId}/messages/{messageId}
```

It retrieves registered user tokens, excludes the message sender, and sends a notification through the Firebase Admin SDK.

### Deploy the function

Install the [Firebase CLI](https://firebase.google.com/docs/cli), authenticate, and select your Firebase project.

From the `android-chat/` directory:

```bash
cd functions
npm install
cd ..
firebase deploy --only functions --project YOUR_FIREBASE_PROJECT_ID
```

Cloud Functions deployment may require the Firebase project's billing plan and enabled services. Review current Firebase pricing and deployment requirements before enabling billing.

**Important:** Never add a service-account JSON file or Admin SDK credentials to the Android app. The Cloud Function uses its managed server-side identity.

## Build and troubleshooting

### Gradle sync fails

- Confirm JDK 17 is selected in Android Studio's Gradle JDK settings.
- Confirm Android SDK Platform 35 is installed.
- Check the network connection and allow Gradle to download dependencies.
- Use the Gradle version compatible with Android Gradle Plugin 8.7.3.

### App opens in preview mode

- Confirm `google-services.json` is in `app/`.
- Confirm the Google Services Gradle plugin is applied.
- Confirm the Firebase Android package name is exactly `com.arafat.cuddlychat`.
- Re-sync Gradle and rebuild the application.

### Messages do not appear across devices

- Confirm Anonymous Authentication is enabled.
- Confirm Firestore is created and the security rules allow the intended operation.
- Confirm both devices have internet access and are signed in.
- Inspect Android Logcat and Firebase Console for errors.

### Push notifications do not arrive

- Confirm the Cloud Function deployed successfully.
- Confirm the recipient has granted notification permission.
- Confirm the recipient's FCM token is present in Firestore.
- Confirm the sender and recipient are different users.
- Inspect Cloud Function logs and Firebase Messaging errors.
- Test on a real device as well as an emulator.

## Privacy and security

This starter is intended for development and learning. Before production use:

- Implement real account registration and account recovery.
- Add authorization for private rooms and conversations.
- Validate and sanitize user-generated content.
- Add abuse reporting, blocking, moderation, and rate limiting.
- Handle FCM token rotation and multiple devices per user.
- Avoid exposing sensitive message content in lock-screen notifications by default.
- Define retention and deletion policies for messages and accounts.
- Use secure release signing and protect signing credentials.
- Consider end-to-end encryption for private conversations.

Firebase Authentication and Firestore transport security do not automatically provide end-to-end encrypted messaging.

## Known limitations

- One general conversation room only.
- Anonymous authentication is used for development.
- No inbox, contact discovery, or private direct messages.
- No group creation or membership management.
- No attachments, image sharing, voice messages, or video calls.
- No typing indicator, read receipt, or presence system.
- No message editing, deletion, or reactions.
- No end-to-end encryption.
- Preview messages are in-memory only.
- A full Gradle build and end-to-end Firebase test must be performed in a configured development environment before release.

## Development roadmap

- [ ] Add registration, sign-in, and account recovery screens.
- [ ] Add user profile and avatar support.
- [ ] Build an inbox and contact discovery experience.
- [ ] Implement one-to-one private conversations.
- [ ] Implement group chats and member permissions.
- [ ] Add message delivery and read receipts.
- [ ] Add online presence and typing indicators.
- [ ] Add image and file attachments.
- [ ] Add message reply, edit, delete, and reactions.
- [ ] Add notification preferences and conversation deep links.
- [ ] Add dark theme and localization.
- [ ] Add automated unit, UI, and integration tests.
- [ ] Prepare a signed Android release build.

## Contributing

Contributions and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Keep changes focused and follow the existing Kotlin style.
4. Test the app and document any Firebase configuration changes.
5. Open a Pull Request with a summary, screenshots where useful, and testing notes.

Please do not commit generated build files, local machine configuration, Firebase secrets, service-account keys, or signing credentials.

## License

No license file is currently included. Until a license is added, the repository's code should not be assumed to be available for unrestricted reuse.

---

**Maintainer:** [Arafat-shuvo](https://github.com/Arafat-shuvo)

**Repository:** [cuddly-octo-meme](https://github.com/Arafat-shuvo/cuddly-octo-meme)
