# TrustLens

**AI-powered real-time scam detection app**

TrustLens is a powerful, real-time security application designed to protect users from phishing attempts and scams. Leveraging advanced heuristics and AI, it intercepts and analyzes messages to calculate a "Trust Score", providing transparent and explainable threat assessments to keep users safe from malicious intents.

## Features
- **Real-Time Threat Detection:** Actively scans incoming messages for phishing, malicious links, and scam content.
- **Explainable AI Scoring:** Calculates a unique "Trust Score" using hybrid AI engines, turning complex heuristics into easy-to-understand explanations.
- **Robust Offline Support:** Features a comprehensive offline analysis engine via Room Database for persistent threat logging and message tracking without internet connectivity.
- **Premium User Interface:** Sports a stunning, modern dark-themed UX/UI complete with custom animations to increase user trust and engagement.
- **Dynamic Dashboards:** Intuitive visualization of threat history, current scanning status, and security statistics.

## Tech Stack
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM (Model-View-ViewModel)
- **Dependency Injection:** Hilt / Dagger
- **Local Persistence:** Room Database
- **Background Tasks:** Coroutines & Flows

## How to Run the Project
1. **Clone the project:**
   ```bash
   git clone https://github.com/YOUR_USERNAME/TrustLens.git
   ```
2. **Open in Android Studio:**
   - Launch Android Studio and select *Open an existing Project*.
   - Navigate to the cloned `TrustLens` directory.
3. **Build the Gradle files:**
   - Wait for Android Studio to sync the Gradle build files automatically.
4. **Run on an Emulator or Device:**
   - Select your preferred emulator or connected physical Android device.
   - Click the **Run** button (or press `Shift + F10`) to deploy the application.
