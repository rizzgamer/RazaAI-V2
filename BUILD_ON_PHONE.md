# Build Raza AI V2 using only your Android phone

1. In Chrome, sign in to GitHub and create a new **public** repository named `RazaAI-V2`.
2. Extract `RazaAI_V2_Android_Project.zip` using your phone's Files app.
3. Open the new GitHub repository in Chrome. Use **Add file > Upload files** and upload the contents of the extracted project, including the hidden `.github` folder. If the mobile page hides hidden folders, use GitHub's web editor to create `.github/workflows/android-apk.yml` and paste the workflow from this file's project copy.
4. Commit the uploaded files to the `main` branch.
5. Open the repository's **Actions** tab, select **Build Raza AI APK**, tap **Run workflow**, then confirm.
6. Wait for the workflow to finish successfully. Open the completed run and download the `Raza-AI-V2-debug-apk` artifact.
7. Extract the downloaded artifact ZIP. Tap `app-debug.apk` to install it. Android may ask you to allow Chrome or Files to install apps from that source. Only allow this for the APK you built from your own repository.

Notes:
- The repository must contain `settings.gradle`, root `build.gradle`, `gradle.properties`, `app/`, and `.github/workflows/android-apk.yml` at its top level.
- This produces a debug APK for testing, not a Play Store release.
- Full AI chat remains optional and requires you to deploy your own secure backend. The local phone commands work without that backend.
- Do not publish API keys or passwords in the repository.
