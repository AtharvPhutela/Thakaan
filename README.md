<div align="center">

# THAKAAN (थकान)

**Garmi se pehle, Thakaan.** *(Before the heat gets you.)*

*An offline phone app that keeps delivery riders off the road when heat and tiredness make riding unsafe, tells them by voice to pull over, protects the people walking around them, and gets help to anyone hurt on the road*

**Road Safety Innovation Challenge 2027 · Theme 2: Protecting Two-Wheeler Riders and Pedestrians**

**iQOO Builders Cup · India Edition · Finale Dec 26–27, Bengaluru · Build on Mobile (Teams of 1 to 3) · Target: iQOO 16**

*Core offline baseline originally built at the 48-hour iQOO Hackathon 2026 Grand Finale (9–11 Oct 2026, Bengaluru, iQOO 15); expanded for the iQOO 16 with NPU On-Device AI, Prime Core CPU, 165Hz OLED, ultrawide camera, and ultrasonic fingerprint sensing, and for the Road Safety Innovation Challenge with the riding-safety, budget-phone and pedestrian work below.*

**Team Bhole Chature** (Road Safety challenge) · 📄 [**Idea and pitch deck**](docs/road-safety/)

**Team Chole Bhature** (iQOO Hackathon and Builders Cup) · 📄 [**Pitch deck (PDF, 15 slides)**](Thakaan%20—%20iQOO%20Hackathon%202026.pdf)

</div>

> **Protects the people a rider could hit.** In 2023, two-wheelers were the vehicle that hit 28.2% of the pedestrians killed on India's roads, more than cars ([MoRTH, Road Accidents in India 2023](https://morth.nic.in/sites/default/files/Road-Accident-in-India-2023-Publications.pdf)). Three features are for them:
>
> - **Wrong way down a one-way street.** Within 40 m the phone says so, and how much longer the legal way really is (62 seconds on our test street). People crossing look toward the traffic they expect; at junctions, drivers scan the usual direction and miss cyclists coming from the other side ([Summala et al., 1996](https://pubmed.ncbi.nlm.nih.gov/8703272/)).
> - **30 where people walk.** The offline map holds 446 marked crossings, 107 bus stops, 75 schools and the market streets of central Bengaluru. Above 35 km/h in one, the phone says: "Bus stop, people step out from behind the bus. Slow to 30. It costs only 2 seconds. A crash at 45 is 5 times as likely to kill as at 30." School zones count only at school-run times. London's 20 mph zones cut road casualties by 41.9%, most of all for young children ([Grundy et al., BMJ 2009](https://pubmed.ncbi.nlm.nih.gov/20007666/)).
> - **"Someone is hurt."** One button dials 112 or 108, shows the GPS position to read to the operator, and tells every Thakaan phone in Bluetooth range, with no internet, so the nearest rider can get there first. When Stockholm texted volunteers within 500 m of a cardiac arrest, bystander CPR rose from 48% to 62% ([Ringh et al., NEJM 2015](https://pubmed.ncbi.nlm.nih.gov/26061836/)). Three in four Indians said they would not help a crash victim, most for fear of the police and courts ([SaveLIFE survey](https://www.grsproadsafety.org/survey-in-india-reveals-that-3-out-of-4-bystanders-would-not-help-an-injured-road-crash-victim/)), so the screen also shows the helper's rights under Section 134A of the Motor Vehicles Act, in five languages, ready to show a police officer.
>
> **Knows you're too sleepy before your eyes show it.** Thakaan runs the Three-Process Model of Alertness ([Åkerstedt, Folkard and Portin, 2004](https://pubmed.ncbi.nlm.nih.gov/15018267/)), a fatigue model used to check the shift plans of train drivers and airline crews, on how long you slept and when you woke. It tells a night rider "alert until about 01:15" and asks for a 20-minute nap once you cross the line where, in the paper, brain-wave signs of sleepiness can double. No camera needed, so it still works at night, under a visor and in rain.
>
> **Warns you about the sun.** From the sun's position and your GPS heading, it warns you when a low sun is in your eyes, or behind you and in oncoming drivers' eyes. A study of 100,411 pedestrian crashes in Taiwan ([BMJ Open, 2019](https://pmc.ncbi.nlm.nih.gov/articles/PMC6720250/)) found glare-related crashes were more likely to kill.
>
> **Shows what speeding really buys.** Riders speed to save time, so at 62 km/h the phone says it out loud: slowing to 50 for the 4 km left costs only 56 seconds, and a crash at 62 is 2.4 times as likely to kill. The risk comes from the Power Model behind WHO's speed guidance ([fact sheet](https://www.who.int/news-room/fact-sheets/detail/road-traffic-injuries)): every 1% more speed means 4% more risk of a fatal crash. 50 km/h is WHO's urban limit. The ride summary adds up how many seconds speeding actually saved, usually less than a minute.
>
> **Tells you to be seen when the light goes.** In the BMJ's Auckland study of 1,696 motorcycle riders ([Wells et al., 2004](https://pubmed.ncbi.nlm.nih.gov/14742349/)), riders in reflective or fluorescent clothing had 37% fewer crash injuries, and riders in a white helmet 24% fewer. From the sun's position, the phone knows when dusk starts and says once: headlight on, wear something reflective.

---

## Road safety: Theme 2, protecting two-wheeler riders and the pedestrians around them

**Theme:** Protecting Two-Wheeler Riders and Pedestrians. **Who it protects:** app-based delivery riders on two-wheelers in Indian cities, aged mostly 18 to 45, the group the theme names as highest-risk. **Where:** hot Indian cities; the offline map in this build covers central Bengaluru. **Pedestrians:** two-wheelers hit more of the pedestrians killed in India than any other vehicle (28.2% in 2023), so the rider's phone also guards the people a rider could hit: wrong-way warnings, 30 km/h zones and the "Someone is hurt" button. The low-sun glare study cited above is itself a study of pedestrian crashes.

**The problem.** A delivery rider spends 8 to 12 hours on a two-wheeler in the sun, under time pressure, often short of sleep. Heat and fatigue slow reactions and judgement well before the rider feels ill, and the rider is the last to notice. Nothing in the rider's day measures this, and nothing tells them to stop.

**Evidence that heat and drowsiness cause crashes:**
- Motorcycle crash attendances in Sabzevar, Iran (2011 to 2017) rose on hot and extremely hot days, and heat gave the largest risk estimates; about 11% of attendances were attributed to non-optimal temperatures ([Environmental Science and Pollution Research, 2022](https://link.springer.com/10.1007/s11356-022-21151-8)).
- Across 272 Latin American cities (2000 to 2019), road deaths were 1.16 times as likely on very hot days and 1.18 times on extremely hot days as on days at the ideal temperature ([SALURBAL, Drexel University, 2025](https://drexel.edu/lac/media/news/2025/October/heat-road-mortality/)).
- In Jinan, China, high temperatures were associated with road deaths over the following days, most strongly for motorcycle occupants ([case-crossover study](https://pmc.ncbi.nlm.nih.gov/articles/PMC11074458)).
- Measured by eye closure (PERCLOS) on pre-crash video, the driver was drowsy in 9.5% of crashes in a large US naturalistic study of car drivers ([AAA Foundation for Traffic Safety](https://aaafoundation.org/prevalence-drowsy-driving-crashes-estimates-large-scale-naturalistic-driving-study/)). We found no rider-specific figure.
- In a 2025 survey of 1,000 platform workers in 10 Indian cities, 27% reported a traffic accident and 62% a near miss (self-reported, not peer-reviewed; [reported by Trak.in](https://trak.in/stories/27-gig-workers-encounter-accidents-25-work-more-than-70-hrs-week/)).

**What Thakaan does on the road:**

| Moment | What happens | Where in the code |
|---|---|---|
| Before a ride | A 2-minute pickup check (face, pulse, tapping, how you feel). Danger means **do not ride**; Strained, a reported symptom or drowsy eyes mean rest first. Fit needs positive evidence: a face the camera could not read never counts as fit | `ride/RideRules.kt` (`RideFitness`) |
| Sleep clock | From the check-in's hours slept and wake time, the Three-Process Model predicts alertness through the day and shows when it will fall below the sleepiness line. Below it, the pickup check asks for a 20-minute nap and the ride guard says so aloud, at most every 15 minutes. It needs no camera, so it covers the night and visor cases the eye reading misses | `body/SleepClock.kt`, `ride/RideGuard.kt` |
| Speeding | Above 55 km/h for 8 s with at least 500 m to go, one spoken line with the seconds that slowing to 50 would cost and how many times as likely a crash is to kill, (v / 50)^4 from the Power Model WHO cites. At most every 5 minutes. The ride summary adds up the seconds riding above 50 actually saved | `ride/SpeedCost.kt` |
| Dusk and dark | When the sun drops below 6°, and again after civil twilight ends, one spoken line: headlight on, wear something reflective. The pickup page shows the Auckland study's numbers | `ride/BeSeen.kt` |
| Low sun | The sun's position (NOAA algorithm) against the GPS heading: within 25° of the line of travel, one spoken warning to slow down and keep a gap, or, with the sun behind, to watch for oncoming drivers who cannot see you. At most once every 10 minutes, only while moving | `ride/SunGlare.kt` |
| While riding | The front camera reads the eyes in short windows (not at stops, not near the drop point, not when the phone is hot). Drowsy signs or a level of Strained or Danger trigger a **spoken** pull-over prompt with its time cost, repeated every minute while the rider keeps moving | `ride/RideGuard.kt`, `ride/RideMonitor.kt` |
| A crash | Riding at 15 km/h or more, a 3 g impact, then still stopped 8 s later: the phone asks aloud "are you OK" for 15 s. No answer raises the alarm: nearby crew and the supervisor are asked at once, and 60 s later SMS to the emergency contact is offered, with 112 on screen | `motion/RideCrash.kt`, `risk/EscalationLadder.kt` |
| A fall at a stop or a heat collapse | Fall or slump plus stillness, then the same countdown | `motion/Collapse.kt` |
| Wrong way | Every road within 15 m of the GPS fix is checked against the heading. Only when no road there allows the direction of travel and a one-way street forbids it, and after 40 m of riding that way, one spoken line: wrong way, people crossing are looking the other way, and the extra seconds the legal route really takes. At most every 2 minutes; the ride summary counts the stretches. Divided roads (two one-way carriageways side by side) never warn | `chhaya/WrongWay.kt` |
| People on foot | 1,978 zones from OpenStreetMap: marked crossings, bus stops, school grounds (school days, 07:00 to 09:30 and 12:00 to 16:30) and market streets. Inside one, the reference speed drops from 50 to 30; above 35 km/h for 3 s, one spoken line per pass with the seconds that 30 costs over the rest of the zone and the risk ratio (v / 30)^4. A banner shows the zone while inside it | `chhaya/PedZones.kt`, `tools/chhaya/build_zones.py` |
| Someone is hurt | On the Ride tab, the Today screen and the riding screen: call 112 or 108 (the dialler opens, the rider presses call), the place to read to the operator, an anonymous "someone is hurt here" over the crew mesh (no name or number; live 30 minutes; 3 hops), first steps, and the Good Samaritan rights. Phones that hear it show "Someone is hurt about 600 m away" with **Ride there** | `ui/HurtScreen.kt`, `ride/FirstResponder.kt`, `mesh/MeshCodec.kt` |
| Route choice | At Strained or Danger, the route favours shade and adds a water stop; the extra minutes are shown | `chhaya/ChhayaRouter.kt` |

**What is new for this challenge** (the heat-strain engine, sensing and routing were built earlier):
- the spoken pull-over guard and road-crash detection at speed;
- the sleep clock (Three-Process Model of Alertness) and the low-sun glare warning;
- the speed coach (WHO's Power Model figure) and the dusk be-seen reminder (Wells et al., BMJ 2004);
- for pedestrians: the wrong-way warning, 30 km/h pedestrian zones, and the "Someone is hurt" button with a mesh alert to nearby riders and the Good Samaritan rights card;
- the help-escalation ladder with SMS and 112, and the stand-up check after "I'm OK";
- rider-set privacy rules, drink and rest reminders, and an optional Wear OS watch for pulse and falls;
- **runs on budget phones:** the app installs on Android 8.0 and newer, 32-bit or 64-bit, and every model runs on the CPU there. The NPU, GPU and Gemma paths are kept for 64-bit Android 13+ phones such as the iQOO 16 and are switched off on every other phone, so a budget phone never loads their libraries.

**Honest limits.** Read these before any number in this README.
- **No accuracy figure exists for crash detection or drowsiness.** The thresholds are design values. Neither has been tried on a real crash, a real drowsy rider, or a logged ride over potholes and speed breakers.
- **Night, rain and helmets.** The eye reading needs a visible face in usable light. At night, with a tinted or fogged visor, or in rain, it will often read "face not seen", which never counts as fit and never lowers a level, and gives no eye-based drowsiness warning. The sleep clock still warns in these cases, but only if the rider answered the two sleep questions.
- **The speed numbers are an illustration.** The Power Model was fitted to mean speeds on whole roads and fits highways better than city streets (Cameron and Elvik, 2010), and the app knows no posted limits, only WHO's 50 km/h. The Auckland figures are associations from a case-control study, not a measured effect of a vest.
- **The sleep clock is a group average.** The model's parameters come from lab and field studies of drivers, not from this rider, and it leaves out naps, caffeine and the post-lunch dip. It can add a warning, never remove one.
- **Phone placement.** Crash detection assumes the phone is mounted on the handlebar or carried on the rider. A phone falling off its mount at speed looks like a crash (one false countdown, cancelled with a tap). A crash below 15 km/h, or with no GPS fix just before it, is missed by this rule.
- **Distraction.** While moving, the app speaks and vibrates; it never asks for a tap. The "I'm OK" answer comes after the bike has stopped.
- **Wrong way covers about half the one-way length.** On the demo map, 51.5 of 104.4 km of one-way street can warn. Where a one-way road runs within 15 m of a two-way road or of its own other carriageway, the phone cannot tell which one the rider is on and stays silent. GPS heading is unreliable below 7 km/h (2 m/s), so walking a bike the wrong way never warns.
- **The zones are only as good as OpenStreetMap.** Many real crossings and bus stops are not mapped, school hours are a fixed guess, and the zone radii are design values. Above 35 km/h the coach speaks; it knows nothing about who is actually on the road.
- **The hurt alert reaches only Thakaan phones.** It goes as far as Bluetooth carries plus 3 relays, to phones with the crew mesh on. It was tested between two emulators on one computer, not between two phones on a street. A receiver with no GPS fix shows "nearby" with no distance. The first steps are general first aid, not medical advice, and the rights text in languages other than English needs a native speaker's review.
- **Heat to crash is evidence, not proof.** The studies above link heat and drowsiness to crashes; nobody has yet shown that Thakaan's prompts reduce crashes. That needs a pilot.
- **Devices.** It needs no special chip: every model can run on the CPU, and it installs on any Android 8.0 or newer phone, 32-bit or 64-bit. On a 64-bit Android 13+ phone with a Qualcomm NPU (the iQOO 15 and 16) the small models can also use the NPU or GPU, and Gemma can phrase alert lines. It was first built on one high-end phone and checked on emulators; it has not yet been timed on a real budget phone. The watch app has never run on a real watch.

**After the pilot.** Delivery platforms or rider unions would deploy it; it runs on the rider's own phone with no server, so the running cost is the app's upkeep. A pilot needs about 50 riders for 4 weeks, logging crashes, near misses and how often riders pulled over when told to (the ride summary already counts prompts not followed).

---

## Overview

- **What fails today & why now:** City-level heat alerts say "it is hot today" and nothing about one person. Wearables cost too much and are uncomfortable in humid heat. Maharashtra's April 2026 heat SOP names gig and delivery workers and mandates rest from 12 to 4 pm on heat alerts, with water booths and shade—yet reporting from Mumbai and Thane shows informal workers still rarely stop because app pressure turns every rest into lost income. Unions (**IFAT**, a federation launched in Mumbai) have demanded paid cooling breaks, water, shelters, an in-app heat-distress mechanism, and zero penalty for stopping in a heatwave. The rules and the demands exist; nothing measures one rider. Thakaan does.

Thakaan turns the phone a delivery rider, construction worker, or street vendor already carries into a personal heat-strain guardian. Every minute it fuses three kinds of evidence into **one Strain Score**, then acts on it:

- **A nurse watches the body:** fingertip pulse, a hidden core-temperature *trend*, hydration.
- **A teacher watches the mind:** hand tremor, tapping speed, a spoken digit code, gait.
- **A weather reporter watches the street:** sun, shade, wet-bulb heat, how long since the last rest.

All three report to a **coach**, the Thakaan Strain Score (TSS). The coach decides what to say, in which language, and where to send the worker: **Chhaya Route**, a router whose detour budget is set by the rider's own body. At Cool you get the fastest route. At Strained you get a shadier route and a water stop, with the extra minutes shown. At Danger you are sent to the nearest cool seat.

The system answers seven questions, in order, before it says a word to the worker:

1. What is the sun and the street doing to this person right now? *(always available, the score never goes blank)*
2. What is the heart saying, and how recent and clean is that reading?
3. Is the brain slowing down compared with this worker's own normal?
4. What do the worker's own symptoms say?
5. What did we fail to see, and does missing information ever lower the level? *(never)*
6. What is the one action, how long does it take, and in which language?
7. Where is the nearest shade and water that fits inside the detour budget?

## Features

| Capability | Description | State |
|---|---|---|
| Strain Score with anchored levels | Cool / Warming / Strained / Danger from exposure, body, brain and symptoms; the shown level is the highest that the score *or any anchor* supports | Built, seen on phone |
| Core-temperature trend | Personalised ECTemp Kalman filter on a Gagge two-node prior; never shown as a number | Built, 7/7 reference vectors seen on phone |
| Fingertip pulse | Rear camera + torch PPG with quality gates and retry prompts | Built; gates uncalibrated, no accepted capture confirmed against a reference |
| Brain battery | Tremor hold, Fitts tapping, spoken digit code, symptom tap, 3-min PVT-B to confirm a flag | Built; Fitts seen with real taps |
| Liljegren WBGT | `lwbgt` C library through NDK/JNI; never the ACSM87 formula by day | Built, library seen on phone |
| Chhaya Route | Own Dijkstra over an OSM graph, strain-aware cost, forced water stop, flood closures | Built, offline routing seen on phone |
| Shade map | Precomputed shadows from OSM footprints, plus an opt-in satellite-height layer on an H3 grid | Built; computed, not measured |
| Fail-safe invariant | Losing or degrading information can never lower the level; property-tested | Built, 6 live Safety checks seen on phone |
| Provenance chips | Every value is REAL, REPLAY or SIMULATED; replay never shows as REAL | Built, seen on Home and Chhaya |
| Hash-chained exposure log | Keystore-signed proof-of-exposure log, verified in the supervisor console | Built, tamper detection seen on phone |
| Plain reasons | Each alert says why in the rider's language, from fixed template lines that a wording guard checks | Built |
| Guarded LLM phrasing | Gemma 4 E2B phrases what the engine decided, from a fixed action set; template lines are the fallback | Built, loads on GPU (64-bit Android 13+ only) |
| Five languages | Spoken alerts in Hindi, Kannada, Tamil, Telugu and English with offline voices | Built; voices installed, wording needs native-speaker review |
| Collapse detection | Fall or slump plus stillness, with a spoken "say haan" countdown first | Built, countdown seen on phone |
| Supervisor console | Local web page; levels and coarse reasons only, never raw heart rate or voice | Built, verifier cross-checked |
| Crew mesh | Bluetooth LE flood reports and buddy alerts, no internet | Built |
| Pull-over guard | Spoken pull-over prompts while riding when drowsy or Strained or Danger, repeated while the rider keeps moving | Built, laptop-tested; not tried on a real ride |
| Sleep clock | Three-Process Model of Alertness from hours slept and wake time; nap advice at pickup and a spoken prompt while riding | Built, laptop-tested against the paper's worked values |
| Low-sun warning | Sun position against GPS heading; spoken glare warning ahead or behind | Built, laptop-tested; not tried on a real ride |
| Speed coach | Spoken seconds-saved against fatal-risk ratio above 55 km/h; seconds saved in the ride summary | Built, laptop-tested; not tried on a real ride |
| Be seen at dusk | Spoken headlight and reflective-clothing reminder at dusk and dark, from the sun's position | Built, laptop-tested; not tried on a real ride |
| Road-crash detection | Riding speed, impact, then stopped: starts the "are you OK" countdown | Built, laptop-tested with synthetic rides; no real crash data |
| Help escalation | After a fall or crash with no answer: crew and supervisor at once, then SMS to the emergency contact and 112 at 60 s. "I'm OK but not up": crew first, supervisor at 2 min, SMS at 5 min | Built, seen on the emulator |
| Runs on budget phones | Android 8.0 and newer, 32-bit and 64-bit ARM, every model on the CPU (the NPU, GPU and Gemma paths stay off there); newer Android features sit behind version checks | Built; seen on an Android 8.0 emulator with 2 GB of memory, not yet on a real budget phone |

---

## Problem statement

Riding is light work (about 1.5 to 2.5 MET) and the wind keeps the body cool while moving. At a red light over hot tarmac the wind vanishes and the body heats within seconds. Tools built for soldiers and labourers miss this pattern.

| Need | What Thakaan delivers |
|---|---|
| A personal heat signal, not a city alert | A per-worker Strain Score from that worker's own body, brain and exposure |
| No wearable, no expensive phone | Phone only: rear camera + torch, accelerometer, light sensor, GNSS, touchscreen, microphone, on any Android 8.0+ phone |
| Works where the signal is bad | The app declares **no `INTERNET` permission**; routing works in airplane mode |
| An action that fits the job | One action per alert, with its time cost; detours capped by current strain; the job's navigation never blocked |
| The worker's language | Spoken in Kannada, Hindi, Tamil, Telugu or English |
| Privacy from the employer | Raw physiology never leaves the phone; supervisors see levels and coarse reasons only |

---

## Why this is different: five claims

1. **The route is priced by the body.** Chhaya's cost is `time × (1 + λ(TSS) × sun)`, and λ is *exactly zero* below TSS 30. At Cool the route **is** the fastest route; a rider is never made to spend time they did not need to spend.
2. **We act before the estimate fails.** Core-temperature estimates miss almost every hot reading above about 39 °C, which is where heat stroke begins. So every action fires at **38.5 °C or below** (38.0 °C before acclimatisation), and an independent rest-heart-rate rule (sustained above 90 to 100 bpm) backs it up.
3. **Missing information never lowers the level.** Stale heart rate holds its last anchor. Lost GNSS counts as sun. Missing weather counts as the hottest case. A blocked light sensor holds or raises the level. This is a property test, and each guard switched off makes the test fail.
4. **Every number says where it came from.** REAL, REPLAY or SIMULATED is stamped at the sensor hub and inherited by anything computed from it. A strain score driven by replayed heart rate is shown as REPLAY.
5. **The model never decides.** Every alert line is a fixed template built from what the risk engine decided. Gemma (optional, 64-bit Android 13+ phones) may only re-word it: a model line is accepted only if it states the engine's own minute figure, adds no other numbers, quotes no temperature or pulse, and contains no reassurance. Otherwise the template line is shown. This guard was seen rejecting a Gemma line on the phone.

A sixth property ties them together: **a check that cannot fail proves nothing.** Every safety check has a hidden guard switch that must turn it red. This caught a real defect: the "missing weather" guard turned nothing red when flipped, so check 6 was added.

---

## Architecture

### Sensors to actions

```mermaid
flowchart LR
    subgraph S[Phone sensors]
        CAM[Rear camera + torch]
        IMU[Accelerometer + gyroscope]
        LUX[Light + colour temperature]
        GNSS[GNSS L1 + L5]
        TOUCH[Touchscreen + mic]
        CACHE[Cached weather + OSM]
    end
    S --> HUB[Sensor hub: foreground service, provenance stamp]
    HUB --> BODY[Body: ECTemp + Gagge prior, PSI, excess HR, hydration]
    HUB --> BRAIN[Brain: tremor, Fitts, speech, gait, CUSUM]
    HUB --> EXPO[Exposure: WBGT, sun dose, rest and drink ledger]
    BODY --> TSS[Strain Score + anchors]
    BRAIN --> TSS
    EXPO --> TSS
    TSS --> ALERT[Alert ladder: haptic, voice, screen]
    TSS --> ROUTE[Chhaya Route]
    TSS --> LOG[Hash-chained log]
    LOG --> CON[Supervisor console: levels only]
```

### The four levels, and what moves between them

```mermaid
stateDiagram-v2
    [*] --> Cool
    Cool --> Warming: score or anchor rises, immediate
    Warming --> Strained: score or anchor rises, immediate
    Strained --> Danger: score or anchor rises, immediate
    Warming --> Cool: dwell 5 min and score 3 under boundary
    Strained --> Warming: dwell 3 min and score 3 under boundary
    Danger --> Strained: only after a passed recovery check
    Danger --> Collapse: fall or slump plus stillness after countdown
```

### Fail-safe: degraded information holds or raises

```mermaid
flowchart TD
    A[Input degrades] --> B{Which input?}
    B -->|Heart rate missing or stale| C[Exposure and time carry the level; last anchor held; confidence band widens]
    B -->|GNSS lost| D[Shade unknown, counts as sun]
    B -->|Weather missing| E[Counts as hottest case, at least Warming]
    B -->|Light sensor blocked| F[Unknown, counts as sun]
    B -->|Face model or camera unavailable| G[Face check skipped, never counts as fit]
    C --> H[Level holds or rises, never falls]
    D --> H
    E --> H
    F --> H
    G --> H
```

### Chhaya Route: how strain sets the detour

```mermaid
flowchart LR
    T[Strain Score] --> L[lambda: 0 below 30, rises to 6 by 75]
    L --> C[Edge cost = time x 1 + lambda x sun + heat-island + flood]
    C --> D[Dijkstra on offline OSM graph]
    D --> B{Fits detour budget?}
    B -->|Yes| R[Route + shade share + extra time]
    B -->|No| S[Reduce lambda share, search again]
    S --> D
    R --> W[Strained: insert best water stop inside budget]
    R --> X[Danger: drop destination, nearest cool seat]
```

---

## Deep Dive: The Layers

### Body: ECTemp on a physics prior

A published sigmoid maps core temperature to expected heart rate; the Kalman filter corrects its estimate with each clean reading.

$$HR_{exp} = A + \frac{K - A}{\left(1 + 0.06\,e^{-0.89(\hat{CT}_t - 37.84)}\right)^{1/0.07}}$$

$$k_t = \frac{\hat{v}_t\,m_t}{m_t^2\,\hat{v}_t + R_t}, \quad CT_t = \hat{CT}_t + k_t\,(HR_t - HR_{exp}), \quad v_t = (1 - k_t m_t)\,\hat{v}_t$$

Q = 0.000484, R = 356.4544, and a reading is rejected when its normalised innovation squared exceeds 3.84. A (floor) is learned from the worker's lowest sustained resting heart rate; K (ceiling) comes from age (HRmax = 208 − 0.7 × age, Tanaka).

Between readings, a Gagge two-node thermoregulation model steps the estimate forward. It may **cool** the estimate by at most 0.002 °C per minute and **warm** it by up to 0.05 °C per minute, so a wrong prior can never talk the level down quickly. The reference vectors assume a reading every minute, but Thakaan gets them at stops, so the variance must **grow, never shrink,** across gaps. That has its own tests, including a 12-minute gap and an injected 160 bpm spike at rest.

### Body: heart-rate discipline

HR is compared only at the same state and the same time-since-stop, and the first 30 s after a posture change are down-weighted. RMSSD is **never** computed from under 60 s of clean pulse. Under heat the pulse-derived variability reads high (vasodilation), so it is flagged heat-affected rather than counted as good recovery.

### Brain: own normal on own phone

Every brain score is a robust z-score (median and MAD) against the same worker, the same phone, the same placement and the same time-of-day bucket. With no baseline there is no judgement. Change detection is a one-sided CUSUM, a filling bucket where one slow test does not alarm but five mildly slow ones do:

$$C^{+}_t = \max\left(0,\; C^{+}_{t-1} + x_t - \mu_0 - k\right), \qquad k = 0.5\sigma, \quad \text{alarm at } h = 4\text{ to }5\sigma$$

Confirmation needs **independent families** of evidence: motion, touch, voice, navigation and symptoms. Three versions of the same signal do not count as three. Two families flagged with high exposure force at least Strained.

### Exposure: the backbone

WBGT comes from the Liljegren model (`lwbgt` through the NDK), never the ACSM87 formula by day. Sun or shade comes from the light and colour-temperature sensors (direct sun is about 5,000 to 5,500 K, open shade about 7,500 to 10,000 K), cross-checked by GNSS sky view and the sun's azimuth. The phone's own body is **never** used as a globe thermometer. Missing weather scores as the most extreme heat, so no real reading can be more pessimistic than missing data.

### The Strain Score

$$TSS = 100\cdot\sigma\big(w_E\,E + w_B\,B\,q + w_N\,N + w_S\,S + b\big)$$

E is the exposure prior, B body strain, q the freshness and quality of the last heart-rate reading, N brain impairment, S symptoms. All four weights are 3.0 and the bias is −3.0, **fixed by hand and not yet calibrated**, so treat TSS as an ordered score and the *anchored level* as the thing to trust.

| Level | TSS | Anchors that force it (examples) | Default action |
|---|---|---|---|
| Cool | 0 to 29 | None | Normal routing |
| Warming | 30 to 54 | WBGT above the action limit; weather unknown; resting HR above 90 | Nudge to drink; small detours allowed |
| Strained | 55 to 79 | Core trend at 38.5 °C (38.0 °C unacclimatised); hydration deficit above 2%; resting HR above 100 | Water stop routed next; full check at next stop |
| Danger | 80 to 100 | Two brain families flagged; perfusion collapse; severe symptom; never waits for 39 °C | Stop now: nearest shade, alert contact and supervisor, cooling coach |
| Collapse | N7 event | Fall or slump plus stillness after the countdown | Siren, bystander screen, SMS preview |

A level rises immediately but falls only after a dwell time. Anchors latch for 10 minutes. **Danger never auto-clears:** only a passed recovery check steps it down once.

### Chhaya Route

$$C_e = t_e\,\big(1 + \lambda(TSS)\cdot S_e(h)\big) + \mu\,H_e + F_e$$

t is travel time, S the sun-exposure fraction at hour h, H the heat-island penalty, F the flood term (very large, effectively closing the road). The router finds the largest share of λ whose route still fits the detour budget: Warming allows 10% of the fastest time (1 to 5 min), Strained allows 25% (3 to 10 min). Every route shows its price, for example "+2 min, 70% shade", with the fastest route dashed for comparison.

Shade is **computed ahead of time on the laptop** by ray-casting sun position against OSM building footprints for each road segment and each 30 minutes of the day. About 95% of OSM building heights are guessed (3 storeys × 3.2 m), so those segments are marked low-confidence and pushed halfway toward full sun. The screen says so on every route.

### The Hash-chained exposure log

Each entry (shift, time, sun dose, rests, peak level) stores the SHA-256 of the entry before it, and the log is signed with an ECDSA P-256 key held in the Android Keystore (hardware-backed where the phone has secure hardware; the app records which). The console verifies it in the browser and shows "Chain OK" or "Chain BROKEN". **A valid chain proves entries were not edited after they were recorded, not that the observation was true.**

### Air and rain (separate from the strain level)

$$Dose_{PM2.5} = \sum C \times V_E \times \Delta t$$

C is a modelled area PM2.5 value (Copernicus CAMS via Open-Meteo, about an 11 km grid, labelled as modelled, never as the worker's own air). V_E is minute ventilation estimated from heart rate with the Greenwald et al. (2019) pooled power model. Flood reports (one tap plus a fresh photo) close every road segment within 30 m for 3 hours. Neither layer changes the strain level.

---

## Evidence: what the phone has shown

Results from runs on the first test phone, a high-end Android phone:

| Result | Value |
|---|---|
| ECTemp reference vectors | **7/7 pass** on the phone (quadratic reference model matches at 1e-9) |
| Safety checks | 5/5 PASS seen on the phone, guards 1 to 5 each turned red when switched off; check 6 added afterward and unit-tested |
| Safety property test | **1,500 random degraded shifts pass** on the laptop; each guard off makes the property fail |
| Camera stream | Steady **30 fps** (mean 33.4 ms, one dropped frame in 743) |
| Offline operation | No `INTERNET` permission (checked with `dumpsys package`); Chhaya re-routes instantly with **airplane mode on** |
| Chhaya shade | 38% and 49% shade on two test routes; 9 to 35% of each route on guessed heights |
| Hash-chain tamper detection | Hardware-backed key; a changed byte and a cut-off last entry both caught |
| Chest-pocket pulse | Two real recordings read 70.6 and 73.2 against a counted pulse of 70 |
| Provenance | Replay 20x shows the REPLAY chip on Home and Chhaya |
| Gemma explainer | Loads on the GPU in well under 45 s; wording guard seen rejecting a line |

Results on emulators (December 2026):

| Result | Value |
|---|---|
| Unit tests | **629 pass**, 0 fail, 5 skipped by design |
| Android 8.0, 2 GB of memory, 2 cores | Setup, sensing, a fall through to the alarm (crew, supervisor, SMS, 112), the pickup check, a ride, vibration and the signal reading all run with no crash. This run found and fixed two crashes that only happen on older Android |
| Android 16 | The ride screens, "Do not ride now", "Take 5 minutes to rest" and the alarm, captured for the [pitch deck](docs/road-safety/) |
| Older-Android check | Android lint reports no call that needs a newer Android than 8.0 |

---

## Privacy by construction

| Data | Stored | Leaves the phone? |
|---|---|---|
| Camera frames, audio clips | RAM only, discarded after inference | Never |
| HR, HRV, core-temperature trend, brain scores, symptoms | App-private storage | Never |
| Strain level and alerts | On device | Only to contacts or a supervisor the worker approved |
| Flood reports | On device | Over the Bluetooth LE crew mesh, anonymous |
| Proof-of-exposure log | On device, hash-chained, Keystore-signed | Only when the worker exports it (proves entries were not edited afterwards, not that readings were true) |

`ConsoleSafe` maps driver codes to category labels on the phone, so a driver text that quoted a number or symptom cannot leak. **Compliance, not surveillance:** the Keystore-signed, hash-chained log records rest, water, and shade breaks and peak strain levels; supervisors see levels and coarse reasons, never heart rate, voice, or per-minute scores, so the data cannot be used to rate or deactivate workers. Declared permissions: location, camera, microphone, vibrate, notifications and Bluetooth only.

## What we build on the iQOO 16 (Builders Cup)

*Planned tickets #78 to #81 (Phase 14 of the Build Map).*

*Target extensions for the **iQOO Builders Cup · India Edition (Finale Dec 26–27, Bengaluru)**, expanding the October 2026 baseline while keeping all existing fail-safe guards (`missing/experimental signals can raise a level, never lower it`):*

| Capability | iQOO 16 Hardware Used | What it does | Safety & Provenance |
|---|---|---|---|
| **Pupil test + 165Hz smooth-pursuit dot** | **165Hz OLED** as stimulus + **front camera** | Controlled OLED flash measures pupil constriction and recovery speed; a **165Hz** dot adds a smooth-pursuit eye test (~5 s, no typing, new independent brain evidence family) | Run in **shade only** (bright sun constricts the pupil); feeds Brain battery CUSUM |
| **Hydration by camera** | **Rear camera** + **colour-temperature (CCT) sensor** | Urine-colour photo white-balance calibrated with CCT, skin-pinch recovery video, and a bottle-level photo that updates the drink ledger without taps | Camera frames stay in RAM only; updates Hydration deficit (`P15` / `E8`) |
| **Measured sky-dome shade** | **Ultrawide camera** (`NPU`) + **BLE crew mesh** | Segments sky, buildings, and ground on-device to estimate measured sun exposure and surface-material radiant heat load—solving the "computed, not measured" and radiant-heat gaps without using the phone as a globe thermometer | Writes live street-level corrections to the shade grid, spread over the BLE crew mesh |
| **Ultrasonic sweat / moisture proxy** | **Ultrasonic fingerprint sensor** | Sub-surface wet-finger imaging extracts a sweat / skin-moisture proxy (and optional pulse cross-check against camera PPG) | Strictly tagged **`EXPERIMENTAL`**; **raise-only** (never lowers a level) |

---

## Tech Stack

| Area | Technology |
|---|---|
| Language and UI | Kotlin, Jetpack Compose (Material 3), coroutines and Flow |
| Target | Any Android 8.0+ phone (`minSdk` 26, `compileSdk` 36), 32-bit and 64-bit ARM, one APK (about 131 MB debug: the NPU, GPU and Gemma libraries are the bulk, and a phone that cannot use them never loads them) |
| Target hardware (Builders Cup) | **iQOO 16** (NPU On-Device AI, Prime Core CPU, 165Hz OLED, three cameras incl. ultrawide + torch, 200 Hz IMU, light + CCT sensors, GNSS, mic, touchscreen, ultrasonic fingerprint sensor, BLE) — evolved from the **iQOO 15** baseline (64-bit, Android 16 / OriginOS 6) |
| Compute split | **NPU:** small models (activity CNN, heartbeat denoiser, SegFormer sky segmentation) · **GPU:** Gemma re-wording · **CPU:** ECTemp, Gagge, `lwbgt`, CUSUM, Chhaya Dijkstra routing, and every model on a phone without the NPU or GPU path |
| On-device models | LiteRT 1.4 with the QNN delegate (Hexagon NPU) and LiteRT GPU on 64-bit Android 13+ phones, the CPU everywhere else (and as the fallback), MediaPipe Face Landmarker |
| Language model | Gemma 4 E2B through LiteRT-LM on the Adreno GPU (optional: the file is pushed to the phone; 64-bit Android 13+ only) |
| Speech | Vosk offline digit grammar (en-IN, hi); Whisper-tiny as an advisory lab second opinion; Android offline TextToSpeech |
| Native | `lwbgt` (Liljegren WBGT) through the NDK and JNI, built with CMake |
| Routing and map data | Own Dijkstra over an OpenStreetMap-derived graph; shade tables precomputed on the laptop (H3 grid for the satellite-height layer) |
| Weather and air | Cached Open-Meteo forecast and CAMS PM2.5 (no network at demo time) |
| Console | Plain HTML + JavaScript, SHA-256 and ECDSA P-256 through WebCrypto, served locally |
| Tooling | Python (asset fetchers, shade precompute, model push scripts), `adb`, screen mirror |

---

## Project Structure

```
app/src/main/java/com/thakaan/
  sensorhub/    foreground service, provenance stamping, recorder and replay
  core/         provenance labels and Android version helpers
  inference/    InferenceEngine seam (QNN, GPU and CPU back ends; the first two only on 64-bit Android 13+), ModelHost, where pushed model files live on the phone
  ppg/          fingertip PPG pipeline and quality gates
  body/         ECTemp, Gagge/PHS prior, hydration, excess HR, sit-to-stand
  brain/        tremor, Fitts, CUSUM, gait, brief PVT, symptoms
  face/         face rPPG, fatigue signals, frame guidance (display only)
  speech/       digit-code recogniser and speech lab
  exposure/     E1 to E18: light, WBGT, sun dose, rest and drink ledgers, sky view
  motion/       activity, mode and stop detection, collapse countdown, road-crash detector
  ride/         pickup check rules, spoken pull-over guard, ride monitor
  risk/         Strain Score, anchored levels, alert ladder, safety invariant
  coach/        cooling coach
  chhaya/       road graph, shade layers, strain-aware router, flood store
  mesh/         Bluetooth LE crew mesh for flood reports and buddy alerts
  shift/        shift runtime, shift report, quick-check plan
  audit/        hash-chained exposure log and signing
  ml/           small learned shadow models
  settings/     onboarding profile and daily check-in
  ui/           Compose screens
  wrist/        listener for the optional watch
wear/           optional Wear OS watch app for wrist pulse and falls
console/        local supervisor console and chain verifier
assets/         ectemp_vectors.json, OSM graph, shade tables, weather cache, lwbgt
tools/          asset fetchers, shade precompute, model push, console server
docs/           product bibles, build map, ticket tracker, device results
```

---

## Installation

You need Android Studio (with its bundled JDK 17 or newer) and Android SDK platform 36. Gradle fetches the NDK (26.1.10909125) on the first build to compile the native WBGT library.

```bash
git clone https://github.com/AtharvPhutela/Thakaan.git
cd Thakaan
```

Set `JAVA_HOME` to Android Studio's bundled `jbr`, then build the debug APK:

```bash
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
```

The APK is about 131 MB. It holds 32-bit and 64-bit ARM libraries; the NPU, GPU and Gemma paths are only used on a 64-bit Android 13+ phone, everything else runs on the CPU.

### Run on a phone

Connect any Android 8.0 or newer phone with USB debugging on, then:

```bash
./gradlew :app:installDebug
```

### Run on an emulator

The app ships ARM libraries only, so the emulator image must be able to run ARM code.

1. In Android Studio open **Device Manager**, then **Create Virtual Device**, and pick a phone profile such as Pixel 6.
2. Pick the system image: **arm64-v8a** on an Apple Silicon or other ARM computer, or an **x86_64 "Google APIs"** image on Android 11 (API 30) or newer on an Intel or AMD computer (those images translate ARM apps). A plain 32-bit x86 image will not run it.
3. Start the virtual device and check that `adb devices` lists it.
4. Install and open the app:

```bash
./gradlew :app:installDebug
adb shell am start -n com.thakaan/.MainActivity
```

   You can also install the built file with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

What works on an emulator:

- **Replay and the alerts.** The Home screen's replay, the strain gauge, the alerts and Chhaya Route need no sensors.
- **Simulated ride.** The Ride tab has a simulated ride. For a GPS ride, use the emulator's **Extended controls (...) > Location** to play a route or a GPX file.
- **Diagnostics.** ECTemp vectors, the six safety checks and model loading run on the CPU. The NPU and GPU rows say so when the image does not support them.
- **Airplane mode.** `adb shell cmd connectivity airplane-mode enable` shows that nothing needs the internet.

What does not: the fingertip and face checks need a real camera view of a finger or face, motion checks need a real phone, and the "someone is hurt" alert needs a second device or emulator to receive it. These steps have not been re-run from a fresh clone. The project's emulator results (Android 14, and Android 8.0 with 2 GB of memory) are listed in [`docs/road-safety/Idea.md`](docs/road-safety/Idea.md).

**Large assets are not committed.** Model files, OSM extracts and API keys are git-ignored; see [`docs/ASSETS.md`](docs/ASSETS.md). Without the face model the app still runs: the face step says "face model not installed" and can be skipped. Speech and Gemma models are pushed with `adb`:

```bash
tools/push_models.sh                                     # push Gemma (optional), Vosk and Whisper models to the phone
python tools/verify_assets.py --adb <path to adb>        # expect no PROBLEM lines
```

**Phone battery savers kill background work.** Before a shift: battery set to **Unrestricted**, app **locked in Recents**, autostart allowed, location set to "Allow all the time".

**Supervisor console:**

```bash
python -I tools/console/serve.py
```

On the phone tap *Copy status for console*, then paste into the console page. The console shows levels and coarse reasons only.

---

## Testing

```bash
./gradlew :app:testDebugUnitTest      # laptop unit tests (629), including the safety property test
./gradlew :app:lintDebug              # flags any call that needs a newer Android than 8.0
node console/verify_test.js           # console chain verifier against Kotlin-generated fixtures
```

The road-safety rules have their own tests: `RideGuardTest` (pull-over prompts), `SleepClockTest` (the model against the paper's values), `SunGlareTest`, `SpeedCostTest`, `BeSeenTest`, `WrongWayTest` and `WrongWayRealMapTest` (riding the real map both ways), `PedZonesTest`, `HurtMeshTest`, `FirstResponderTest`, `RideCrashTest` (crash, pothole, hard braking, lost GPS) and `ShiftRideCrashTest` (a crash through the whole shift engine).

On the phone, open **Diagnostics**:

- **ECTemp 7/7** vectors run on the device.
- **Safety checks** run six live scenarios with PASS/FAIL; each has a hidden guard switch that must turn its row red.
- **Model compute** loads a tiny test model through the inference seam and shows which back end it really ran on. A session that loads without throwing may still be on the CPU, so Diagnostics reads the delegated-ops count ("N/N ops on NPU") instead of trusting a successful load. On a phone without the NPU/GPU path it says so and uses the CPU.
- **Face model**, **Small models** and **Gemma** load each model once and report whether it ran (or that its file is not installed).

Device-only checks and their state are tracked in [`docs/TICKETS.md`](docs/TICKETS.md).

---

## Demo

Everything on the path works with the phone in **airplane mode**, and "replay" is said aloud whenever the chip says REPLAY.

1. **Set the scene.** A delivery rider, noon, 41 °C. Home screen, REAL chip.
2. **Replay the shift.** Replay 20x: the gauge goes Cool, Warming, Strained, with the forecast line and a REPLAY chip.
3. **The alert.** One action, in the worker's language, with its time cost. Switch Hindi to Kannada.
4. **Chhaya Route.** Fastest at Cool; a shadier route plus water stop at Strained; the nearest cool seat at Danger.
5. **Quick check.** A teammate who has never seen it does the 90-second check: finger, hold still, tap, how do you feel.
6. **Console.** Copy status, paste, see levels and coarse reasons only. Change one byte in the log: "Chain BROKEN".
7. **Safety checks.** 6/6 PASS, flip one guard, its row turns red.
8. **Ride.** Ride tab, simulated ride: the pickup check says rest at Strained; during the ride a Strained level makes the phone say to pull over. On a phone, a hard knock while moving and then stopping starts the crash countdown.
9. **Limits.** Shade is computed, the level is an estimate, not a medical device, ECTemp needs a licence; drowsiness and crash detection have no measured accuracy yet.

The pitch deck is in the repository root; demo videos will be added under `docs/`. The 2-minute video script for the challenge is in [`docs/road-safety/README.md`](docs/road-safety/README.md).

---

## Team

**Team Bhole Chature: Arush Kumar Jain (team leader), Naman Bhandari and Bhavya Garg.** Thakaan started as a heat-strain tool; for the Road Safety Innovation Challenge it was extended for two-wheeler riders, and [what is new](docs/road-safety/) is listed separately.

**Team Chole Bhature** (Atharv Phutela, Bhavya Garg, Bhaskar Kumar Arya) are building Thakaan for the **iQOO Builders Cup · India Edition** (**Finale Dec 26–27, Bengaluru**, *Build on Mobile · Teams of 1 to 3*) targeting the **iQOO 16** — building directly on our offline prototype from the 48-hour iQOO Hackathon 2026 Grand Finale (Bengaluru, 9 to 11 October). The pitch deck is [`Thakaan — iQOO Builders Cup.pdf`](Thakaan%20—%20iQOO%20Builders%20Cup.pdf).

Ownership by role:

| Role | Owns |
|---|---|
| **A, Body** | Fingertip PPG, ECTemp, heat-balance prior, body vectors |
| **B, Brain + World** | Motion, environment, brain battery, Chhaya Route |
| **C, Systems + Demo** | Skeleton, risk engine, safety checks, screen mirror, console, metrics, demo |
| **Shared** | Riding safety, budget phones and pedestrians (#66 to #77) |

---

## Glossary

| Term | Meaning |
|---|---|
| TSS | Thakaan Strain Score, 0 to 100 |
| Chhaya Route | Strain-aware routing to shade and water |
| ECTemp | US Army Kalman-filter model that estimates a core-temperature trend from heart rate |
| Gagge two-node model | Core and skin heat-balance model of the body |
| WBGT | Wet-bulb globe temperature, a heat-stress index; Liljegren method here |
| PPG | Photoplethysmography: pulse from light through a fingertip |
| RMSSD | Beat-to-beat variability; never from under 60 s of clean pulse |
| PSI | Physiological Strain Index, 0 to 10 |
| CUSUM | Cumulative-sum change detection: small repeated slowdowns fill a bucket until it overflows |
| Fitts tapping | Tapping between two targets to test motor coordination, scored in bits/s |
| PVT-B | Brief psychomotor vigilance test |
| Independent families | Different kinds of brain evidence that must agree before a flag counts |
| Provenance | REAL, REPLAY or SIMULATED label on every reading |
| Safety invariant | Losing or degrading information may never lower the strain level |
| Guard switch | A hidden switch that disables one safety guard so its check must turn red |
| Shadow model | A learned model that runs beside the rule-based path and never decides a level |
| Hash chain | Each log entry stores a fingerprint of the previous one, so editing history is detectable |
| NIS | Normalised innovation squared: the outlier test for filter observations (gate 3.84) |

---

## Documentation

- [`docs/road-safety/`](docs/road-safety/): the idea document, pitch deck (printed from `deck.html`, with real app screens) and demo video script for the Road Safety Innovation Challenge 2027
- [`docs/Thakaan — Product Bible.md`](docs/Thakaan%20—%20Product%20Bible.md): intent, vectors, formulas, UX, demo and privacy (source of truth on *why*)
- [`docs/Thakaan — Product Bible, Simplified.md`](docs/Thakaan%20—%20Product%20Bible%2C%20Simplified.md): the same product in plain words
- [`docs/Thakaan — Build Map v1.md`](docs/Thakaan%20—%20Build%20Map%20v1.md): 81 tickets in strict dependency order, including the riding-safety, budget-phone and pedestrian work (source of truth on *execution*)
- [`docs/TICKETS.md`](docs/TICKETS.md): live checklist
- [`docs/Thakaan-Architecture.html`](docs/Thakaan-Architecture.html): the architecture diagram and a built-vs-verified ledger
- [`docs/Thakaan-Inside.html`](docs/Thakaan-Inside.html): every sensor, model and formula, in plain words, with a score playground
- [`docs/Collapse — Evidence and False Alarms.md`](docs/Collapse%20—%20Evidence%20and%20False%20Alarms.md): why a bare "I'm OK" is not trusted, and the crash and collapse tuning targets
- [`docs/ASSETS.md`](docs/ASSETS.md): model files and data caches, where they come from and their licences
- [`docs/PROJECT_GUIDE.md`](docs/PROJECT_GUIDE.md): invariants, traps and code layout for anyone changing the code

---



<div align="center">

**Thakaan** · Road Safety Innovation Challenge 2027 · Theme 2 · iQOO Builders Cup · India Edition · Target: iQOO 16

</div>
