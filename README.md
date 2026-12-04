<p align="center">
  <img src="docs/logo.jpg" alt="DUGTONG-BUHAY Logo" width="160" />
</p>

# DUGTONG-BUHAY

**Rare Blood Donor Matching and Emergency Response Network**

Group 14 · OOP 101 · Batangas State University, Alangilan Campus · AY 2026–2027

| Contents | |
| --- | --- |
| [Project description](#project-description) | [Technologies used](#technologies-used) |
| [Problem being addressed](#problem-being-addressed) | [Team members and roles](#team-members-and-roles) |
| [Project objectives](#project-objectives) | [OOP concepts demonstrated](#oop-concepts-demonstrated) |
| [Target users](#target-users) | [Running the program](#running-the-program) |
| [Main features](#main-features) | [Sample screenshots](#sample-screenshots) |
| [Project structure](#project-structure) | [Testing](#testing) |
| [Known limitations](#known-limitations) | [Future improvements](#future-improvements) |
| [Project contributors](#project-contributors) | |

## Project description

DUGTONG-BUHAY is an **Android app written in Java** for coordinating blood requests, donor responses and hospital stock searches. The public can find the nearest hospitals that can supply a blood type. Donors receive alerts on their page and accept or decline them, and hospital staff are notified of each reply. Administrators manage accounts and privacy requests.

The app has four main tabs (**Home**, **Find blood**, **Stock** and **Sign in**) and a separate screen for each role: donor, hospital staff and administrator.

Its object-oriented core is the `model`, `service`, `auth` and `exception` packages in [src/](src/). The Android project compiles these packages directly instead of copying them. A **console version** in [src/app/](src/app/) uses the same core. It runs the same workflows from the command line and is what the automated tests use, so the rules for compatibility, eligibility, matching, storage and passwords are tested once and identical in both. (An earlier Java Swing desktop interface was retired in favour of the Android app; it remains in the Git history.)

> This is a classroom simulation with simplified compatibility and eligibility rules. Hospitals and qualified healthcare professionals must confirm availability, donor eligibility and transfusion suitability. In an emergency, contact the hospital or emergency services directly.

## Problem being addressed

When a patient needs blood, especially a rare type such as O- or AB-, families and hospital staff often search through scattered sources: group chats, social media posts, phone calls to individual hospitals and personal contacts of known donors. This causes several problems:

- It is hard to know which nearby hospital can supply a blood type right now.
- Donors are contacted without checking whether they are compatible, eligible to donate again or willing to be contacted.
- Donor phone numbers are shared widely, often without the donor's consent.
- There is no reliable record of who was asked, who replied and whether the request was filled.

DUGTONG-BUHAY organizes this information as objects (donors, hospitals, requests, donations, staff and administrators) with rules that decide who can be matched and when contact details may be shared.

## Project objectives

### General objective

To develop an object-oriented Java application that helps hospitals find compatible, willing blood donors and helps the public find hospitals that can supply a blood type, while protecting donor privacy.

### Specific objectives

1. Organize donor, hospital, stock and request information in classes with validated, encapsulated data.
2. Match blood requests to donors using compatibility, consent, health status, donation waiting periods and distance.
3. Offer interchangeable ranking strategies (nearest first, most reliable first, balanced) through one interface.
4. Share a donor's contact details with a hospital only after the donor accepts a request.
5. Let donors answer requests directly and notify hospital staff of each acceptance or decline.
6. Protect accounts with hashed passwords, role-based sign-in and account deactivation.
7. Preserve records between sessions using CSV files with recovery after an interrupted save.
8. Deliver the system as an Android app that reuses the same tested object-oriented core as the console version.

## Target users

| User | Main actions |
| --- | --- |
| Public and patients' families | Search for the nearest hospitals that can supply a blood type and view last-reported stock |
| Donors | Register, manage consent and health status, record donations, and accept or decline hospital requests |
| Hospital staff | Update stock, post requests, rank and alert donors, receive donor replies, and mark requests fulfilled |
| Administrators | Create staff accounts, handle consent (privacy) requests, deactivate or restore accounts, and review the audit log |

## Main features

**Home, Find blood and Stock tabs (no sign-in)**
- Home screen with live totals (hospitals, ready donors, open requests) and quick actions.
- Hospital search: tap a blood type, set the units (1 to 10) and a starting location. Results show the nearest hospitals that can supply it, with OpenStreetMap map and directions links.
- Stock board: colour-coded status (OK, low, critical, out) for each blood type at each hospital.

**Sign in tab**
- Role picker (Donor, Hospital staff, Admin), sign-in, donor registration, and first-time password setup for sample accounts.

**Donor screen**
- Profile with blood type, eligibility today, next eligible date and reliability score.
- Switches for consent to receive alerts and for being fit to donate.
- **My alerts:** tap an alert to open an **Accept / Decline / Later** pop-up. The hospital receives the donor's name and mobile number only on Accept.
- Donation history with automatic next-eligible dates, profile editing, password change and deactivation.

**Hospital staff screen**
- **Donor replies:** each acceptance or decline with "NEW" markers and the accepting donor's contact number, a pop-up of new replies, and a phone notification when a donor answers. Tapping a reply removes it from the list (no pop-up). Once a request is fulfilled, its replies move to **Request history**.
- Post a blood request with a patient code (never a real name), urgency level and ranking strategy. Eligible donors are screened by compatibility, consent, health, waiting period and distance, ranked, and alerted.
- Record replies, mark requests fulfilled, update stock by tapping a blood type, and view the shortage forecast, inbox and request history.

**Admin screen**
- Summary of donors, consenting donors and open requests.
- Staff account creation and first-password setup, consent withdrawal on a donor's request, account deactivation and restoration, and the audit log.

**System**
- PBKDF2 password hashing, role-based sign-in, and self-deactivation that keeps at least one active administrator.
- CSV persistence with staged saves and recovery of a completed snapshot after an interruption.
- Specific exceptions for invalid input, duplicates, missing records, failed matches and storage errors.

## Technologies used

| Technology | Use |
| --- | --- |
| Java 17 | Language for the Android app, the shared core and the console version |
| Android SDK (Android 8.0 / API 26 and newer) | The app's interface, using Android framework widgets only (no AndroidX) |
| Android Studio and Gradle | Building and running the app (Android Gradle Plugin 8.7.3, Gradle 8.11.1, compile SDK 35) |
| Java standard library | Collections, `java.time`, `java.nio.file` for CSV storage, `javax.crypto` for password hashing. No third-party libraries |
| Git and GitHub | Version control, branches, pull requests and collaboration |
| VS Code with the Extension Pack for Java | Optional editor for the console version and the tests |
| Mermaid | UML class diagrams in [docs/UML-Diagram.md](docs/UML-Diagram.md) |
| OpenStreetMap | Map and road-direction links opened in the browser |

## Team members and roles

| Member | GitHub | Role | Recorded areas of contribution |
| --- | --- | --- | --- |
| Pasamba, Carl Kendy Vincent A. | [kendyow](https://github.com/kendyow) | Team leader and main programmer | Core Java application, shared classes and the earlier Swing interface |
| Faltado, Rosceth | [roscethf](https://github.com/roscethf) | UI/UX design | Menu design, screen flow, and status colors |
| Cadelino, John Andrei | [cadelinodrei](https://github.com/cadelinodrei) | Documentation | README, test cases, screenshots, and CSV tests |

All members are expected to explain their own work and the main application flow. The repository's commit history and pull requests record individual changes.

## OOP concepts demonstrated

| Concept | Where it is implemented | Purpose |
| --- | --- | --- |
| **Encapsulation** | Private fields with validated methods in [`User`](src/model/User.java), [`Donor`](src/model/Donor.java), [`Hospital`](src/model/Hospital.java) and [`BloodRequest`](src/model/BloodRequest.java). Read-only lists from [`Registry`](src/service/Registry.java). Android: [`AppCore`](android/app/src/main/java/com/group14/dugtongbuhay/AppCore.java) keeps the registry, storage and accounts in one place, and `Ui.Form` hides how form dialogs are built | Consent, stock, requests and accounts can only change through methods that check the rules |
| **Inheritance** | `Donor`, `HospitalStaff` and `Admin` extend the abstract `User`. `WholeBlood`, `Platelets` and `Plasma` extend `Donation`. All custom exceptions extend `DugtongBuhayException`. Android: `DonorActivity`, `StaffActivity` and `AdminActivity` extend the abstract [`RoleActivity`](android/app/src/main/java/com/group14/dugtongbuhay/RoleActivity.java), which extends Android's `Activity` | Shared fields and behaviour are written once and specialized per type |
| **Abstraction** | Abstract classes `User` and `Donation`, interfaces [`MatchStrategy`](src/service/MatchStrategy.java) and [`Notifiable`](src/model/Notifiable.java). Android: abstract `RoleActivity.render()` and the `AppCore.Work` / `Done` / `Failed` interfaces for background work | Code depends on what an object does, not how it does it |
| **Polymorphism** | Each donation type overrides `computeNextEligibleDate()`. `NearestFirst`, `MostReliableFirst` and `BalancedMatch` provide different rankings through `MatchStrategy.rank()`. `MatchingService` sends alerts to any `Notifiable` (donor or staff). Android: each role screen overrides `render()`, and `RoleActivity.refresh()` calls the right one | The same call behaves correctly for each object type |

These Java concepts from the course are also used throughout:

| Java concept | Examples |
| --- | --- |
| Variables, data types and operators | Units, distances and reliability scores (`int`, `double`, `boolean`), scoring formulas in `BalancedMatch` |
| Control structures | Menu loops and `switch` statements in [`ConsoleMenu`](src/app/ConsoleMenu.java), eligibility checks in `MatchingService.findEligibleDonors()` |
| Arrays and collections | `BloodType.values()` and `UrgencyLevel[]` arrays, `List`, `Map` and `EnumMap` for donors, stock and alerts |
| Methods and modularization | Packages for `model`, `service`, `auth`, `exception` and `app`. Android screens share helpers in `Ui` and `Notifier`, and the shared `service.DonorReplies` holds the donor reply steps |
| Classes, objects and constructors | Validating constructors such as `Donor(...)` and `BloodRequest(...)`, and `BloodRequest.restore(...)` for loading saved data |
| Exception handling | Custom checked exceptions in [src/exception/](src/exception/), `try`/`catch`/`finally` around saving and passwords, and user-facing error messages instead of crashes |

See the [UML class diagrams](docs/UML-Diagram.md) for the domain model, services, exceptions, authentication and the Android app, and the [Android code guide](docs/Android-Code-Guide.md) for a walkthrough of the app's classes.

## Running the program

### Android app (main version)

1. Install [Android Studio](https://developer.android.com/studio). On first launch, choose the **Standard** setup so it downloads the Android SDK.
2. Choose **File → Open** and select the **`android`** folder (not the repository root).
3. Wait for **Gradle Sync** to finish. The first sync downloads the Android build tools.
4. Start an emulator from **Device Manager**, or connect a phone with USB debugging on (Android 8.0 or newer).
5. Select the **app** configuration and press **Run ▶**.

If Sync fails with `Unsupported class file major version 69`, your Android Studio is running Gradle on Java 25. Open **Settings → Build, Execution, Deployment → Build Tools → Gradle**, set **Gradle JDK** to a Java 21 JDK (**Download JDK… → Version 21** if none is listed), then sync again. See [android/README.md](android/README.md) for more details, including building from VS Code's terminal.

### Console version

The console version runs the same workflows with numbered menus. Run these commands from the repository folder that contains this README, so the program uses the local `data/` folder.

**Windows PowerShell**

```powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d bin $sources
# Continue after compilation succeeds.
java -cp bin app.Main
```

**macOS or Linux**

```sh
find src -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin
java -cp bin app.Main
```

In VS Code, open [Main.java](src/app/Main.java) and select **Run** above `main`.

### Accounts and sample data

The first run creates sample records. Public search and the stock board work immediately. New donors choose a password when they register.

| Role | Sample IDs |
| --- | --- |
| Administrator | `A001` |
| Hospital staff | `S001`, `S002` |
| Donors | `D001` to `D008` |

Sample accounts start without a password. Passwords need at least 15 characters.

- **Android:** **Sign in → First-time setup → Set up an account**, then choose the matching role before signing in.
- **Console:** `java -cp bin app.Main --setup-account A001` (replace the ID as needed).

The phone keeps its records in the app's private storage, and the console version keeps its own in the local `data/` folder. The two do not share data. The `data/` folder contains personal records and password hashes and is excluded from Git.

## Sample screenshots

Screens from the Android app running on a Pixel 8 emulator with the sample data:

| Home (dashboard) | Find blood | Stock board | Sign in |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/android/home.png" alt="Home dashboard" width="200"> | <img src="screenshots/android/find-blood.png" alt="Find blood search" width="200"> | <img src="screenshots/android/stock.png" alt="Hospital stock board" width="200"> | <img src="screenshots/android/sign-in.png" alt="Sign in" width="200"> |
| Live totals and the main actions | Blood type, units and starting location | Colour-coded status per blood type | Role picker, registration and first-time setup |

Screenshots of the search results, donor alert pop-up, staff donor replies and admin screen will be added from the team's test run; see the checklist in [Testing Evidence, Part E](docs/Testing-Evidence.md#part-e-android-app). Use sample data only, never real names or phone numbers.

## Project structure

| Location | Responsibility |
| --- | --- |
| [android/](android/) | **Android Studio project (main version):** the `shared` module compiles the four shared packages below, and `app` holds the phone screens |
| [src/model/](src/model/) | Users, hospitals, donations, requests and domain rules (shared by all versions) |
| [src/service/](src/service/) | Registry, matching, searching, forecasting and CSV storage (shared) |
| [src/auth/](src/auth/) | Password hashing, sign-in, credentials and account status (shared) |
| [src/exception/](src/exception/) | Specific errors handled by the application (shared) |
| [src/app/](src/app/) | Console version: entry point, role menus and input handling (also used by the automated tests) |
| [tests/app/](tests/app/) | Runnable automated checks and a CSV test example |
| [docs/](docs/) | UML diagrams, testing evidence and the [Android code guide](docs/Android-Code-Guide.md) for the team's Q&A preparation |
| [screenshots/](screenshots/) | Android screenshots and historical test images |

For study, start with [User](src/model/User.java), [Donor](src/model/Donor.java) and [BloodRequest](src/model/BloodRequest.java). Then read [Registry](src/service/Registry.java) and [MatchingService](src/service/MatchingService.java). Follow a user action on Android from [MainActivity](android/app/src/main/java/com/group14/dugtongbuhay/MainActivity.java) through [RoleActivity](android/app/src/main/java/com/group14/dugtongbuhay/RoleActivity.java) into [StaffActivity](android/app/src/main/java/com/group14/dugtongbuhay/StaffActivity.java) and [DonorActivity](android/app/src/main/java/com/group14/dugtongbuhay/DonorActivity.java). Finally, study [AppCore](android/app/src/main/java/com/group14/dugtongbuhay/AppCore.java), [DataStore](src/service/DataStore.java) and [AccountAccess](src/auth/AccountAccess.java).

| Area | Classes to study together |
| --- | --- |
| Android screens | AppCore, MainActivity, RoleActivity, DonorActivity, StaffActivity, AdminActivity, RegisterActivity, Notifier, Ui |
| People and permissions | User, Donor, HospitalStaff, Admin, Notifiable |
| Donation rules | Donation, WholeBlood, Platelets, Plasma, BloodType |
| Requests and hospitals | BloodRequest, UrgencyLevel, Hospital |
| Places and distance | Location, GeoUtils, PlaceCatalog |
| Matching and searching | MatchingService, MatchStrategy, NearestFirst, MostReliableFirst, BalancedMatch, HospitalFinder, DonorReplies |
| Records and storage | Registry, DataStore, CsvUtil, SampleData, AuditLog |
| Forecasting | StockForecast |

The app saves these CSV files in its private storage on the phone (and the console version in `data/`):

| File | Stored information |
| --- | --- |
| `donors.csv`, `staff.csv`, `admins.csv` | User profiles |
| `accounts.csv` | Password hashes and account status |
| `hospitals.csv` | Hospitals and stock |
| `donations.csv` | Donation history |
| `requests.csv`, `alerted.csv` | Requests and pending donor invitations |
| `forecast.csv`, `audit.csv` | Forecast samples and activity records, including donor replies |
| `backups/` | Local repair backups |

A temporary `pending-save/` folder may appear while saving. Keep it, so startup can finish an interrupted save.

## Testing

Compile the application and test sources together, then run the checks from the project folder.

```powershell
$sources = @(Get-ChildItem src,tests -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d bin $sources
java -cp bin app.SystemTests
java -cp bin app.EmergencyRequestWorkflowTests
java -cp bin app.DonorReplyTests
```

On macOS or Linux, compile with `find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin`. In VS Code, include both `src` and `tests` in the Java source paths.

These checks test the shared rules the Android app uses, including `DonorReplyTests` for the donor Accept / Decline flow. On December 4, 2026, all 13 test classes passed (100/100 system checks, 9 emergency workflow checks and 25 donor reply checks), and all 20 console manual test cases passed. The Android app was built in Android Studio and run on a Pixel 8 emulator, and a crash found during that testing was fixed. See [Testing Evidence](docs/Testing-Evidence.md) for all test classes, manual test cases, the Android checks and the defects found.

## Known limitations

- Matching rules and donation waiting periods use classroom assumptions that need professional review.
- Distances are straight-line estimates. Map and direction links need internet access.
- Stock values reflect saved reports and may differ from actual hospital availability.
- Alerts are simulated inside the app. No SMS or push messages reach other phones: the donor's reply and the staff notification appear on the same device, so donors and staff take turns signing in on one phone.
- The app needs Android 8.0 or newer. Newer Android Studio versions need the Gradle JDK set to Java 21, as described above.
- Signing in takes a few seconds on a phone because of the strong password hashing.
- Alert messages are kept only while the app runs. Pending requests and donor replies are saved and rebuilt after a restart.
- The phone app and the console version keep separate records and do not synchronize. In the console version, staff record donor replies themselves.
- The forecast uses shared historical samples and an assumed holiday factor.
- The console version uses numbered menus and is meant for testing and demonstration.
- CSV records are plain text. Passwords are hashed, but access to the device or folder must still be controlled.
- Use one running application per data folder. Sudden power loss can still affect the latest changes.

## Future improvements

- A shared, secured online database so several phones (and other clients) use the same records.
- Real notifications (SMS or push) delivered to each donor's and hospital's own device.
- Road-route distances and travel times instead of straight-line estimates.
- Hospital-specific forecast data.
- An updated Android build (Gradle 9 and Android Gradle Plugin 9) that runs directly on Java 25.
- Automated Android interface tests.

These would need additional design, testing and coordination with hospitals and blood services.

## Project contributors

| Contributor | Contribution |
| --- | --- |
| Pasamba, Carl Kendy Vincent A. ([kendyow](https://github.com/kendyow)) | Core application, shared classes, the earlier Swing interface, integration and most commits |
| Faltado, Rosceth ([roscethf](https://github.com/roscethf)) | UI/UX design, screen flow and status colors |
| Cadelino, John Andrei ([cadelinodrei](https://github.com/cadelinodrei)) | Documentation, test cases, screenshots and CSV tests |

See the repository's **Insights → Contributors** page and the commit history for individual contributions.

### References and assistance

- Oracle Java SE documentation and Android developer documentation were used as references.
- Map and direction links use [OpenStreetMap](https://www.openstreetmap.org/).
- AI-assisted programming tools supported development, review and documentation. The Android version (the `android/` folder and the small Android-compatibility changes in `PasswordHasher` and `DataStore`) was developed with an AI assistant on the `feature/android-app` branch; those commits are labelled "Claude" in the history. The team is responsible for understanding, testing and explaining all submitted code, as the project guidelines require. Confirm the required attribution format with the instructor.
