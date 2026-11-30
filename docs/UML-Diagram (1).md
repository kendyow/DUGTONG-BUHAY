# DUGTONG-BUHAY UML Class Diagrams

Four diagrams cover the domain model, services, exceptions, and authentication. They show selected fields and methods used to explain the main responsibilities.

## Exported diagrams

The four diagrams were rendered successfully and visually checked on November 30, 2026. Open the full-size images to read the detailed model and services diagrams.

- [Domain model](./UML-Model.png)
- [Services](./UML-Services.png)
- [Exceptions](./UML-Exceptions.png)
- [Authentication](./UML-Authentication.png)

## How to turn these into the PNG the guidelines ask for (`docs/UML-Diagram.png`)

1. Go to **https://mermaid.live** in your browser.
2. Delete the sample code on the left, then paste **one diagram at a time**. Copy only the lines that start with `classDiagram` and stop before the closing three backticks. Do not copy the lines with the backticks or the word `mermaid`.
3. Export each diagram as a PNG into the `docs/` folder, using `UML-Model.png`, `UML-Services.png`, `UML-Exceptions.png`, and `UML-Authentication.png`.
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
