# Thakaan — Product Bible

Team Bhole Chature · updated Dec 16, 2026 · iQOO Builders Cup extensions by Team Chole Bhature (Finale Dec 26–27, Bengaluru, Build on Mobile, Teams of 1 to 3) · Baseline v3 (11 Oct 2026) · @Ashish

**Version:** v4, updated to the as-built state on 16 Dec 2026. `docs/TICKETS.md` holds the live ticket state. Where this text or a deck disagrees with the code, the code wins.

**Lineage & scope:** The core offline Android codebase was built for the 48-hour iQOO Hackathon 2026 Grand Finale (9–11 Oct 2026, Bengaluru, iQOO 15). In December 2026 it was extended for the Road Safety Innovation Challenge 2027 (riding safety, budget phones and pedestrians: tickets #66 to #77). For the **iQOO Builders Cup · India Edition (Dec 26–27, Bengaluru)**, Thakaan also targets the **iQOO 16**—preserving the verified baseline while specifying four new phone-only hardware capabilities (pupil + 165Hz smooth-pursuit check, camera hydration, ultrawide sky-dome measured shade, and ultrasonic fingerprint sweat proxy: tickets #78 to #81). Where this text and `Thakaan — Build Map v1.md` disagree, this document wins on intent and the Build Map wins on execution order. Where either disagrees with what the phone has shown, `docs/DEVICE_RESULTS.md` and `docs/TICKETS.md` win on status.

## About this version

The first text of this bible described the product as designed. Since then the design moved to v3, most of it was built over 48 hours in Bengaluru as a heat-strain tool, and the build taught us where the design was wrong. In December 2026 (v4) the product was extended for the **Road Safety Innovation Challenge 2027, Theme 2: Protecting Two-Wheeler Riders and Pedestrians**, and made to run on budget phones. This version folds all of it in.

**Road-safety changes (v4, December 2026).** The heat-strain engine, sensing and routing are unchanged. What is new is listed here and described in "Riding safety".

- **Spoken pull-over guard** (`ride/RideGuard.kt`): while riding, drowsy eyes or a level of Strained or Danger make the phone say aloud to pull over, with the time it costs, and say it again a minute later if the rider is still moving.
- **Road-crash detection** (`motion/RideCrash.kt`): riding at 15 km/h or more, a hard impact, then still stopped 8 s later starts the spoken "are you OK" countdown.
- **Get-Up Vote** (`motion/GetUpVote.kt`): after an "I'm OK", steps, an upright phone and a quick reply decide whether to believe it.
- **Escalation ladder** (`risk/EscalationLadder.kt`): crew, supervisor, then an SMS to the emergency contact with 112 on screen, each step timed; silence always moves to the next person.
- **Sharing rules in the worker's own words** (`settings/SharingRules.kt`), and **drink, rest and check-in reminders** between alerts (`shift/ShiftReminders.kt`).
- **An optional Wear OS watch** (`wear/`) for wrist pulse and a second fall signal.
- **Budget phones:** the app installs on Android 8.0 and newer, 32-bit or 64-bit, and every model runs on the CPU there. The Qualcomm NPU and GPU paths and the on-device language model (Gemma) are kept for 64-bit Android 13+ phones such as the iQOO 16 and are never loaded on any other phone; alert lines are fixed templates either way. The debug APK is about 131 MB with those libraries (36 MB without them, 144 MB before the budget-phone work).

**Design changes (v2 to v3):**

- The 5-second reaction and speech tests are gone. The brain battery is now a tremor hold plus Fitts tapping (20 s), a digit code, a symptom tap, and a 3-minute PVT-B only to confirm a flag.
- The ECTemp filter uses the published sigmoid observation model, matches the seven reference vectors first, and is personalised only after that.
- WBGT is Liljegren (`lwbgt` through the NDK), never the ACSM87 formula by day. The phone's own body temperature is no longer used as a globe thermometer.
- HRV and PRV need at least 60 s of clean pulse. Windows under 60 s never produce RMSSD.
- Provenance (REAL, REPLAY, SIMULATED), the safety invariant, the hash-chained log and the honest limitations are core, not add-ons.

**Product changes (app experience).** The app is meant to feel like a real app a worker opens on the job, not a lab. See "Worker panels and the app experience".

- Four bottom tabs per kind of work, one calm design system, and every lab, recorder and developer tool moved into Settings.
- The worker says what job they do (delivery partner, construction, police or security, other gig work). The job decides the tabs and the Quick check steps.
- Delivery partners get a Ride panel: a pickup check that says fit to ride or rest, then a riding screen with turn-by-turn directions beside the live score, with the front camera switched on and off by speed and position.
- Everyone else gets a shift panel: scheduled checks with a reminder, the score, and the chance of reaching Strained in the next 20 minutes from heat, dust and the trend, with one line of advice.
- The worker never sees "not sure" wording. A clean number is shown only when the reading passed its gates; otherwise there is no number and one instruction.

**Numbers reported by hand.** Two numbers the team reported, fingertip pulse about 95% and shade more than 90%, are recorded here **as reported, with no log kept**, never as validated. The measured route trade-off (a minute or less of extra time for a few points of shade) is in the Chhaya section.

**Build decisions that differ from the first text** (each is marked **As built** where it applies):

- Routing is our own Dijkstra over an OSM-derived graph, not GraphHopper or Valhalla.
- Shade is computed ahead of time on the laptop, not measured, and ships as tables. Two layers exist: OSM footprints, and satellite building and canopy heights on an H3 res-11 grid.
- The spoken digit code uses an offline Vosk digit grammar. Whisper-tiny is an advisory second opinion in a lab screen only.
- The TSS weights are fixed, not fitted, and no probability calibration is applied yet.
- The four small learned models were trained on simulated data and run as shadow models. None decides a level.
- Riding smoothness (N2), passive touch drift (N5), confusion markers (N6) and the rotation advisor are not built.

**How to read status.** Three words are used on purpose:

- **Built:** code exists and laptop unit tests pass (620 test cases on 17 Dec 2026, plus the watch app's own tests).
- **Seen on the phone:** the first test phone, a high-end Android phone, showed it working.
- **Seen on the emulator:** an Android emulator showed it working in December 2026 (Android 16, and Android 8.0 with 2 GB of memory and 2 cores for the budget-phone build).
- **Not verified:** built, but a human, a reference device, a real ride or real outdoor conditions are still needed. Nothing in this class may be claimed as working.

A full status table is in "Build status as of 16 Dec 2026" near the end.

## Vision

Thakaan turns the phone an outdoor worker already carries into a personal heat-strain guardian: it senses the body, the brain and the sun, and steers the worker to shade and water before heat takes them down. Everything runs on the worker's own phone, offline, with no wearable and no `INTERNET` permission. For riders it also tells them by voice to pull over when riding has become unsafe, and gets help to them after a crash. It is targeted at the **iQOO Builders Cup · India Edition (Finale Dec 26–27, Bengaluru)** on the **iQOO 16** (building on our Oct 2026 iQOO 15 prototype).

- **One-liner:** A phone that feels your heat strain and routes you to shade before you collapse.
- **Tagline:** *Garmi se pehle, Thakaan.* (Before the heat gets you.)
- **Name:** Thakaan (थकान) means exhaustion; the product exists so the worker never reaches it.
- **Sub-product:** Chhaya Route (छाया, shade), strain-aware routing to shade and water.
- **Platform:** Any Android 8.0 or newer phone (32-bit or 64-bit ARM), including the budget phones delivery riders carry; every model can run on the CPU. On a 64-bit Android 13+ phone the small models can also use the NPU (QNN) or GPU, and Gemma can phrase alert lines, but nothing depends on them. Kotlin and Compose.
- **Target hackathon (iQOO):** **iQOO Builders Cup · India Edition** (**Finale Dec 26–27, Bengaluru**, *Build on Mobile · Teams of 1 to 3*) on **iQOO 16** (NPU On-Device AI, Prime Core CPU, 165Hz OLED, triple cameras + ultrawide + torch, 200 Hz IMU, light + CCT sensors, GNSS, mic, touchscreen, ultrasonic fingerprint sensor, BLE), OriginOS / Android 16+. (Oct 2026 baseline measured on iQOO 15 / Snapdragon 8 Elite Gen 5.)
- **Track (October hackathon):** `docs/DECISIONS.md` locked **HealthTech** on 10 Oct ("heat illness is an occupational-health emergency"; fallback Open Innovation). The Oct deck cover was labelled **Open Innovation**.
- **Challenge:** Road Safety Innovation Challenge 2027 (IIT Madras), **Theme 2: Protecting Two-Wheeler Riders and Pedestrians**. Thakaan protects app-based delivery riders on two-wheelers, and the pedestrians those riders could hit: a wrong-way warning on one-way streets, 30 km/h zones at crossings, bus stops, schools and markets, and a "Someone is hurt" button that calls 112 or 108, alerts nearby Thakaan phones over Bluetooth and shows the helper's legal rights (Build Map #75 to #77). The idea document and pitch deck are in `docs/road-safety/`.
- **Team:** Team Bhole Chature (Road Safety challenge): Arush Kumar Jain (team leader), Naman Bhandari and Bhavya Garg. Team Chole Bhature (iQOO hackathon and Builders Cup): Atharv Phutela, Bhavya Garg, Bhaskar Kumar Arya.
- **Framing:** a heat-strain wellbeing tool, not a medical device.

## Problem, Why Now, and Users

Heat hits judgement before it hits the body, so riders keep working until they collapse. They are paid per order, so every rest is lost income. City heat alerts say "it is hot today" and nothing about the person. Wearables (chest straps, patches, smartwatches) cost money they don't have and are uncomfortable in humid heat. At a red light over hot tarmac the wind that cools a moving rider disappears, and the body heats in seconds (riding is ~1.5 to 2.5 MET while moving, followed by sudden airflow loss at every stop).

- **Why now (policy & union gap):** Maharashtra's April 2026 heat SOP names gig and delivery workers and mandates rest from 12 to 4 pm on heat alerts, with water booths and shade. Reporting from Mumbai and Thane shows informal workers still rarely stop, and for gig workers the pressure comes directly from the app. Unions (**IFAT**, a federation launched in Mumbai) have asked for paid cooling breaks, water, shelters, an in-app heat-distress mechanism, and no penalty for stopping in a heatwave. The rules and the demands exist. Nothing measures one rider. Thakaan does.
- **The gap Thakaan fills:** a personal, real-time heat-strain signal plus one action with its time cost, routed to shade and water, with a tamper-evident compliance ledger instead of worker surveillance.

| User | Where the phone lives | What they need |
| --- | --- | --- |
| Delivery rider (scooter / motorcycle) | Handlebar mount, screen facing rider | A pickup check before riding, a spoken pull-over prompt when riding is unsafe, help after a crash, shaded routes and water stops |
| Construction worker | Pocket, put down at breaks | Break-time check-ins, rest pacing, collapse alarm |
| Traffic police, street vendors, farm workers | Pocket or hand | Exposure dose, rest prompts, collapse alarm |
| Site supervisor / fleet lead | Laptop + phone | Crew-level risk view without raw health data |

## The 12 rules Thakaan never breaks

These invariants hold for every feature; a change that breaks one needs a team decision. They are checked against every code change.

1. **Phone only.** No wearable, no external sensor, no cloud dependency for the core loop.
2. **On-device, offline.** All sensing, models, risk scoring, routing and alerts run on the phone. No network call may exist on the core path (fonts, tiles and analytics included). Network is used only to sync the shade map, weather and optional layers. **As built:** the app declares no `INTERNET` permission at all (checked with `dumpsys package` on the phone), and Chhaya re-routes with airplane mode on.
3. **Strain, not temperature.** The UI shows Cool, Warming, Strained and Danger, each with colour, shape and words. It never shows a body-temperature number.
4. **Sense when the body is still.** Heart checks fire at hand-overs, stops and breaks; motion sensors run continuously.
5. **Prevention over detection.** The best alert is a shaded route or a rest taken early, not an alarm at collapse.
6. **Act early.** Every core-temperature action fires at or below 38.5 °C (38.0 °C before acclimatisation). No action ever waits for an estimate above 39 °C, where the heart-rate method is weakest. An independent rule (sustained rest HR of 90 to 100 bpm or more) backs it up.
7. **The worker owns the data.** Raw physiology (HR, HRV, core trend, brain scores, symptoms) never leaves the phone. Camera frames and audio are RAM-only. The supervisor console sees levels, never raw HR or voice.
8. **Speak the worker's language.** Every instruction is spoken in Kannada, Hindi, Tamil, Telugu or English, short and actionable.
9. **Earnings-aware.** Every alert names one action and shows its time cost; detours are capped by current strain.
10. **Never block the job.** Navigation and the delivery flow always stay usable; Thakaan sits on top, not in the way.
11. **Fail safe.** Losing or degrading information may never lower the level. Missing or stale HR, lost GNSS (unknown shade counts as sun), a blocked light sensor, missing weather or an unavailable model all hold the level or raise it. If the safety property test fails, fix the engine, never the test.
12. **Provenance on every reading.** Each value carries REAL, REPLAY or SIMULATED, stamped at the sensor hub and inherited by anything computed from it. Replay never shows as REAL.

Two further rules sit beside these. The language model never changes a level: it only phrases what the risk engine decided, from a fixed action set, and template lines are the fallback (the lines alerts speak are fixed templates built from what the risk engine decided, and a wording guard checks any model line). And a check that cannot fail proves nothing, so every safety check has a hidden guard switch that turns it red.

## System architecture

Five sensor groups feed three detection layers; one strain score drives every action, all on the phone.

&#91;embedded content: Thakaan architecture · sensors to actions\]

E1 light readings and E12 sky-view readings also flow into the shared shade map that Chhaya Route uses, so every rider's ride improves everyone's routes. **As built:** the rider's own readings correct the computed layer on the phone; sharing shade readings between phones is design only, and only crew flood reports travel between phones (over the Bluetooth LE mesh).

A plain way to hold the picture: a **nurse** watches the body (heart and the hidden core trend), a **teacher** watches the mind (hands, taps, speech, gait), and a **weather reporter** watches the street (sun, shade, heat). All three report to a **coach**, the strain score, which decides what to say and where to send the worker. The weather reporter is always available, so the score never goes blank.

### The eleven sensors

All eleven are inside the phone; budget phones may lack the colour-temperature sensor or GNSS measurements, which then count as unknown (sun). The rates are the ones the sensor hub registers or the first test phone measured.

| Sensor | Rate | What it is used for |
| --- | --- | --- |
| Accelerometer | 200 Hz | Activity, stops, falls and collapse, road crashes, Get-Up Vote steps, tremor, gait, chest heartbeat |
| Gyroscope | 200 Hz | Lifting vs walking; stillness gate for the chest heartbeat |
| Light sensor | measured 10 Hz | Sun or shade now; sunlight strength in W/m² |
| Colour-temperature sensor | on change | Blue shade light vs yellow direct sun. Gave no data indoors |
| GPS position | 1 Hz | Map position, routing, moving or stopped, riding wind, riding speed before a crash |
| GPS satellites (GnssMeasurement) | 1 Hz | Sky view: weak satellites near the sun mean a tree or roof overhead. Indoors only so far |
| Rear camera + torch | 30 fps | Fingertip heart rate and HRV; street photo for sky share and flood reports |
| Front camera | 30 fps | Eye closing and yawns while riding (pull-over guard); face pulse and breathing (display only) |
| Microphone | on demand | Spoken digit test; "pani piya" drink logging |
| Touchscreen | event time | Tapping speed and accuracy |
| Phone temperature | on change | Blocks checks when the phone is too hot; nudges air temperature (device care only, never a body or globe temperature) |

Saved on the phone for offline use: the weather and PM2.5 forecast cache and the OSM road graph with its shade layer.

## Body model (physiological detection)

Thakaan simulates the worker's body heat balance every minute and corrects the simulation with every clean heart-rate reading. Fingertip PPG is the primary heart channel; chest vibration (SCG) is a supporting channel; the front camera is optional and display-only.

### Core idea: a physics prior corrected by heart rate

Two guesses are blended every minute. Guess one is physics: given weather, sun, workload, clothing and time out, how much would the body warm this minute? Guess two is the heart: a hotter body usually means a faster heartbeat, so a clean reading checks guess one. A clean reading is trusted a lot; a noisy one barely counts. Between readings only the physics runs, and the uncertainty grows.

- **Process model (prediction between readings):** a Gagge two-node thermoregulation model steps core and skin temperature forward. It is added to the ECTemp prediction step and sits behind a switch, so the plain ECTemp path still runs. A simplified ISO 7933 Predicted Heat Strain (PHS) model gives sweat rate and water loss.
- **Model inputs:** metabolic rate from activity (E6; riding about 1.5 to 2.5 MET, walking and loads from Pandolf and MET tables), air temperature and humidity (E9, E16), radiant load from solar irradiance (E15), air speed as apparent wind (E17), and clothing and helmet insulation from onboarding.
- **Filter state:** core temperature (a trend, never shown), its variance, hydration deficit, acclimatisation level and a personal HR offset.
- **Cautious asymmetries (as built):** the heat-balance prior may cool the estimate by at most 0.002 °C per minute and warm it by at most 0.05 °C per minute, so a wrong prior can never talk the level down quickly. The adaptive filter feeds anchors only through the larger of the plain and adaptive values.

**Observation model (v3).** ECTemp maps core temperature to expected heart rate with a sigmoid. The floor A is learned from the worker's lowest sustained resting HR (a 5-minute rest minimum) and the ceiling K comes from age (HRmax = 208 − 0.7 × age, Tanaka).

```latex
HR_{exp} = A + \frac{K - A}{\left(1 + 0.06\,e^{-0.89(\hat{CT}_t - 37.84)}\right)^{1/0.07}}
```

```latex
k_t = \frac{\hat{v}_t\,m_t}{m_t^2\,\hat{v}_t + R_t}, \quad CT_t = \hat{CT}_t + k_t\,(HR_t - HR_{exp}), \quad v_t = (1 - k_t m_t)\,\hat{v}_t
```

Here m is the slope of expected HR against core temperature, Q = 0.000484 is the process noise and R = 356.4544 is the heart-rate noise (about 19 bpm SD). A reading is rejected when its normalised innovation squared exceeds 3.84.

**Cause terms.** Measured HR is also explained as workload HR plus a thermal term, a dehydration term, a posture term and a stop-transient term. Literature priors, refined per person: about 15 to 18 bpm per °C core rise (range 10 to 25) and about 4 to 5 bpm per 1% body-mass loss (range 3 to 8).

- **Hydration state:** PHS sweat loss minus logged drinks (E8) gives the running hydration deficit; each 1% deficit also adds about 0.15 to 0.20 °C to the core prior. A missed drink log inflates the deficit, so it is shown as a range and the app nudges "did you drink?" before escalating on hydration alone.

**Test discipline.** The Kotlin filter must reproduce all seven cases in `ectemp_vectors.json` with personalisation off before anything is personalised (it matches to 1e-9; the Diagnostics screen shows 7/7 on the phone). The reference cases assume a reading every minute, but Thakaan feeds readings mainly at stops, so gaps are predict-only and variance must grow, never shrink. That has its own tests, including a 12-minute gap and an injected 160 bpm spike at rest.

**Patent.** ECTemp is covered by US Patent 10,702,165 (US Army, USARIEM). A commercial product needs a licence through the Defense Health Agency.

### Heart-rate channels

| ID | Channel | Sensor | Method | When | Outputs |
| --- | --- | --- | --- | --- | --- |
| P2 | Fingertip PPG (primary) | Rear camera + torch | Camera2 locked at 640 × 480, 30 fps, AE/AWB/AF off, exposure aimed during the 10 s settle then frozen; cubic-spline resample, 0.5 to 4.0 Hz band-pass, Daubechies-4 wavelet denoise, derivative peak detection with 300 ms refractory, Viterbi tracking; quality gates | Delivery hand-over, breaks, "tap to check", prompted stops | HR, RMSSD (full check only), pulse amplitude, perfusion, respiration |
| P3 | Chest SCG (supporting) | Accelerometer + gyroscope, high rate | Stillness-gated pipeline, per-window principal axis, band-pass, gyro-referenced adaptive cancelling, beat-spacing plus autocorrelation agreement, learned denoiser as a second opinion | Phone in chest pocket, worker seated and still | HR, breathing by-product |
| P1 | Face rPPG (optional, display only) | Front camera | Per-region POS and CHROM pulse in 16 s windows, EfficientPhys as a second opinion, background and motion cancelling, 60 s analysis window | Red lights, face clear | HR, breathing, rough variability, experimental oxygen estimate |

**Quick vs full check.** A quick check is a 10 s settle (discarded) plus a measured window, about 35 s in the app, and returns HR only. A full check is a 10 s settle plus 60 s, and returns HR, RMSSD, perfusion index, pulse amplitude and respiration. About one check in four fails in the field, so the app says why ("wipe finger and lens", "shade the phone", "press lighter") and tries again. A bad capture never produces a number.

**Quality gates (design values):** reject a window if perfusion index is under 0.3%, beat-template correlation under 0.85, SNR under 5 dB, frames were dropped, or the torch dimmed mid-capture. No capture starts while the phone is thermally critical.

**As built, and the honest state.** These gates were set from the literature and have never been calibrated on real data, and they were not loosened to make a capture pass. On the phone, no red-channel capture has passed them yet (best perfusion 0.4 to 1.7%, correlation 0.63 to 0.79, SNR −4 to 0 dB). A real-recording analysis found the pulse present in the signal (strongest in green) but jumping between windows in the red-only view. The fix is `FingertipPos`: POS over red, green and blue, plus "must stay consistent across 8 s windows", plus agreement with one independent colour view. On four real captures it accepted only the table-resting capture (about 62 bpm) and rejected the other three. That 62 bpm was not confirmed against a counted pulse.

**Update.** The fingertip step now looks again every 5 s for up to 15 s longer when the reading was unsteady, applying the same strict gate to the last 25 s each time (nothing was loosened). The team then reported, by hand, about **95% accuracy against a reference device**. That figure is **reported, not logged**: no paired readings were kept, the reference, the number of readings, the rest-versus-exercise split and the meaning of "95%" (within 5% of the reference?) are not recorded, so it cannot be reproduced. Post-exercise accuracy is not separated. The only counted rejection rate is 3 of 4 real captures (n = 4, one person). It is a development-time, REPORTED figure. Say "about 95% in our own check against a reference", never "validated", and never for exercise.

### Body vectors

| ID | Vector | Source | Method | Output |
| --- | --- | --- | --- | --- |
| P4 | Respiration rate | P2 pulse envelope, P3 low band, face | Respiratory-induced amplitude and frequency variation, 0.15 to 0.40 Hz | Breaths per minute (unvalidated) |
| P5 | Core-temperature trend | Gagge prior + ECTemp filter | Personalised sigmoid ECTemp Kalman filter, one step per minute on the median HR | Core trend + variance (internal, never shown) |
| P6 | Physiological Strain Index | P5 + HR | Moran PSI against personal resting baselines | PSI 0 to 10 |
| P7 | HR recovery (Site only) | P2 / P3 | 60 s and 120 s drop after vigorous work; not used after riding | Recovery score |
| P8 | Sweat and flush cues | Front camera | Skin-shine and redness vs baseline | Optional flag (seed only) |
| P9 | Excess HR | P2 / P3 + E6 | Measured HR minus HR expected for workload, posture and stop phase | Thermal + drift HR (bpm) |
| P10 | Idle-state HR drift | Repeated standard states | HR at the same state at the same time-since-stop vs the morning value | Drift (bpm) over the shift |
| P11 | HRV (PRV, RMSSD) | P2 full check, P3 | Time-domain RMSSD vs personal baseline; **never from under 60 s of clean pulse**; under heat, PRV reads high (vasodilation), so it is flagged heat-affected rather than counted as good recovery | Vagal-withdrawal score |
| P12 | PPG amplitude and perfusion | P2 | Pulse amplitude and perfusion index vs baseline | Peripheral-perfusion change |
| P13 | Sit-to-stand HR rise | P2 | Seated 30 s, stand, HR rise at 30 to 60 s vs baseline | Dehydration check |
| P14 | Forehead thermistor | Phone's own temperature sensors | Press phone to forehead; heat-transfer curve from the device thermistor; only when the phone is cool | Seed only, not on the demo path |
| P15 | Hydration deficit | PHS model + E8 + P13 | Model state, corrected by sit-to-stand and HR drift | % body mass, shown with a band |
| P16 | Acclimatisation state | Shift history | Builds over 10 to 14 days of heat work; decays about 2.3% per day off | Lowers expected HR and core prior |
| P17 | Perfusion collapse | P2 | Perfusion index high in heat, then a sudden fall across successive checks, counted only when contact quality is good (hard finger pressure also lowers perfusion) | Hypovolemic-strain cue (feeds a Danger anchor) |

### Measurement protocols that remove confounders

- **Stop transient:** when a rider stops, airflow stops, skin heats and HR jumps within seconds. Every reading carries time-since-stop, and HR is compared only at the same time-since-stop.
- **Posture:** dismounting adds a 10 to 20 bpm orthostatic rise for 30 to 60 s. The IMU keeps a time-since-posture-change clock, and readings in the first 30 s after a change are down-weighted.
- **Standard states:** P10 compares like with like: seated idle with seated idle, seated break with seated break.
- **HRR scope:** HR recovery is used only after vigorous site work, because riding is too low-intensity for a meaningful recovery curve.

### Personalisation

- **Onboarding (as built):** language, body size (age, sex, weight, height), heat experience (acclimatisation), an emergency number and what is shared, in about a minute. Clothing, helmet and HR-blunting medicines are in the profile model; a full cool-baseline capture is a separate step.
- **HRmax:** 208 − 0.7 × age (Tanaka).
- **Medicine flag:** HR-based channels are down-weighted; brain, exposure and symptom channels carry more weight.
- **Cool-morning baseline:** resting HR, RMSSD, PPG amplitude, sit-to-stand rise and idle-state HR, plus tremor and tapping baselines.
- **Daily 3-tap check-in:** slept well, ate, feel unwell. Each answer shifts the priors.
- **Start-of-shift:** CT₀ comes from a time-of-day curve (36.8 °C at 05:00 to 37.4 °C at 17:00). Starting variance is 0.02, or 0.2 if fingertip HR is above 100 or WBGT above 30 °C, and Q is inflated for the first 20 minutes.
- **Cautious defaults:** unknown acclimatisation counts as 0 days (earlier anchor), unknown resting HR is 70 bpm, location sharing is off.
- **Online learning:** k_T, k_D and the stop-transient template are designed to update from each worker's history; the live engine still uses literature priors.

### Quality gates

- **Innovation test:** each HR observation is checked against the filter's prediction (NIS above 3.84 is rejected).
- **Rate limit:** HR changes faster than physiologically possible between readings are rejected.
- **Cross-source agreement:** when two channels (P2 + P3, or P2 + P1) are available, they must agree before the reading counts at full weight.
- **Signal quality:** perfusion index for fingertip; SNR and kurtosis for camera; motion energy for SCG.
- **Stimulant flag:** recent caffeine or nicotine widens the observation noise.
- **Adaptive R:** a moving average of innovations; when it stays biased, R is inflated so humidity-driven circulatory drift is tracked as P9 / P10 instead of pushed into the core trend. Inflating R must never lower a shown level.
- **Fallback:** with no fresh HR, the physics prior keeps running and the uncertainty band widens. A stale reading holds its last anchor, it never clears one.

## Detection vectors: neurological and behavioural

Heat stroke is a brain emergency, so Thakaan watches directly for the brain slowing down. Cognition holds up until core temperature passes about 38.5 °C or body-mass loss passes 2%, and motor coordination degrades first, so the battery targets motor control, not simple reaction time. The 5-second tests of the first design could not catch lapses and are swamped by touchscreen latency (up to about 100 ms between phones); they were dropped.

| Order | Test | Time | Metric |
| --- | --- | --- | --- |
| 1 | Tremor hold (N9) | 10 to 15 s | Accelerometer 4 to 12 Hz band power; skipped or flagged within 60 s of lifting |
| 2 | Fitts tapping (N4) | 20 s | Throughput (bits/s) and spatial error rate between two shifting targets, from `MotionEvent` event time |
| 3 | Speech code (N3) | 5 s | Correct digits, articulation rate, pauses |
| 4 | Symptoms (N10) | 2 taps | Thirst, headache, dizziness, nausea, cramps, effort 1 to 10 |
| On flag | Brief PVT (N11) | 3 min | Lapses over 500 ms, false starts, mean 1/RT; only at a break, to confirm |

Passive and event vectors run alongside the battery:

| ID | Vector | Sensor | Method | Status |
| --- | --- | --- | --- | --- |
| N1 | Gait instability | Accelerometer + gyroscope | Stride-time variability, autocorrelation peak height, lateral sway vs a per-placement baseline | Built |
| N2 | Riding smoothness | Handlebar IMU | Approximate entropy of steering yaw, per-road-segment baselines | **Not built** (needs many rides on the same streets) |
| N3 | Speech check | Microphone | Fixed random 4-digit code; correctness, articulation rate, pauses. Jitter, shimmer and CPP only when quiet | Built (Vosk digit grammar) |
| N4 | Fitts tapping | Touchscreen | As above | Built, runs with real finger taps |
| N5 | Passive interaction drift | Touchscreen | Tap accuracy on app buttons, typing speed | **Not built** |
| N6 | Confusion markers | GNSS + app state | Wrong-turn rate, circling, long unexplained stops in sun | **Not built** |
| N7 | Collapse detection | Accelerometer + gyroscope | Fall, tip-over, or slow slump followed by stillness | Built |
| N8 | Eye and face fatigue | Front camera | Blink rate, eyelid closure, yawning | Built as display-only; off outdoors |
| N9 | Hand tremor | Accelerometer | 4 to 12 Hz band power, hold test and passive version | Built |
| N10 | Symptoms | Touch | As above | Built |
| N11 | Brief PVT-B | Touchscreen | As above | Built |

### Brain-detection logic

- **Own normal on own phone:** every N-score is a robust z-score (median and MAD) against the same worker, same phone, same placement (pocket vs hand gait) and same time-of-day bucket. With no baseline there is no judgement. Brain scores are never compared across phones.
- **The bucket filling:** change detection is a one-sided CUSUM on those z-scores, `C⁺ = max(0, C⁺ + x − μ₀ − k)`, with k = 0.5σ and an alarm at h = 4 to 5σ. One bad test does not alarm; five mildly slow ones do.
- **Independent families:** confirmation needs agreement across different kinds of evidence: motion (N1, N2, N7, N9 count as one), touch (N4, N5, N11), voice (N3), navigation (N6) and symptoms (N10). Three versions of the same signal do not count as three.
- **Context prior:** sleep loss, time of day (the post-lunch dip) and recent caffeine adjust the expected score, because they affect attention more than mild heat does. The prior can only down-weight a flag when exposure is low and a benign cause is known; an unknown answer is neutral.
- **Exposure-conditioned:** brain flags escalate only when the exposure prior is meaningfully high, so a tired cool morning does not trigger heat alerts.
- **Confirmation rule:** a past-threshold battery raises the level one step and schedules N11 at the next break; two families flagged with high exposure force at least Strained.
- **Speech check (as built):** a fixed digit code, so it works across Kannada, Tamil, Telugu, Hindi and English, but the offline recogniser is Vosk with a digit grammar (English-India and Hindi models), which has not yet been tried with a real voice. Whisper-tiny multilingual runs in a lab screen as an advisory second opinion; it is weak in Hindi and weaker in Kannada, and no transcript ever changes a level.
- **Squint correction (N8):** sun squint is separated from eyelid-closure fatigue using ambient light (E1) and eye-aperture shape. Because face checks do not work outdoors, N8 is off there.
- **Collapse (N7):** detects falls, bike tip-overs and slow slumps followed by stillness. Heat collapse is often a slump, not a fall. A spoken "are you OK, say haan" countdown always runs first; an on-screen "I'm OK" button ends the countdown or clears the alarm. A phone put down after being carried can still start a countdown, and the countdown plus the button are the safeguard. **Timing:** at least 23 s from impact to alarm (8 s of stillness, then a 15 s countdown that "haan" or the I'm-OK button cancels). These are design constants in `CollapseRules` and `CountdownMachine`; the countdown start and the alarm were seen on the phone, but the time was not stopwatch-measured.
- **Symptom vector (N10):** one-tap or voice symptoms, asked at every check and level change. Dizziness or confusion with high exposure forces at least Strained; a severe symptom forces Danger.

## Detection vectors: environmental and exposure

Exposure is the backbone of the score: it is always available, and it drives both the strain prior and the Chhaya shade map. Two riders on the same street can face very different heat: one under a tree, one on open tarmac.

| ID | Vector | Sensor | Method | Output |
| --- | --- | --- | --- | --- |
| E1 | Sun / shade / overcast state | Ambient-light sensor + colour-temperature sensor | Lux drop plus CCT jump (direct sun about 5,000 to 5,500 K; open shade about 7,500 to 10,000 K), tilt correction from gravity, self-shadow check (sun behind the rider, from heading vs solar azimuth) | State per second |
| E2 | Cumulative sun dose | E1 over time | Minutes and energy in direct sun, weighted by solar elevation | Sun dose for the shift |
| E3 | Device heat soak | Battery + thermal-zone temperatures, `getThermalHeadroom()` | Used **only** for device care and the E16 correction. The phone's body is never used as a globe thermometer (mass, internal heat, flat shape and a case make it unreliable) | Thermal state |
| E4 | Sky and surroundings | Rear camera (on demand) | SegFormer-B0 Cityscapes view of sky, tree and building share | Display-only cross-check |
| E5 | Surface and road type | Map | Road class from OSM | Heat-island penalty per segment |
| E6 | Activity and workload | IMU + GNSS speed | Riding, walking, stairs, lifting, idle; metabolic-equivalent estimate; rules first, a small CNN as a shadow model | Work intensity |
| E7 | Work / rest ledger | E6 + E1 | A real rest is shade plus still for over 5 minutes; a long red light in the sun is not a rest | Rest debt |
| E8 | Hydration log | One tap, voice ("pani piya" in hi, kn, ta, te, en phrases), water-stop arrival | Logs drinks; sweat loss from PHS | Hydration debt |
| E9 | Weather | Cached Open-Meteo hourly forecast | Interpolated offline for temperature, humidity and wind | Air temperature, humidity, wind |
| E10 | Acclimatisation | Shift history | Days worked in heat over the last 14 days | Acclimatisation factor |
| E11 | Time-of-day risk | Clock + solar position | Solar elevation, peak-heat window | Time risk multiplier |
| E12 | GNSS sky view | `GnssMeasurement`, 1 Hz, L1 + L5 | Per-satellite LOS probability (C/N0, ΔC/N0, elevation, Doppler residual, L1−L5 gap) from a small tree model; 10° sky bins; Bayesian update; cosine-weighted sky-view factor | Sky-view factor, sun direction blocked or clear |
| E13 | Shade type | E12 | Canopy (moderate drop, high scintillation) vs building or flyover (sharp drop) | Tree / structural / open |
| E14 | Body-shadow mask | E12 + heading | Learns the C/N0 loss behind the rider so the rider's body is not read as shade | Per-device mask |
| E15 | Solar irradiance | E1 | Lux ÷ 110 ≈ W/m²; above sensor saturation (about 65,000 lux) a clear-sky model by sun position | Shortwave load (W/m²) |
| E16 | Local air temperature | E9 + battery temperature | Forecast is the base; a battery-temperature transient model with self-heat subtraction nudges it, only when the phone is idle and uncased | Air temperature |
| E17 | Apparent wind | GNSS speed + forecast wind | Vehicle speed as airflow; near zero at stops, and that spike is real | Air speed |
| E18 | Heat stress for standards | E9 + E15 + E16 + E17 | **Liljegren WBGT** through the `lwbgt` C library (NDK, JNI); never the ACSM87 formula by day. UTCI is computed too, as a secondary display-only index | WBGT, UTCI |

- **Sun-direction check:** if satellites near the sun's azimuth and elevation are blocked, the rider is likely in the sun's shadow. This cross-checks the light sensor and the computed shadow layer.
- **Unknown is hot:** missing weather scores as the most extreme heat, so no real reading can be more pessimistic than missing data. A missing or invalid WBGT input returns null, which the risk engine treats as hot.
- **Weather coverage (as built):** the cache covers 8 to 13 October 2026 for the Bengaluru demo point.
- **Crowdsourcing:** E1 and E12 readings are map-matched to road segments and correct the computed shade layer on the rider's own phone (see Chhaya Route).

## Risk engine: Thakaan Strain Score

The Thakaan Strain Score (TSS, 0 to 100) fuses exposure, body, brain and symptoms into one number per minute, with a forecast of minutes until the next level. Think of a fuel gauge for the body: low is fine, high means act now.

**Four layers**

1. **Exposure prior.** WBGT, sun dose, rest and drink debt, time of day and acclimatisation give a baseline strain expectation for this worker right now. Always computed, so the score never goes blank.
2. **Body update.** Core trend, PSI, excess HR, idle drift, hydration and perfusion collapse shift the prior, weighted by how recent and clean the last HR reading was.
3. **Brain update.** CUSUM alarms by family. Two independent families force at least Strained.
4. **Symptoms.** Enter the fusion directly.

```latex
TSS = 100\cdot\sigma\big(w_E\,E + w_B\,B\,q + w_N\,N + w_S\,S + b\big)
```

E is the exposure prior, B body strain, q the freshness and quality weight of the last HR reading, N brain impairment, S symptoms, σ the logistic function. **As built:** all four weights are 3.0 and the bias is −3.0, fixed by hand. Weights are not fitted on the worker's history, and no isotonic or Platt calibration is applied yet, so the same number does not yet carry a proven equal risk across workers. Treat TSS as an ordered score, and the anchored level as the thing to trust.

**The shown level is the highest that the score or any anchor supports.**

| Level | TSS | Anchors that force it (examples) | Default action |
| --- | --- | --- | --- |
| Cool | 0 to 29 | None | Normal routing; passive logging |
| Warming | 30 to 54 | WBGT above the work-rest action limit; weather unknown; PSI above 3; resting HR above 90; several symptoms | Nudge to drink; Chhaya allows small detours |
| Strained | 55 to 79 | Core trend at the action point (38.5 °C, or 38.0 °C unacclimatised); PSI above 5; excess HR over the personal limit; hydration deficit above 2%; resting HR above 100; one brain family plus high exposure; dizzy or sick in heavy exposure | Water stop routed next; full check at next stop |
| Danger | 80 to 100 | Core trend very high (never waits for 39 °C); PSI above 7; two brain families flagged; perfusion collapse; severe symptom | Stop now: nearest shade, alert contact and supervisor, cooling coach |
| Collapse | N7 event | Fall or slump plus stillness after the countdown | Siren, bystander screen, SMS preview with location (no automatic SMS or 108 call is built) |

- **Stability (as built):** a level rises immediately but falls only after a dwell time (Strained 3 min, Warming 5 min) and only when the score is 3 points under the boundary. Anchors latch for 10 minutes. Danger never auto-clears: only a passed recovery check steps it down once, after which ordinary dwell rules apply.
- **Stale evidence holds:** body anchors come only from a fresh reading; a reading older than 15 minutes holds the last anchor level and widens the confidence band instead of dropping.
- **Chest pulse is raise-only:** the chest channel never counts as fresh heart evidence and cannot relax a held anchor; a resting chest pulse above 90 or 100 can only add a floor.
- **Forecast:** a linear trend projects TSS 15 and 30 minutes ahead and shows "Strained in about N min". The forecast never extrapolates a falling score downward. A small GRU runs as a shadow model and can only raise a warning; it is no better than the linear forecast and is not relied on.
- **Uncertainty:** each score carries a confidence band, shown as a soft halo around the gauge.
- **Explainability:** every level change records its top three drivers ("2 h without shade, resting pulse above 90, tapping slower") for the explainer to speak.
- **Feedback loop (design, not built):** an "alert was right / wrong" button as labels for personal tuning.

## Chhaya Route: strain-aware shade routing

Chhaya Route lets the rider's body set how much shade the route buys: the higher the strain, the more detour time the router will spend on shade and water. At Cool it gives the fastest route and no detour. Every route shows its price: "+2 min, 70% shade".

**Shade map (as built)**

1. **Computed shadows.** Sun position (date, time, lat/long) ray-cast against OSM building footprints and canopy polygons, precomputed on the laptop for each road segment and each 30 minutes of the day (`tools/chhaya/shade.py`). About 95% of OSM building heights are guessed (3 storeys × 3.2 m), so those segments are marked low-confidence and their sun fraction is pushed halfway to full sun. Trees and awnings are mostly not modelled.
2. **Satellite-height layer (opt-in).** A second table built from satellite building and tree heights (Open Buildings 2.5D Temporal 2023, Meta/WRI canopy height) on an H3 resolution-11 grid, 4 seasons × 30-minute slots, 4,159 cells. It is modelled, validated against no real light yet, and height error was measured only in the Global North, so it stays opt-in on the map ("Shade from: Satellite heights").
3. **Measured corrections.** The rider's own E1 and E12 readings, map-matched to segments, move a Bayesian shade estimate over the computed layer slowly. Single GPS points are never trusted; narrow streets make GPS jump sides.
4. **Heat-island and surface penalty.** A penalty on sunny arterials.

**Water and cooling stops**

- OSM drinking-water points, shops, tea stalls, fuel stations and rest points, shown as **"listed, quality unverified"** until riders confirm them. OSM cannot vouch for water quality.
- Rider tags by voice or tap ("pani yahan milta hai", "chhaya, baith sakte hain") pin a stop with type and hours (design; the flood report is the built tag).
- **Thakaan Pyaau network** (shops opt in with a QR sticker; a scan confirms the stop is live) is design only, not built.

**Routing engine (as built).** Our own Dijkstra over an OSM-derived graph, not GraphHopper or Valhalla: no JVM-heavy dependency, runs fully offline and returns in milliseconds.

```latex
C_e = t_e\,\big(1 + \lambda(TSS)\cdot S_e(h)\big) + \mu\,H_e + F_e
```

t is travel time, S the sun-exposure fraction at hour h, H the heat-island penalty, F the flood term (a very large cost, effectively closing a road). λ is exactly 0 below TSS 30 and rises to 6 by TSS 75, so at Cool the route **is** the fastest route; Warming and Strained are floored at 1.0 and 2.5 so shade preference never vanishes inside the budget. The router finds the largest share of λ whose route still fits the detour budget.

- **Detour budget (as built):** scales with the trip. Warming allows 10% of the fastest time, between 1 and 5 minutes; Strained allows 25%, between 3 and 10 minutes. Danger drops the destination and goes to the nearest cool seated stop (an exposed-seat penalty applies), or to the nearest shade if none is reachable.
- **Forced water stop:** at Strained the router inserts the best listed water stop whose total detour stays inside the budget, and shows the extra seconds.
- **Shade ETA:** every route shows extra time (in seconds under 90 s), shade share, the fastest route dashed for comparison, and how much of the route rests on guessed heights.
- **Navigation hand-off:** the map is its own screen. Turn-by-turn overlay on top of a delivery app is not built.
- **Not built:** shift planner, return-trip choice, walking-leg shade preference.

**What the router actually buys (measured by `RouteMetricsTest`).** Median over 150 random walking trips of 1.5 to 4 km per run on the real Bengaluru graph, two seeds, at 16:15 (the hottest slot in the table), OSM shade layer. "Changed" is the share of trips where the strain-aware route is not the fastest one.

| Level | Changed (seed 1 / seed 2) | Extra time (seed 1 / seed 2) | Shade gain, points of route length |
| --- | --- | --- | --- |
| Cool | 0% / 0% | none | 0 |
| Warming | 65% / 64% | +4 s (1.0%) / +3 s (0.7%) | +2.5 / +2.0 |
| Strained | 86% / 90% | +30 s (6.7%) / +51 s (11.5%) | +4.8 / +2.4 |

Read it plainly: Cool is always the fastest route, as designed. The shade gain is **small**. At Strained the fastest route is about 18% shaded and the strain-aware one about 21 to 23% (OSM layer; about 34% rising to 37% on the satellite layer). There is shade to find, so the limit is the detour budget, not a shortage of shade: a shadier street usually means a longer walk. Claim "never costs time at Cool, and at Strained trades under a minute for a few points of shade". Do not claim much shadier routes. The two seeds disagree on Strained extra time by a factor of about 1.7, so quote a range. If a bigger difference is wanted, the budget is the knob, and the cost is more walking in the heat. Shade is modelled and has not been compared with real light.

**Shade accuracy (reported, not logged).** The team reported that shade matched real conditions more than 90% of the time in an outdoor check by hand. Which layer (OSM or satellite), how many places, whether it was judged by eye or by the light sensor, and what 90% means are not recorded. Say "in our own check", never "validated". A 15-minute walk with sun or shade written down every 2 minutes would let the app's own log turn it into a reproducible number.

**Map layers (as built, one at a time, each with a legend in plain words).** Shade; Water; Floods; Phone signal; Traffic; Air. Credit: © OpenStreetMap contributors (ODbL).

- **Phone signal:** this phone's own radio level on streets it has passed (a street needs 3 samples). It differs by network and phone and is not a coverage map.
- **Traffic:** an assumed typical pattern by road type and hour, plus the rider's measured speed on streets they rode. It is not live traffic.
- **Air:** one modelled area value (CAMS through Open-Meteo, about an 11 km grid, India's CPCB scale) laid over the whole map. It cannot tell one street from another.
- **None of Signal, Traffic or Air changes a route or a level.** Flood reports and the strain level do.

## Interventions and alert ladder

Every alert names one action, says it in the worker's language, and shows what it costs in time.

| Level | Haptic | Voice (example, Hindi) | Screen | Other |
| --- | --- | --- | --- | --- |
| Warming | 1 soft pulse | "Paani pee lo, agle signal pe." (Drink water at the next signal.) | Amber ring on gauge | Water stop suggested |
| Strained | 2 strong pulses | "Shareer garam ho raha hai. 3 minute aage chhaya aur paani hai." | Orange banner with route | Chhaya Route switches on; full check at next stop |
| Danger | 3 long pulses, continuous until acknowledged | "Abhi ruk jao. Chhaya mein baitho, paani piyo." | Red takeover with nearest shade | Contact + supervisor alert; cooling coach starts |
| Collapse or crash | Alarm after the spoken 15 s countdown ("Kya aap theek hain? Haan boliye.") | The escalation ladder: crew and supervisor asked at once | Who has been asked, who is coming, 112 on screen | SMS with location offered at 60 s; nothing is sent or dialled without a tap |

At Danger, the contact and supervisor alert is the level summary the console reads; automatic SMS is never sent. Spoken lines exist for en-IN, hi-IN, kn-IN, ta-IN and te-IN, and all five offline voices were installed on the first test phone; a budget phone may need the voices downloaded once from its text-to-speech settings. How they sound has not been checked by a human ear, and **the language strings need native-speaker review** before any real deployment.

**Intervention features**

- **Cooling coach (built):** a guided 10-minute recovery (shade, drink, wet cloth on neck, fan), then a full check plus tremor and tapping. Danger clears only when recovery passes.
- **Smart snooze:** "I'm at a drop-off" snoozes non-danger alerts until the next stop, never at Danger.
- **Shift report (built):** time at each level, peaks, changes and provenance mix. Time with no readings is shown as its own line and never as Cool time. The copy button hands out levels only.
- **Proof of exposure (built):** a signed, hash-chained on-device log the worker can export (see Additional features, item 5).
- **Bystander mode:** on collapse the screen offers first-aid steps and the SMS preview. A lock-screen emergency card is design only.
- **Earnings view** (an early 10-minute rest versus an unplanned stop later): design only.

## Worker modes: Rider and Site

Thakaan detects where the phone is and switches modes, so the same app serves a rider on a handlebar and a labourer with a phone in his pocket. Mode detection uses the IMU vibration spectrum, mount orientation and GNSS speed to pick Rider (mounted), Pocket, In-hand or Desk; the worker can also pick a mode at sign-up.

| Feature | Rider Mode (handlebar) | Site Mode (pocket) |
| --- | --- | --- |
| Heart rate | P2 fingertip PPG at every hand-over and prompted stop; P10 idle-state drift | P3 chest SCG when seated and still; P2 + P13 sit-to-stand at every break; P7 recovery after heavy work |
| Brain vectors | N1 gait at drop-offs, N3 / N4 / N9 at stops | N1 gait (continuous), N3 / N4 / N9 at breaks |
| Exposure | E1 continuous (sensor faces the sky), E6 riding load, E17 apparent wind | E1 at breaks and when the phone is out, E6 lifting and climbing load |
| Interventions | Chhaya Route, water-stop insertion, voice prompts | Break scheduler (work/rest ratio by TSS), shade-spot finder |
| Stop detector | Speed ≈ 0 + idle vibration triggers a check prompt | Still + upright + break time |
| Thermal care | Capture blocked while thermal status is severe; torch dimming voids a window | Not needed |

**Honest state.** Activity, mode and stop detection are built with the five states Moving, Stopping, Stopped, Walking, Resting and two clocks (time since stop, time since posture change). A full device thermal governor that dims the screen and duty-cycles the NPU and GNSS is not built; only the capture guard is. **Site extras not built:** crew roll-call and the rotation advisor. **Built, not run on two phones:** buddy pairing over the crew mesh (a shared code; if one phone reaches Danger, the buddy's phone is alerted).

## Worker panels and the app experience

*Updated for riding safety. Intent first; the "Honest state" paragraph at the end says what has and has not been seen on the phone.*

### The idea

A worker should open Thakaan and see one answer, not a diagnostic tool. The look is the road the rider is on, the same as the pitch deck: road-paint ground, asphalt ink, and road-marking yellow as the one accent, kept for the next action and the current tab. The tab bar is an asphalt strip, each main tab has a lane marking under its title, and routes are drawn as asphalt with a yellow centre line. Overpass, a typeface drawn from highway signage, is bundled for reading at a glance in sun. Amber is for caution, red only for alerts and help, numerals are tabular so numbers do not jump, icons are drawn in code, and tap targets are large. Everything that exists for development, the demo or the audit (record and replay, the console copy, Safety checks, Diagnostics, the face live view, sensor streams) lives in Settings, so the worker's screens stay clean and a reviewer can still open them.

### Tabs by kind of work

| Kind of work | Tabs | Panel |
| --- | --- | --- |
| Delivery partner | Ride, Today, Route, Report | Ride panel (pickup check, riding screen) |
| Construction, police or security, other gig | Today, Check, Route, Report | Shift panel (scheduled checks, outlook) |

The worker picks the job in onboarding (the "Your work" step) and can change it in Settings. An unknown value is treated as other gig work. Settings, Quick check, Face check, Safety and Diagnostics open as pages on top of the tabs and have a back arrow.

### Quick check depends on the work

The face check is no longer called optional. Every worker gets a Face check card in the Check tab. What differs is the order and which steps fit the gear the worker wears.

| Work | Steps | Why |
| --- | --- | --- |
| Delivery partner | Face, fingertip, tapping game, symptoms | The face is the quickest read; the tapping game is a short hand and eye check |
| Construction | Fingertip, face, tremor hold, tapping game, symptoms | Noise rules out speech; if gloves make the taps unreadable the step is recorded as skipped, never as fine |
| Police or security | Fingertip, face, Fitts tapping, symptoms | Caps and sunglasses come off for the face step; no quiet place for speech |
| Other gig | Fingertip, face, tremor, tapping, speech, symptoms | The full set |

The face step tells the worker to take off helmet, goggles, sunglasses or cap, hold the phone at arm's length in good light but not direct sun, and keep still for about 40 seconds. It reads eye closure, yawns and skin colour. Nothing is saved or sent. It never replaces the fingertip check.

### One rule for how readings are shown

The worker sees a clean number only when the reading passed its quality gates (enough clean pulse, a found face, a stable signal). When a reading did not pass, the screen shows no number and one instruction, for example "Do a quick check to read your pulse" or "Pulse not read, hold still and try again". It never shows a guess, a range or a hedge word beside a number.

This keeps the fail-safe rule intact. Showing a failed signal as a sure number would be wrong, and a missing reading still holds or raises the level, never lowers it. Statements about data sources and limits (modelled air, listed water, the heat-strain wellbeing tool, not a medical device) live in Settings, About, and in the Diagnostics labs, which keep their pass and fail detail.

### Delivery partner: the Ride panel

1. **At pickup (restaurant).** The worker sets the drop point by tapping the offline map, then starts the pickup check: face, fingertip, tapping game, symptoms, about 2 minutes.
2. **The verdict.** One of four, never a fifth:
   - **Fit to ride.** The face was read and the level is Cool or Warming with no symptoms and no sign of drowsiness. The map starts.
   - **Rest 5 minutes and drink water.** Strained, any symptom, or drowsy eyes (eye closure at or above 15% of the time, two or more long closures, or two or more yawns).
   - **Rest 10 minutes.** Danger. There is no "ride anyway" at Danger.
   - **Look again.** The face could not be read. A missing or invalid face is never treated as fit.
   At the rest verdicts below Danger the worker can still choose to ride; Thakaan sits on top of the job and never blocks it (rule 8), but it says plainly what it advises.
3. **While riding.** One screen: the offline map with the route, the next instruction in big type ("Turn left in 150 m"), and the live score beside it. Directions are turn-by-turn from the same offline road graph; the graph has no street names, so a step says what to do and how far. A stub or hook at the start of the route is never announced.
4. **The camera is off most of the time.** It runs in short windows so it does not burden or heat the phone:
   - On when riding at 3 m/s or more for 8 seconds: a window of about 42 seconds, then an 80-second rest (30 seconds after a drowsy window).
   - Off when stopped (under 1 m/s for 5 seconds), when within 150 m of the drop point, and when the phone is hot.
   - Unknown speed is treated as riding, so losing GPS never turns the guard off.
   A drowsy window, or a level of Strained or Danger, makes the phone **say aloud** to pull over, with the time it costs (see "Riding safety"). The collapse and crash countdown ("Are you OK?") and the rest advice at Strained or Danger appear on every Ride screen.
5. **Delivered.** A short summary, including how many pull-over prompts the rider did not follow. For demos indoors a Simulated ride moves along the route without GPS and is marked SIMULATED everywhere it appears.

### Construction, police, security and other gig: the shift panel

- **Scheduled checks.** A check comes due every 45 minutes at Cool, 30 at Warming, 15 at Strained and 10 at Danger. A card on Today says when one is due and a reminder is vibrated, spoken in the worker's language (hi, kn, ta, te, en) and posted as a notification; it repeats every 10 minutes while overdue. Each check is the worker's Quick check for their kind of work, with the face step included.
- **Score and outlook.** Today shows the level and the strain gauge, and an outlook card: the chance of reaching Strained in the next 20 minutes, with one line of advice.
- **How the outlook is made.** From the current strain score, its recent slope, the rise in WBGT expected from the weather forecast (heat), and a rising PM2.5 (dust). The spread is wider when the score is uncertain. It is a design estimate, not a fitted or calibrated probability. At Strained or Danger it says 100% and the advice changes to act now.
- **Advice, one line, in the worker's language.** Drink water (low and rising), take a rest in shade (high chance or Strained), be cautious (heat rising but not there yet). The advice comes from fixed lines chosen by the engine; the language model never changes a level or the percentage (rule 5).

### Riding safety (v4)

*Added 16 Dec 2026 for the Road Safety Innovation Challenge 2027. Every value below is a design value, not tuned on real riders or real crashes.*

**Why.** Heat and drowsiness slow reactions and judgement before a rider feels ill, and studies link hot days and drowsiness to more road crashes (sources in `docs/road-safety/Idea.md`). A rider cannot read a banner at speed, so every riding prompt is spoken.

**1. Pull-over guard (`ride/RideGuard.kt`).**

- It speaks when there is a reason (drowsy eyes from the camera window, or a level of Strained or Danger) and the rider is moving (above about 7 km/h).
- Each line names the time it costs, in the rider's language.
- If the rider is still moving 60 s later, it says it again and counts the prompt as not followed. A more urgent reason (Strained to Danger) is said at once.
- After 10 s stopped it says one closing line and clears the drowsy flag; the pickup check decides whether the rider goes on.
- Fail-safe: with no speed reading the rider counts as moving, so lost GPS never silences a warning. Drowsiness stays flagged until the rider actually stops.
- It never asks for a tap while the bike is moving.

**2. Road-crash detection (`motion/RideCrash.kt`).**

- A crash candidate needs riding speed (15 km/h or more) in the 5 s before a hard impact (about 3 g), then a stop within 5 s, and still no riding 8 s after the impact.
- A fresh GPS fix showing riding speed again cancels it (a pothole or speed breaker). Missing speed after the impact never cancels it, because a phone under a fallen bike often loses its fix.
- It only starts the spoken "are you OK" countdown (15 s). It never raises the alarm by itself, so a false trigger costs one tap.
- Known false trigger: the phone falling off its mount at speed. Known misses: a crash below 15 km/h, and a crash with no GPS fix just before it. A fall at a stop is covered by the collapse detector instead.

**3. Get-Up Vote (`motion/GetUpVote.kt`).** After an "I'm OK", the worker's word is one vote and three body voters decide whether to believe it, over 60 s:

- V1 steps: at least 6 steps.
- V2 upright: the phone held near vertical (within 35°) for 15 s, as in the pocket of someone standing.
- V3 reply: the answer came within 4 s of the prompt.
- A voter with no data abstains, and an abstention counts as "not up". One vote clears below Strained; two are needed at Strained or Danger.
- "Madad", "help", a pain word or the "I need help" button overrides every vote and goes straight to the alarm. A phone lying flat and still for 20 s means the body cannot be read: nobody is alerted and the worker is asked again.

**4. Escalation ladder (`risk/EscalationLadder.kt`).** Every path ends with a person; silence from one rung is a timeout that moves on, never "all clear".

| Situation | Who is asked, and when |
| --- | --- |
| Alarm: no answer to the countdown, or the worker asked for help | Crew (Bluetooth mesh) and the supervisor at once; the SMS to the emergency contact is offered at 60 s, with 112 on screen |
| Check: "I'm OK" but the body did not agree | Crew first; the supervisor at 2 minutes; the SMS at 5 minutes |
| Someone said "coming" but has not arrived in 10 minutes | The next rung is asked |

Emergency services are never dialled automatically, and the SMS is sent from the phone's own messaging app after a human tap, so the app holds no SMS permission.

**5. Reminders between alerts (`shift/ShiftReminders.kt`).**

- A check-in 2 minutes into the shift (once a shift), a drink when the sweat ledger says so, and a rest when time since the last real rest passes what the level tolerates: 120 minutes at Cool, 75 at Warming, 40 at Strained.
- Never while riding (it waits for the next stop), never during a collapse or escalation, never at Danger (the level alert already names the action), never twice within 10 minutes, and the same kind only every 30 minutes.
- A reminder can only add a prompt; it never changes a level.

**6. Sharing rules in the worker's words (`settings/SharingRules.kt`).**

- The worker can say, for example, "supervisor ko location mat dikhao" or "don't share my level with the crew". The phone reads the rule back and applies it only after a "haan".
- Rules only ever take sharing away. Raw physiology is never on the list: it never leaves the phone at all.
- One exception, told to the worker when a rule is set: during a collapse alarm the level and location go to whoever is being asked to come, because a hidden location cannot be found. Reasons stay hidden even then.

**7. Optional watch (`wear/`).** For a worker who already wears a Wear OS 3+ watch:

- A wrist pulse every 30 s can only raise concern; a low wrist reading never clears anything.
- A hard wrist impact followed by stillness starts the phone's countdown.
- The watch talks only to the paired phone, has no internet permission and stores nothing. It is off until the worker turns on Settings, Use a watch.

**8. Budget phones.**

- The app installs on Android 8.0 and newer, on 32-bit and 64-bit ARM, and every model runs on the CPU. The NPU, GPU and Gemma paths load only on a 64-bit Android 13+ phone (`ModelHost.acceleratorsSupported`); everywhere else they are never touched.
- Features from newer Android versions sit behind version checks and fall back on older phones: vibration, camera sessions, thermal status, the Keystore security level, the foreground-service type, signal strength and the notification permission.
- A missing face model makes the face step say "face model not installed" and lets the rider skip it; it never counts as fit.

**Honest state.**

- **Built, laptop-tested:** all eight items, with their own tests (pull-over guard, crash, pothole, hard braking, lost GPS, a full crash through the shift engine, Get-Up Vote, ladder, reminders, sharing rules, watch signals).
- **Seen on the emulator:**
  - a simulated ride with spoken pull-over prompts;
  - a fall through the countdown to the alarm (crew, supervisor, SMS, 112);
  - the whole app on Android 8.0 with 2 GB of memory, where two crashes that only happen on older Android were found and fixed.
- **Not verified:** a real ride, a real crash or a staged drop of a mounted phone, a drowsy rider, helmet visors, night and rain, a real watch, and a real budget phone.

### Maps and layers

The Route tab has a Shade layer and layers for Water, Phone signal (the rider log of signal strength by road), Traffic (an assumed typical pattern by road class and hour, labelled assumed, not live) and Air (CPCB bands for modelled PM2.5). The legend wraps on narrow phones. After dark the Shade layer says the sun is down, and the router stops chasing shade. The flood-prone layer was dropped on purpose (it needed elevation and drain data downloads); reported floods still close roads.

### Honest state

- **Built, tests green:** work-type picker, tabs, design system, all wording rules, Quick check by work, pickup verdict rules, camera policy, directions, simulated ride, scheduled checks, outlook, layers.
- **Seen on the phone:** the redesigned screens, the work-type picker and Check tab text, the face step running inside Quick check, the shift panel with the outlook card and the check-due reminder, the Ride tab, pickup check wording and the Look again and Rest verdicts, the simulated riding screen with camera On and Off.
- **Not verified:** the riding camera on a real moving bike with a real face, drowsy detection and its vibration, the Fit verdict with a readable face, the Delivered summary, an outlook above 0% in real heat, the Signal layer (the test phone has no SIM), and the first-run reminder, which did not appear once and is unexplained.
- **Not claimed:** the outlook percentage is not calibrated; the drowsiness limits are design values, not tuned on riders; the face check is a wellbeing cue, not a drowsiness test or a medical one.

## Supervisor console

The supervisor sees crew risk levels and alerts, never raw heart rate or voice.

**Thakaan Console (as built):** a local web page (`console/index.html`) that anyone can open from a QR code. The phone's "Copy status" button puts a signed level summary on the clipboard; the supervisor pastes it into the console.

- Crew board: level, trend, minutes since last rest, coarse reasons, provenance chip. Crew members beyond the real phone are shown as SIMULATED.
- Map coloured by level. Position is opt-in and coarse.
- Hash-chain verifier in the browser (SHA-256 and ECDSA P-256 through WebCrypto), cross-checked against fixtures generated by the Kotlin code. It shows "Chain OK" or "Chain BROKEN".
- **Privacy by construction:** `ConsoleSafe` maps driver codes to category labels on the phone, so a driver text that quoted a number or symptom cannot leak. The console receives level, trend and coarse reasons only.

**Help requests.** When the escalation ladder asks the supervisor, the worker's status carries a "needs a check" reason, so it shows on the crew board.

**Getting the status to a laptop.** The status paste flow above needs only a shared clipboard; model files, exposure logs and APKs move by adb. Danger and Collapse alerts on the laptop (notification sync) are not built.

**Crew mesh (no internet).** Built as Bluetooth LE extended advertising only; Wi-Fi Aware is not built. Flood reports hop phone to phone (limited to 3 hops, 20 an hour and 3 km, and they can only add closures). Buddy alerts use a shared pairing code. The relay rules are laptop-tested, but nothing has yet run between two phones, and a report heard from the mesh is anonymous and unverified.

## On-device AI and runtime stack

Small models run on the phone through LiteRT; on a 64-bit Android 13+ phone they can run on the NPU (QNN) or GPU, and the language model runs on the Adreno GPU through LiteRT-LM. A session that loads without throwing may still be on the CPU, so Diagnostics reads the delegated-ops count ("N/N ops on NPU") instead of trusting a successful load. Every model also runs on the CPU through LiteRT, Vosk or MediaPipe, and that is the only path on a phone that is 32-bit or older than Android 13, so the app works the same on a budget phone as on a flagship. It installs on Android 8.0 and newer, on 32-bit and 64-bit ARM.

| Component | Model / method | Runtime | Compute unit (as built) |
| --- | --- | --- | --- |
| Fingertip PPG, SCG, activity, gait, tremor, CUSUM | Kotlin DSP | JVM / NDK | CPU |
| Core-temp filter | ECTemp EKF (sigmoid) + Gagge prior | Kotlin | CPU |
| WBGT | `lwbgt` (Liljegren) | NDK / JNI | CPU |
| Routing | Own Dijkstra with custom weights | Kotlin | CPU |
| Face detection + mesh | MediaPipe Face Landmarker | MediaPipe | Loads on the phone |
| Face pulse | POS + CHROM, EfficientPhys as second opinion | LiteRT | Loads; never seen a real face against a reference |
| Sky / shade view | SegFormer-B0 Cityscapes | LiteRT | Loads; never seen a real street |
| SCG denoiser, activity CNN, strain GRU | 1D-CNN / GRU trained on **simulated** data | LiteRT CPU interpreter | CPU; shadow models only |
| Line-of-sight classifier | XGBoost-style trees on simulated data | Kotlin | CPU; shadow model only |
| Digit code | Vosk offline grammar (en-IN, hi) | Vosk | CPU |
| Speech lab | Whisper-tiny multilingual | LiteRT | Loads and transcribes a self-test clip; advisory |
| Explainer + coach phrasing | Fixed template lines (hi, kn, ta, te, en); optionally Gemma 4 E2B | Kotlin; LiteRT-LM | Templates on the CPU; Gemma on the GPU (64-bit Android 13+; loads on the phone in well under 45 s) |
| Voice out | Android offline TextToSpeech (hi, kn, ta, te, en) | Android | CPU |

**Model inventory (deck slide 13).** Made by us: `activity_cnn` (1D CNN, 2 s of motion to idle, riding, walking, stairs or lifting); `scg_denoiser` (dilated 1D CNN, cleans chest vibration, 5 s at 100 Hz); `strain_gru` (GRU with 24 units, the last 20 minutes of strain and sun to a score at +15 and +30 minutes); `los_xgboost` (40 trees, per satellite: clear sky or blocked by a tree or building); and POS, a colour-maths pulse method that is not a learned model. Converted to run on the phone: Gemma 4 E2B (1.9 GB, GPU), MediaPipe Face Landmarker (478 face points), EfficientPhys (72×72 face frames), SegFormer-B0 (sky, tree or building per pixel) and Vosk (English-India and Hindi). Maths models that set the level: ECTemp, Gagge, Liljegren WBGT, NOAA sun position and CUSUM. The four learned models were trained on simulated data and are shadow models.

**Runtime architecture**

- **Sensor hub:** a foreground service owns all sensors and publishes timestamped streams, each stamped REAL, REPLAY or SIMULATED. Phone battery savers kill background work, so the app must be locked in Recents with battery set to unrestricted. The level engine runs in a process-wide scope so it survives the screen closing.
- **Inference seam:** every model sits behind one `InferenceEngine` interface with QNN, GPU and CPU back ends (the first two only on a 64-bit Android 13+ phone, see `inference/ModelHost`), and Diagnostics shows each model's back end. Every model also runs on the CPU, and Diagnostics loads each one once and reports whether it ran.
- **LLM guardrails (as built):** the template line is always built first. A model line is accepted only if it states the engine's own minute figure, adds no other numbers, quotes no temperature or pulse, and contains no reassurance. Otherwise the template is shown. The level and action never come from model text. This guard was seen working on the phone: the first Gemma line was rejected for writing the minutes as a word, and the template was shown.
- **Wording guard:** every alert line is a fixed template built from the engine's decision, and the guard also covers any phrasing model: it rejects a line that changes the minute figure, adds numbers, quotes a temperature or pulse, or reassures.
- **Thermal guard:** blocks fingertip capture when thermal status is severe or headroom is near 1.0.
- **Storage:** app-private storage on the phone (the OS encrypts it at rest). An application-level encrypted database (Room + SQLCipher) is not built.

## Data, privacy, consent

Health data stays on the phone; the only things that ever leave are anonymised shade readings (design), crew flood reports, and alerts the worker chooses to share.

| Data | Stored where | Leaves the phone? |
| --- | --- | --- |
| Camera frames, audio clips | RAM only, discarded after inference | Never |
| HR, HRV, core-temp trend, brain scores, symptoms | App-private storage on the phone | Never |
| TSS level + alerts | On device | Only to contacts / supervisor the worker approved |
| Light readings on road segments | On device | Design: anonymised, time-bucketed, snapped to segments. Not built as an upload |
| Flood reports | On device | Over the crew mesh, anonymous |
| Proof-of-exposure log | On device, hash-chained, signed with a Keystore key (hardware-backed where the phone has secure hardware) | Only when the worker exports it |
| Level, reasons, location to the supervisor or crew | On device | Only as the worker's sharing rules allow; during a collapse alarm the level and location go to whoever is asked to come |
| Watch readings (optional) | On the paired phone | Never; the watch sends pulse and fall events only to the paired phone |

- **Consent:** onboarding asks what is shared. Separate per-feature consent screens (camera, voice, shade sharing, supervisor alerts), a consent log and a one-tap "erase my data" are designed for DPDP Act 2023 alignment but are **not built yet**.
- **No penalty use:** the console shows levels, never scores per minute or raw signals, so data cannot be used to rate or deactivate workers.
- **Permissions (as built):** no `INTERNET`; location, camera, microphone, vibrate, notifications and Bluetooth only (scan and advertise on Android 12 and newer, the older Bluetooth permissions on Android 8 to 11). No SMS permission: the SMS opens in the phone's own messaging app. Dependencies that added network, phone-state and storage permissions had them removed in the manifest.
- **Framing:** a heat-strain warning and wellbeing tool, not a medical diagnosis. A person who holds the unlocked phone can see everything on it.

## UX flows and screens

The home screen is one big strain gauge a rider can read in half a second at a red light.

**Onboarding (about a minute, once; the cool baseline is a separate step)**

1. Language pick.
2. Body size (age, sex, weight, height), heat experience.
   *Your work:* delivery partner, construction, police or security, other gig. This sets the tabs and the Quick check steps.
3. Emergency number and what is shared.
4. Daily 3-tap check-in (slept, ate, unwell), shown once per day.
5. Cool baseline: fingertip check, sit-to-stand, tremor, tapping, speech code, 30 s walk (partly built).

**Screens**

| Screen | Contents |
| --- | --- |
| Home / gauge | Level with colour, shape and words, confidence halo, forecast "Strained in about N min", sun dose, rest and water debt, air dose today, provenance chip, one big action, Replay 20x |
| Ride (delivery) | Drop-point map, route time and distance, Simulated ride switch, Start pickup check |
| Pickup check | Face, fingertip, symptoms, then the verdict: fit to ride, rest 5 minutes and water, rest 10 minutes, or look again |
| Riding | Offline map and the next turn in big type beside the live score; camera On or Off, speed; spoken pull-over prompts; crash and collapse countdown |
| Alarm | Who has been asked, who is coming, the SMS button and 112 on screen; "I'm OK" and "I need help" |
| Sharing rules | Rules in the worker's own words, read back for a "haan", with toggles when a rule cannot be understood |
| Today (shift panel) | Level and gauge, four numbers, check-due card, outlook card with the chance of Strained in the next 20 minutes and one line of advice |
| Settings | Your work, Sharing rules, Use a watch, Demo tools (record, replay), Share, Checks and labs, Sensor streams, About with sources and limits |
| Chhaya map | Route with shaded segments, water and shade pins, "+2 min, 70% shade" chip, layers (Shade, Water, Floods, Phone signal, Traffic, Air), flood report, OSM credit |
| Quick check | Steps depend on the work (see Worker panels): face, fingertip with live waveform and perfusion ring, tremor hold, Fitts tapping, speech code, symptoms; 85 to 125 s |
| Alert takeover | Level colour, one instruction, route to shade, "I'm OK" / "I'm resting" |
| Cooling coach | 10-minute timer, steps, re-check at the end |
| Shift report | Time at each level, peaks, changes, gaps, provenance mix, levels-only copy |
| Diagnostics | Sensor health, phone and Android version, thermal headroom, ECTemp 7/7, Safety checks, Keystore self-test, voices, Face model and Small models self-tests |
| Safety checks | Six live scenarios with PASS / FAIL and hidden guard switches |
| Labs | PPG lab, Chest lab, Speech lab, Face check and live face view (development and display-only) |

**Design rules**

- Colour plus shape plus words for every level (works in glare and for colour-blind users).
- Text at least 20 sp on the gauge; everything readable at arm's length in sunlight; high-contrast light theme for direct sun.
- Voice-first: every prompt can be answered by a spoken "haan" / "nahi".

## Demo

The road-safety demo is a 2-minute video; its script is in `docs/road-safety/README.md`. Everything on the path works with the phone in airplane mode. "Replay" and "simulated" are said aloud whenever the chip says REPLAY or SIMULATED.

| Beat | On the phone |
| --- | --- |
| The rider and the risk: a delivery rider, noon, a hot day, short of sleep | Home, level and chip |
| Pickup check: face, fingertip, tapping, how you feel | "Do not ride now" or "Take 5 minutes to rest" |
| Riding: Simulated ride, a Strained level | The phone says aloud to pull over, with the time it costs |
| A crash or a fall, no answer | "Are you OK" countdown, then the alarm: crew, supervisor, SMS and 112 on screen |
| Shade and water | Chhaya Route in airplane mode: fastest at Cool, shade and a water stop at Strained |
| Limits | Crash and drowsiness have no measured accuracy; not tried on a real ride |

The longer walkthrough for a reviewer adds the supervisor console (copy status, paste, levels and coarse reasons only; change one byte in the log for "Chain BROKEN"), Safety checks 6/6 with one guard flipped red, and ECTemp 7/7 on Diagnostics.

Backups: if the camera misbehaves, skip the finger step and show Safety checks. If the phone is unavailable, use the screen recording.

**Demo prep checklist**

- [ ] Record the 2-minute video from the script
- [ ] Real 30 to 60 min ride recorded for the replay (#51; until then the replay is a labelled recording and is not called a real ride)
- [x] Shade tables and offline graph for the demo area bundled in the APK
- [ ] Phone cool, case off, not charging
- [ ] Listen to one alert and one pull-over line in each language and note which sound wrong
- [ ] One real rider quote (#65), or say "we have not yet tested this with riders"

## Pitch and reviewer questions

The pitch deck (10 slides, built from real app screens) and the idea document are in `docs/road-safety/`. They argue three things: heat and tiredness make riders crash, nothing in the rider's day measures it, and Thakaan acts before the crash (a pickup check and a spoken pull-over prompt) and after it (crash detection and a help ladder). **Rule: every number said must have a source in this bible or in `docs/road-safety/Idea.md`.** Crash and drowsiness accuracy, strain accuracy, early-warning lead time and a rider's quote are not measured; say so instead of guessing. Two numbers are **team-reported with no log kept** and may be said only as "in our own check": fingertip pulse about 95% against a reference device, and shade more than 90% accurate. There is **no held-out session** (a recording or walk nobody tuned against), so nothing is validation.

**Do not say:**

- That crash detection or drowsiness detection has a measured accuracy, or that either was tried on a real crash or a real drowsy rider.
- That riding was tested on a bike, with a helmet, at night or in rain.
- That it runs well on a real budget phone: it was run on an Android 8.0 emulator only.
- That it protects pedestrians.
- That Thakaan's prompts reduce crashes: that needs a pilot.
- That the 20-minute outlook is validated: it is a model with design constants.
- "Detects heat stroke" (it flags strain and recommends an action).
- That Gemma decides anything: it only re-words a line the engine chose, a wording check can reject it, and the template is the fallback. The alert lines themselves are fixed templates from the engine's decision.
- That the 95% pulse or the 90% shade figure is validated or held-out.
- That Strained routes are much shadier: the measured gain is a few points of shade for under a minute.
- That the recorded ride is real: replay is labelled replay.

**Story arc**

1. **Problem:** delivery riders spend 8 to 12 hours on a two-wheeler in the heat, often short of sleep. Heat and drowsiness slow reactions before the rider feels ill, and the rider is the last to notice.
2. **Insight:** crash risk can be judged from the rider's body, not only the road. Heart-rate trends reveal heat strain (the US Army's ECTemp approach), and the eyes, hands and taps show tiredness. A phone can sense all of it.
3. **Product:** a pickup check before riding, a spoken pull-over prompt while riding, crash detection and a help ladder after a crash, on the rider's own phone, offline, in their language.
4. **Differentiator:** it runs on the budget phone a rider already has, with no wearable, no server and no SIM data, and its fit verdict needs positive evidence.
5. **Depth:** ECTemp Kalman filter with a Gagge prior, Liljegren WBGT, CUSUM brain battery, GNSS sky view, strain-aware offline routing, template alert lines with a wording guard.
6. **Honesty:** truth labels on every number, a safety invariant with guard switches, 7/7 reference vectors, a tamper-evident log, and the limits named on the deck.

### The pitch deck (`Thakaan — iQOO Hackathon 2026.pdf`)

A 15-slide deck, Team Chole Bhature, Bengaluru, 9 to 11 Oct 2026. It follows the story arc above and states **no accuracy figure**, which is consistent with the claim ledger. Slide to section map:

| Slide | Title | Bible section |
| --- | --- | --- |
| 1 | Cover: tagline, team, event | Vision |
| 2 | The problem, and the red-light spike | Problem and users |
| 3 | The idea: one phone, no wearable, fully offline | Vision |
| 4 | Three watchers, one score, one action | System architecture; Risk engine |
| 5 | Eleven sensors, all inside the phone | The eleven sensors |
| 6 | Four levels, never a temperature; anchors; no flicker | Risk engine; Interventions |
| 7 | Watcher 1, Body: fingertip pulse, ECTemp 7/7, heat-balance prior, 38.5 °C | Body model |
| 8 | Watcher 2, Brain: tremor, tapping, speech code, symptoms, CUSUM | Neurological and behavioural vectors |
| 9 | Watcher 3, Sun: light and colour, satellite sky view, WBGT, "when unsure, assume worse" | Environmental and exposure vectors |
| 10 | Chhaya Route: the cost formula and the budget per level | Chhaya Route |
| 11 | Map layers: shade, pollution, flooding, traffic and signal, crew mesh | Chhaya Route; Additional features 7 |
| 12 | Built for the iQOO 15: what runs where, the LLM guardrail | On-device AI and runtime stack |
| 13 | Models: five made by us, five converted | On-device AI and runtime stack |
| 14 | Privacy: the worker owns the data, no INTERNET permission | Data, privacy, consent |
| 15 | The vision: platforms, compliance, government | Where this goes |

**Where the deck's wording does not match the code or the phone.** Fix these before presenting; the code and the phone are the source of truth.

1. **Track (cover).** The cover says Open Innovation; `DECISIONS.md` locked HealthTech. Confirm which was submitted.
2. **Speech code (slides 8 and 12).** The deck says "on-device Whisper-tiny" and lists kn. The Quick check speech step uses the **Vosk digit grammar**, which has English-India and Hindi models only. Whisper-tiny runs in the Speech lab as an advisory second opinion, is weak in Hindi and weaker in Kannada, and never changes a level. Neither has been tried with a real voice.
3. **Lambda (slide 10).** The deck (and `DECISIONS.md`) say λ rises to 3 by score 75. The code has `MAX_LAMBDA = 6.0`, reached at TSS 75, with floors of 1.0 at Warming and 2.5 at Strained. The Bible's figure of 6 is the as-built one.
4. **Shade layer (slides 10 and 11).** The deck describes the H3 satellite-height grid as the shade map. The default map layer is the **OSM footprint** layer; the satellite-height layer is opt-in, modelled, and checked against no real light.
5. **Light sensor rate (slide 5).** The deck says about 5 Hz; the phone measured 10 Hz.
6. **Measured corrections (slide 11).** "Riders' light and satellite readings correct it" is true only on the rider's own phone. Sharing shade readings between phones is design only.
7. **Check length (slide 8).** "A ~90-second check" holds for the delivery pickup check (about 87 s). The Quick check is 87 to 125 s depending on the kind of work (140 s with the speech step), and none was stopwatch-timed (`METRICS.md` rows 4 and 5).
8. **Privacy (slide 14).** "Follows DPDP Act 2023 principles" and "Light and sky readings: anonymised, snapped to map cells" go further than the build. Per-feature consent screens, a consent log and erase-my-data are **not built**, and the shade-reading upload is **not built**. Say "designed toward DPDP principles; consent and erase-my-data are not built yet".
9. **Models (slide 13).** "5 models we made" includes POS, which is a colour-maths method, not a learned model. The four learned models (activity CNN, SCG denoiser, strain GRU, line-of-sight trees) were trained on **simulated data**, run as shadow models, and never decide a level. The slide's own footer ("maths models set the level; AI gives a second opinion") is correct.
10. **Vision (slide 15).** "A mandated safeguard under gig-worker welfare rules" and "built into delivery apps" are aspirations. The payer is undecided (ticket #62), and nothing in the repo records an agreement with a platform, insurer or board. The signed log shows rest, water and shade breaks that the app recorded; the hash chain proves no edits after recording, not that the observation was true.

**Likely reviewer questions**

| Question | Answer |
| --- | --- |
| How accurate is the crash detection? | Not measured. The thresholds are design values. It needs staged drops of a mounted phone and logged rides over potholes and speed breakers before anyone quotes a number. A false trigger costs one tap, because it only starts the "are you OK" countdown. |
| What if the phone falls off its mount? | That looks like a crash: one false countdown, cancelled with a tap. |
| Does drowsiness detection work with a helmet or at night? | The eye reading often does not: a tinted or fogged visor, night or rain gives "face not seen", which never counts as fit and never lowers a level. The sleep clock covers this gap: from hours slept and wake time it predicts sleepiness with the Three-Process Model of Alertness, with no camera. |
| Will it run on a cheap phone? | It installs on Android 8.0 and newer, 32-bit or 64-bit, with every model on the CPU there (the NPU, GPU and Gemma paths load only on 64-bit Android 13+ phones). The debug APK is about 131 MB because of those libraries. It ran on an Android 8.0 emulator with 2 GB of memory; it has not been timed on a real budget phone. |
| What does it do for pedestrians? | Three things, all from the rider's phone. Wrong way down a one-way street: a spoken warning after 40 m with the seconds the legal way really costs. Near crossings, bus stops, schools (at school-run times) and markets: above 35 km/h it asks for 30 and says what that costs in seconds. And "Someone is hurt": 112 or 108, an alert to nearby Thakaan phones, and the Good Samaritan rights on screen. Two-wheelers hit 28.2% of the pedestrians killed in India in 2023. |
| Why would a passing rider stop to help? | Three in four Indians said they would not, mostly for fear of the police and courts (SaveLIFE survey). The screen shows the law: no civil or criminal liability for helping (Section 134A, Motor Vehicles Act), no one can force them to give their name or address, and they are a witness only if they agree (G.S.R. 594(E), 2020). |
| Does the rider have to tap while riding? | No. While moving it only speaks and vibrates. "I'm OK" is answered after the bike has stopped, by voice or a tap. |
| Who gets called after a crash? | Crew and the supervisor at once, then an SMS to the emergency contact at 60 s with 112 on screen. Nothing is sent or dialled without a human tap. |
| Can you read heart rate on a moving bike? | No, and we don't try. We check at pickups and stops; the heat-balance model carries the estimate between readings. |
| How do you know core temperature without a thermometer? | We estimate a trend (personalised ECTemp on a Gagge prior) and never show a number. Every action fires at or below 38.5 °C because the method loses sensitivity above about 39 °C, and an independent resting-HR rule backs it up. |
| Is the pulse working today? | Be exact: the camera holds a steady 30 fps and a POS method accepts a stable capture. In our own check against a reference device it read about 95% accurate, but we did not log the paired readings, so it is not reproducible and not validated, and we have not separated post-exercise readings. |
| What about darker skin tones for camera heart rate? | Face-based pulse is optional and display-only. Fingertip PPG with the torch is the primary channel. |
| Isn't this just a weather alert? | Weather is one input. Two riders on the same street get different levels. |
| How do we know your numbers are real? | Every number has a REAL, REPLAY or SIMULATED chip; the filter passes 7/7 reference vectors; six safety checks run live and turn red when a guard is switched off. |
| What does the hash chain prove? | That a log entry was not edited after it was recorded. Not that the observation was true. |
| Is the shade real? | It is computed from map and satellite data, not measured, and the screen says so. In our own outdoor check it matched more than 90% of the time, but we did not keep a log, so we do not call it validated. |
| Is it DPDP Act compliant? | Not claimed. It is designed toward the principles (data stays on the phone, no INTERNET permission, sharing rules set by the worker), but per-feature consent screens, a consent log and erase-my-data are not built. |
| What about privacy and employers? | Raw health data never leaves the phone. Supervisors see levels and coarse reasons only, and the worker can hide even those. |
| Does it drain the battery or overheat the phone? | Sensing is event-driven, the riding camera runs in short windows, and a capture guard blocks checks on a hot phone. Battery cost has not been measured. |
| Who deploys it, and who pays? | Delivery platforms or rider unions. It runs on the rider's own phone with no server, so the running cost is the app's upkeep. The payer is not decided (ticket #62). |
| Why on-device? | Roads and sites lose signal, health data is sensitive, and a crash alarm can't wait for a server. |

## Limitations (what Thakaan does not do)

The deck's "where it fails" slide is a short form of this list. Naming the limits ourselves is better than a reviewer finding them.

- **No accuracy figure exists for crash detection or drowsiness.** The thresholds are design values. Neither has been tried on a real crash, a real drowsy rider, or a logged ride over potholes and speed breakers.
- **Night, rain and helmets.** The eye reading needs a visible face in usable light. With a tinted or fogged visor, at night or in rain it will often read "face not seen": never fit, never a lower level, and no eye-based warning. The sleep clock still warns if the rider answered the sleep questions.
- **Phone placement.** Crash detection assumes a handlebar mount or a phone carried on the rider. A phone falling off its mount at speed looks like a crash. A crash below 15 km/h, or with no GPS fix just before it, is missed.
- **Wrong way covers about half the one-way length.** 51.5 of 104.4 km on the demo map can warn; beside a parallel road or the other carriageway the phone cannot tell which road the rider is on and stays silent. Never tried on a real street.
- **Pedestrian zones come from OpenStreetMap.** Unmapped crossings and bus stops get no zone; school hours are a fixed guess; the radii are design values.
- **The hurt alert reaches only Thakaan phones with the crew mesh on.** Tested between two emulators, not two phones. The first steps are general first aid, not medical advice; the rights in languages other than English need a native speaker's review.
- **Heat to crash is evidence, not proof.** Studies link heat and drowsiness to crashes; nobody has shown that Thakaan's prompts reduce crashes. That needs a pilot.
- **Budget phones are not yet measured.** The app ran on an Android 8.0 emulator with 2 GB of memory; speed, battery and heat on a real budget phone, and the 32-bit build, are untested.
- **The watch has never run on a real watch.**

- **Core-temperature estimates fail near the danger zone.** Field validations report high sensitivity below about 38.75 °C and almost every hot reading missed above 39 °C, which is exactly where heat stroke begins. So every action fires at or below 38.5 °C, and a heart-rate rule does not depend on the temperature estimate.
- **Heart checks are spot readings,** not continuous, and fingertip pulse needs a still finger and a cool phone. The team's own check against a reference device reported about 95% accuracy, but the paired readings were not logged, so it cannot be reproduced; no held-out session exists. The only counted rejection rate is 3 of 4 real captures (n = 4, one person), too few to quote as a rate.
- **Validation populations are narrow.** The underlying models were validated mostly on young, Western, often military or athletic men. No study covers South Asian workers, women, older workers or budget phones in motion.
- **Brain signals are personal drift signals,** not validated heat-illness detectors. They are supporting evidence, not a diagnosis.
- **Shade is computed, not measured.** About 95% of OSM building heights are guessed, trees and awnings are mostly unmodelled, and the satellite layer is modelled and unchecked against real light. The team's own outdoor check reported more than 90% agreement, but no log was kept. The route gain from shade is small (a few points of shade for under a minute at Strained).
- **Learned models were trained on simulated data** (activity CNN, chest denoiser, strain GRU, line-of-sight trees). They run as shadow models and never decide a level.
- **Chest-pocket pulse** works only seated and still, and was tuned on synthetic data; real recordings so far come from one person.
- **Face pulse, breathing, variability and oxygen** come from skin colour and are unconfirmed against a reference; the oxygen figure is uncalibrated.
- **Air** is one modelled area value and ventilation from heart rate can be off by about 45% per estimate (middle half), averaging out over a shift.
- **Floods** show "reported flooded", never a depth; a photo freshness check cannot prove a road is flooded.
- **Not a medical device.** ECTemp is patent-covered (US 10,702,165), so commercial use needs a licence.
- **Language strings need native-speaker review** before real deployment.
- **The two panels are untested on a person or a bike.** The riding camera and the pull-over guard have been seen only with a simulated ride. Drowsiness limits (eye closure at or above 15%, two long closures or two yawns) are conservative design values, not tuned on riders. Helmet visors, sunglasses, glare, night, vibration and a handlebar mount are untested.
- **The 20-minute outlook is not calibrated.** It uses fixed push sizes chosen to lean toward warning (3 points per degree of heat-index rise, 2 for dust, 3 when the weather is unknown). It can only add concern.
- **The Quick check choices per job are assumptions** about each kind of work, not yet tested with those workers (#65). Leaving the app mid-check resets the check.
- **The map covers the demo window only** (about 3.3 km in Bengaluru). Directions say what to do and how far because the graph has no street names; arrival time uses road-class speeds and typical traffic for the hour, not live traffic. The weather cache covers 8 to 13 October 2026.
- **No held-out session exists,** so every number in this bible is development-time. Nothing in it is validation.

**Where this goes — Compliance, not surveillance**
A Keystore-signed, hash-chained log records rest, water and shade breaks and peak level. Supervisors see levels and coarse reasons, never heart rate or voice. **The chain proves entries were not edited afterwards; it does not prove the reading was true.**

## What we build on the iQOO 16 (Builders Cup · Planned Extensions, tickets #78 to #81)

For the **iQOO Builders Cup · India Edition (Finale Dec 26–27, Bengaluru)**, four new capabilities unlock hardware present on the **iQOO 16** (165Hz OLED, ultrawide camera, NPU On-Device AI, Prime Core CPU, ultrasonic fingerprint sensor) while obeying every existing safety invariant (all four are **Planned / Target** extensions, not yet part of the Oct 2026 verified baseline):

1. **Pupil + 165Hz smooth-pursuit eye check (OLED stimulus + front camera):** The OLED flashes a controlled light while the front camera films how fast the pupil constricts and recovers, and a **165Hz** dot on screen adds a smooth-pursuit tracking check. It takes ~5 seconds, requires no typing, and adds a new independent evidence family to the Brain battery. Executed **in shade only**, since bright sun shrinks the pupil.
2. **Hydration by camera (rear camera + CCT):** A photo of urine colour, white-balance calibrated with the colour-temperature sensor; a skin-pinch recovery video; and a bottle-level photo that updates the drink ledger (`E8`) without manual taps. Frames stay in RAM only.
3. **Measured sky-dome shade (ultrawide camera on NPU + BLE crew mesh):** Directly addresses the baseline's admitted *"computed, not measured"* weakness (95% guessed OSM building heights) and the radiant-heat gap avoided by refusing to use the phone as a globe thermometer. The ultrawide camera segments sky, buildings and ground on the **NPU** to estimate measured sun exposure and surface-material radiant heat, writing local corrections into the shade grid and spreading them across nearby phones over the **BLE crew mesh** so riders build a live street-level heat map.
4. **Ultrasonic fingerprint sweat / skin-moisture proxy (`EXPERIMENTAL`):** Uses the **ultrasonic fingerprint sensor** (which works on wet fingers and images sub-surface skin) to extract a sweat and skin-moisture proxy—and potentially a pulse signal to cross-check against rear-camera PPG. Strictly labelled **`EXPERIMENTAL`** on provenance chips since it is unvalidated, and **may only raise a strain level, never lower it**.

## Where this goes

*A direction, not a result, and not a funded plan.*

1. **Pilot.** About 50 riders for 4 weeks in one city, comparing near misses and crashes with a matched group, and logging how often riders pulled over when told to (the ride summary already counts prompts not followed). Before the pilot: staged drops of a mounted phone and logged rides, to set and measure the crash thresholds.
2. **Platforms: built into delivery apps.** A riding-safety layer every rider gets on the phone they already use. This fits rule 10 (Thakaan sits on top of the job), but no delivery platform integration exists.
3. **Compliance: proof of safe shifts.** The signed exposure log shows that rest, water and shade breaks were offered and taken, at the level of levels only, never health data. Keep the caveat: the chain proves entries were not edited, not that the observation was true.
4. **Government: a mandated safeguard.** Heat-strain and fatigue monitoring as a requirement for platforms under gig-worker welfare rules. This is an aspiration, not a regulation we have confirmed.

What stands between today and that vision: crash and drowsiness thresholds measured on real rides, pulse and strain accuracy measured against a reference on a held-out session, fitted and calibrated Strain Score weights, shade checked against real light, a real budget phone and a real watch, consent screens, encrypted storage and erase-my-data, tests with real riders (#65), native-speaker review of every line, and an ECTemp licence or an unpatented replacement.

## Build plan

Build in phases, each ending in something that works on its own. The ticket-level plan is `docs/Thakaan — Build Map v1.md` (65 tickets in strict dependency order) and the live status is `docs/TICKETS.md`. Priority: CORE first, SUPPORTING after the spine works end to end, SEED narrate-only; Phase 9 is cut first when time runs out.

| Phase | What gets built | Status |
| --- | --- | --- |
| 0 Skeleton | Kotlin + Compose app, sensor hub with provenance, inference seam, Diagnostics, recorder and replay | Built; seam and Diagnostics seen on the phone |
| 1 Fingertip PPG | Camera2 lock, pipeline, quality gates, quick and full checks, thermal guard | Built; steady 30 fps seen; no red-only capture passed in early tests; about 95% reported against a reference, not logged |
| 2 Motion and context | Activity and mode, stop detector, collapse with countdown | Built; collapse countdown seen on the phone |
| 3 Environment and exposure | E1, irradiance and dose, weather cache, WBGT, rest and drink, sky view | Built; WBGT library seen on the phone; sun and shade outdoors not yet |
| 4 Body model | ECTemp 7/7, personalisation, Gagge prior, hydration, excess HR, sit-to-stand, onboarding, chest SCG, face | ECTemp 7/7 seen on the phone; rest built, not verified |
| 5 Brain battery | Tremor, Fitts, speech code, symptoms, CUSUM, gait, brief PVT | Built; Fitts seen with real taps; speech not tried with a real voice |
| 6 Risk engine and safety | TSS, alert ladder, property test, Safety checks tab, cooling coach, forecast, quick-check flow | Safety checks seen on the phone; property test green |
| 7 Chhaya Route | OSM graph, shade layers, strain-aware routing, map, light-map logging, recorded ride | Offline routing seen on the phone; real recorded ride not done |
| 8 Console and proof | Supervisor console, hash-chained log, provenance chips, airplane-mode proof | Keystore signing and tamper detection seen on the phone |
| 9 Optional | Gemma coach, air dose, flood reports and crew mesh | Gemma and air built; mesh not run between two phones |
| 10 Proof and demo | Limitations, pitch, demo video, rider feedback | Idea document, 10-slide deck from real app screens and video script written; the video, a rider quote and a held-out session still to do |
| 11 Riding safety (v4) | Pull-over guard, road-crash detection, Get-Up Vote, escalation ladder, sharing rules, reminders, watch | Built and laptop-tested; pull-over prompts and the alarm seen on the emulator; no real ride or crash |
| 12 Budget phones (v4) | Android 8.0+, 32-bit libraries, every model on the CPU there (NPU, GPU and Gemma gated to 64-bit Android 13+), version checks | Built; seen on an Android 8.0 emulator with 2 GB of memory; not on a real budget phone |

## Build status as of 16 Dec 2026

Legend: **Phone** = seen working on the first test phone; **Emulator** = seen working on an Android emulator (December); **Built** = code and laptop tests only; **No** = not built.

| Area | State | Notes |
| --- | --- | --- |
| Offline operation | Phone | No `INTERNET` permission; routing works in airplane mode |
| Provenance REAL / REPLAY / SIMULATED | Phone | Replay 20x shows REPLAY on Home and Chhaya; not yet checked on every screen |
| ECTemp 7/7 vectors | Phone | Quadratic reference model matches at 1e-9; sigmoid is the personalised path |
| Personalised filter live in the engine | Built | Vectors, 12-minute gap and 160 bpm spike tests pass on the laptop; live switch-on not confirmed |
| Safety checks (6) with guard switches | Phone | 5/5 seen, guards 1 to 5 seen red; check 6 added after one guard turned nothing red, unit-tested, not re-seen |
| Safety property test | Built | 1,500 random degraded shifts pass on the laptop; each guard off makes the property fail |
| Keystore signing, tamper detection | Phone | Hardware-backed key on the test phone; changed byte and cut-off end both caught. On older phones the app reads the security level the older way |
| Fingertip pulse | Built | Gates uncalibrated; no capture accepted by the red-only gates in early tests; POS method accepts a table capture; about 95% against a reference reported by the team, no paired readings logged (development-time, not validated) |
| Shade vs real light | Reported | More than 90% in the team's own outdoor check, no log; layer, number of places and method not recorded |
| Route trade-off per level | Built | Measured on the real graph, 150 trips, two seeds: Strained about +30 to 51 s for +2 to 5 shade points; not seen against real shade |
| Tremor, Fitts, symptoms, CUSUM, gait, PVT-B | Built | Fitts accepted with real taps; five baseline runs still to do |
| Speech code | Built | Vosk grammar loads; real voices untried |
| Collapse detection | Phone | Upright-to-flat still phone starts the countdown; "I'm OK" effect and cushion drop not reported |
| Sun / shade, GNSS sky view | Built | Indoors only so far; GNSS and colour-temperature sensor gave no data indoors |
| WBGT (Liljegren) | Phone | Library loads, plausible value |
| Risk engine, alerts, voices | Phone | Five voices installed; how they sound is unchecked |
| Chhaya routing, OSM layers | Phone | 38% and 49% shade on two test routes; shade is computed |
| Air and Traffic layers | Phone | Both draw with legends; Air matches Home's air dose, Traffic is an assumed pattern |
| Phone signal layer | Built | Not tested: the test phone has no SIM; needs a phone with a SIM and a walk |
| Tabs, work-type picker, Quick check by work | Phone | Seen; the onboarding step on a fresh profile not yet seen |
| Shift panel: scheduled checks, outlook | Phone | Outlook card, check-due card and reminder seen; first-run reminder missed once, cause unknown; outlook above 0% in real heat not seen |
| Ride panel: pickup check, simulated riding screen | Phone | Look again and Rest verdicts, rest countdown, riding page seen with the simulated ride; the Fit verdict, Delivered summary and the camera on a moving bike with a real face not verified |
| Flood reports, crew mesh | Built | Photo check and relay rules laptop-tested; mesh not run between two phones |
| Gemma explainer | Phone | Loads on GPU; wording guard seen rejecting a line |
| Whisper-tiny, Vosk, EfficientPhys, SegFormer, four shadow models | Phone | Load and produce output; accuracy unproven. Model files are not in the repository and are pushed separately |
| Chest pulse | Built | Real chest recordings agree with a counted pulse of 70 in two runs (70.6, 73.2) at the lab tolerance of 6 beats; the continuous stream stays at 4 |
| Console and chain verifier | Built | Verifier cross-checked against Kotlin fixtures; console clipboard flow not tested on the phone |
| Shift report | Phone | Levels logged; survives closing the screen |
| Riding smoothness N2, passive touch drift N5, confusion N6 | No | |
| Probability calibration of TSS, fitted weights | No | |
| Encrypted database, per-feature consent, erase-my-data | No | |
| Thermal governor beyond capture guard | No | |
| Notification sync, Wi-Fi Aware mesh | No | |
| Pyaau QR network, rotation advisor, crew roll-call, shift planner | No | |
| Pull-over guard | Emulator | Spoken prompts seen on a simulated ride; laptop tests for prompts, repeats, lost speed and stopping; never on a real bike |
| Road-crash detection | Built | Laptop tests: crash, pothole, hard braking, short stop, lost GPS, a phone dropped while parked, a full crash through the shift engine; no real crash data |
| Get-Up Vote | Built | Laptop tests for each voter, abstentions and the help override |
| Escalation ladder, SMS and 112 | Emulator | A fall with no answer reached crew, supervisor, SMS and 112 on Android 16 and Android 8.0 |
| Sharing rules | Emulator | Rules read from the worker's words, read back, applied; alarm exception tested |
| Drink, rest and check-in reminders | Built | Laptop tests for gaps, riding, collapse and Danger silence |
| Watch companion | Built | Builds and its signal tests pass; never run on a real watch |
| Android 8.0+, 32-bit, CPU path | Emulator | Android 8.0 emulator with 2 GB of memory: setup, sensing, the fall alarm, pickup check and a ride with no crash; lint finds no call too new for Android 8.0; not on a real budget phone; the 32-bit build not run |
| Metrics table (#60) | Partly | Not carried into this repository; the figures that matter are quoted in this bible with their state. No held-out session exists |
| Demo video (#63), rider quote (#65) | No | The video script is ready (`docs/road-safety/README.md`). Strain, crash and drowsiness accuracy and early-warning lead time are unmeasured: say nothing. Pulse about 95% and shade more than 90% only as "in our own check" |
| Idea document and pitch deck (#64) | Done | `docs/road-safety/`: the idea document and a 10-slide deck built from real app screens |

## Glossary

| Term | Meaning |
| --- | --- |
| ApEn | Approximate entropy: how irregular a signal is; planned for steering yaw (N2, not built) |
| CCT | Correlated colour temperature, from the colour-temperature sensor |
| Chhaya Route | Thakaan's strain-aware shade and water routing |
| CUSUM | Cumulative-sum change detection: small repeated slowdowns add up like a filling bucket until it overflows |
| ECTemp | US Army Kalman-filter model that estimates core-temperature trend from heart rate (patent US 10,702,165) |
| EKF | Extended Kalman filter |
| Fitts tapping | Tapping between two targets to test motor coordination; scored as throughput in bits/s |
| HRV / PRV / RMSSD | Heart-rate variability / its pulse-derived version / its beat-to-beat measure; never from under 60 s of clean pulse |
| Independent families | Different kinds of brain evidence (motion, touch, voice, navigation, symptoms) that must agree before a flag counts |
| Perfusion index | How strong the pulse signal is in the fingertip; too hard a press kills it |
| POS | Plane-orthogonal-to-skin, a classic PPG / rPPG colour projection |
| PSI | Physiological Strain Index, 0 to 10 |
| Pyaau | A public water point; Thakaan's opt-in water-stop network (design only) |
| PVT-B | Brief psychomotor vigilance test: lapses over 500 ms, false starts, mean 1/RT |
| rPPG | Remote photoplethysmography: pulse from skin colour on camera |
| SCG | Seismocardiography: heartbeat from chest vibration |
| TSS | Thakaan Strain Score, 0 to 100 |
| C/N0 | GNSS carrier-to-noise density: satellite signal strength |
| Gagge two-node model | Core + skin heat-balance model of the body |
| H3 | Uber's hexagonal grid; used here for the baked satellite-height shade table (res 11) |
| LOS / NLOS | Satellite seen directly / only by reflection |
| NIS | Normalised innovation squared: outlier test for filter observations (gate 3.84) |
| PHS (ISO 7933) | Predicted Heat Strain model: sweat rate and core rise |
| UTCI / WBGT | Heat-stress indices; WBGT (Liljegren) drives anchors, UTCI is display-only |
| REAL / REPLAY / SIMULATED | Provenance labels: measured live, recorded then played back, or generated |
| Safety invariant | The rule that losing or degrading information may never lower the strain level |
| Guard switch | A hidden switch that disables one safety guard so its check must turn red |
| Hash chain | Each log entry stores a fingerprint of the previous one, so editing history is detectable |
| Test vector | A fixed input with a known correct output, used to check an implementation |
| Minute ventilation (V_E) | Litres of air a person breathes per minute |
| PM2.5 | Fine particles (2.5 micrometres or smaller) that reach deep into the lungs |
| ODbL | The open licence for OpenStreetMap data; requires a credit line |

## Additional features

These seven features were added after the first text of this bible; the v4 riding-safety features are described under "Riding safety". Each now has a defined shape and a build state.

| # | Addition | One-line purpose | State |
| --- | --- | --- | --- |
| 1 | Truth labels: REAL / REPLAY / SIMULATED | Every number on screen says where it came from | Built; seen on Home and Chhaya |
| 2 | Limitations | Say plainly what the models cannot do | Written; a short form is on the deck's "where it fails" slide |
| 3 | Safety-invariant test and a Safety checks screen | Prove that lost or bad data never lowers the level | Built; seen on the phone |
| 4 | ECTemp test vectors | Prove the core-temperature filter is implemented correctly | Built; 7/7 seen on the phone |
| 5 | Hash-chained proof-of-exposure log | Make the exported heat log tamper-evident | Built; verified on the phone and in the browser |
| 6 | Offline map bundle from OpenStreetMap | Roads, water points and rest stops for the demo city | Built; bundled in the APK |
| 7 | Air and rain layers | Breathing dose, rain and waterlogging, in the same app | Built, laptop-tested; flood layer from rider reports only |

### 1. Truth labels: REAL, REPLAY, SIMULATED

**What it is.** Every number the app or the Console shows carries a small chip saying where it came from.

| Label | Meaning | Example in Thakaan |
| --- | --- | --- |
| REAL | Measured live, now, on this phone, or a real public data source | Live fingertip heart rate; a cached weather reading |
| REPLAY | A real recording played back later | The 20x replay of the recorded ride |
| SIMULATED | Generated for the demo, not measured | Any made-up colleagues on the crew board; any invented hotspot; demo level overrides on the map |

**How it works.** A `provenance` field is stamped on every reading at the sensor-hub layer. Anything computed from a REPLAY or SIMULATED input inherits that label, so a strain score driven by replayed heart rate is shown as REPLAY, never REAL. One chip appears on the gauge, the forecast, the sun dose, the Chhaya chips and each Console row. On the phone, a replay run reported REPLAY on every stream.

**Why.** No reviewer can claim something shown as live was staged, and the boundary between measured and replayed data is visible instead of hidden.

### 2. Limitations

See the "Limitations" section above. A short form is on the deck, and each item is a ready answer to a reviewer's question.

### 3. Safety-invariant test and a "Safety checks" screen

**The rule.** *Losing or degrading information may never lower the strain level.* This is rule 11, turned into an automated test and a screen.

**Part A: a property test.** Run the level calculation on randomly generated shifts, then randomly remove or corrupt inputs (HR missing, stale or noisy; GNSS lost; light sensor blocked; model unavailable). A degraded run is compared with a reference run whose body and brain evidence freezes at the moment of degradation, and the degraded run may never show a lower level. The test fails if any dropout produces a lower level. Each guard switched off makes the property fail, and it fails when a deliberate bug lowers a level.

**Part B: a "Safety checks" tab** on the Diagnostics screen that runs these scenarios on the phone and shows PASS or FAIL for each:

1. No fresh heart rate: level falls back to exposure and time, never to Cool by default.
2. Stale heart rate: confidence widens and the level does not drop.
3. GNSS lost: shade state is treated as unknown, which counts as sun.
4. Body score says Cool but two brain families are flagged: level is at least Strained.
5. The language model (or any phrasing hook) suggests a different level: the model's text is ignored; the engine's level stands.
6. Missing weather counts as hot: level is at least Warming with no weather data.

**Making the checks mean something.** Each scenario is shown to fail when its guard is switched off. This caught a real defect: the "missing weather" guard turned nothing red when flipped, so check 6 was added. A check that cannot fail proves nothing.

### 4. ECTemp test vectors

**What ECTemp is.** A published Kalman-filter method from US Army research (Buller et al., 2013) that estimates a person's core-temperature trend from heart rate alone, named in this bible as the core-temperature filter (P5).

**How it works.** `ectemp_vectors.json` holds seven reference cases that earlier Python and TypeScript implementations reproduce. The Kotlin implementation loads the same file, runs each case with personalisation off, and must match. Diagnostics shows "ECTemp vectors 7/7 pass", on the phone and on the laptop.

**Filter settings to use** (unless a test says otherwise):

- one filter step per minute, using the median heart rate of that minute;
- Q = 0.000484, R = 356.4544, NIS gate 3.84;
- starting variance 0.02, or 0.2 if the worker logs on already hot;
- action thresholds at or below 38.5 °C (38.0 °C for workers not yet acclimatised), never relying on an estimate above 39 °C.

**One thing tested explicitly.** The reference cases assume a reading every minute. Thakaan feeds readings mainly at stops, so the filter predicts through gaps and its variance grows, never shrinks. That behaviour has its own tests.

### 5. Hash-chained proof-of-exposure log

**What it is.** Each log entry (shift, time, sun dose, rests, peak level) stores a short fingerprint (SHA-256) of the entry before it, and the log is signed with an ECDSA P-256 key held in the Android Keystore (hardware-backed where the phone has secure hardware). If anyone edits or deletes an earlier entry, every later fingerprint stops matching.

**How it works.** The Shift report export includes the chain and signature. The console verifies it in the browser and shows "Chain OK" or "Chain BROKEN". On the phone: a changed byte is caught (entry content was changed), a cut-off last entry is caught (expected 3 entries, found 2), and changed data fails the signature. The demo beat is to change one byte and show "Chain BROKEN".

**Honest caveat.** A valid chain shows that entries have not changed since they were recorded. It does not prove the original observation was true. Say this whenever the log is shown.

### 6. Offline map bundle from OpenStreetMap

**What it is.** Chhaya Route needs roads, water points, shops and rest stops for the demo area, packed to run offline.

**How it works.** Scripts (`tools/chhaya/build_graph.py`) fetch roads and amenities from OpenStreetMap for the Bengaluru demo area and pack them into a compact graph that ships in the APK with the precomputed shade tables. Amenities pulled: roads, `amenity=drinking_water`, tea stalls and shops, fuel stations and rest points.

**Label limits honestly.** OpenStreetMap cannot certify water quality. Water points show as "listed, quality unverified" until riders confirm them.

**Licence.** OpenStreetMap data is © OpenStreetMap contributors (ODbL); the credit is shown wherever OSM data appears. Satellite-height and canopy sources carry their own CC BY credits (see `docs/ASSETS.md`); the SegFormer weights are non-commercial research use only.

### 7. Optional air and rain layers

These layers extend the app beyond heat. They must never delay or weaken the core strain loop. They do not change the strain level; they are shown as separate cards and map layers.

#### 7a. Breathing dose (air pollution)

**What it is.** The amount of polluted air a worker actually breathes, not the city headline number.

```latex
Dose_{PM2.5} = \sum C \times V_E \times \Delta t
```

C = PM2.5 concentration (µg/m³), V_E = minute ventilation (litres of air breathed per minute), Δt = time in each interval.

**How it works (as built).**

- **Concentration.** The phone has no PM2.5 sensor. The value is a modelled area value from Open-Meteo (Copernicus CAMS, about an 11 km grid), cached for the demo week, and labelled as such, not as a station reading and not the worker's own air. An OpenAQ key was not obtained.
- **Ventilation.** Estimated from heart rate with the Greenwald et al. (2019) pooled power model (471 people, 14,550 measurements). It is essentially unbiased on average, but single estimates can be off by roughly 45% (middle half), averaging down over a shift. It was validated with measured heart rate, not phone camera pulse. Between heart-rate checks, ventilation is a workload estimate from E6 and is labelled as an estimate.
- **Lung capacity.** A typical value and an unknown sex (middle value) are used until entered.
- **Output.** An "Air dose today" card on Home, shown to one decimal under 10 µg. The shift report shows levels only.

#### 7b. Rain and waterlogging

**What it is.** Warn a rider about a flooded road and keep the route off it.

**How it works (as built).**

- **Rider flood report.** One tap plus a fresh photo: "road flooded here". A photo freshness check rejects stale or blank photos, but it cannot prove a road is flooded. A report closes every road segment within 30 m (parallel lane, side road) and expires after 3 hours.
- **Crew mesh.** A report heard from a nearby phone closes roads like a local one, but is anonymous and unverified, so reports are limited to 3 hops, 20 an hour and 3 km, and can only add closures.
- **Rain-onset cue.** The test phone has no barometer, so the cue comes from a lux and colour-temperature drop plus the cached forecast. It is a local hint, not a measurement of rainfall.
- **Not built:** a modelled flood-prone layer (no elevation or drain data was fetched, by choice) and a known-hotspot list.
- **Honest limit.** Flood depth is not measured. The app shows "reported flooded", never a depth. An unverified report is shown as caution, not clear.

**Extended route cost.** The flood term is part of the live edge cost:

```latex
C_e = t_e\,\big(1 + \lambda(TSS)\cdot S_e(h)\big) + \mu\,H_e + F_e
```

F_e is very large (the road is effectively closed) for an edge with an active report until the report expires. At F_e = 0 the cost is the original formula. The air term (ν A_e) from the first design is not used: the air value is one number for the whole area, so it cannot rank streets, and the Air map layer is display-only.

### Glossary additions

| Term | Meaning |
| --- | --- |
| Shadow model | A learned model that runs beside the rule-based path, is shown on Diagnostics, and never decides a level |
| Crew mesh | Bluetooth LE extended advertising between nearby phones for flood reports and buddy alerts |
| Pickup check | The delivery partner's check at the restaurant that gives the verdict: fit to ride, rest, or look again |
| Outlook | The estimated chance of reaching Strained in the next 20 minutes, from heat, dust and the strain trend; a design estimate, not calibrated |
| Camera window | A short stretch of front-camera watching while riding, switched on and off by speed, position and heat |
| Development-time | A number the team looked at while building, so it may be tuned to. Not validation |
| Held-out session | A recording or walk nobody tuned against, kept aside for measuring accuracy. None exists yet |
| REPORTED (metric label) | A figure the team reported by hand with no log kept, so it cannot be reproduced. Say "in our own check" |
| Pitch deck | The road-safety deck in `docs/road-safety/`; the 15-slide October PDF `Thakaan — iQOO Hackathon 2026.pdf` (Team Chole Bhature) |
| HTP / QNN | Qualcomm Hexagon tensor processor / Qualcomm neural network runtime |
| Pull-over guard | The spoken prompt to pull over while riding, repeated while the rider keeps moving |
| Get-Up Vote | Steps, an upright phone and a quick reply that decide whether to believe an "I'm OK" |
| Escalation ladder | Crew, supervisor, then SMS and 112, each step timed; silence moves to the next person |
| Sharing rule | A rule the worker sets in their own words that hides the level, reasons or location from the supervisor or crew |
