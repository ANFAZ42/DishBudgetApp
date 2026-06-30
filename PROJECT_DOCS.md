# DishBudget App Documentation

## Project Overview
**DishBudget** is a premium Android application designed to track daily meal expenses, manage weekly budgets, and provide visual analytics of spending habits. It features a modern "Gemini-style" UI with gradients, glassmorphism, and fluid animations.

---

## 🛠 Technologies & Libraries
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Modern declarative UI)
- **Architecture**: Repository Pattern with Kotlin Coroutines & Flow
- **Database**: Room Persistence Library (SQLite abstraction)
- **Navigation**: Navigation3 (experimental lightweight navigation)
- **Styling**: Material Design 3 (Material3)
- **Exports**:
    - **PDF**: Custom `PdfDocument` generation
    - **CSV**: Standard file writing for spreadsheet compatibility
- **Animations**: Compose Animation (AnimatedContent, animateColorAsState)

---

## 📁 File Structure & Responsibilities

### 1. Data Layer (`com.example.dishbudgetapp.data`)
- **`Entry.kt`**: The core data model. Defines a meal entry (Dish, Category, Qty, Rate, Date).
- **`Category.kt`**: Defines meal categories (Breakfast, Lunch, etc.). Includes an `isDefault` flag.
- **`Budget.kt`**: Defines weekly budget limits per category.
- **`Daos.kt`**: Data Access Objects. Contains all SQL queries for Room.
    - *Crucial*: `getEntriesForDateFlow` is ordered by ID ASC to maintain the "Added First" order.
- **`AppDatabase.kt`**: Room database configuration. Includes a callback to populate default categories in a specific order (Breakfast -> Lunch -> Dinner).
- **`DataRepository.kt`**: The single source of truth for data. Abstracts the DAOs from the UI.

### 2. UI Layer - Components (`com.example.dishbudgetapp.ui.components`)
- **`SharedComponents.kt`**: Contains reusable UI elements:
    - `GeminiBackground`: The signature linear gradient background.
    - `GlassCard`: A translucent, bordered card component.
    - `CustomDatePickerButton`: A themed button that opens the system DatePickerDialog.
    - `DateUtils`: Centralized date formatting logic (Format: `30 june 2026 tuesday`).
- **`DayDetailsDialog.kt`**: A reusable popup that shows the itemized breakdown of any specific day. Used in Weekly and Monthly views.

### 3. UI Layer - Screens (`com.example.dishbudgetapp.ui.*`)
- **`main/MainDashboard.kt`**: The entry point of the UI. Contains the `ModalNavigationDrawer` and the `AnimatedContent` logic for tab switching.
- **`daily/DailyTab.kt`**: The home screen. Displays daily totals, category groups, and allows entry management (Edit/Delete/Duplicate).
- **`add/AddEditEntryScreen.kt`**: The form for adding/editing meals.
    - *Feature*: Includes an `ExposedDropdownMenu` for auto-completing dish names based on history.
- **`weekly/WeeklyTab.kt`**: Shows a 7-day breakdown (Monday-Sunday) with clickable days.
- **`monthly/MonthlyTab.kt`**: Monthly summary, category breakdown, and a "Daily Activity" list.
- **`charts/ChartsTab.kt`**: Visual analytics using custom `Canvas` drawing (Donut chart and Bar chart).
- **`budget/BudgetsTab.kt`**: Weekly goal tracking with progress bars that change color (Green -> Amber -> Red) based on spend ratio.
- **`search/SearchTab.kt`**: Allows searching through all historical entries by dish name.

### 4. Core App Logic
- **`MainActivity.kt`**: Initializes the repository and sets up the Compose theme and navigation.
- **`Navigation.kt`**: Defines the navigation graph and keys.
- **`theme/Color.kt` & `theme/Theme.kt`**: Contains the "Gemini" color scheme and Material3 theme configuration.

---

## 💎 Key Features for Future Developers

### 1. Currency Formatting
All prices are displayed using the **Indian Rupee (₹)** symbol. Search the code for `₹` or `String.format("%.2f", ...)` to change currency logic.

### 2. Date Formatting
The app uses a custom format: `( 30 june 2026 tuesday )`. This is controlled entirely by `DateUtils.formatDisplayDate()` in `SharedComponents.kt`.

### 3. Entry Ordering
Entries are displayed in the order they were added (ID ASC). To change this to newest-first, modify `Daos.kt` to use `ORDER BY id DESC`.

### 4. The Gemini Aesthetic
The "Gemini" look is achieved via:
- `GeminiBackground` (Gradient)
- `GlassCard` (Translucency)
- Dark mode primary background: `#131314`
- Premium Logo: Located in `res/drawable/ic_logo.xml` and `res/drawable/ic_launcher_foreground.xml`.

---

## 🚀 How to Upgrade
1. **Adding a New Tab**: Add an entry to the `DashboardTab` enum in `MainDashboard.kt`, add the icon, and update the `when` block in the `AnimatedContent`.
2. **Database Changes**: If you modify `Entry.kt` or `Category.kt`, increment the `version` in `AppDatabase.kt`.
3. **Sharing the App**: Always run the Gradle task `:app:assembleDebug` to generate a fresh APK at `app/build/outputs/apk/debug/app-debug.apk`.

**Documentation generated for AI transition.**
