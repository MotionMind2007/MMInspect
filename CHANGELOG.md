# Changelog

All notable changes to this project will be documented in this file.

## [1.0.1] - 2026-07-17

### Added
- **Qwant Integration:** Set the privacy-focused, unbiased search engine Qwant as the default home browser.
- **Brand New App Logo:** Rolled out a fresh, modern icon reflecting the developer/inspector tools utility.
- **Full Dark Theme UI:** Implemented a system-wide sleek Dark Mode for comfortable long-night debugging sessions.
- **Improved Source Code Colors:** Customized the code syntax highlighting colors (such as the beautiful `#98C379` light green) for much better readability.
- **Non-Blocking UI Loading (Spinner):** Added an interactive progress spinner inside the source code panel. Now, when processing massive HTML source codes, the UI shows an active loading state instead of looking frozen or unresponsive.

### Fixed
- **Heavy Page Freezing:** Resolved the main-thread bottleneck where rendering large website source codes would freeze the app screen. Heavy string processing is now safely posted to the next UI frame using queue-delayed rendering.

---

*For older releases, see below:*

## [1.0.0] - Previous Release
- Initial MPV (Minimum Viable Product) release with basic WebView and raw Console tracking.