# Aaralink Rental Management

A Kotlin Multiplatform-ready codebase for the Aaralink rental management experience. The Android app is implemented with XML layouts/View-based UI and consumes a shared Clean Architecture core that can also back a future iOS client.

## Feature Highlights

- **Dashboard** – Summaries for active properties, tenants, maintenance tickets, applicants, and net cash flow.
- **Properties** – Create properties with units/sub-units, manage activation, and review assignments.
- **Tenants** – Map tenants to properties, toggle activity, and manage records.
- **Maintenance** – Submit requests with media references, progress status, and capture resolutions.
- **Applicants** – Track applicants through the rental workflow (draft → approval).
- **Accounting** – Record invoices and rent/expense transactions, with reporting by property and period.

## Architecture

### Modules

```text
shared/                  # Kotlin Multiplatform (KMP) core with domain, repository contract, and use cases
└── src/commonMain/...    # Pure Kotlin business logic shared across platforms
app/                     # Android app written with XML layouts and the Android View system
└── src/main/java/...     # Presentation (MVVM ViewModel) and Fragment-based UI consuming the shared core
```

### Layers

- **Domain & Use Cases (shared module)** – Framework-agnostic models, repository contract, and business actions exposed via suspend functions and flows.
- **Data (shared module)** – An in-memory repository implementing the contract. Swap with real persistence or network data sources without touching UI.
- **Presentation (app module)** – Android `ViewModel` orchestrating use cases and exposing state flows for the View layer.
- **UI (app module)** – XML layouts, RecyclerViews, and the Navigation component backed by Material 3 theming.

This separation keeps business logic portable for Kotlin Multiplatform adoption while retaining familiar MVVM ergonomics for Android.

## Getting Started

1. Open the project in Android Studio Koala (or newer) with the Kotlin Multiplatform plugin.
2. Sync Gradle files. The project targets **Android SDK 34**, **minSdk 24**, and Kotlin **1.9.24**.
3. Run `app` on an emulator or device. The shared module already compiles for Android and iOS targets; hook it into an iOS UI when ready.

## Next Steps

- Introduce persistent data sources (Room/SQLDelight, REST/gRPC clients) by implementing `AaralinkRepository` in the shared module.
- Wire authentication flows (username/password and OTP) in the app module using the shared use cases.
- Integrate media upload pipelines for maintenance attachments.
- Extend accounting to export Ontario-aligned tax summaries and integrate receipt scanning services.
