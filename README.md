# MMInspect - Live Web Inspector Browser

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)]()
[![Author](https://img.shields.io/badge/Author-MotionMind2007-blue.svg)](https://github.com/MotionMind2007)

**MMInspect** is a powerful, lightweight **Live Web Inspector Browser** designed for Android. This utility app allows developers, testers, and tech enthusiasts to easily debug and inspect any web page right from their mobile devices by viewing live JavaScript Console Logs and nicely formatted HTML Source Code.

---

## Features

- **Full Dark Theme UI:** Sleek, custom dark mode interface designed for comfortable long-night debugging sessions.
- **Qwant Default Browser:** Independent European search engine integration for privacy-first, neutral browsing.
- **Live Console Log Tracking:** Automatically captures and streams all JavaScript console messages (`log`, `info`, `warn`, `error`) in real-time.
- **Dynamic URL Syncing:** Standard browser behavior where the URL address bar updates dynamically whenever you click any link inside the web page.
- **HTML Source Code Viewer:** Inspect the complete source code of any web page with beautiful `#98C379` green syntax-highlighted layout, automatic indentation, and wrap-handling.
- **Non-Blocking UI Loader:** Includes an interactive spinner when rendering massive HTML structures, ensuring the UI remains active and never freezes the screen.
- **Browser-Style Progress Bar:** High-performance horizontal progress bar below the URL bar to track real-time page loading status.
- **Advanced Navigation & UX:**
    - **Swipe-to-Refresh:** Pull down from the top to easily reload the active web page.
    - **Auto-Keyboard Hide:** Automatically dismisses the soft keyboard and clears input focus upon pressing "Go" or "Done".
    - **Smart Back Navigation:** Prevents accidental app closure by allowing users to navigate back through the browser's history one page at a time.

## Architecture & Tech Stack

- **Language:** Kotlin
- **UI Architecture:** XML Layouts with Google Material Design Components
- **Core Technology:** Android `WebView`, `WebChromeClient`, `WebViewClient`, and custom `JavascriptInterface` (Android Bridge)
- **Dependencies:** `SwipeRefreshLayout` for smooth pull-to-refresh animations

---

## Installation & Setup

To run this project locally on your machine, follow these simple steps:

1. **Clone the Repository:**
    ```bash
    git clone https://github.com/MotionMind2007/MMInspect.git
    ```

2. **Open in Android Studio**:
Launch Android Studio, select Open an Existing Project, and choose the cloned repository folder.

3. **Sync Gradle**:
Allow Android Studio to sync dependencies automatically (including the SwipeRefreshLayout component).

4. **Run the App**:
Connect your physical Android device or launch an Emulator, then press Run (Shift + F10).

## 🤝 Contributing (Open Source)
Contributions are what make the open-source community such an amazing place to learn, inspire, and create. Any contributions you make to MMInspect are greatly appreciated!

1. Fork the Project.

2. Create your Feature Branch (git checkout -b feature/AmazingFeature).

3. Commit your Changes (git commit -m 'Add some AmazingFeature').

4. Push to the Branch (git push origin feature/AmazingFeature).

5. Open a Pull Request (PR).

## License
Distributed under the MIT License. See the [LICENSE](LICENSE) file for more details.

## Author
- GitHub: **@MotionMind2007**
- Feel free to reach out for feedback, feature suggestions, or bug reports!