# Aaralink Rental Management

A Kotlin Multiplatform-ready codebase for the Aaralink rental management experience. The shared Kotlin module exposes business logic, authentication flows, and dashboard data that power both the Android and iOS shells.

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
shared/                  # Kotlin Multiplatform (KMP) business logic, repositories, and DI definition (Koin)
common/                  # Shared UI abstractions (e.g., coroutine-enabled view model base class)
android/                 # Android UI module with navigation, fragments, and RecyclerView dashboards
ios/                     # SwiftUI screens that consume the shared KMP layer
```

### Layers

- **Domain & Use Cases (shared module)** – Platform-agnostic models, repositories, and coroutine-based flows for authentication, dashboard metrics, and session management.
- **Infrastructure (shared module)** – Mock repositories plus secure credential storage contracts with Android/iOS implementations.
- **Presentation (common/shared)** – KMP `DashboardViewModel` and `UserAuth` classes exposed via Koin for Android/iOS.
- **Android UI (android module)** – Fragment/navigation graph stack with Material components, RecyclerViews, and Koin-powered `ViewModel`s.
- **iOS UI (ios directory)** – SwiftUI views that resolve shared services through the same Koin graph, providing parity with Android flows.

This separation keeps business logic portable for Kotlin Multiplatform adoption while retaining familiar MVVM ergonomics for Android.

## Getting Started

1. Open the project in Android Studio Koala (or newer) with the Kotlin Multiplatform plugin.
2. Sync Gradle files. The project targets **Android SDK 34**, **minSdk 26**, and Kotlin **1.9.24**.
3. Run the `android` module on an emulator or device. The shared module already compiles for Android and iOS targets; the SwiftUI client in `ios/` demonstrates how to embed the shared services.

## Next Steps

- Introduce persistent data sources (Room/SQLDelight, REST/gRPC clients) by implementing `AaralinkRepository` in the shared module.
- Wire authentication flows (username/password and OTP) in the app module using the shared use cases.
- Integrate media upload pipelines for maintenance attachments.
- Extend accounting to export Ontario-aligned tax summaries and integrate receipt scanning services.
