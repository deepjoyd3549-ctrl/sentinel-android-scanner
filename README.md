# Sentinel – Android IoT Vulnerability Scanner

Native Android application built with **Java** and **XML** for local network reconnaissance and IoT vulnerability telemetry.

## Key Features
- **Local Network Port Scanning:** Scans devices on the local Wi-Fi network to identify open ports and potential IoT exposures.
- **Timestamped Report Export:** Built-in File I/O engine (`SAVE REPORT`) that exports scan findings as timestamped `.txt` reports to device storage.
- **Real-Time Cloud Sync:** Streams telemetry directly to **Firebase Realtime Database** for live monitoring.
- **Analytics Integration:** Feeds historical and real-time scan data into a **Python/Streamlit** web dashboard and **Power BI** reports.

## Tech Stack
- **Mobile:** Java, XML, Android SDK, Gradle (Kotlin DSL)
- **Backend & Telemetry:** Firebase Realtime Database
- **Companion Analytics:** Python, Pandas, Streamlit, Power BI
