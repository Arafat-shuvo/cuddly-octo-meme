# Cuddly Octo Meme

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Status](https://img.shields.io/badge/Status-Development-orange)

A repository for software and machine-learning experiments. This repository currently includes **Cuddly Chat**, a native Android chat application built with Kotlin, Jetpack Compose, and Firebase.

> **Project note:** Cuddly Chat is an actively developed starter application. It demonstrates a native chat interface, a Firestore-backed public room, and a Firebase Cloud Messaging notification pipeline. It is not yet a production-ready private messenger.

---

## Contents

- [Project overview](#project-overview)
- [Cuddly Chat for Android](#cuddly-chat-for-android)
- [Features](#features)
- [Technology stack](#technology-stack)
- [Repository structure](#repository-structure)
- [Getting started](#getting-started)
- [Firebase configuration](#firebase-configuration)
- [How messaging works](#how-messaging-works)
- [Push notification flow](#push-notification-flow)
- [Security considerations](#security-considerations)
- [Current limitations](#current-limitations)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Project overview

Cuddly Chat is a lightweight Android messaging project designed as a foundation for a modern chat experience. The Android client uses declarative UI components and separates the presentation layer from the chat state and Firebase data operations.

The initial implementation focuses on a single general conversation room. It can run in a local preview mode without Firebase, making it possible to explore the interface before configuring a backend. When a Firebase project is connected, users can sign in anonymously and exchange messages through Cloud Firestore.

## Cuddly Chat for Android

The Android application lives in the `android-chat/` directory.

**Application details**

| Property | Value |
|---|---|
| App name | Cuddly Chat |
| Application ID | `com.arafat.cuddlychat` |
| Platform | Android |
| Language | Kotlin |
| UI toolkit | Jetpack Compose |
| Design system | Material 3 |
| Minimum Android version | Android 7.0 (API 24) |
| Compile SDK | 35 |
| Backend | Firebase Authentication and Cloud Firestore |
| Push notifications | Firebase Cloud Messaging |
| Server-side notification sender | Firebase Cloud Functions |

### Features

- **Chat interface:** Material 3 screen with a conversation header, message list, message bubbles, timestamps, and a message composer.
- **Local preview:** Send sample messages locally without a Firebase configuration. Preview messages are held in memory and disappear when the process is restarted.
- **Anonymous authentication:** Firebase Authentication can create a development user without a custom sign-up screen.
- **Live room updates:** Firestore snapshot listeners keep the general conversation synchronized across connected clients.
- **Device registration:** The app obtains an FCM registration token and stores it in the signed-in user's Firestore document.
- **Push notification receiver:** The Android messaging service handles incoming FCM messages and displays a system notification.
- **Server-side notification trigger:** A Cloud Function sends a notification to other registered users when a new room message is created.

### Technology stack

| Layer | Technology |
|---|---|
| Programming language | Kotlin |
| UI | Jetpack Compose |
| Components and styling | Material 3 |
| Android lifecycle | AndroidX Lifecycle |
| Authentication | Firebase Authentication |
| Realtime data | Cloud Firestore |
| Push delivery | Firebase Cloud Messaging |
| Notification UI | AndroidX Core NotificationCompat |
| Serverless backend | Firebase Cloud Functions |
| Server runtime | Node.js 20 |
| Admin access | Firebase Admin SDK |

## Repository structure

```text
.
├── README.md
└── android-chat/
    ├── app/
    │   ├── build.gradle.kts
    │   └── src/main/
    │       ├── AndroidManifest.xml
    │       └── java/com/arafat/cuddlychat/
    │           ├── MainActivity.kt
    │           ├── ChatViewModel.kt
    │           ├── AppContextHolder.kt
    │           └── ChatFirebaseMessagingService.kt
    ├── functions/
    │   ├── index.js
    │   └── package.json
    ├── build.gradle.kts
    ├── settings.gradle.kts
    ├── gradle.properties
    ├── firebase.json
    └── README.md
```

## Getting started

### Prerequisites

- Android Studio Ladybug or newer
- JDK 17
- Android SDK Platform 35
- An Android emulator or physical Android device
- Internet connection for Gradle dependency downloads

### Open the project

1. Clone this repository:
   ```bash
   git clone https://github.com/Arafat-shuvo/cuddly-octo-meme.git
   cd cuddly-octo-meme
   ```
2. In Android Studio, choose **Open** and select the `android-chat/` directory (not the repository root).
3. Allow Android Studio to synchronize the Gradle project and download dependencies.
4. Select the `app` run configuration.
5. Run the application on an emulator or connected Android device.

The application can display its local preview without Firebase. Online multi-device chat and push notifications require the Firebase setup described below.

## Firebase configuration

For the full setup, including the Google Services Gradle plugin, Firestore rules, and Cloud Functions deployment, see the dedicated [Android application guide](android-chat/README.md).

At a high level:

1. Create a Firebase project.
2. Register an Android app using package name `com.arafat.cuddlychat`.
3. Add the downloaded `google-services.json` to `android-chat/app/`.
4. Configure the Google Services Gradle plugin.
5. Enable Anonymous Authentication and Cloud Firestore.
6. Create the Firestore database and apply appropriate security rules.
7. Deploy the notification Cloud Function.
8. Install the app on two devices and test messages and notifications.

Do not commit `google-services.json`, service-account keys, private signing keys, or other secrets. The Android directory's `.gitignore` excludes the Firebase configuration file.

## How messaging works

The current app uses a single room:

```text
rooms/
└── general/
    └── messages/
        └── {messageId}
            ├── senderId
            ├── senderName
            ├── text
            └── createdAt

users/
└── {uid}
    └── fcmToken
```

The Android client signs in anonymously, subscribes to the general room's messages ordered by creation time, and writes new messages to that collection. The snapshot listener updates the message list when Firestore data changes.

## Push notification flow

1. The Android app obtains an FCM registration token.
2. The token is stored in the authenticated user's `users/{uid}` document.
3. A user sends a message to the general room.
4. Firestore creates a message document.
5. The `notifyRoomMembers` Cloud Function is triggered.
6. The function loads registered device tokens, excludes the sender, and sends a notification through Firebase Cloud Messaging.
7. Android receives the notification through `ChatFirebaseMessagingService` and displays it.

The sender function runs on Firebase infrastructure. Never embed Firebase Admin credentials in the Android application.

## Security considerations

This repository is a development starter, not a complete secure messaging product. Before a public release:

- Replace anonymous-only identity with an appropriate account and identity lifecycle.
- Restrict Firestore reads and writes to authorized room members.
- Validate message content, size, sender identity, and timestamps using trusted rules or server code.
- Add abuse prevention, rate limiting, blocking, reporting, and moderation.
- Protect user profile and device-token data.
- Review notification content for privacy before displaying message previews on a lock screen.
- Configure production signing, backups, monitoring, and release testing.
- Consider end-to-end encryption if private messaging is introduced.

## Current limitations

- Only one shared general room is implemented.
- No private one-to-one or group conversation management.
- No dedicated sign-up, login, password recovery, or profile editing screens.
- No image, video, audio, or file attachments.
- No read receipts, typing indicators, presence management, or message reactions.
- No end-to-end encryption.
- Local preview messages are not persisted.
- Firebase setup and deployment are required for live messaging and push delivery.

## Roadmap

Planned improvements, subject to prioritization:

- [ ] Add account registration, login, and profile management.
- [ ] Build a conversation inbox and user directory.
- [ ] Implement private one-to-one conversations.
- [ ] Add group conversations and membership management.
- [ ] Add message delivery and read states.
- [ ] Add typing indicators and online presence.
- [ ] Support image and file attachments.
- [ ] Add message search, reply, edit, and delete.
- [ ] Add push notification preferences and deep links to conversations.
- [ ] Improve accessibility, localization, and dark theme.
- [ ] Add automated unit, UI, and integration tests.
- [ ] Prepare a signed release build and deployment checklist.

## Contributing

Contributions, bug reports, and feature suggestions are welcome.

1. Fork the repository.
2. Create a focused feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Make your changes and test them locally.
4. Commit with a descriptive message:
   ```bash
   git commit -m "Add: describe your change"
   ```
5. Push your branch and open a Pull Request with a clear summary and testing notes.

Please avoid committing generated build outputs, local IDE configuration, Firebase secrets, or signing credentials.

## License

No license file is currently included. Unless a license is added to this repository, all rights remain with the copyright holder and reuse should not be assumed.

---

**Maintainer:** [Arafat-shuvo](https://github.com/Arafat-shuvo)

**Project:** [Cuddly Octo Meme](https://github.com/Arafat-shuvo/cuddly-octo-meme) · [Android application documentation](android-chat/README.md)
