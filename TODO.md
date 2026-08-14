# NetScout Development TODO & Roadmap

## Phase 0: Dependencies & Build Scaffolding
- [x] Add required libraries to `gradle/libs.versions.toml` (KSP, Navigation, Room, Retrofit, Coroutines, Security, Biometric)
- [x] Update `app/build.gradle.kts` with KSP and plugins
- [x] Verify build and test setup (`./gradlew assembleDebug`)

## Phase 1: Core Shell, Settings & First-Run Disclaimer
- [x] Register `NetScoutApplication.kt` and manifest permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`)
- [x] Implement `ConsentManager` and first-run Disclaimer Dialog
- [x] Implement `SettingsManager` for storing optional NVD API Key (`EncryptedSharedPreferences`)
- [x] Create `MainActivity` with `BottomNavigationView` and Navigation Graph linking Dashboard, PortScan, Audit, History, and Settings fragments
- [x] Unit tests for `ConsentManagerTest` and `SettingsManagerTest`

## Phase 2: Local Subnet Scanner (Host Discovery)
- [x] Implement `NetworkUtils` to calculate local IPv4 subnet address and range
- [x] Implement `SubnetScannerEngine` coroutine-based sweep with bounded concurrency (`Semaphore(20)`)
- [x] Implement `DashboardViewModel` with UI state management
- [x] Build `DashboardFragment` UI (subnet info, start scan button, progress bar, `HostAdapter` `RecyclerView`)
- [x] Unit tests for `NetworkUtilsTest` and `SubnetScannerEngineTest`

## Phase 3: Target Port Scanner (Device Detail)
- [x] Implement `PortScannerEngine` for parallel TCP probes on target ports (21, 22, 80, 443, 8080)
- [x] Implement `PortScanViewModel` accepting target host IP via SafeArgs
- [x] Build `PortScanFragment` UI (host card, port status badges, Audit CVE action buttons)
- [x] Unit tests for `PortScannerEngineTest`

## Phase 4: Automated CVE Auditor & NVD Rate Limiting
- [x] Define Retrofit `NvdApiService` and NVD JSON DTO models
- [x] Map open ports to service keywords
- [x] Implement `CveRepository` with API Key support, request throttling/backoff, and local caching
- [x] Build `AuditFragment` UI (CVE vulnerability cards, CVSS badges, NVD links)
- [x] Unit tests for `CveRepositoryTest`, `ServiceMapperTest`, and DTO parsing

## Phase 5: Room Storage & Audit History Management (Full CRUD)
- [x] Define Room entities (`ScanSession`, `HostResult`, `PortResult`, `CveFinding`, `AuditNote`)
- [x] Create DAOs (`ScanSessionDao`, `AuditNoteDao`) and `AppDatabase`
- [x] Connect ViewModels to auto-save scan sessions via `AuditRepository`
- [x] Build `HistoryFragment` UI (session history list, detail view, remediation notes EditText CRUD, session deletion)
- [x] Room unit tests (`AuditRepositoryTest`)

## Phase 6: Local Authentication Gate & Security
- [x] Implement `AuthManager` handling PIN storage and verification (`EncryptedSharedPreferences`)
- [x] Build `AuthFragment` (`BiometricPrompt` + PIN fallback gate)
- [x] Unit tests for `AuthManagerTest`
