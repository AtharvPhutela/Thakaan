# Thakaan — project guide

Thakaan (थकान) is an on-device, offline Android app (Kotlin + Compose) that turns an outdoor worker's phone into a personal heat-strain guardian: it senses body, brain and sun, fuses them into one Strain Score (TSS), and routes the worker to shade and water (Chhaya Route) before heat takes them down. For delivery riders it also says aloud when to pull over, detects a crash and climbs a help ladder (crew, supervisor, SMS, 112). It runs on any Android 8.0+ phone, 32-bit or 64-bit, with every model able to run on the CPU; on a 64-bit Android 13+ phone such as the **iQOO 16** the small models can also use the NPU and GPU, and a Gemma language model can phrase alert text. It has two targets: the Road Safety Innovation Challenge 2027 (Theme 2: protecting two-wheeler riders; see `docs/road-safety/`), and the **iQOO Builders Cup | India Edition** (Finale Dec 26–27, Bengaluru; Build on Mobile, Teams of 1 to 3) on the **iQOO 16**, built on the 48-hour iQOO Hackathon 2026 Grand Finale baseline (Bengaluru, 9 to 11 Oct, iQOO 15).

## iQOO Builders Cup Targets (iQOO 16 Extensions, tickets #78 to #81)

1. **Pupil + 165Hz smooth-pursuit test:** Controlled OLED flash + front camera measures pupil constriction/recovery in shade; 165Hz OLED dot adds smooth-pursuit tracking (~5 s, no typing, new Brain evidence family).
2. **Hydration by camera:** Urine colour photo white-balanced with the CCT sensor, skin-pinch recovery video, and bottle-level photo updating the drink ledger without taps.
3. **Measured sky-dome shade:** Ultrawide camera segments sky, buildings, and ground on NPU to measure sun exposure and surface radiant load, writing corrections to the shade grid and spreading live street-level heat maps over BLE crew mesh.
4. **Ultrasonic fingerprint sweat proxy (`EXPERIMENTAL`):** Sub-surface wet-finger scan for sweat/moisture (and optional pulse cross-check vs camera PPG); must carry `EXPERIMENTAL` provenance and **may only raise a level, never lower it**.

## Source of truth (read these, do not guess)

| File | Use it for |
| --- | --- |
| `docs/Thakaan — Product Bible.md` | Intent, vectors (P/N/E ids), formulas, UX, demo, privacy. Source of truth on **why**. |
| `docs/Thakaan — Product Bible, Simplified.md` | Same product, plain words + technical view + decoder. Reflects Bible v4. |
| `docs/Thakaan — Build Map v1.md` | 77 tickets (#1 to #77) with Build / Watch out / Test / Done when. Source of truth on **execution order**. |
| `docs/TICKETS.md` | Live checklist of all tickets (status, owner, blockers). Update it as tickets land. |

When bible and build map disagree: bible wins on intent, build map wins on execution. Where a document and the code disagree, the code wins; fix the document.

## Non-negotiable invariants (every change is checked against these)

1. **Phone only, on-device, offline.** No wearable, no cloud in the core loop. No network call may exist on the core path (fonts, tiles, analytics included). The app declares no `INTERNET` permission; caches are prepared on the laptop.
2. **Strain, not temperature.** UI shows Cool / Warming / Strained / Danger. Never display a body-temperature number.
3. **Fail safe: losing or degrading information may NEVER lower the level.** Missing/stale HR, lost GNSS (unknown shade = sun), blocked light sensor, model unavailable → level holds or rises. If the safety property test (#41) fails, fix the engine, never the test.
4. **Act early.** Core-temperature anchors fire at ≤ 38.5 °C (38.0 °C before acclimatisation). No action ever waits for an estimate above 39 °C. An independent HR rule (sustained rest HR > 90 to 100 bpm) backs it up.
5. **The model never changes a level or an alert.** Alert lines are fixed templates from the risk engine's decision, checked by a wording guard. Gemma (optional, 64-bit Android 13+ only) may only re-word a template line from a fixed action set; its line is dropped if it changes the action or the minutes, adds a number or reassures, and the template is the fallback.
6. **Provenance on every reading:** `REAL | REPLAY | SIMULATED`, stamped at the sensor hub, inherited by anything computed from it. Replay must never show as REAL.
7. **Worker owns the data.** Raw physiology (HR, HRV, core trend, brain scores, symptoms) never leaves the phone. Camera frames and audio are RAM-only. Supervisor console sees levels, never raw HR/voice.
8. **Never block the job.** Navigation/delivery flow stays usable; Thakaan sits on top.
9. **Every alert names one action, speaks it in the worker's language (hi/kn/ta/te/en), and shows its time cost.**
10. **Heat-strain wellbeing tool, not a medical device.** State limits honestly; ECTemp is patent-covered (US 10,702,165) so commercial use needs a licence.

## Things the docs flagged as traps

- Never use the phone body temperature as a globe thermometer (dropped in v3). Never use the ACSM87 WBGT formula by day; use Liljegren (`lwbgt` via NDK/JNI).
- Match published ECTemp equations exactly (Q = 0.000484, R = 356.4544, NIS gate 3.84) and pass all 7 cases in `ectemp_vectors.json` **with personalisation off** before personalising. Reference vectors assume a reading every minute; Thakaan gets them at stops, so variance must grow (never shrink) across gaps and that needs its own tests.
- Never compute RMSSD from < 60 s of clean PPG. Compare HR only at the same state and time-since-stop; down-weight the first 30 s after a posture change.
- Brain scores are compared only to the same worker on the same phone, same placement (pocket vs hand gait), same time of day. Touch timestamps come from `MotionEvent` event time, not UI callbacks.
- Every model must run on the CPU: the app must run on budget Android 8.0+ phones, 32-bit included. The NPU (QNN), the GPU delegate and Gemma are optional extras that load only on a 64-bit Android 13+ phone (`ModelHost.acceleratorsSupported`); never make a feature depend on them.
- A model session that loads without throwing may still be on CPU; read the delegated-ops count ("N/N ops on NPU").
- Phone battery savers kill background work: foreground service, battery unrestricted, app locked in Recents.
- A check that cannot fail proves nothing: every safety check needs a hidden guard switch that turns it red.
- Hash chain proves entries were not edited after recording, not that the observation was true. Say so.

## Team and ownership (Build Map "Roles")

- **A, Body:** PPG, ECTemp, heat-balance prior, body vectors: #8–#12, #22–#31
- **B, Brain + World:** motion, environment, brain battery, Chhaya Route: #13–#21, #32–#38, #46–#51
- **C, Systems + Demo:** skeleton, risk engine, safety checks, screen mirror, console, metrics, demo: #5–#7, #39–#45, #52–#56, #60–#65. C also guards the held-out session for #60.
- **Shared:** riding safety, budget phones and pedestrians, #66–#77.
- **iQOO Builders Cup extensions (#78–#81):** pupil + smooth-pursuit test B, hydration by camera A, sky-dome shade B, ultrasonic sweat proxy A.
- Roles are not yet assigned to names.

## Working rules

- **Golden rule:** do not start a ticket until its blockers pass their own Test. "Mostly works" is not done. Tickets are in strict dependency order (`Blocked by` only points lower).
- Work one ticket at a time: load the ticket, check its blockers, build, run the ticket's Test, and tick `docs/TICKETS.md`.
- Priority: 🟥 CORE first (the spine), 🟨 SUPPORTING after the spine works end to end, ⬜ SEED token only. Phase 9 is cut first when time runs out.
- Light tags (⚪ PRE-BUILD, 🟢 GREEN, 🔴 RED-OK) come from the first build event and are kept as history.
- Before calling a change done: `./gradlew :app:testDebugUnitTest :app:lintDebug :wear:assembleDebug`. Lint must show no call too new for Android 8.0.
- Everything is demoable at each phase boundary. Prefer deterministic parts (routing) in the live demo; use REPLAY for the shift story.
- Keep the plain ECTemp path runnable behind a switch when adding the Gagge prior (#24).

## Code layout

```
app/                    Kotlin + Compose Android app (any Android 8.0+ phone; iQOO 16 target / iQOO 15 baseline, Android 16)
  core/                 provenance labels, Android version helpers (Compat.kt)   (#5, #73)
  sensorhub/            foreground service, provenance stamping, recorder/replay  (#5, #7)
  inference/            InferenceEngine seam: QNN / GPU / CPU back ends (the first two on 64-bit Android 13+ only),
                        ModelHost, where pushed model files live on the phone    (#6)
  ppg/ body/ brain/     fingertip PPG, ECTemp + Gagge/PHS, sleep clock, tremor/Fitts/speech/CUSUM
  face/ speech/         face check and riding camera, digit-code recogniser
  exposure/             E1/E15/WBGT/GNSS sky view, rest + drink ledgers
  motion/               activity, stops, collapse countdown, road crash, Get-Up Vote (#13–#15, #67, #68)
  ride/                 pickup check rules, pull-over guard, ride monitor, low-sun glare, speed coach, be seen,
                        first-responder steps and Good Samaritan rights (#66, #77)
  risk/                 TSS, anchored levels, alert ladder, escalation ladder, optional Gemma phrasing,
                        safety invariant (#39–#42, #57, #69)
  chhaya/               graph, shade layers, strain-aware cost, map screen,
                        wrong-way warning, pedestrian zones                      (#46–#51, #75, #76)
  mesh/ audit/          Bluetooth LE crew mesh (floods, buddy alerts, hurt alerts), hash-chained log and signing (#77)
  shift/ settings/      shift runtime, reminders, onboarding, sharing rules      (#70, #71)
  wrist/                listener for the optional watch                          (#72)
  ui/                   Compose screens, incl. Diagnostics (ECTemp 7/7, Safety checks)
wear/                   optional Wear OS watch app                               (#72)
console/                local web view supervisor console + chain verifier       (#53, #54)
assets/                 ectemp_vectors.json, OSM graph, weather cache, lwbgt (#4)
tools/                  asset fetchers, shade precompute, model push, console server
docs/                   bibles, build map, TICKETS.md, road-safety/ (idea document, deck)
```

## Conventions

- Kotlin, coroutines/Flow for streams, Compose UI. Heavy DSP in Kotlin/NDK on the CPU; small models through LiteRT on the CPU everywhere, and on the NPU (QNN) or GPU on 64-bit Android 13+ phones; the optional LLM on the GPU via LiteRT-LM.
- UI: colour + shape + words for each level, ≥ 20 sp on the gauge, high-contrast light theme for sun, every prompt answerable by spoken "haan"/"nahi".
- Credit: "© OpenStreetMap contributors" wherever OSM data is shown. Water points are "listed, quality unverified" until riders confirm.
- Tests: property test for the safety invariant (#41) runs on the laptop in CI; ECTemp vectors run on-device and on the laptop.
- Do not commit model files, OSM extracts, or API keys (see `.gitignore`); stage them via adb and list them in `docs/ASSETS.md` (#4).
