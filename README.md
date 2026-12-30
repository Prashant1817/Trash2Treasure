# Trash2Treasure

An Android application built with Java and Firebase that encourages responsible waste disposal and recycling by classifying uploaded waste images and awarding reward points to users.

> **Prebuilt APK:** Download `app-debug.apk` from the [Releases](https://github.com/Prashant1817/Trash2Treasure/releases) page to try the app directly on Android.

---

## Features

- **User Authentication & Profile** (`LoginActivity`, `RegistrationActivity`, `ProfileActivity`, `UserSession`)
  - Email/password sign-up and sign-in backed by Firebase Authentication and Firebase Realtime Database.
  - Persistent local user session management.
- **Waste Upload & Classification** (`UploadWasteActivity`)
  - Capture a waste photo with the camera or pick one from the gallery.
  - Sends the image to a prediction backend (`/predict1`) to detect waste categories and returns a processed image with detected labels.
  - Uploads waste pickup requests and images to Firebase Storage & Realtime Database.
  - Preconfigured pickup locations (`NIE College`, `NIE Library`, `Infosys Campus`) plus custom address entry.
- **Reward Points System** (`WalletActivity`)
  - Tracks user submissions and calculates total rewards earned:

    | Waste Category | Points |
    | --- | --- |
    | Biodegradable | 5 |
    | Metal | 5 |
    | Cardboard | 3 |
    | Paper | 3 |
    | Glass | 2 |
    | Plastic | 1 |

- **Admin / Pickup Management** (`RtoHomeActivity`, `ComplaintsActivity`, `PendingOrderTransactionAdapter`)
  - View and manage **In Progress** and **Completed** waste pickup requests.
  - Optional email notification helper (`GMailSender`).
- **Home Dashboard & FAQ** (`HomeActivity`, `HomeOffersAdapter`, `FaqActivity`)
  - Banner image slider, navigation drawer, quick access to Upload Waste, Pickup History, Wallet, Profile, and FAQ.
- **On-device TensorFlow Lite Support**
  - Includes CameraX and TensorFlow Lite dependencies and a bundled `best_float32.tflite` model asset.

---

## Tech Stack

- **Language:** Java (Java 8 compatibility)
- **Platform:** Android (`minSdkVersion 33`, `targetSdkVersion 33`, `compileSdkVersion 33`)
- **Backend / Cloud:** Firebase Authentication, Firebase Realtime Database, Firebase Storage, Firebase Analytics
- **ML / Camera:** TensorFlow Lite (`2.8.0`), TensorFlow Lite Task Vision (`0.4.0`), CameraX (`1.3.0-alpha04`), Google ML Kit Vision Common
- **UI & Utilities:** AndroidX AppCompat, Material Components, ConstraintLayout, CircleImageView, `android-gif-drawable`, JavaMail (`android-mail`, `android-activation`)

---

## Project Structure

```text
Trash2Treasure/
├── app/
│   ├── libs/                          # Bundled JavaMail JARs
│   ├── src/main/
│   │   ├── assets/best_float32.tflite # Bundled TFLite model
│   │   ├── java/rule/breaker/         # Activities, adapters, Firebase DAO, mail & session helpers
│   │   │   └── rto/                   # Admin pickup management activities & adapter
│   │   ├── res/                       # Layouts, drawables, menus, values, XML configs
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── google-services.json.example   # Firebase config template
├── gradle/wrapper/
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
└── README.md
```

---

## Setup & Build

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Prashant1817/Trash2Treasure.git
   cd Trash2Treasure
   ```

2. **Configure Firebase:**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Register an Android app with package name `rule.breaker`.
   - Enable **Authentication (Email/Password)**, **Realtime Database**, and **Storage**.
   - Download `google-services.json` and place it at `app/google-services.json` (see `app/google-services.json.example` for the expected structure).

3. **Configure Email Credentials (Optional):**
   - If you use the email notification helper, replace the placeholder values (`YOUR_EMAIL@gmail.com`, `YOUR_APP_PASSWORD`, `RECIPIENT_EMAIL@gmail.com`) in `app/src/main/java/rule/breaker/rto/PendingOrderTransactionAdapter.java`.

4. **Configure Waste Classification Backend URL (Optional):**
   - Update the prediction endpoint URL in `UploadWasteActivity.java` if you host your own classification API.

5. **Open & Run in Android Studio:**
   - Open the project folder in Android Studio, allow Gradle sync to complete, and run on an Android 13 (API 33) or newer device/emulator.
