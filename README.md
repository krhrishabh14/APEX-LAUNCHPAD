<div align="center">

<img src="web/icon.svg" width="96" alt="Apex Launchpad icon" />

# Apex Launchpad

An Android app that helps engineering students from tier 2, 3 and 4 colleges prepare for jobs at top companies.

**[Website](https://apex-launchpad-alpha.vercel.app)** · [Download](#download-for-android) · [Features](#features) · [Build it](#build-it) · [Contact](mailto:hrishabh@quadengineers.online)

</div>

## Download for Android

**[Download apex-launchpad.apk](https://github.com/krhrishabh14/APEX-LAUNCHPAD/releases/latest/download/apex-launchpad.apk)** (Android 7.0 or newer)

1. Open the link on your phone and download the file.
2. Tap the downloaded file. If Android asks, allow your browser to install apps.
3. Tap **Install**, then open **Apex Launchpad**.

This is a debug build for testing. It has no AI key inside, so the AI features show built-in sample guidance. For live AI answers, [build it](#build-it) with your own Gemini API key. Each build is signed with a new key, so to update you must uninstall the old app first, which also deletes the data saved in it.

## Features

- **Resume analyzer:** paste your project bullets to get a score and stronger rewrites
- **Mock interviews:** pick a target role, write an answer, then compare it with feedback and a model answer
- **Career counsellor:** ask about your resume, off-campus applications or system design
- **Skill roadmaps:** follow a path for your role, with projects that prove your skills
- **Outreach playbook:** templates for cold emails and referral requests, plus offer negotiation

## Status

In development, and not on Google Play yet. Feedback in the app is written by AI, so treat it as practice.

## Tech stack

- Kotlin with Jetpack Compose
- Room for on-device storage
- Gemini API for the AI features
- Gradle with the Kotlin DSL
- Android 7.0 (API 24) or newer

## Build it

You need a recent version of Android Studio with Android SDK 36.

1. Clone the repository:

   ```bash
   git clone https://github.com/krhrishabh14/APEX-LAUNCHPAD.git
   cd APEX-LAUNCHPAD
   ```

2. Create the debug signing key. The build looks for it in the project root, and it is not stored in Git:

   ```bash
   keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug"
   ```

3. Copy `.env.example` to `.env` and set `GEMINI_API_KEY` to your own [Gemini API key](https://aistudio.google.com/apikey). The AI features need it. The key is packed into the app you build, so don't share a build that contains a private key.
4. Open the folder in Android Studio, let Gradle sync, then run the `app` configuration.

The repository does not include the Gradle wrapper, so build from Android Studio or with your own Gradle install.

## Project layout

```text
APEX-LAUNCHPAD/
├── app/          Android app
├── web/          Landing page, deployed to Vercel
├── gradle/       Dependency versions
└── .env.example  Settings template
```

## About

Made by [Hrishabh Kumar](https://github.com/krhrishabh14) as part of [Quad Engineers](https://quadengineers.online).

© 2026 Quad Engineers. All rights reserved.
