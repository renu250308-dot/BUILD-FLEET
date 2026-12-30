# BuildFleet – Smart AI Vehicle Rental Marketplace

**Tagline:** *Heavy Equipment. Less Heavy Lifting.*

BuildFleet is an Android construction equipment rental marketplace connecting customers (contractors, builders, site engineers) with verified local vehicle owners across India (Sriperumbudur, Chennai, Bengaluru, Whitefield, Hoskote, Kanchipuram).

## Technology Stack

- **Kotlin** (2.2.10) + **Jetpack Compose** + **Material 3** (Compose BOM `2026.02.01`)
- **Architecture:** Clean MVVM with unidirectional `StateFlow` UI state
- **Dependency Injection:** Hilt (`2.61`) with KSP (`2.3.16`)
- **Navigation:** Navigation Compose (`2.10.2`)
- **Local Persistence:** Room Database (`2.8.5`) with offline-first seed data
- **Image Loading:** Coil 3 (`3.7.0`) + bundled photorealistic equipment drawables
- **Serialization:** Kotlinx Serialization (`1.13.0`)
- **Cloud-Ready Abstraction:** `RemoteDataSource` configured for Firebase Authentication, Cloud Firestore, and Firebase Storage
- **Testing:** JUnit 4, Kotlin Coroutines Test, Compose UI Testing

## Architecture & Folder Structure

```text
app/src/main/java/com/buildfleet/
├── data/
│   ├── model/         # Immutable @Serializable models, enums, Firestore collection constants
│   ├── local/         # Room entities, DAOs, BuildFleetDatabase, entity mappers
│   ├── remote/        # Firebase-ready RemoteDataSource + demo fallback adapter
│   └── repository/    # SeedData + Auth, Equipment, Booking, OwnerOperations, Notification repos
├── domain/
│   ├── model/         # Validators & PricingCalculator
│   └── usecase/       # FilterEquipmentUseCase, LocalAiRecommendationEngine, SmartPricing, DemandForecast
├── presentation/
│   ├── onboarding/    # Splash, Welcome, Role Selection
│   ├── authentication/# AuthViewModel, Login (Password & Demo OTP), Registration
│   ├── customer/      # CustomerHomeViewModel, CustomerHomeScreen
│   ├── equipment/     # EquipmentViewModel, ExploreEquipmentScreen, EquipmentDetailsScreen
│   ├── assistant/     # AssistantViewModel, AiAssistantScreen
│   ├── booking/       # BookingViewModel, 4-step BookingFlowScreen, CustomerBookingsScreen
│   ├── owner/         # OwnerDashboard, RentalRequests, WorkProgress, SmartPricing, DemandPrediction
│   ├── fleet/         # FleetViewModel, FleetManagementScreen, 3-step Add/Edit Vehicle
│   ├── earnings/      # EarningsViewModel, EarningsScreen
│   ├── notifications/ # NotificationViewModel, NotificationsScreen
│   └── profile/       # ProfileViewModel, ProfileScreen (with Workspace Switcher)
├── navigation/        # Routes & BuildFleetNavHost
├── components/        # Reusable Material 3 buttons, fields, cards, charts, bottom bars
├── theme/             # Industrial Construction Yellow (#F5B800) & Deep Charcoal (#20252B) theme
├── di/                # Hilt DatabaseModule & RemoteModule
├── BuildFleetApplication.kt
└── MainActivity.kt
```

## Features Implemented

### Customer Workspace
- **Onboarding & Auth:** Animated Splash, Hero Welcome screen, Role Selection, Login (Password + Demo OTP), Registration with inline validation.
- **Customer Home:** Location selector, search bar, AI Assistant banner, promo banner, 8 equipment categories, nearby & recommended vehicles, recent searches.
- **Explore Equipment:** Functional search, category chips, bottom-sheet filters (location, daily budget, distance, rental days, operator availability, available now), and 5 sorting options.
- **Equipment Details:** Multi-photo gallery, verified owner card, specs grid, availability badge, rental conditions, and customer reviews.
- **AI Equipment Assistant (Demo Mode):** Local deterministic recommendation engine matching project descriptions, budget, location, duration, and operator preference with value vs. top-rated comparisons.
- **4-Step Booking Flow:** Details -> Review Estimate (with GST & delivery breakdown) -> Simulated Demo Payment (UPI/Card/Net Banking) -> Confirmation saved in Room DB.
- **Customer Bookings:** Active, Completed, and Cancelled tabs with a 6-step simulated tracking timeline.

### Vehicle Owner Workspace
- **Owner Dashboard:** Monthly earnings hero card, KPI grid, current job progress banner, 6 quick actions, and revenue bar chart.
- **Fleet Management:** All / Available / On Rent / Maintenance tabs, inline status switcher, view/edit/delete with confirmation dialog.
- **3-Step Add/Edit Vehicle:** Basic Info -> Specs & Photo Slots (up to 5) -> Preview & Publish directly to Room DB.
- **Rental Requests:** New / Accepted / Declined tabs with conflict prevention against double-booking vehicles already on rent.
- **Work Progress Tracker:** Start work, log shift hours and operator notes, complete shift (releases vehicle back to Available), and progress history.
- **Earnings & Payouts:** Time filters (This Month, Last Month, Custom), completed vs. pending dues, bar chart, and rental ledger.
- **Smart Pricing (Demo Estimates):** Nearby market ranges, demand deltas, rationale, and one-tap suggested rate updates persisted to Room DB.
- **Demand Prediction (Simulated):** Location switcher, 7-day / 30-day trend line chart, popular category demand bars, and peak day insights.

### Shared Features
- **Notifications Center:** Unread badge counts, mark individual/all read, deep navigation to target screens.
- **Profile & Settings:** Edit profile dialog, saved locations manager, notification toggle, privacy/support dialogs, logout, and **Workspace Switching** preserving all bookings and fleet records.

## Demo Accounts

- **Demo Customer:** `Arjun Mehta` (`arjun.mehta@buildfleet.in` / `9840123456`)
- **Demo Owner:** `Sree Balaji Earthworks` (`ops@balajiearthworks.in` / `9841223344`)
- Available directly from the **Instant Demo Access** tiles on the Welcome screen and Login screen.

## Firestore Collection Structure (Cloud-Ready)

Defined in `FirestoreCollections`:
`users`, `equipment`, `owners`, `bookings`, `rental_requests`, `rental_progress`, `earnings`, `notifications`, `locations`, `reviews`.

## Firebase & External API Setup

The project runs out-of-the-box in **Demo Mode** backed by Room Database with zero external keys required. To enable live Firebase:

1. Create a Firebase project and register Android package `com.buildfleet`.
2. Download `google-services.json` into `app/`.
3. Add the Firebase BoM (`firebase-auth`, `firebase-firestore`, `firebase-storage`) and Google Services plugin to `gradle/libs.versions.toml` and `app/build.gradle.kts`.
4. Implement a `FirebaseRemoteDataSource : RemoteDataSource` and bind it in `di/AppModule.kt`.
5. For Google Maps SDK, add the Maps dependency and `com.google.android.geo.API_KEY` metadata in `AndroidManifest.xml`.
6. For live AI recommendations, plug a Retrofit service into `AssistantViewModel` replacing `LocalAiRecommendationEngine`.

## Build, Run & Test

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run unit tests
./gradlew :app:testDebugUnitTest

# Run instrumented Compose UI tests (device/emulator required)
./gradlew :app:connectedDebugAndroidTest
```

## Requirements & Setup Notes

- Minimum SDK: **35** (Android 15) | Compile/Target SDK: **37**
- Java compatibility: **11**
- All equipment imagery for core categories is bundled offline in `app/src/main/res/drawable/` so the app renders crisply without network access.
- `lorry`, `tractor`, and `road_roller` share fallback equipment photography due to offline asset limits; replace with dedicated high-res images or Firebase Storage URLs for production.

## Remaining Limitations (Demo Mode)

- Payment, OTP, GPS tracking, demand forecasts, and smart pricing run locally as labeled **Demo** simulations.
- Firebase Authentication, Cloud Firestore sync, and Firebase Storage image uploads require adding `google-services.json` and binding the live remote adapter.
- Live AI assistant API integration is prepared via `LocalAiRecommendationEngine` seam and awaiting backend API credentials.
