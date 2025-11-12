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

### Running in Android Studio

1. Install Android Studio **Koala** (or newer) with the Kotlin Multiplatform Mobile plugin enabled.
2. From the welcome screen choose **Open**, then select this project directory.
3. When Android Studio prompts for a Gradle distribution, pick **Use Android Studio's Gradle JDK and distribution** so the IDE provisions Gradle 8.x automatically during the first sync.
4. After the Gradle sync finishes, select the `android` run configuration and press **Run**. The emulator/device build targets **compileSdk 34** with **minSdk 26**.
5. The Android app launches into the redesigned authentication flow; signing in (or registering) with any email routes you to the dashboard populated with high-fidelity mock content.

> ℹ️  The Kotlin Multiplatform `shared/` module compiles for Android and iOS. Sample SwiftUI screens under `ios/` demonstrate how to consume the shared Koin graph from Xcode.

## Next Steps

- Swap the mock repositories for live data sources (REST/gRPC, Room, or SQLDelight) by implementing the interfaces in the shared module.
- Connect the OTP and registration flows to backend endpoints when they become available.
- Layer in tenant- and property-specific features for the quick actions to navigate to dedicated screens.
- Extend the design system with adaptive typography and dark-mode palettes shared across Android and iOS shells.
