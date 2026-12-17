# 🏪 ShopVisit - Offline-First Field Agent App

> **Android application built with Kotlin, Jetpack Compose, Room Database, Koin Dependency Injection, and Clean Architecture (MVVM).**  
> Built for field agents logging shop visits throughout the day in environments with weak, intermittent, or absent network coverage.

---

## 🎯 Core Requirements & Stretch Goals Delivered

### 📱 Core Requirements
- **Two Core Screens**:
  1. **Today's Visits Screen**: Displays today's logged visits with real-time sync status badges (`Synced` 🟢, `Pending Sync` 🟠, `Sync Failed` 🔴), shop names, visit outcome chips, timestamps, notes, photo thumbnails, and manual retry options. Includes an interactive **Network Simulator Banner** at the top allowing instant toggling between **Online**, **Offline**, and **Flaky (50% failure rate)** modes.
  2. **Log Visit Form Screen**: Form with input validation for **Shop Name**, choice chips for **Visit Outcome** (*Sale Completed*, *Follow Up Needed*, *No Sale*, *Shop Closed*), multi-line **Notes**, and optional **Shop Front Photo**.
- **Offline-First Persistence**: Visits are saved locally to **Room Database** (`@Entity`, `@Dao`) immediately upon form submission. Data persists across app restarts and process kills.
- **Sync & Retry Engine**: Visits logged offline remain queued as `Pending Sync` or `Sync Failed`. When network connectivity is restored or when tapping **Sync Now**, pending entries automatically push to the remote server endpoint stub and update local state to `Synced`.

### 🌟 Stretch Goals Completed
- **📸 Shop Front Photo**: Field agents can capture a shop front photo using the phone camera (`TakePicture` contract) or choose one from the gallery (`PickVisualMedia`). Photos are stored locally in app storage and rendered on visit cards via Coil.
- **🧪 Unit Test Suite**: Comprehensive test suite covering offline logging, online sync, failure resilience, retry logic, and ViewModel UI states (**9 unit tests passing**).

---

## 🏗️ Architecture & Technical Stack

The app follows **Clean Architecture** combined with **MVVM**:

```
app/src/main/java/com/example/shopvisit/
├── domain/                         # Domain Layer (Pure Kotlin Business Logic)
│   ├── model/                      # ShopVisit, VisitOutcome, SyncStatus, SyncResult
│   ├── repository/                 # VisitRepository Interface
│   └── usecase/                    # LogVisitUseCase, GetTodaysVisitsUseCase, SyncVisitsUseCase, SetNetworkModeUseCase
├── data/                           # Data Layer (Room & Remote Data Sources)
│   ├── local/                      # Room Entity, DAO, RoomDatabase, LocalDataSource
│   │   ├── ShopVisitEntity.kt
│   │   ├── ShopVisitDao.kt
│   │   ├── ShopVisitDatabase.kt
│   │   └── RoomShopVisitLocalDataSource.kt
│   ├── remote/                     # NetworkMode & FakeVisitRemoteApi endpoint stub
│   └── repository/                 # VisitRepositoryImpl (Implements Domain Interface)
├── di/                             # Dependency Injection Layer (Koin)
│   └── AppModule.kt                # databaseModule, networkModule, repositoryModule, useCaseModule, viewModelModule
├── ui/                             # UI Layer (Jetpack Compose & ViewModels)
│   ├── components/                 # VisitCard, SyncStatusBadge, OutcomeChip, NetworkStatusBanner
│   ├── navigation/                 # AppNavigation graph (koinViewModel())
│   ├── screens/
│   │   ├── logvisit/             # LogVisitScreen & LogVisitViewModel
│   │   └── todaysvisits/         # TodaysVisitsScreen & TodaysVisitsViewModel
│   └── theme/                      # Material 3 Theme & Colors
├── utils/                          # DateTimeUtils, ImageStorageUtils
└── ShopVisitApplication.kt          # Koin Application initialization
```

---

## 💡 What I'd Do Next (Future Improvements)

1. **Android WorkManager Integration**:
   - Integrate `WorkManager` with `Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)` to handle background sync periodically in the background even when the app is completely closed or terminated.
2. **Image Downsampling & WebP Compression**:
   - Compress captured shop front photos before uploading over mobile networks to save bandwidth for field agents.
3. **Multi-Device Conflict Resolution**:
   - Implement conflict resolution strategies (e.g. server-timestamp vs client-timestamp merging or last-write-wins policy) for concurrent multi-device updates.
4. **Agent Authentication & Location Tagging**:
   - Add GPS coordinate tagging for shop locations and agent authentication using Credential Manager.

---

## 🚀 How to Run

### 1. Run Unit Tests (One Command)
```bash
./gradlew test
```
*Runs all 9 unit tests across Repositories, Use Cases, and ViewModels (100% passing).*

### 2. Build Debug APK (One Command)
```bash
./gradlew assembleDebug
```
The output APK will be generated at:  
`app/build/outputs/apk/debug/app-debug.apk`

### 3. Install & Launch on Connected Device / Emulator
```bash
./gradlew installDebug
```

Screen Recording: https://drive.google.com/file/d/12sos41K9nc-ly-NM_vorjvYlwHp019Hj/view?usp=sharing

Screen shots: 

<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/b8763985-ab00-4692-9876-92b0d7bc3ae6" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/2747c2b4-ff05-49e9-af3f-bbcce70ac0ac" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/e97df0d5-4b23-4e82-995d-0898cace5477" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/b2f3478f-a13d-4690-826e-9a1d6595c73a" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/51a64a0a-781b-49e5-a123-cb96dfcf1dee" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/86935c71-2561-4e88-8a69-0a89a020fddc" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/3aa923ca-0151-49e6-b3cc-e1f3e442e552" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/f34b45cf-81ba-4ad1-99c7-217d341bb87f" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/40de5edd-55e8-4501-8d1f-31e8b10f9344" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/af229442-c99a-42e6-b470-bef9438589ad" />
<img width="1080" height="2400" alt="image" src="https://github.com/user-attachments/assets/b5329a8d-d539-4f1b-b01b-9bc28d344f59" />














