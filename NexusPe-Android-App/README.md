# PayPulse — Android Banking & UPI App (Kotlin + Jetpack Compose)

A PhonePe-inspired Android banking and UPI payments application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **MVVM** architecture.

> **Demo Mode Notice:** This project ships with `MockBankingRepository` (`BuildConfig.DEMO_MODE = true`) for safe local testing. Demo MPIN & UPI PIN are both `1234`. Real-world production deployment requires NPCI/PSP certification, RBI-compliant KYC, hardware-backed Android Keystore encryption, certificate pinning, and Play Integrity verification.

## Features Implemented
- **MPIN & Biometric Lock Gate** (`LockScreen`)
- **Home Dashboard** (`HomeScreen`): Primary bank card, Quick Transfers (Scan QR, To Mobile, To UPI ID, Self Transfer), Quick Pay Contacts, Recharge & Bill Pay grid, UPI AutoPay Mandates toggles, and Recent Activity
- **Scan & Pay** (`ScanPayScreen`): Animated QR viewfinder, torch toggle, and instant merchant QR simulation
- **UPI Payment Flow & Receipt** (`PayScreen`): Recipient & amount validation, bank account selector, UPI PIN verification modal, and Success/Failure receipt with UTR number
- **Bank Accounts & Balance Check** (`BalanceScreen`): PIN-gated balance reveal and primary account switching
- **Transaction History** (`HistoryScreen`): Search by name/UPI ID/UTR, filter chips (`All`, `Sent`, `Received`, `Bills`, `Failed`), and detail bottom sheet
- **Unit Tests**: `PaymentValidatorTest` & `BankingViewModelTest`

## Build & Run Commands (Local)
```bash
# 1. Run unit tests
./gradlew test

# 2. Build Debug APK (for local device/emulator testing)
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# 3. Build Release APK (requires signingConfig in app/build.gradle.kts)
./gradlew assembleRelease

# 4. Build Android App Bundle (AAB for Google Play Store)
./gradlew bundleRelease
```

## Prerequisites
- Android Studio Ladybug / Meerkat or newer
- JDK 17
- Android SDK Platform 35 (`compileSdk = 35`, `minSdk = 24`)
