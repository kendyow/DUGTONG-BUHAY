# DUGTONG-BUHAY Testing Evidence

Group 14 | OOP 101 | Tested by: ____________________ | Date: ____________________

## Part A. Automated tests (`tests/app/SystemTests.java`)

**How to run** — Compile both source folders using the README testing instructions, then run `java -cp bin app.SystemTests`. In VS Code, add `src` and `tests` as Java source paths before running the test class.
**Expected last line:** `RESULT: 100 passed, 0 failed`

Take a screenshot of the full output and save it as `screenshots/08-automated-tests.png`.

| Group | IDs | What is checked |
|---|---|---|
| Blood types | BT-01 to BT-05 | Compatibility rules, case-insensitive parsing, invalid type rejected |
| Validation | VA-01 to VA-09 | Location bounds, phone format, empty name, `InputReader` parsing rules |
| Eligibility | EL-01 to EL-10 | Waiting periods per donation type, unhealthy donor, future date rejected, read-only history, consent off by default |
| Requests | RQ-01 to RQ-14 | Units limits, required fields, restored records, request status, urgency radius, and who may post requests |
| Matching | MT-01 to MT-17 | Screening, ranking, alert privacy, reliability, withdrawn consent, hospital ownership, and closed requests |
| Stock and forecast | ST-01 to ST-08, FN-01 to FN-03, FC-01 to FC-07 | Stock status, compatible units, insufficient stock, nearest hospital search, moving average and holiday factor |
| CSV | CSV-01 to CSV-03 | Comma and quote handling, round trip, empty fields |
| Persistence and registry | PS-01 to PS-24 | Save then load keeps donors, stock, reliability, consent, donations, and requests. Duplicate and unknown records rejected |

## Part B. Manual test cases (console menu)

Use a separate demonstration copy of the project with fresh sample data. Set up the sample account passwords before testing. The numbered steps below are historical examples. Follow the current menu labels and sign-in prompts. Fill in **Actual result** and **Pass/Fail** while you run each case, and attach a screenshot for each.

| ID | Role | Steps (what you type) | Expected result | Actual result | Pass/Fail | Screenshot |
|---|---|---|---|---|---|---|
| M-01 | Any | Main menu: type `abc`, then `9` | `Please enter a whole number.` then `Please enter a number from 0 to 4.`, menu asks again | | | |
| M-02 | Public | `1`, blood type `b-`, units `4`, place `1` | Lists Lipa Medical Center (about 23 km) then Manila General Hospital (about 94 km) | | | |
| M-03 | Public | `1`, blood type `XX` | `Valid blood types: O-, O+, A-, A+, B-, B+, AB-, AB+.` and asks again | | | |
| M-04 | Staff | `2`, ID `S999` | `No hospital staff found with ID S999.` | | | |
| M-05 | Staff | `2`, `s001`, `1` | Stock board of Batangas Medical Center with statuses (A- shows OUT) | | | |
| M-06 | Staff | `2` (add stock) with `O-`, `10` | O- now 12 (OK) | | | |
| M-07 | Staff | `3` (use stock) with `A-`, `1` | `Not enough A- in stock (have 0, need 1).` | | | |
| M-08 | Staff | `4`: patient `PT-0050`, `A+`, `2` units, urgency `2`, strategy `3` | `Posted: REQ-001 ...`, ranked donors, alerts sent | | | |
| M-09 | Staff | `5`, request `1`, donor `1`, `y`, then `8` | Inbox shows the donor's contact number only after acceptance | | | |
| M-10 | Staff | `6`, request `1` | `REQ-001 is now FULFILLED.` | | | |
| M-11 | Staff | `7` | Forecast table with AT RISK or ok per blood type | | | |
| M-12 | Donor | `3`, `1`: name `Dela Cruz, Juan Jr.`, phone `0912`, then a valid phone | Phone error and asks again, then registration succeeds | | | |
| M-13 | Donor | Register with phone `09171234567` | `A donor with this mobile number is already registered.` | | | |
| M-14 | Donor | `3`, `2`, `D001`, then `1` | Profile with blood type, consent, reliability, eligibility | | | |
| M-15 | Donor | `4` record a donation: Whole Blood, `0` days ago, then `1` | Can donate today is false, next eligible date is 3 months later | | | |
| M-16 | Donor | `3` withdraw consent, then staff posts an A+ request | That donor is not in the ranked list | | | |
| M-17 | Admin | `4`, `a001`, `3` | Audit log lists logins, requests, alerts, and replies | | | |
| M-18 | Admin | `4`, `a001`, `2`, donor `D002` | `Consent withdrawn for Maria Santos.` | | | |
| M-19 | Persistence | Register a donor, exit, run again, log in as that donor | Donor is still there and the first line says `Loaded saved data` | | | |
| M-20 | Persistence | Change a blood type in `data/donors.csv` to `XX`, run | `Saved data looks corrupted: Invalid blood type: XX` and the program stops | | | |

## Part C. Optional screenshots to capture

- [ ] `01-main-menu.png`
- [ ] `02-public-search.png`
- [ ] `03-stock-board.png`
- [ ] `04-ranked-donors.png`
- [ ] `05-alert-and-reply.png`
- [ ] `06-forecast.png`
- [ ] `07-audit-log.png`
- [ ] `08-automated-tests.png`

## Part D. Summary

| Measure | Result |
|---|---|
| Automated checks passed | ___ / 100 |
| Manual cases passed | ___ / 20 |
| Defects found and fixed | |
| Known limitations | See the README limitations section |


## Latest verification

On November 30, 2026, separate runs passed 100 system checks and 9 emergency workflow checks. Earlier runs passed 23 account deactivation checks, 3 donor profile checks, and 7 sign-in checks. The user reported successful stock, staff, and donor walkthroughs. Blank manual-test fields above remain available for the team to record a formal run.

Additional runnable checks include `app.AccountDeactivationTests`, `app.DonorProfileTests`, `app.LoginIntegrationTests`, `app.PasswordHasherTests`, `app.StaffAccountTests`, `app.StaffSetupRecoveryTests`, `app.RequestHistoryIntegrationTests`, `app.RequestHistoryPanelTests`, and `app.FinderPanelTests`. Run them with `java -cp bin` followed by the class name.

## Historical persistence evidence

All five checks passed using Java 21. Each restart launched a fresh JVM. The application ran in an isolated working directory, and the evidence images show excerpts from the captured console and CSV output.

| # | Test | Steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| 1 | First run | Launch with no test data | First-run message and nine CSV files | All nine files were created. Sample donor values matched, and Lea Garcia's donation was dated ten days before the run. | [Pass](../screenshots/tests/first-run.png) |
| 2 | Donor persistence | Register D009, give consent, restart, and open the profile | Quoted comma in CSV and full name after restart | The CSV quoted Dela Cruz, Juan Jr. The restarted profile showed the full name and consent as YES. | [Pass](../screenshots/tests/donor-persistence.png) |
| 3 | Request and alert persistence | Post REQ-001, restart, accept Maria's reply, and post again | Open request and pending alerts restored. New request uses REQ-002. | REQ-001 reopened with D002 and D009 waiting. Maria's acceptance appeared in the inbox. The next request was REQ-002. | [Pass](../screenshots/tests/request-persistence.png) |
| 4 | Corruption detection | Try blood type XX and latitude abc, then restore the CSV | Startup reports corruption and leaves the CSV intact. Restored data loads. | Both variants stopped before the menu. The donor CSV hash stayed the same during each failed launch. Startup succeeded after restoration. | [Pass](../screenshots/tests/corruption-detection.png) |
| 5 | CSV round trip | Run CsvTest with a comma and embedded quotes | CSV quotes both fields and parsing recovers four values | Both output lines matched the expected round trip. | [Pass](../screenshots/tests/csv-round-trip.png) |

After separating the source folders, application-only compilation and combined application/test compilation succeeded with Java 17. All 14 automated test entry points and the CSV example completed successfully in an isolated temporary directory. This includes 100 system checks and 9 emergency workflow checks. Test file hashes matched their committed contents after relocation.
