# Raza AI – Android starter app

A simple Android Studio project for a voice + chat phone assistant.

## Included commands
- `open WhatsApp` / `open YouTube` (matches installed launcher apps)
- `volume up`, `volume down`, `mute`
- `brightness high`, `brightness low` (requires the special Modify system settings permission)
- `camera`
- `what time is it`
- `Wi-Fi settings`, `Bluetooth settings`
- `help`

## Build
1. Install Android Studio on a computer.
2. Choose **Open** and select this `RazaAI_Android` folder.
3. Let Gradle sync. Use JDK 17 if prompted.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Press Run.

## Notes
- This is a local command-based starter, not yet a cloud generative-AI chatbot. It does not send your conversations anywhere.
- Android deliberately restricts some actions. Wi-Fi and Bluetooth changes open Android's own settings panels instead of silently changing system state.
- Brightness asks for the Android special permission when first used.
- Voice recognition may use the speech service configured on your phone and may require internet.
- Do not put private API keys directly in an Android app. A later AI-chat upgrade should use a secure backend.
