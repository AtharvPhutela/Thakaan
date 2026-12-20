# Thakaan — Ticket Tracker

Generated from `docs/Thakaan — Build Map v1.md` (81 tickets: #1 to #65 from the first build, #66 to #74 added in December 2026 for riding safety and budget phones, #75 to #77 for pedestrians, #78 to #81 the planned iQOO Builders Cup extensions). Updated 17 Dec 2026. Tick a box only when the ticket's **Done when** passes its own **Test**. Golden rule: don't start a ticket until its blockers are ticked.

Owner: A = Body, B = Brain + World, C = Systems + Demo, all = shared. Priority: 🟥 CORE · 🟨 SUPPORTING · ⬜ SEED. Light: ⚪ PRE-BUILD · 🟢 GREEN · 🔴 RED-OK.

**Status note:** `[~]` = code written and laptop unit tests green (629 on 20 Dec 2026), but the device-only part (camera, GNSS, light sensor, speech, haptics, a real ride, a real budget phone, human-in-the-loop) is untested. #41 is `[x]` because its Test runs on the laptop (1,500 random degraded shifts, guard-off-must-fail proofs). Tickets 9-11, 13-21, 24-27, 29, 32-40, 42, 46-48, 50, 54 are in this state. What the first test phone showed, and what the emulator showed in December, is in the Product Bible's "Build status" table.


## Phase 0: Pre-build decisions and foundations

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 1 | Scope and submission lock (name and entry locked: Road Safety Innovation Challenge 2027, Theme 2; roles and demo teammate still open) | all | 🟥 CORE | ⚪ PRE-BUILD | before coding | — |
| [~] | 2 | Loaner smoke test (10 of 11 items measured on the first test phone, GNSS L5 needs an outdoor re-run; repeat on a budget phone in #74) | all | 🟥 CORE | 🔴 RED-OK | first hour | — |
| [ ] | 3 | Screen mirror and adb loop rehearsed | all | 🟥 CORE | ⚪ PRE-BUILD | CP-A | — |
| [x] | 4 | Assets pre-fetched | all | 🟥 CORE | 🟢 GREEN | first Green window | — |
| [~] | 5 | App skeleton, sensor hub and provenance (10-min run OK for IMU + light, all REAL; GNSS stream needs outdoor check; battery-saver lock settings by hand) | C | 🟥 CORE | 🔴 RED-OK | CP-A | #2 |
| [x] | 6 | Inference seam and Diagnostics screen | C | 🟥 CORE | 🟢 GREEN | CP-A | #5 |
| [~] | 7 | Stream recorder and replay harness (unit tests + phone replay verified; 5-min walking recording still to do) | C | 🟥 CORE | 🔴 RED-OK | CP-A | #5 |

## Phase 1: Fingertip PPG (the heart spine)

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 8 | Camera2 lock and torch capture | A | 🟥 CORE | 🔴 RED-OK | CP-A | #5 |
| [~] | 9 | PPG signal pipeline to heart rate | A | 🟥 CORE | 🔴 RED-OK | CP-A | #8 |
| [~] | 10 | Signal-quality gates and retry UX | A | 🟥 CORE | 🔴 RED-OK | CP-A | #9 |
| [~] | 11 | Quick and full checks | A | 🟥 CORE | 🔴 RED-OK | CP-A | #10 |
| [~] | 12 | Thermal guard for captures | A | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #11 |

## Phase 2: Motion and context

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 13 | Activity, workload and mode detection | B | 🟥 CORE | 🔴 RED-OK | CP-A | #5, #7 |
| [~] | 14 | Stop detector and posture clock | B | 🟥 CORE | 🔴 RED-OK | CP-A | #13 |
| [~] | 15 | Collapse detection with countdown | B | 🟥 CORE | 🔴 RED-OK | CP-A | #14 |

## Phase 3: Environment and exposure

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 16 | Sun / shade state (E1) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #2, #5 |
| [~] | 17 | Irradiance and sun dose (E15, E2) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #16 |
| [~] | 18 | Weather cache and local air temperature (E9, E16) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #4, #5 |
| [~] | 19 | Apparent wind and Liljegren WBGT (E17, E18) | B | 🟥 CORE | 🟢 GREEN | CP-A | #4, #17, #18 |
| [~] | 20 | Rest ledger and drink log (E7, E8) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #14, #16 |
| [~] | 21 | GNSS sky view (E12, E13, E14) | B | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #2, #16 |

## Phase 4: Body model

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [x] | 22 | ECTemp core filter and test vectors | A | 🟥 CORE | 🔴 RED-OK | CP-A | #4, #6 |
| [~] | 23 | Personalisation, gating and start-of-shift | A | 🟥 CORE | 🔴 RED-OK | CP-B | #22, #11 |
| [~] | 24 | Gagge / PHS heat-balance prior | A | 🟥 CORE | 🔴 RED-OK | CP-B | #13, #17, #18, #19, #22 |
| [~] | 25 | Hydration deficit (P15) | A | 🟥 CORE | 🔴 RED-OK | CP-B | #20, #24 |
| [~] | 26 | Excess HR and idle-state drift (P9, P10) | A | 🟥 CORE | 🔴 RED-OK | CP-B | #14, #23, #24 |
| [~] | 27 | Sit-to-stand and perfusion collapse (P13, P17) | A | 🟥 CORE | 🔴 RED-OK | CP-B | #11, #14 |
| [~] | 28 | Onboarding and cool baseline | A | 🟥 CORE | 🔴 RED-OK | CP-B | #11, #27 |
| [~] | 29 | Adaptive R and drift handling | A | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #26 |
| [~] | 30 | Chest SCG (P3) | A | 🟨 SUPPORTING | 🟢 GREEN | Stretch | #6, #13 |
| [~] | 31 | Face rPPG and forehead thermistor (P1, P14) | A | ⬜ SEED / PITCH-ONLY | 🟢 GREEN | Stretch | #6, #8 |

## Phase 5: Brain battery

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 32 | Tremor hold (N9) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #13 |
| [~] | 33 | Fitts tapping (N4) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #5 |
| [~] | 34 | Speech code (N3) | B | 🟨 SUPPORTING | 🟢 GREEN | CP-B | #6 |
| [~] | 35 | Symptom tap (N10) | B | 🟥 CORE | 🔴 RED-OK | CP-A | #5 |
| [~] | 36 | CUSUM engine and context prior | B | 🟥 CORE | 🔴 RED-OK | CP-B | #28, #32, #33 |
| [~] | 37 | Gait instability (N1) | B | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #13, #36 |
| [~] | 38 | Riding smoothness and brief PVT (N2, N11) | B | 🟨 SUPPORTING | 🔴 RED-OK | Stretch | #36 |

## Phase 6: Risk engine, alerts and safety

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 39 | Thakaan Strain Score and anchored levels | C | 🟥 CORE | 🔴 RED-OK | CP-A (v1), CP-B (full) | #11, #19, #20, #35 |
| [~] | 40 | Alert ladder | C | 🟥 CORE | 🔴 RED-OK | CP-A | #15, #39 |
| [x] | 41 | Safety-invariant property test | C | 🟥 CORE | 🟢 GREEN | CP-B | #39 |
| [~] | 42 | Safety checks tab with guard switches | C | 🟥 CORE | 🔴 RED-OK | FINAL | #6, #41 |
| [~] | 43 | Cooling coach | C | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #11, #40 |
| [~] | 44 | Strain forecast | C | 🟨 SUPPORTING | 🟢 GREEN | Stretch | #39 |
| [~] | 45 | Quick-check flow | C | 🟥 CORE | 🔴 RED-OK | CP-A | #11, #32, #33, #35, #39 |

## Phase 7: Chhaya Route

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 46 | OSM bundle and offline graph | B | 🟥 CORE | 🟢 GREEN | CP-B | #4 |
| [~] | 47 | Computed shadow layer | B | 🟥 CORE | 🟢 GREEN | CP-B | #46 |
| [~] | 48 | Strain-aware routing | B | 🟥 CORE | 🔴 RED-OK | CP-B | #39, #47 |
| [~] | 49 | Chhaya map screen | B | 🟥 CORE | 🔴 RED-OK | CP-B | #48 |
| [~] | 50 | Light-map logging and aggregation | B | 🟨 SUPPORTING | 🔴 RED-OK | CP-B | #16, #21, #46 |
| [ ] | 51 | Recorded ride and 20x replay | B | 🟥 CORE | 🔴 RED-OK | CP-B | #7, #49 |

## Phase 8: Systems, screen mirror and console

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [ ] | 52 | Screen mirror live during Red Light | C | 🟥 CORE | 🔴 RED-OK | CP-A | #3, #5 |
| [~] | 53 | Supervisor console | C | 🟥 CORE | 🟢 GREEN | CP-B | #39, #52 |
| [~] | 54 | Hash-chained exposure log and verifier | C | 🟥 CORE | 🔴 RED-OK | FINAL | #39, #53 |
| [~] | 55 | Provenance chips everywhere | C | 🟥 CORE | 🔴 RED-OK | FINAL | #5, #49, #53 |
| [~] | 56 | Airplane-mode proof | C | 🟥 CORE | 🔴 RED-OK | CP-B | #40, #48 |

## Phase 9: Optional and cut-first

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 57 | Gemma coach and explainer (optional; template lines are the fallback, and what alerts use) | all | 🟨 SUPPORTING | 🟢 GREEN | Stretch | #4, #6, #39 |
| [~] | 58 | Breathing-dose card | all | ⬜ SEED / PITCH-ONLY | 🔴 RED-OK | Stretch | #11, #13, #18 |
| [~] | 59 | Flood reports and crew mesh | all | ⬜ SEED / PITCH-ONLY | 🔴 RED-OK | Stretch | #48, #53 |

## Phase 10: Proof and demo (do not skip)

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 60 | Metrics table (the first table was not carried into this repository; figures and their state are in the Product Bible; no held-out session exists) | C | 🟥 CORE | 🔴 RED-OK | CP-B | #11, #39, #48 |
| [ ] | 61 | Demo built and rehearsed (2-minute road-safety run, script in docs/road-safety/README.md) | C | 🟥 CORE | 🔴 RED-OK | FINAL | #42, #45, #51, #56 |
| [~] | 62 | Limitations and reviewer answers (written in the Product Bible and on the deck; Done-when needs each teammate to answer cold, and 'who pays' is undecided) | C | 🟥 CORE | ⚪ PRE-BUILD | CP-A | — |
| [ ] | 63 | Demo video | C | 🟥 CORE | 🔴 RED-OK | FINAL | #61 |
| [x] | 64 | Idea document and pitch deck (docs/road-safety/, both printed to PDF) | C | 🟥 CORE | 🔴 RED-OK | FINAL | #60, #61, #62 |
| [ ] | 65 | Real-worker feedback | C | 🟨 SUPPORTING | ⚪ PRE-BUILD | FINAL | — |

## Phase 11: Riding safety (December 2026)

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 66 | Spoken pull-over guard (seen on a simulated ride on the emulator; never on a real bike) | all | 🟥 CORE | n/a | FINAL | #14, #39 |
| [~] | 67 | Road-crash detection (laptop tests incl. a crash through the shift engine; no real crash or staged drop) | all | 🟥 CORE | n/a | FINAL | #15 |
| [~] | 68 | Get-Up Vote (laptop tests; not tried with a person) | all | 🟥 CORE | n/a | FINAL | #15 |
| [x] | 69 | Escalation ladder (a fall with no answer reached crew, supervisor, SMS and 112 on the emulator) | all | 🟥 CORE | n/a | FINAL | #53, #68 |
| [~] | 70 | Sharing rules in the worker's words (laptop tests; console and mesh not checked end to end) | all | 🟨 SUPPORTING | n/a | FINAL | #52 |
| [x] | 71 | Drink, rest and check-in reminders (laptop tests prove they never change a level) | all | 🟨 SUPPORTING | n/a | FINAL | #20, #39 |
| [~] | 72 | Optional watch companion (builds, tests pass; never on a real watch) | all | ⬜ SEED | n/a | Stretch | #15, #26 |

## Phase 12: Budget phones (December 2026)

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 73 | Run on any Android 8.0+ phone: every model on the CPU, the NPU, GPU and Gemma paths gated to 64-bit Android 13+ (done on an Android 8.0 emulator with 2 GB of memory; not on a real phone) | all | 🟥 CORE | n/a | FINAL | #5, #6 |
| [ ] | 74 | Timed on a real budget phone | all | 🟥 CORE | n/a | Stretch | #73 |

## Phase 13: Pedestrians (December 2026)

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [~] | 75 | Wrong-way warning (a GPS ride the wrong way down a real one-way street warned on the emulator; never on a real street) | all | 🟥 CORE | n/a | FINAL | #46, #66 |
| [~] | 76 | 30 km/h pedestrian zones (a 45 km/h GPS pass through a bus stop warned on the emulator; never on a real street) | all | 🟥 CORE | n/a | FINAL | #46, #66 |
| [~] | 77 | "Someone is hurt" button (alert passed between two emulators over emulated Bluetooth; never between two phones) | all | 🟥 CORE | n/a | FINAL | #53, #69 |

## Phase 14: iQOO Builders Cup (Dec 26–27, Bengaluru) — iQOO 16 Extensions

Target extensions building on the Oct 2026 baseline above for the **iQOO Builders Cup | India Edition** (`Teams of 1 to 3`, `Build on Mobile`) on **iQOO 16**. Nothing in Phase 14 is built in Kotlin yet (`[ ]`). These four were numbered #66 to #69 when they were first planned; they were renumbered to #78 to #81 when the riding-safety work took #66 to #77.

| Done | # | Ticket | Owner | Priority | Light | Checkpoint | Blocked by |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [ ] | 78 | Pupil constriction + 165Hz smooth-pursuit dot (OLED + front camera, shade-gated) | B | 🟥 CORE | 🔴 RED-OK | Builders Cup | #31, #36 |
| [ ] | 79 | Hydration by camera (CCT-calibrated urine colour, skin-pinch video, bottle photo) | A | 🟨 SUPPORTING | 🔴 RED-OK | Builders Cup | #16, #25 |
| [ ] | 80 | Measured sky-dome shade (ultrawide camera NPU sky/building/ground + BLE mesh grid) | B | 🟥 CORE | 🟢 GREEN | Builders Cup | #47, #59 |
| [ ] | 81 | Ultrasonic fingerprint sweat proxy (`EXPERIMENTAL`, raise-only, PPG cross-check) | A | ⬜ SEED / EXPERIMENTAL | 🔴 RED-OK | Builders Cup | #8, #39 |

## App experience (not Build Map tickets)
The tabs, the Ride panel for delivery partners, the shift panel (scheduled checks and outlook), Quick check by kind of work and the clean-reading wording rule are described in `Thakaan — Product Bible.md` ("Worker panels and the app experience"). They are built with laptop tests green and seen on the first test phone only in part (see the Product Bible's "Build status" table). They touch #60 (face check numbers still unreferenced), #61 (the demo now centres on the Ride panel) and #62 (new limits). Nothing here is ticked `[x]`.
