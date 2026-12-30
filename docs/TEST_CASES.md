# Test cases for the reviewer feedback round (30 December 2026)

Executed automatically: UI and integration cases on BlueStacks (Android 9) against the local Firebase emulators, unit cases on the computer, rules cases against the Firestore emulator. None of these cases was executed by hand. The runs are in [TEST_EXECUTION_REPORT.md](TEST_EXECUTION_REPORT.md).

| ID | Feature | Level | Objective | Preconditions | Test data | Steps | Expected result | Actual result | Status | Evidence |
|---|---|---|---|---|---|---|---|---|---|---|
| PET-DEL-001 | Recycle Bin | UI | Undo restores a deleted task | Signed in; pet Milo; one task today | Task "Feed" | 1. Open the task. 2. Delete and confirm. 3. Tap Undo | The task is back in the list; deletedAt is removed in Firestore | Task shown again; the document has no deletedAt field | Pass | `RecordsFlowTest.undoBringsADeletedTaskBack` ([screen](screenshots/reviewer-feedback/after/after-phone-undo.png)) |
| PET-DEL-002 | Recycle Bin | UI | Two deletions in a row can both be recovered | Two open tasks | "Feed", "Brush" | 1. Delete both. 2. Open the bin. 3. Restore one. 4. Delete the other forever, first cancelling | Both listed with "30 days left"; restore, cancel and permanent deletion work | Both listed; Feed restored; Brush kept on Cancel and removed on confirm; bin empty | Pass | `RecordsFlowTest.afterTwoDeletionsBothWaitInTheBin` ([screen](screenshots/reviewer-feedback/after/after-phone-recycle-bin.png)) |
| PET-DEL-003 | Recycle Bin | UI | A deleted pet returns with its own records | Pet with a task | Pet "Milo" | 1. Delete the pet. 2. Restore it from the bin | The pet and the task deleted with it return | Pet and task visible again | Pass | `RecordsFlowTest.aDeletedPetComesBackWithItsTasks` ([screen](screenshots/reviewer-feedback/after/after-phone-recycle-bin.png)) |
| PET-DEL-004 | Recycle Bin | Integration | Only records older than 30 days are purged | Deleted records of different ages | 29, 30 and 31 days | Run the clean-up | Expired records are removed, younger ones stay | Records at and past 30 days removed, younger kept | Pass | `RecordsIntegrationTest.theCleanUpRemovesOnlyWhatIsOlderThanThirtyDays` |
| PET-DEL-005 | Recycle Bin | Integration | Permanent deletion does not touch spending | Pet with task and expense | Pet "Milo" | Delete the pet forever | Pet and care records removed; the expense stays | As expected | Pass | `RecordsIntegrationTest.deletingForeverRemovesThePetAndItsRecordsButNotItsExpenses` |
| PET-DEL-006 | Recycle Bin | Rules | The server refuses a wrong expiry date | Firestore emulator with the rules | expireAt other than deletedAt + 30 days | Write the record | Write denied | Denied for pets, tasks, routines, completions, expenses and places | Pass | `firestore.rules.test.js: "a record can be moved to the bin for exactly 30 days"` |
| SCH-DAY-001 | Daily schedule | UI | Move between days; status is shared with the task list | Tasks today and tomorrow | "Feed", "Vet" | 1. Open Daily. 2. Tick Feed. 3. Next day. 4. Next day again. 5. Today | Each day shows only its own tasks; an empty day says so; the tick is stored | As expected; completed = true in Firestore | Pass | `RecordsFlowTest.theDailyViewMovesBetweenDaysAndSharesTheTaskStatus` ([screen](screenshots/reviewer-feedback/after/after-phone-schedule-day.png)) |
| SCH-DAY-002 | Daily schedule | UI | A tap on the week strip opens that day | Tasks on two days of this week | "Feed", "Vet" | 1. Open Daily. 2. Tap the other day | Only the task of that day is listed and the day is marked | As expected | Pass | `RecordsFlowTest.aTapOnTheWeekStripOpensThatDay` ([screen](screenshots/reviewer-feedback/after/after-phone-schedule-day.png)) |
| SCH-DAY-003 | Daily schedule | UI | A new task starts on the day being viewed | Daily view on tomorrow | - | Tap Add task | The form shows tomorrow's date | Tomorrow's date shown | Pass | `RecordsFlowTest.aTaskAddedInTheDailyViewStartsOnThatDay` ([screen](screenshots/reviewer-feedback/after/after-phone-schedule-day.png)) |
| SCH-WEEK-001 | Weekly schedule | UI | A week shows seven days; viewing writes nothing | Tasks this week and next week | "Feed", "Vet" | 1. Open Weekly. 2. Next week | Monday to Sunday with counts; next week shows Vet; still two task documents | As expected | Pass | `RecordsFlowTest.theWeeklyViewShowsSevenDaysAndAnotherWeek` ([screen](screenshots/reviewer-feedback/after/after-phone-schedule-week.png)) |
| SCH-WEEK-002 | Weekly schedule | Unit | Week limits, month ends, leap days and clock changes | - | 13 date cases | Run ScheduleTest | All dates fall on the right day | 13 of 13 passed | Pass | `ScheduleTest` |
| RTN-HIS-001 | Routine history | UI | Show completions by day and by week | Routine with completion records | Breakfast, daily 7:30 | 1. Open History. 2. Switch to Weekly | Daily timeline, newest first; weekly grid of completed days | As expected | Pass | `RecordsFlowTest.routineHistoryShowsDaysAndWeeks` ([screen](screenshots/reviewer-feedback/after/after-phone-routine-history.png)) |
| RTN-HIS-002 | Routine history | UI | A routine without completions | No records | - | Open History | Empty message, no Daily/Weekly switch | As expected | Pass | `RecordsFlowTest.routineHistoryWithoutRecordsSaysSo` |
| EXP-CRUD-001 | Expenses | UI | Validate, save, change and delete an expense | Pet Milo | Empty form; 0; 45.50 USD | 1. Save empty. 2. Amount 0. 3. Valid data. 4. Edit. 5. Delete | Field errors; saved with exact amount; edited total; moved to the bin | As expected; amountMinor = 4550 | Pass | `RecordsFlowTest.anExpenseIsCheckedSavedChangedAndDeleted` ([screen](screenshots/reviewer-feedback/after/after-phone-expense-edit.png)) |
| EXP-SUM-001 | Expenses | UI | A shared purchase is split between pets | Milo and Biscuit | 50.00 for both, 7.00 for Biscuit | Compare the overview with each pet | 57.00 in total; Milo 25.00; Biscuit 32.00 | 57.00, 25.00 and 32.00 shown | Pass | `RecordsFlowTest.aSharedExpenseIsSplitOnThePetsPage` ([screen](screenshots/reviewer-feedback/after/after-phone-expenses.png)) |
| EXP-SUM-002 | Expenses | UI | The pet chips choose whose spending is shown | Two pets with expenses | 50.00 and 7.00 | 1. Tap Biscuit. 2. Rotate. 3. Tap All pets | 7.00, still 7.00, then 57.00 | As expected | Pass | `RecordsFlowTest.thePetChipsChooseWhoseSpendingIsShown` ([screen](screenshots/reviewer-feedback/after/after-phone-pet-expenses.png)) |
| EXP-SUM-003 | Expenses | Unit | Splitting loses no cent; currencies stay separate | - | e.g. 10.00 for three pets | Run ExpensesTest | Shares add up to the amount; one total per currency | 9 of 9 passed | Pass | `ExpensesTest` |
| EXP-FRM-001 | Expenses | UI | Extra fields follow the category | Expense form | Medication, then Food | 1. Choose Medication, enter a dosage. 2. Rotate. 3. Choose Food | Dosage appears, survives rotation, then hides | As expected | Pass | `RecordsFlowTest.theCategoryDecidesTheExtraFieldsAndTheFormSurvivesATurn` ([screen](screenshots/reviewer-feedback/after/after-phone-expense-edit.png)) |
| PET-HLT-001 | Pet health | UI | Add and remove allergy, vaccination and toy | Pet Milo | Chicken; Rabies; Red ball | 1. Add each. 2. Save. 3. View. 4. Remove the toy | Required fields checked; entries stored and shown; only the toy removed | As expected | Pass | `RecordsFlowTest.allergyVaccinationAndToyAreAddedShownAndRemoved` ([screen](screenshots/reviewer-feedback/after/after-phone-pet-details-health.png)) |
| PET-HLT-002 | Pet health | Integration | Pets saved by the earlier version still open | Pet without the new lists, pet with null lists | - | Load both | Empty lists, no error | As expected | Pass | `RecordsIntegrationTest.aPetFromBeforeThisVersionStillLoads` |
| HOM-NAV-001 | Home | UI | Home opens a pet and the profile | Pet Milo | - | 1. Tap Milo. 2. Back. 3. Tap the profile button | Pet details, then the profile | As expected | Pass | `RecordsFlowTest.homeOpensAPetAndTheProfile` ([screen](screenshots/reviewer-feedback/after/after-phone-home.png)) |
| GEO-SRC-001 | Geotagging | UI | Typing does not send address requests | Add place form | "Shwedagon Pagoda" | Type the text and wait 2 seconds | No search starts until the arrow or search key is used | No status and no results shown | Pass | `PlacesTest.typingAnAddressDoesNotSearchByItself` ([screen](screenshots/reviewer-feedback/after/after-phone-place-edit.png)) |
| GEO-MAP-001 | Geotagging | UI | Adding places does not freeze the app | Places screen | 12 places | Add 12 places one after the other, each with its map | Every form closes and the list shows the new place | All 12 places saved, app responsive. The earlier freeze was rare, so a pass is not a proof | Pass | `PlacesTest.addingManyPlacesNeverFreezesTheApp` ([screen](screenshots/reviewer-feedback/after/after-phone-places.png)) |
| GEO-SRC-002 | Geotagging | Unit | The same address is listed once | - | Reply with a repeated address | Run NominatimParserTest | Two different addresses from three entries | 2 results | Pass | `NominatimParserTest.theSameAddressIsListedOnce` |
| SEC-ISO-001 | Data privacy | Integration | No access to another user's expenses and bin | Two accounts | - | Sign in as the second user and read the first user's data | PERMISSION_DENIED | PERMISSION_DENIED for both collections | Pass | `RecordsIntegrationTest.anotherUserSeesNeitherExpensesNorTheBin` |

## Not executed

| ID | Feature | Objective | Status |
|---|---|---|---|
| TOY-PHO-001 | Pet health | Add a photo to a favourite toy through the system photo picker | Not tested |
| PET-DEL-007 | Recycle Bin | Automatic removal by a Firestore TTL policy | Not tested |
| ACC-SCR-001 | Accessibility | Use the main screens with TalkBack | Not tested |
| OFF-SYN-001 | Data storage | Change data without internet and synchronise later | Not tested |
| GEO-GPS-001 | Geotagging | Current position from a real GPS receiver | Not tested |

## Requirement traceability

| Requirement | Implementation | Test cases | Screens | Status |
|---|---|---|---|---|
| Registration and login | ui/auth/, AuthRepository, UserRepository | AuthFlowTest (5); manual Tests 1-5 | login, register | Tested |
| Create, edit and delete pets | PetEditActivity, PetRepository, RecycleBinRepository | PetAndTaskEditTest, PetAndTaskFlowTest, PET-DEL-003; manual Tests 7-10 | pets, pet-edit | Tested |
| Create, edit and delete care tasks | TaskEditActivity, TaskRepository, RecycleBinRepository | PetAndTaskEditTest, PET-DEL-001, PET-DEL-002; manual Tests 11-13, 16 | task-edit, delete-dialog | Tested |
| Complete tasks | TaskRepository.setCompleted, TaskSwipeCallback | PetAndTaskFlowTest, SwipeWithAnimationsTest; manual Tests 14-15 | tasks | Tested |
| Create, edit and delete care routines | RoutineEditActivity, RoutineRepository, RoutineGenerator | RoutineTasksTest, FormFixesTest; manual Tests 17-19, 30 | routines, routine-edit | Tested |
| SMS delegation | SmsDelegationActivity | SmsDelegationTest (4); manual Tests 20-21 | sms | Tested |
| Geotagging | ui/places/, map/, geo/, PlaceRepository | PlacesTest, GEO-SRC-001, GEO-SRC-002, GEO-MAP-001; manual Tests 22-26 | places, place-edit | Tested |
| Data storage and privacy | data/repository/, firestore.rules | Firestore rules tests, SEC-ISO-001, PET-DEL-006 | - | Tested |
| External services | CloudinaryClient, NominatimGeocoder, MapSetup | CloudinaryClientTest, NominatimParserTest, GEO-SRC-002 | place-picker | Tested |
| Reminders | notifications/ | NotificationTest (5); manual Test 28 | - | Tested |
| Recover deleted data (30 days) | bin/, RecycleBinActivity | PET-DEL-001 to PET-DEL-006 | undo, recycle-bin | Tested |
| Daily and weekly schedule | schedule/, ScheduleAdapter, DayStrip | SCH-DAY-001 to -003, SCH-WEEK-001, -002 | schedule-day, schedule-week | Tested |
| Routine history | RoutineHistoryActivity, HistoryAdapter | RTN-HIS-001, RTN-HIS-002 | routine-history | Tested |
| Expenses, overall and per pet | expenses/, ui/expenses/, ExpenseRepository | EXP-CRUD-001, EXP-SUM-001 to -003, EXP-FRM-001 | expenses, pet-expenses | Tested |
| Allergies, vaccinations, favourite toys | PetHealthEditor, HealthSection | PET-HLT-001, PET-HLT-002 | pet-details-health | Tested |

"Manual Tests" refers to the 30 tests done by hand on 23 December 2026 on the version of that day; they were not repeated by hand. "Tested" means the named automated tests passed in this round. `CloudinaryIntegrationTest` was not part of it, because it uses the real Cloudinary account.
