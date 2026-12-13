# Raza AI v2 — Android voice + chat assistant

## What's new in v2
- Refreshed dark chat interface
- Voice input language selector: English and Urdu (device speech recognition support required)
- Text-to-speech replies with an on/off setting
- Local phone commands: launch installed apps, media volume, mute, brightness, camera, time, Wi-Fi settings and Bluetooth settings
- Optional real AI chat through a separate HTTPS backend
- Backend example keeps the provider API key off the phone

## Build the Android app
1. Install Android Studio.
2. Open this folder as an existing project.
3. Allow Gradle sync (JDK 17 recommended).
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Press Run.

## Enable full AI chat
The Android app is deliberately not shipped with an API key. Deploy the example in `backend/` to a trusted HTTPS server:
1. Install Node.js 18+ on your server.
2. In `backend/`, run `npm install`.
3. Set `AI_API_URL`, `AI_API_KEY`, and `AI_MODEL` as server environment variables.
4. Run `npm start`.
5. In the app, open Settings (⚙), paste your HTTPS endpoint ending in `/chat`, and save.

The backend example expects an OpenAI-compatible Chat Completions API. Adjust `server.js` if your provider uses a different API format. Never place your secret API key in the Android app or share it in chat.

## Phone permissions and Android limitations
- Microphone: requested the first time voice input is used.
- Brightness: Android may ask you to grant “Modify system settings”.
- Wi-Fi/Bluetooth: opens Android system settings; Android does not let ordinary apps silently toggle these on modern versions.
- This app does not provide hidden monitoring, bypass lock screens, or remotely control your device.
- Voice recognition availability and Urdu support depend on speech services installed on your phone.

## Current status
This is a source project, not a signed APK. Build it in Android Studio to create/install an APK. No AI backend is included or hosted automatically.
