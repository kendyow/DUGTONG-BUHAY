# Android App: Code Guide for the Team

This guide helps every member explain the Android app during the presentation and Q&A. Read it with the code open in Android Studio. The class diagram is in [UML-Diagram.md, section 5](UML-Diagram.md#5-android-app).

## 1. The big picture

The Android app is a new interface on top of the code the team already wrote.

```
android/app   (screens: Activities, layouts, Ui helpers)
      │ uses
      ▼
src/model, src/service, src/auth, src/exception   (shared rules, also used by the console version and the tests)
```

- `android/shared/build.gradle` compiles the four shared packages straight from `src/`. Nothing is copied, so a rule fixed in `src/` is fixed in the app too.
- The screens never re-implement a rule. For example, finding hospitals calls `HospitalFinder.findNearestWithStock`, and ranking donors calls `MatchingService.findMatches`, exactly like `ConsoleMenu`.

## 2. Files to know (in reading order)

| File | What to say about it |
| --- | --- |
| `DugtongApp.java` | Runs once when the app starts and calls `AppCore.start()`. |
| `AppCore.java` | Creates `Registry`, `DataStore` and `AccountAccess` (like the console `Main`) using the phone's private storage. `background()` runs password hashing on another thread so the screen does not freeze. |
| `MainActivity.java` | The four tabs: Home, Find blood, Stock, Sign in. `search()` calls `HospitalFinder`. `signIn()` checks the password with `AccountAccess.login()` and opens the right role screen. |
| `RoleActivity.java` | **Abstract** base class for signed-in screens. It owns the header, sign-out, change password and deactivate, and declares `abstract void render(LinearLayout content)`. |
| `DonorActivity.java`, `StaffActivity.java`, `AdminActivity.java` | **Extend** `RoleActivity` and **override** `render()` to draw their own content. |
| `RegisterActivity.java` | Donor registration with the same checks as `ConsoleMenu.registerDonor`. |
| `ui/Ui.java` | Reusable building blocks (cards, rows, blood-type chips, stock grid) and `Ui.Form` for pop-up forms. |
| `Notifier.java` | Shows the phone notification when a donor replies. |
| `src/service/DonorReplies.java` (shared) | The donor's Accept / Decline steps, the alerts that still need an answer, and the list of replies for a hospital. Tested by `DonorReplyTests`. |
| `res/layout/*.xml`, `res/values/*.xml` | The look: layouts, colours (`colors.xml`), text and button styles (`themes.xml`). Open them in the Layout Editor. |

## 3. Walk through four actions

**Search for blood (public)**
1. The user taps a blood type chip, sets units and a place, and taps **Search nearest hospitals**.
2. `MainActivity.search()` calls `finder.findNearestWithStock(hospitals, type, units, here)`.
3. Each result is shown as a card (`item_hospital.xml`) with distance and compatible units.

**Sign in**
1. `MainActivity.signIn()` copies the password into a `char[]` and clears the field.
2. `AppCore.background()` runs `AccountAccess.login()` (PBKDF2 hashing takes a few seconds) while a progress dialog shows.
3. If the account's role matches the selected role, `DonorActivity`, `StaffActivity` or `AdminActivity` opens with the user ID.

**Staff posts a request**
1. `StaffActivity.showPostRequest()` shows a form (patient code, blood type, units, urgency, ranking strategy).
2. `HospitalStaff.postRequest()` creates the `BloodRequest`. `MatchingService.findMatches()` screens and ranks donors, and `sendAlerts()` adds an alert to each top donor (through the `Notifiable` interface).
3. `Registry.recordAlerted()` remembers who must answer; this is saved in `alerted.csv`.

**Donor accepts or declines**
1. `DonorActivity.render()` lists alerts that still need an answer, from `DonorReplies.waitingFor()`.
2. Tapping one opens `showAnswer()`: an Accept / Decline / Later pop-up.
3. `DonorReplies.respond()` calls `MatchingService.recordResponse()` (reliability, and the contact number only on Accept), removes the invitation and writes "Donor D001 accepted REQ-001" to the audit log.
4. `Notifier.notifyStaff()` shows a phone notification. When staff open their screen, `StaffActivity` reads the replies back from the audit log with `DonorReplies.forHospital()` and shows the new ones in a pop-up. Only replies to open requests are listed. Tapping a reply removes it from the list (remembered per staff account), and once a request is fulfilled, its replies appear in **Request history** instead.

## 4. Where the four OOP principles are

| Principle | Example to show | One-sentence explanation |
| --- | --- | --- |
| Abstraction | `RoleActivity.render()` is abstract; `MatchStrategy` is an interface | The base class knows *that* each role draws its screen, not *how*. |
| Encapsulation | `AppCore` holds the registry, storage and accounts; `Donor` fields are private | Screens change data only through methods that check the rules, such as `giveConsent()` or `useUnits()`. |
| Inheritance | `DonorActivity extends RoleActivity extends Activity`; `Donor extends User` | Shared behaviour (header, sign-out, password change) is written once in `RoleActivity`. |
| Polymorphism | `refresh()` calls `render()`, which runs the donor, staff or admin version | The same call does the right thing for whichever screen is open. |

## 5. Practice questions

| Question | Short answer |
| --- | --- |
| Why does the Android app reuse `src/` instead of copying it? | One copy of the rules means one place to fix bugs, and the automated tests cover the app's logic too. |
| Why is `RoleActivity` abstract? | It should never be opened by itself; it only provides what all role screens share, and each role must supply its own `render()`. |
| Why does sign-in run in the background? | PBKDF2 with 600,000 rounds takes seconds on a phone. Doing it on the UI thread would freeze the app. |
| How is donor privacy protected? | Contact numbers are shared only when the donor accepts. The public search shows hospitals only. Requests use patient codes, never names. |
| What happens to replies when the app is closed? | Replies are written to `audit.csv` and pending invitations to `alerted.csv`, so both are rebuilt when the app starts again. |
| What bug did you find and fix? | Tapping **Search** crashed with a `NullPointerException` because an `<include>` id replaced the ScrollView's id. We now look the view up by the tab's id. |
| How did you test the Android app? | The shared rules are covered by 13 automated test classes (including `DonorReplyTests`), and the screens by the manual Android cases in Testing Evidence, Part E. |
| What would you improve next? | A shared online database and real notifications to each donor's own phone. |

## 6. Before the presentation

- Each member runs the app once (see the README) and walks through section 3 on the emulator.
- Decide who explains which part: tabs and search, donor screen, staff screen, admin screen, shared classes and tests.
- Be ready to say which parts were written with AI assistance and how the team checked them (the README's *References and assistance* section).
