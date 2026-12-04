# DUGTONG-BUHAY for Android

This folder is an Android Studio project for the phone version of DUGTONG-BUHAY. It uses the **same** `model`, `service`, `auth` and `exception` classes as the console version and the automated tests. The `shared` module compiles them straight from [`../src`](../src), so a rule changed there applies to both apps. Nothing is copied.

## Open and run

1. Open Android Studio and choose **File → Open**. Select this **`android`** folder, not the repository root.
2. Wait for **Gradle Sync** to finish. The first sync downloads Gradle and the Android build tools, which takes a few minutes.
3. Create an emulator in **Device Manager** (any phone with Android 8.0 or newer), or connect a phone with USB debugging on.
4. Select the **app** configuration and press **Run ▶**.

The project builds with the versions it ships with: AGP 8.7.3, Gradle 8.11.1, compile SDK 35 and minimum SDK 26. If Android Studio suggests a Gradle or plugin upgrade, you can ignore it. The newer versions have not been tested with this project.

### If Gradle Sync fails

| Message | Fix |
| --- | --- |
| `Unsupported class file major version 69` | New Android Studio versions run Gradle on Java 25, which Gradle 8.11.1 does not support. Go to **File → Settings → Build, Execution, Deployment → Build Tools → Gradle** and set **Gradle JDK** to a Java 21 JDK. If none is listed, choose **Download JDK… → Version 21**. Then click **Sync Now**. |
| `SDK location not found` | Open the project in Android Studio once so it creates `local.properties`, or create it with `sdk.dir=` followed by your Android SDK path. |

### Building from a terminal (for example in VS Code)

Android Studio must be installed for the Android SDK. Point `JAVA_HOME` at a Java 17 or 21 JDK, then run from this folder:

```powershell
.\gradlew.bat installDebug
```

This installs the app on the running emulator or connected phone.

## First sign-in

The app creates the same sample records as the console version on first launch. Sample accounts start without a password:

1. Open the **Sign in** tab and tap **Set up an account** under *First-time setup*.
2. Enter a sample ID (`A001`, `S001`, `S002`, or `D001` to `D008`) and a password of at least 15 characters.
3. Sign in with that ID and the matching role.

New donors can register from **Home → Become a donor** and choose their own password.

The phone keeps its own records in the app's private storage, separate from the console version's `data/` folder. To start again with fresh sample data, clear the app's storage in Android settings.

| Home | Find blood | Stock | Sign in |
| :---: | :---: | :---: | :---: |
| <img src="../screenshots/android/home.png" alt="Home" width="180"> | <img src="../screenshots/android/find-blood.png" alt="Find blood" width="180"> | <img src="../screenshots/android/stock.png" alt="Stock" width="180"> | <img src="../screenshots/android/sign-in.png" alt="Sign in" width="180"> |

## Screens

| Screen | What it does | Console equivalent |
| --- | --- | --- |
| Home | Totals, quick actions and the safety notice | Main menu |
| Find blood | Blood-type chips, units, location, ranked hospital cards with OpenStreetMap links | `ConsoleMenu.publicSearch` |
| Stock | Colour-coded stock per blood type for each hospital | `ConsoleMenu.showStockBoard` |
| Sign in | Role picker, sign-in, donor registration, first-time setup | `ConsoleMenu` sign-in, `Main --setup-account` |
| Donor | Profile and eligibility, tappable alerts with an **Accept / Decline** pop-up, consent and health switches, alerts, donations, profile edit | `ConsoleMenu.donorMenu` |
| Hospital staff | **Donor replies** with a pop-up and phone notification, stock updates, post a request and rank donors, record replies, fulfilment, forecast, inbox, history | `ConsoleMenu.staffMenu` |
| Admin | Summary, donor privacy requests, staff accounts, account status, audit log | `ConsoleMenu.adminMenu` |

## Donor replies

1. Staff post a request. Matching donors get an invitation.
2. Under **My alerts** on the donor's page, alerts that still need an answer are marked "Tap to accept or decline". Tapping one opens a pop-up with **Accept**, **Decline** and **Later**. Accepting shares the donor's name and mobile number with the hospital. Declining shares nothing and lowers the reliability score, as in the staff's "Record a donor's reply".
3. The phone shows a notification, and the staff screen shows the reply under **Donor replies**, with the donor's number when accepted. Tapping a reply removes it from the list without a pop-up; the app remembers this for each staff account. Replies to fulfilled requests leave the list automatically. All replies stay in **Request history**, with contact numbers for accepted donors.

Replies are read from the saved audit log (`audit.csv`) and pending invitations from `alerted.csv`, so both survive an app restart. Replies recorded in the console with "Record a donor's reply" also appear.

## Code layout

| File | Responsibility |
| --- | --- |
| `app/.../AppCore.java` | Creates `Registry`, `DataStore` and `AccountAccess` (as the console `Main` does) and runs password hashing off the UI thread |
| `app/.../MainActivity.java` | Public tabs and sign-in |
| `app/.../RoleActivity.java` | Base screen for signed-in users, with change password and deactivate |
| `app/.../DonorActivity.java`, `StaffActivity.java`, `AdminActivity.java` | One screen per role, following the matching `ConsoleMenu` methods |
| `app/.../RegisterActivity.java` | Donor registration |
| `../src/service/DonorReplies.java` (shared) | A donor's Accept / Decline steps, pending invitations for a donor, and donor replies read from the audit log. Kept with the shared code so `DonorReplyTests` covers it |
| `app/.../Notifier.java` | Phone notifications for staff when a donor replies |
| `app/.../ui/Ui.java` | Shared building blocks: cards, rows, chips, stock grid, form dialogs |
| `app/src/main/res/` | Layouts, colours, styles, icons. Edit these in the Layout Editor |

The app uses only the Android framework (no AndroidX libraries), so the only download is the Android build plugin itself.

## Notes

- Password hashing uses 600,000 PBKDF2 rounds, like the console version. Signing in can take a few seconds on a phone, and a progress dialog shows while it runs.
- This remains a classroom simulation. Alerts are simulated in-app messages, and hospitals and healthcare professionals must confirm stock, eligibility and transfusion decisions.
