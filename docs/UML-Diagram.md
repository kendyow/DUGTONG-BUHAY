# DUGTONG-BUHAY UML Class Diagrams

Five diagrams cover the domain model, services, exceptions, authentication, and the Android app. They show selected fields and methods used to explain the main responsibilities.

## Exported diagrams

The four diagrams were rendered successfully and visually checked on November 30, 2026. Open the full-size images to read the detailed model and services diagrams.

- [Domain model](./diagrams/UML-Model.png)
- [Services](./diagrams/UML-Services.png)
- [Exceptions](./diagrams/UML-Exceptions.png)
- [Authentication](./diagrams/UML-Authentication.png)
- [Android app](./diagrams/UML-Android.png) (added December 4, 2026)

## Exporting the diagrams

1. Go to **https://mermaid.live** in your browser.
2. Delete the sample code on the left, then paste **one diagram at a time**. Copy only the lines that start with `classDiagram` and stop before the closing three backticks. Do not copy the lines with the backticks or the word `mermaid`.
3. Export each diagram as a PNG into the `docs/diagrams/` folder, using `UML-Model.png`, `UML-Services.png`, `UML-Exceptions.png`, `UML-Authentication.png`, and `UML-Android.png`.
4. Optional: in VS Code, install the extension **Markdown Preview Mermaid Support**, then press `Ctrl+Shift+V` on this file to preview the diagrams.

Legend: `<|--` inheritance, `<|..` implements an interface, `o--` has a collection of, `-->` uses or has, `..>` depends on.

---

## 1. Domain model

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -String id
        -String name
        -String contactNumber
        -boolean accountActive
        +isAccountActive() boolean
        +activateAccount()
        +deactivateAccount()
        +getRole() String
        +canPostRequests() boolean
    }
    class Donor {
        -BloodType bloodType
        -Location location
        -boolean consentToBeContacted
        -boolean healthyToDonate
        -double reliabilityScore
        +canDonate(LocalDate) boolean
        +getNextEligibleDate(LocalDate) LocalDate
        +recordDonation(Donation)
        +giveConsent()
        +withdrawConsent()
        +updateReliability(boolean)
    }
    class HospitalStaff {
        -String hospitalName
        -Location hospitalLocation
        +postRequest(String, BloodType, int, UrgencyLevel) BloodRequest
    }
    class Admin {
        +forceWithdrawConsent(Donor)
    }
    class Notifiable {
        <<interface>>
        +receiveAlert(String)
        +getInbox() List
    }

    class Donation {
        <<abstract>>
        -LocalDate donationDate
        +computeNextEligibleDate() LocalDate
        +getTypeName() String
    }
    class WholeBlood {
        +computeNextEligibleDate() LocalDate
    }
    class Platelets {
        +computeNextEligibleDate() LocalDate
    }
    class Plasma {
        +computeNextEligibleDate() LocalDate
    }

    class BloodType {
        <<enumeration>>
        O_NEG
        O_POS
        A_NEG
        A_POS
        B_NEG
        B_POS
        AB_NEG
        AB_POS
        +canDonateTo(BloodType) boolean
    }
    class UrgencyLevel {
        <<enumeration>>
        CRITICAL
        URGENT
        ROUTINE
        +getSearchRadiusKm() double
        +getResponseWindowMinutes() int
    }
    class Location {
        -String name
        -double latitude
        -double longitude
        +distanceKmTo(Location) double
    }
    class BloodRequest {
        -String requestId
        -String patientCode
        -BloodType bloodTypeNeeded
        -int unitsNeeded
        -UrgencyLevel urgency
        -Status status
        +isCompatibleWith(Donor) boolean
        +isWithinSearchRadius(Location) boolean
        +fulfill()
        +cancel()
    }
    class Hospital {
        -String id
        -String name
        -Location location
        -Map stock
        +addUnits(BloodType, int)
        +useUnits(BloodType, int)
        +getStatus(BloodType) StockStatus
        +getCompatibleUnits(BloodType) int
        +canSupply(BloodType, int) boolean
    }

    User <|-- Donor
    User <|-- HospitalStaff
    User <|-- Admin
    Notifiable <|.. Donor
    Notifiable <|.. HospitalStaff

    Donation <|-- WholeBlood
    Donation <|-- Platelets
    Donation <|-- Plasma

    Donor "1" o-- "0..*" Donation : history
    Donor --> BloodType
    Donor --> Location
    Hospital --> Location
    Hospital --> BloodType : stock per type
    BloodRequest --> BloodType
    BloodRequest --> UrgencyLevel
    BloodRequest --> Location
    HospitalStaff ..> BloodRequest : posts
    Admin ..> Donor : withdraws consent
```

---

## 2. Services (matching, stock, storage)

```mermaid
classDiagram
    direction TB

    class MatchStrategy {
        <<interface>>
        +rank(List, BloodRequest) List
        +getName() String
    }
    class NearestFirst {
        +rank(List, BloodRequest) List
    }
    class MostReliableFirst {
        +rank(List, BloodRequest) List
    }
    class BalancedMatch {
        -double RELIABILITY_WEIGHT
        -double DISTANCE_WEIGHT
        +score(Donor, BloodRequest) double
        +rank(List, BloodRequest) List
    }
    class MatchingService {
        -MatchStrategy strategy
        +setStrategy(MatchStrategy)
        +findEligibleDonors(List, BloodRequest, LocalDate) List
        +findMatches(List, BloodRequest, LocalDate) List
        +sendAlerts(List, BloodRequest) List
        +recordResponse(Donor, HospitalStaff, BloodRequest, boolean)
    }
    class HospitalFinder {
        +findNearestWithStock(List, BloodType, int, Location) List
    }
    class StockForecast {
        +recordWeek(BloodType, int, int)
        +projectedStock(Hospital, BloodType, Month) double
        +isShortageRisk(Hospital, BloodType, Month) boolean
    }
    class Registry {
        -List donors
        -List hospitals
        -List staff
        -List admins
        -List requests
        +addDonor(Donor)
        +findDonor(String) Donor
        +findStaff(String) HospitalStaff
        +updateDonorProfile(Donor, String, String)
        +nextDonorId() String
        +removePendingAlerts(Donor)
        +clearPendingAlerts(String)
    }
    class AuditLog {
        +record(String, String)
        +getEntries() List
    }
    class DataStore {
        +save(Registry)
        +load(Registry)
        +hasSavedData() boolean
        -writeSnapshot(Registry)
        -recoverPendingSave()
    }
    class CsvUtil {
        +escape(String) String
        +join(Object...) String
        +parseLine(String) List
    }
    class ConsoleMenu {
        +run()
    }
    class InputReader {
        +readInt(String, int, int) int
        +readBloodType(String) BloodType
        +readPhone(String) String
    }

    MatchStrategy <|.. NearestFirst
    MatchStrategy <|.. MostReliableFirst
    MatchStrategy <|.. BalancedMatch
    MatchingService --> MatchStrategy : uses
    Registry --> StockForecast
    Registry --> AuditLog
    DataStore ..> Registry : saves and loads
    DataStore ..> CsvUtil
    ConsoleMenu --> Registry
    ConsoleMenu --> MatchingService
    ConsoleMenu --> HospitalFinder
    ConsoleMenu --> DataStore
    ConsoleMenu --> InputReader
```

---

## 3. Exceptions

```mermaid
classDiagram
    direction TB

    class Exception
    class DugtongBuhayException
    class InvalidInputException
    class DuplicateRecordException
    class RecordNotFoundException
    class NoMatchFoundException
    class DataStorageException

    Exception <|-- DugtongBuhayException
    DugtongBuhayException <|-- InvalidInputException
    DugtongBuhayException <|-- DuplicateRecordException
    DugtongBuhayException <|-- RecordNotFoundException
    DugtongBuhayException <|-- NoMatchFoundException
    DugtongBuhayException <|-- DataStorageException
```

## 4. Authentication

```mermaid
classDiagram
    direction TB
    class AccountAccess {
        +login(String, char[]) Optional
        +enroll(String, char[])
        +changePassword(String, char[], char[]) boolean
        +deactivate(String, char[]) boolean
        +setAccountActive(String, char[], String, boolean) boolean
    }
    class AccountStore {
        +load(Iterable) Map
        +save(Map)
    }
    class AuthService {
        +login(String, char[]) Optional
    }
    class PasswordHasher {
        +hash(char[]) String
        +verify(char[], String) boolean
    }
    ConsoleMenu --> AccountAccess
    AccountAccess --> Registry
    AccountAccess --> AccountStore
    AccountAccess --> AuthService
    AccountAccess ..> PasswordHasher
    AuthService ..> PasswordHasher
    AccountStore ..> User
    AccountStore ..> CsvUtil
```

The menu delegates account operations to `AccountAccess`. That class connects the user profiles in `Registry` with credential storage and password verification. Account deactivation also clears the donor's consent and pending invitations.

### Explaining save recovery

`DataStore.save` prepares all application CSV files in a staging directory. After they are complete, a marker permits replacement of the active files. `recoverPendingSave` finishes a marked snapshot during startup or before another save. Credentials use `AccountStore` separately. This recovery design assumes one running application per data directory.

---

## 5. Android app

The Android app in `android/` adds screens around the same shared classes. Grey classes come from the Android framework, purple classes are the shared classes in `src/`, and the other colours are Android app classes.

```mermaid
classDiagram
    direction TB

    class Activity {
        <<Android framework>>
    }
    class Application {
        <<Android framework>>
    }
    class DugtongApp {
        +onCreate()
    }
    class AppCore {
        +Registry registry
        +DataStore store
        +AccountAccess accounts
        +get()$ AppCore
        +save()
        +background(Activity, Work, Done, Failed)
    }
    class MainActivity {
        -HospitalFinder finder
        -showTab(int)
        -search(boolean)
        -signIn()
        -showAccountSetup()
    }
    class RegisterActivity {
        -register()
    }
    class RoleActivity {
        <<abstract>>
        #AppCore core
        #String userId
        #render(LinearLayout)*
        #refresh()
        #act(Action)
        #addAccountSection(LinearLayout)
    }
    class DonorActivity {
        -MatchingService matching
        #render(LinearLayout)
        -showAnswer(Donor, BloodRequest)
        -respond(Donor, BloodRequest, boolean)
    }
    class StaffActivity {
        -MatchingService matching
        #render(LinearLayout)
        -showPostRequest(HospitalStaff)
        -showNewReplies()
    }
    class AdminActivity {
        #render(LinearLayout)
        -showCreateStaff(Admin)
        -showAccountStatus(Admin)
    }
    class DonorReplies {
        +respond(Registry, MatchingService, Donor, BloodRequest, boolean)$ HospitalStaff
        +waitingFor(Registry, Donor)$ List
        +forHospital(Registry, String)$ List
        +staffFor(Registry, BloodRequest)$ HospitalStaff
        +alertMessage(BloodRequest)$ String
    }
    class Notifier {
        +askPermission(Activity)$
        +notifyStaff(Context, String, String)$
    }
    class Ui {
        +card(ViewGroup)$ LinearLayout
        +actionRow(...)$ View
        +bloodTypeChips(...)$ List
        +stockGrid(...)$
        +attempt(Context, AppCore, Action)$ boolean
    }
    class Form {
        +text(String, String) EditText
        +password(String) EditText
        +choice(String, List, int) Spinner
        +show(String, String, Submit) AlertDialog
    }

    Application <|-- DugtongApp
    Activity <|-- MainActivity
    Activity <|-- RegisterActivity
    Activity <|-- RoleActivity
    RoleActivity <|-- DonorActivity
    RoleActivity <|-- StaffActivity
    RoleActivity <|-- AdminActivity

    DugtongApp ..> AppCore : starts
    MainActivity --> AppCore
    RegisterActivity --> AppCore
    RoleActivity --> AppCore
    Ui *-- Form
    DonorActivity ..> DonorReplies
    DonorActivity ..> Notifier
    StaffActivity ..> DonorReplies

    AppCore --> Registry
    AppCore --> DataStore
    AppCore --> AccountAccess
    DonorActivity --> MatchingService
    StaffActivity --> MatchingService

    style Activity fill:#F3F4F6,stroke:#9CA3AF,stroke-width:2px
    style Application fill:#F3F4F6,stroke:#9CA3AF,stroke-width:2px
    style DugtongApp fill:#FDF0FB,stroke:#E879F9,stroke-width:2px
    style AppCore fill:#FDF0FB,stroke:#E879F9,stroke-width:2px
    style MainActivity fill:#EEF9F1,stroke:#4ADE80,stroke-width:2px
    style RegisterActivity fill:#EEF9F1,stroke:#4ADE80,stroke-width:2px
    style RoleActivity fill:#FFF5EB,stroke:#FB923C,stroke-width:2px
    style DonorActivity fill:#FFF5EB,stroke:#FB923C,stroke-width:2px
    style StaffActivity fill:#FFF5EB,stroke:#FB923C,stroke-width:2px
    style AdminActivity fill:#FFF5EB,stroke:#FB923C,stroke-width:2px
    style DonorReplies fill:#F3F0FF,stroke:#A78BFA,stroke-width:2px
    style Notifier fill:#ECFDFC,stroke:#2DD4BF,stroke-width:2px
    style Ui fill:#ECFDFC,stroke:#2DD4BF,stroke-width:2px
    style Form fill:#ECFDFC,stroke:#2DD4BF,stroke-width:2px
    style Registry fill:#F3F0FF,stroke:#A78BFA,stroke-width:2px
    style DataStore fill:#F3F0FF,stroke:#A78BFA,stroke-width:2px
    style AccountAccess fill:#F3F0FF,stroke:#A78BFA,stroke-width:2px
    style MatchingService fill:#F3F0FF,stroke:#A78BFA,stroke-width:2px
```

- **Inheritance:** every screen extends Android's `Activity`. `DonorActivity`, `StaffActivity` and `AdminActivity` also extend the abstract `RoleActivity`, which provides the header, sign-out, change password and deactivate options once for all three roles.
- **Abstraction and polymorphism:** `RoleActivity.render()` is abstract. `refresh()` calls `render()`, and each role screen draws its own content, so the base class never needs to know which role is signed in.
- **Encapsulation:** `AppCore` creates and holds the shared `Registry`, `DataStore` and `AccountAccess`, the same objects the console `Main` creates. It also runs slow password hashing on a background thread.
- **Donor replies:** `DonorActivity` calls the shared `DonorReplies.respond()`, which uses `MatchingService.recordResponse()`, the same method as the staff's "Record a donor's reply". `DonorReplies` (in `src/service/`, tested by `DonorReplyTests`) also reads replies back from the saved audit log, and `Notifier` shows the phone notification.

