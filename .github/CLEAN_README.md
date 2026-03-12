# Product Browser App (Kotlin Multiplatform)

A cross-platform mobile product catalog prototype built with Kotlin Compose Multiplatform for Android and iOS.

## Business Requirements
This app translates the following requirements into a functional mobile experience:
- **Product List:** View products with name, price, and thumbnail.
- **Product Details:** Detailed view including title, description, brand, price, and rating.
- **Search:** Keyword-based search integrated with the [DummyJSON API](https://dummyjson.com/docs/products).
- **Architecture:** Scalable and maintainable structure following Clean Architecture principles.

## Project Architecture
The project follows **Clean Architecture** with a clear separation of concerns:
- **Data Layer:** Handles API communication using **Ktor Client** and **kotlinx.serialization**.
- **Domain Layer:** Contains business logic, models, and Use Cases (e.g., `GetProductsUseCase`, `SearchProductsUseCase`).
- **Presentation Layer:** Shared UI components built with **Compose Multiplatform**, using **StateFlow** and **ViewModels** for state management.
- **Dependency Injection:** Powered by **Koin**.

## Tech Stack
- **Kotlin Multiplatform** & **Compose Multiplatform**
- **Ktor** (Networking)
- **Coil 3** (Image Loading)
- **Koin** (DI)
- **Navigation Compose** (Navigation)
- **Kotlinx Serialization** (JSON Parsing)

## How to Build and Run

### Android
1. Open the project in Android Studio.
2. Select the `composeApp` run configuration.
3. Click **Run**.

### iOS
1. Open the project in Android Studio on a macOS machine (or use Xcode for the `iosApp` directory).
2. Select the `iosSimulatorArm64` or a specific simulator target.
3. Click **Run**.

## Trade-offs and Assumptions
- **In-memory Caching:** The repository currently uses a simple in-memory cache for product details to avoid redundant API calls within the same session.
- **Manual Error Handling:** Basic error states are implemented; a production app would include more robust retry mechanisms and offline support (e.g., using SQLDelight).
- **UI Consistency:** Used Material 3 components for a consistent feel across platforms, though platform-specific adjustments can be added to the `iosMain` source set.
