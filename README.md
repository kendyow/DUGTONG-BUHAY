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

DUGTONG-BUHAY is a Java application for coordinating blood requests, donor responses and hospital stock searches. It has three interfaces built on the same object-oriented core:

- a **desktop application** (Java Swing) with a map-based hospital search, a stock board and role dialogs,
- a **console application** with numbered menus, and
- an **Android phone application** with a home screen, hospital search, stock board, sign-in, and separate screens for donors, hospital staff and administrators.

All three use the same `model`, `service`, `auth` and `exception` packages in [src/](src/). The Android project compiles these packages directly instead of copying them, so the rules for compatibility, eligibility, matching, storage and passwords are identical everywhere.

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
8. Provide desktop, console and Android interfaces that reuse the same object-oriented core.

## Target users

| User | Main actions |
| --- | --- |
| Public and patients' families | Search for the nearest hospitals that can supply a blood type and view last-reported stock |
| Donors | Register, manage consent and health status, record donations, and accept or decline hospital requests |
| Hospital staff | Update stock, post requests, rank and alert donors, receive donor replies, and mark requests fulfilled |
| Administrators | Create staff accounts, handle consent (privacy) requests, deactivate or restore accounts, and review the audit log |

## Main features

**Public (no sign-in)**
- Hospital search by blood type, units needed and starting location, nearest first, with OpenStreetMap map and directions links.
- Hospital stock board with colour-coded status (OK, low, critical, out).

**Donors**
- Registration with Philippine mobile number validation and a password of at least 15 characters.
- Opt-in consent for alerts, a health status switch, and donation history with automatic next-eligible dates.
- Android: tappable alerts that open an **Accept / Decline / Later** pop-up. Contact details are shared only on Accept.

**Hospital staff**
- Stock updates (units received or used) and a shortage forecast.
- Blood requests with a patient code (never a real name) and an urgency level that sets the search radius and reply time.
- Donor screening by compatibility, consent, health status, waiting period and distance, with three ranking strategies.
- Simulated alerts to the top-ranked donors, reply recording, fulfilment and request history.
- Android: a **Donor replies** list with "NEW" markers, a pop-up of new replies, a phone notification when a donor answers, and tap-to-call for accepted donors.

**Administrators**
- Staff account creation and first-password setup.
- Withdrawal of a donor's consent on request, account deactivation and restoration, and an audit log of key actions.

**System**
- PBKDF2 password hashing, role-based sign-in, and self-deactivation that keeps at least one active administrator.
- CSV persistence with staged saves and recovery of a completed snapshot after an interruption.
- Specific exceptions for invalid input, duplicates, missing records, failed matches and storage errors.

## Technologies used

| Technology | Use |
| --- | --- |
| Java 17 (JDK 17 or newer) | Language for all three interfaces and the shared core |
| Java Swing | Desktop interface |
| Java standard library | Collections, `java.time`, `java.nio.file` for CSV storage, `javax.crypto` for password hashing. No third-party libraries |
| Android SDK (Android 8.0 / API 26 and newer) | Phone interface, using Android framework widgets only (no AndroidX) |
| Android Studio and Gradle | Building and running the Android app (Android Gradle Plugin 8.7.3, Gradle 8.11.1, compile SDK 35) |
| Git and GitHub | Version control, branches, pull requests and collaboration |
| VS Code with the Extension Pack for Java | Optional editor for the desktop and console versions |
| Mermaid | UML class diagrams in [docs/UML-Diagram.md](docs/UML-Diagram.md) |
| OpenStreetMap | Map and road-direction links opened in the browser |

## Team members and roles

| Member | GitHub | Role | Recorded areas of contribution |
| --- | --- | --- | --- |
| Pasamba, Carl Kendy Vincent A. | [kendyow](https://github.com/kendyow) | Team leader and main programmer | Core Java application and Swing integration |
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
| Methods and modularization | Packages for `model`, `service`, `auth`, `exception`, `gui` and `app`. Android helpers in `Ui`, `DonorReplies` and `Notifier` |
| Classes, objects and constructors | Validating constructors such as `Donor(...)` and `BloodRequest(...)`, and `BloodRequest.restore(...)` for loading saved data |
| Exception handling | Custom checked exceptions in [src/exception/](src/exception/), `try`/`catch`/`finally` around saving and passwords, and user-facing error messages instead of crashes |

See the [UML class diagrams](docs/UML-Diagram.md) for the domain model, services, exceptions, authentication and the Android app.

## Running the program

### Desktop application (Swing)

Open the repository folder that contains this README and [src/](src/). Run the commands from that folder so the application uses the correct local `data/` folder.

**Windows PowerShell**

```powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d bin $sources
# Continue after compilation succeeds.
java -cp bin app.GuiMain
```

**macOS or Linux**

```sh
find src -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin
java -cp bin app.GuiMain
```

For the console version, run `java -cp bin app.Main`. In VS Code, open [GuiMain.java](src/app/GuiMain.java) and select **Run** above `main`.

### Android application

1. In Android Studio, choose **File → Open** and select the **`android`** folder (not the repository root).
2. Wait for **Gradle Sync** to finish. The first sync downloads the Android build tools.
3. Start an emulator from **Device Manager**, or connect a phone with USB debugging on (Android 8.0 or newer).
4. Select the **app** configuration and press **Run ▶**.

If Sync fails with `Unsupported class file major version 69`, your Android Studio is running Gradle on Java 25. Open **Settings → Build, Execution, Deployment → Build Tools → Gradle**, set **Gradle JDK** to a Java 21 JDK (**Download JDK… → Version 21** if none is listed), then sync again. See [android/README.md](android/README.md) for more details.

### Accounts and sample data

The first run creates sample records. Public search and the stock board work immediately. New donors choose a password when they register.

| Role | Sample IDs |
| --- | --- |
| Administrator | `A001` |
| Hospital staff | `S001`, `S002` |
| Donors | `D001` to `D008` |

Sample accounts start without a password. Passwords need at least 15 characters.

- **Desktop:** `java -cp bin app.GuiMain --setup-account A001` (replace the ID as needed).
- **Android:** **Sign in → First-time setup → Set up an account**, then choose the matching role before signing in.

The desktop keeps its records in the local `data/` folder, and the phone keeps its own records in the app's private storage. The two do not share data. The `data/` folder contains personal records and password hashes and is excluded from Git.

## Sample screenshots

| Desktop: hospital search | Desktop: stock board | Android: home |
| --- | --- | --- |
| ![Map and hospital search](screenshots/hospital-search.png) | ![Hospital stock board](screenshots/hospital-stock.png) | ![Android home screen](screenshots/android/home.png) |

Additional Android screenshots (search results, donor alert pop-up, staff donor replies, admin screen) are listed in [Testing Evidence, Part E](docs/Testing-Evidence.md#part-e-android-app). Use sample or test data only, never real names or phone numbers. Historical test images are in [screenshots/tests/](screenshots/tests/).

## Project structure

| Location | Responsibility |
| --- | --- |
| [src/model/](src/model/) | Users, hospitals, donations, requests and domain rules (shared by all interfaces) |
| [src/service/](src/service/) | Registry, matching, searching, forecasting and CSV storage (shared) |
| [src/auth/](src/auth/) | Password hashing, sign-in, credentials and account status (shared) |
| [src/exception/](src/exception/) | Specific errors handled by the application (shared) |
| [src/app/](src/app/) | Desktop and console entry points, role menus and input handling |
| [src/gui/](src/gui/) | Swing windows, forms, dashboard, map and tables |
| [tests/app/](tests/app/) | Runnable automated checks and a CSV test example |
| [android/](android/) | Android Studio project: the `shared` module compiles the four shared packages, and `app` holds the phone screens |
| [docs/](docs/) | UML diagrams and testing evidence |
| [screenshots/](screenshots/) | Desktop and Android screenshots and historical test images |

For study, start with [User](src/model/User.java), [Donor](src/model/Donor.java) and [BloodRequest](src/model/BloodRequest.java). Then read [Registry](src/service/Registry.java) and [MatchingService](src/service/MatchingService.java). Follow a user action from [MainWindow](src/gui/MainWindow.java) through [RoleDialogs](src/gui/RoleDialogs.java) into [ConsoleMenu](src/app/ConsoleMenu.java), or on Android from [MainActivity](android/app/src/main/java/com/group14/dugtongbuhay/MainActivity.java) into [StaffActivity](android/app/src/main/java/com/group14/dugtongbuhay/StaffActivity.java) and [DonorActivity](android/app/src/main/java/com/group14/dugtongbuhay/DonorActivity.java). Finally, study [DataStore](src/service/DataStore.java) and [AccountAccess](src/auth/AccountAccess.java).

| Area | Classes to study together |
| --- | --- |
| People and permissions | User, Donor, HospitalStaff, Admin, Notifiable |
| Donation rules | Donation, WholeBlood, Platelets, Plasma, BloodType |
| Requests and hospitals | BloodRequest, UrgencyLevel, Hospital |
| Places and distance | Location, GeoUtils, PlaceCatalog |
| Matching and searching | MatchingService, MatchStrategy, NearestFirst, MostReliableFirst, BalancedMatch, HospitalFinder |
| Records and storage | Registry, DataStore, CsvUtil, SampleData, AuditLog |
| Forecasting | StockForecast |
| Android screens | AppCore, MainActivity, RoleActivity, DonorActivity, StaffActivity, AdminActivity, RegisterActivity, DonorReplies, Notifier, Ui |

| Files inside `data/` | Stored information |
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
```

On macOS or Linux, compile with `find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin`. In VS Code, include both `src` and `tests` in the Java source paths.

On December 4, 2026, after the shared code was adapted for Android, all 14 test classes passed again, including 100 system checks and 9 emergency workflow checks. The Android app was built in Android Studio and run on a Pixel 8 emulator. A crash found during that testing was fixed. See [Testing Evidence](docs/Testing-Evidence.md) for all test classes, manual test cases, the Android checks and the defects found.

## Known limitations

- Matching rules and donation waiting periods use classroom assumptions that need professional review.
- Distances are straight-line estimates. Map and direction links need internet access.
- Stock values reflect saved reports and may differ from actual hospital availability.
- Alerts are simulated inside the app. No SMS or push messages reach other phones. On Android, the donor's reply and the staff notification appear on the same device.
- On the desktop, staff still record donor replies themselves. Inbox messages are kept only while the program runs. Android rebuilds donor replies from the saved audit log.
- The desktop and Android apps keep separate records and do not synchronize.
- The Android app needs Android 8.0 or newer. Newer Android Studio versions need the Gradle JDK set to Java 21, as described above.
- Signing in takes a few seconds on a phone because of the strong password hashing.
- The forecast uses shared historical samples and an assumed holiday factor.
- Desktop role workflows use numbered dialogs.
- CSV records are plain text. Passwords are hashed, but access to the device or folder must still be controlled.
- Use one running application per data folder. Sudden power loss can still affect the latest changes.

## Future improvements

- A shared, secured online database so the desktop and phone apps use the same records.
- Real notifications (SMS or push) delivered to each donor's and hospital's own device.
- Road-route distances and travel times instead of straight-line estimates.
- Hospital-specific forecast data.
- An updated Android build (Gradle 9 and Android Gradle Plugin 9) that runs directly on Java 25.
- Automated Android interface tests.

These would need additional design, testing and coordination with hospitals and blood services.

## Project contributors

| Contributor | Contribution |
| --- | --- |
| Pasamba, Carl Kendy Vincent A. ([kendyow](https://github.com/kendyow)) | Core application, Swing interface, integration and most commits |
| Faltado, Rosceth ([roscethf](https://github.com/roscethf)) | UI/UX design, screen flow and status colors |
| Cadelino, John Andrei ([cadelinodrei](https://github.com/cadelinodrei)) | Documentation, test cases, screenshots and CSV tests |

See the repository's **Insights → Contributors** page and the commit history for individual contributions.

### References and assistance

- Oracle Java SE documentation and Android developer documentation were used as references.
- Map and direction links use [OpenStreetMap](https://www.openstreetmap.org/).
- AI-assisted programming tools supported development, review and documentation. The Android version (the `android/` folder and the small Android-compatibility changes in `PasswordHasher` and `DataStore`) was developed with an AI assistant on the `feature/android-app` branch; those commits are labelled "Claude" in the history. The team is responsible for understanding, testing and explaining all submitted code, as the project guidelines require. Confirm the required attribution format with the instructor.
