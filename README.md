# Kotlin Calculator App

A basic Android Calculator app written in Kotlin using Android XML layouts. Includes a GitHub Actions workflow that automatically builds the debug APK on every push.

## Features
- Addition (`+`), subtraction (`−`), multiplication (`×`), division (`÷`)
- Percentage (`%`), decimal input (`.`), backspace (`⌫`), and all clear (`AC`)
- Chained calculations and division-by-zero error handling
- Adaptive dark-mode UI

## Build the APK with GitHub Actions
1. Create a new repository on GitHub.
2. Push the contents of this folder to the `main` (or `master`) branch:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Kotlin Calculator app"
   git branch -M main
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git push -u origin main
   ```
3. Open the **Actions** tab on GitHub.
4. Wait for the **Build Android APK** workflow to finish (you can also trigger it manually via **Run workflow**).
5. Download the `calculator-debug-apk` artifact and extract `app-debug.apk`.
6. Transfer it to your Android device and install it (enable *Install unknown apps* if prompted).
