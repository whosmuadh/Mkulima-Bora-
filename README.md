# Mkulima Bora 🌿
## Kenya's Digital Farming Hub — Android App

### Features
- 🏠 **Home Feed** — Weather, market prices, featured produce
- 👨‍🌾 **Community Feed** — Instagram-style posts, stories, likes, comments, selling
- 🤖 **Mkulima AI** — Claude-powered chat with live web search for farming advice
- 🔬 **Plant Doctor** — Camera-based plant disease scanner using Claude Vision
- 🛒 **Checkout** — M-Pesa & cash orders
- 👤 **Profile** — User account, order history, settings
- 🌙 **Dark Mode** — Persists across sessions

### Setup Instructions

#### 1. Open in Android Studio
Unzip → File → Open → select the `MkulimaBora` folder → wait for Gradle sync

#### 2. Add your Anthropic API Key
Open `app/build.gradle.kts` and replace:
```
buildConfigField("String", "ANTHROPIC_API_KEY", "\"YOUR_ANTHROPIC_API_KEY_HERE\"")
```
with your real key from https://console.anthropic.com

#### 3. Run
Connect your Android device or start an emulator (API 26+), press ▶️ Run

### Tech Stack
- Kotlin + Jetpack Compose
- Navigation Compose
- CameraX (plant scanner)
- DataStore Preferences (persistent login/settings)
- OkHttp + Gson (API calls)
- Coil (image loading)
- Claude API (claude-opus-4-5) with web search tool
- Material 3

### Minimum Requirements
- Android 8.0 (API 26) and above
- Internet connection required for AI features
