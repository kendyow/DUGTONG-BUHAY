# DUGTONG-BUHAY

**Rare Blood Donor Matching and Emergency Response Network**

Group 14 · OOP 101 · Batangas State University, Alangilan Campus · AY 2026–2027

## Project overview

DUGTONG-BUHAY is a Java application with Swing and console interfaces for coordinating blood requests, donor responses, and hospital stock searches. It addresses the difficulty of finding nearby hospitals and willing donors when information is scattered across messages and individual contacts.

This classroom simulation uses simplified compatibility and eligibility rules. Hospitals and qualified healthcare professionals must confirm availability, donor eligibility, and transfusion suitability. Contact emergency services directly in an emergency.

## Objectives and users

The project aims to organize donor and hospital information, match requests using consent and eligibility checks, protect donor contact details, and preserve records between sessions. Java classes represent the people, records, and rules involved in these workflows.

| User | Main actions |
| --- | --- |
| Public and patients' families | Search nearby hospitals and view last-reported stock |
| Hospital staff | Update stock, post requests, rank donors, and record responses |
| Donors | Register, update profiles, manage consent, and record donations |
| Administrators | Manage accounts, handle consent requests, and review audit records |

## Main features

- Public hospital search using blood type, required units, and location.
- Donor filtering by compatibility, consent, health status, waiting period, and distance.
- Three ranking choices through a shared matching interface.
- Hospital stock levels, shortage warnings, and a simple forecast.
- Password-protected role workflows and account deactivation.
- Simulated alerts, request history, and audit records.
- CSV persistence with recovery of completed snapshots after an interrupted save.

## Technologies

JDK 17 or newer, Java Swing, Java collections, `java.time`, and `java.nio.file`. The phone version uses Android Studio and the Android SDK. The application uses the Java standard library. Git and GitHub support collaboration. VS Code with the Extension Pack for Java is optional.

## Run the application

Open the repository folder containing this README and [src/](src/). Run commands from that folder so the application uses the correct local data directory.

### Windows PowerShell

```powershell
$sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d bin $sources
# Continue after compilation succeeds.
java -cp bin app.GuiMain
```

### macOS or Linux

```sh
find src -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin
java -cp bin app.GuiMain
```

For the console interface, run `java -cp bin app.Main`. In VS Code, open [GuiMain.java](src/app/GuiMain.java) and select **Run** above `main`.

### Accounts and local data

The first run creates sample records in `data/`. Public search and the stock board are available immediately. Donors choose a password during registration.

For an existing sample profile, the trusted local operator can assign its first password using the desktop setup dialog. Passwords require at least 15 characters.

```powershell
java -cp bin app.GuiMain --setup-account A001
```

| Role | Initial sample IDs |
| --- | --- |
| Administrator | `A001` |
| Hospital staff | `S001`, `S002` |
| Donors | `D001` through `D008` |

Substitute the required profile ID in the setup command. Existing local data may contain different accounts. The setup command assigns the first password only.

The local `data/` directory contains personal records and credentials and is excluded from Git. Back it up before changing saved records. For a fresh demonstration, use a separate copy of the project with its own data directory.

## Android app

An Android Studio project is in [android/](android/). It reuses the `model`, `service`, `auth` and `exception` packages from `src/`, so both apps follow the same rules. In Android Studio, choose **File → Open**, select the `android` folder, wait for Gradle Sync, then press **Run**. It needs Android 8.0 or newer. See [android/README.md](android/README.md) for first sign-in and the screen list.

## Project structure and reading order

| Location | Responsibility |
| --- | --- |
| [src/app/](src/app/) | Application entry points, shared role menus, and input handling |
| [tests/app/](tests/app/) | Runnable automated checks and CSV test example |
| [src/gui/](src/gui/) | Swing windows, forms, dashboard, map, and tables |
| [src/model/](src/model/) | Users, hospitals, donations, requests, and domain rules |
| [src/service/](src/service/) | Registry, matching, searching, forecasting, and CSV storage |
| [src/auth/](src/auth/) | Password hashing, sign-in, credentials, and account status |
| [src/exception/](src/exception/) | Specific errors handled by the application |
| [docs/](docs/) | UML diagrams and testing evidence |
| [android/](android/) | Android Studio project for the phone app |
| [screenshots/](screenshots/) | Interface images and earlier persistence evidence |

`bin/` contains generated class files and `data/` contains local records. Both are excluded from Git.

For study, start with [User](src/model/User.java), [Donor](src/model/Donor.java), and [BloodRequest](src/model/BloodRequest.java). Then read [Registry](src/service/Registry.java) and [MatchingService](src/service/MatchingService.java). Follow a user action from [MainWindow](src/gui/MainWindow.java) through [RoleDialogs](src/gui/RoleDialogs.java) into [ConsoleMenu](src/app/ConsoleMenu.java). Finally, study [DataStore](src/service/DataStore.java) and [AccountAccess](src/auth/AccountAccess.java).

### Model and service responsibilities

| Area | Classes to study together |
| --- | --- |
| People and permissions | User, Donor, HospitalStaff, Admin, Notifiable |
| Donation rules | Donation, WholeBlood, Platelets, Plasma, BloodType |
| Requests and hospitals | BloodRequest, UrgencyLevel, Hospital |
| Places and distance | Location, GeoUtils, PlaceCatalog |
| Matching and searching | MatchingService, MatchStrategy, NearestFirst, MostReliableFirst, BalancedMatch, HospitalFinder |
| Records and storage | Registry, DataStore, CsvUtil, SampleData, AuditLog |
| Forecasting | StockForecast |

### Local data layout

| Files inside `data/` | Stored information |
| --- | --- |
| `donors.csv`, `staff.csv`, `admins.csv` | User profiles |
| `accounts.csv` | Password hashes and account status |
| `hospitals.csv` | Hospitals and stock |
| `donations.csv` | Donation history |
| `requests.csv`, `alerted.csv` | Requests and pending donor invitations |
| `forecast.csv`, `audit.csv` | Forecast samples and activity records |
| `backups/` | Local repair backups |

The storage classes expect these CSV filenames. A temporary `pending-save/` folder may appear during saving or recovery. Keep it available so startup can finish an interrupted save.

The documentation folder contains the UML source and testing evidence, with exported images in [docs/diagrams/](docs/diagrams/). Interface screenshots are in [screenshots/](screenshots/), and historical test images are in [screenshots/tests/](screenshots/tests/).

## OOP concepts

| Concept | Implementation and purpose |
| --- | --- |
| Encapsulation | Private model fields and validated methods control changes to consent, requests, and stock. |
| Inheritance | Donor, hospital staff, and administrator extend `User`. Donation types extend `Donation`. |
| Abstraction | `Donation` defines common donation behavior. `MatchStrategy` defines how ranking implementations are used. |
| Polymorphism | Donation subclasses calculate their own waiting dates. Matching strategies provide different rankings through the same interface. |

See the [UML source and exported diagrams](docs/UML-Diagram.md) for class relationships.

## Testing

Compile application and test sources together, then run the main checks from the project folder.

```powershell
$sources = @(Get-ChildItem src,tests -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -d bin $sources
java -cp bin app.SystemTests
java -cp bin app.EmergencyRequestWorkflowTests
```

On macOS or Linux, compile tests with `find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -d bin`. In VS Code, include both `src` and `tests` in the Java source paths when running tests. Test classes keep the `app` package so their existing launch commands continue to work.

The latest recorded runs passed 100 system checks and 9 emergency workflow checks. The team also reported successful stock, hospital staff, and donor walkthroughs. See [Testing Evidence](docs/Testing-Evidence.md) for additional test classes, manual cases, and historical screenshots.

## Screenshots

### Hospital search

![Map and hospital search](screenshots/hospital-search.png)

### Stock board

![Hospital stock board](screenshots/hospital-stock.png)

These repository screenshots illustrate the interface. Compare them with the current build when preparing the final presentation.

## Team and contributions

| Member | Role | Recorded areas of contribution |
| --- | --- | --- |
| Pasamba, Carl Kendy Vincent A. | Team leader and main programmer | Core Java application and Swing integration |
| Faltado, Rosceth | UI/UX design | Menu design, screen flow, and status colors |
| Cadelino, John Andrei | Documentation | README, test cases, screenshots, and CSV tests |

The repository history records individual changes. Each member should be able to explain their work and the main application flow.

## Limitations

- Matching and donation waiting periods use classroom assumptions requiring professional review.
- Distances are straight-line estimates. Browser-based map directions need internet access.
- Stock values reflect saved reports and may differ from current hospital availability.
- Alerts are simulated in the application. Staff enter donor responses, and inbox messages are session-only.
- The forecast uses shared historical samples and an assumed holiday factor.
- Role workflows include numbered dialogs.
- CSV records are plain text. Passwords are hashed, and local filesystem access must be controlled.
- Use one running application per data folder. Credential saves are separate from application snapshots, and sudden power-loss durability is limited.

## Future improvements

Potential extensions include a secured database, road-route distances, hospital-specific forecast data, and verified notification delivery. These would require additional design, testing, and institutional coordination.

## Development references and assistance

Java documentation and AI-assisted programming tools supported development, review, and documentation. The team is responsible for understanding, testing, and explaining the submitted implementation. Confirm permitted assistance and any required attribution format with the instructor, and acknowledge significant external references used by the team.
