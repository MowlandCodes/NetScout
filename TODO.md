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
- [ ] Define Retrofit `NvdApiService` and NVD JSON DTO models
- [ ] Map open ports to service keywords
- [ ] Implement `CveRepository` with API Key support, request throttling/backoff, and Room caching
- [ ] Build `AuditFragment` UI (CVE vulnerability cards, CVSS badges, NVD links)
- [ ] Unit tests for `CveRepositoryTest` and DTO parsing

## Phase 5: Room Storage & Audit History Management (Full CRUD)
- [ ] Define Room entities (`ScanSession`, `HostResult`, `PortResult`, `CveFinding`, `AuditNote`)
- [ ] Create DAOs (`ScanSessionDao`, `AuditNoteDao`) and `AppDatabase`
- [ ] Connect ViewModels to auto-save scan sessions via `AuditRepository`
- [ ] Build `HistoryFragment` UI (session history list, detail view, remediation notes EditText CRUD, session deletion)
- [ ] Room in-memory unit tests (`AppDatabaseTest`)

## Phase 6: Local Authentication Gate & Security
- [ ] Implement `AuthManager` handling PIN storage and verification (`EncryptedSharedPreferences`)
- [ ] Build `AuthFragment` (`BiometricPrompt` + PIN fallback gate)
- [ ] Unit tests for `AuthManagerTest`
