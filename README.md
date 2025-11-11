# Aaralink Android Application

A Kotlin-based Android application for small-scale landlords and property managers to manage rental properties, tenants, maintenance, applicants, and accounting workflows.

## Features

- **Authentication-ready structure** – UI scaffolding prepared for secure sign-in (username/password + OTP flows can be attached to existing navigation shell).
- **Dashboard** – Highlights active properties and tenants, open maintenance requests, pending applicants, and net income.
- **Properties** – Add properties with unit/sub-unit hierarchies, manage activation status, and review assignments.
- **Tenants** – Map tenants to properties, manage activation states, and handle record deletion.
- **Maintenance** – Submit requests with attachment references, update statuses through resolution, and track notes.
- **Applicants** – Intake applicant information and progress them through the rental workflow.
- **Accounting** – Capture invoices and rent/expense transactions, then generate Ontario-aligned income/expense summaries filtered by property and date range.

## Project Structure

```
app/
├── src/main/java/com/aaralink
│   ├── data/              # Data layer implementations (in-memory repository)
│   ├── domain/            # Clean Architecture domain models, repository contract, and use cases
│   ├── presentation/      # MVVM ViewModel orchestrating UI state from use cases
│   ├── navigation/        # Navigation host and destinations
│   ├── ui/screens/        # Compose screens for each feature area
│   └── ui/theme/          # Material 3 theme definitions
└── src/main/res/          # Android resources
```

The UI is implemented with Jetpack Compose and Navigation-Compose, while presentation follows MVVM backed by Clean Architecture layers. Domain models and use cases are framework-agnostic, an in-memory repository provides sample data storage, and the `AaralinkViewModel` composes state for the UI. Swap the repository implementation to integrate persistence or backend APIs.

## Getting Started

1. Open the project in Android Studio Giraffe or newer.
2. Sync Gradle files. The project targets **Android SDK 34** with **Kotlin 1.9.24** and Compose **1.6.7 (compiler extension 1.5.14)**.
3. Build and run the `app` configuration on an API 24+ emulator or device.

## Next Steps

- Integrate actual authentication services (email/phone OTP, credential store).
- Connect repositories to a database or backend APIs.
- Implement media upload handling for maintenance requests.
- Extend accounting to export PDF/CSV reports and integrate scanning services for invoice auto-fill.

