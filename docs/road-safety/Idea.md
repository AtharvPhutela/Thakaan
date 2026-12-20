# Thakaan: on-device fitness-to-ride AI that keeps heat-tired delivery riders off the road, and the people around them safe

**Road Safety Innovation Challenge and Hackathon 2027 · Theme 2: Protecting Two-Wheeler Riders and Pedestrians · Team Bhole Chature**

**At a glance.** Thakaan is an offline-first, privacy-by-design Android app. It turns the phone a delivery rider already carries into a rider-assist and crash-response system.

- **Before each ride:** edge AI on the phone combines computer-vision drowsiness detection, contactless camera pulse and offline speech recognition with heat, sleep and GPS data. The result is one **fitness-to-ride** decision.
- **While riding:** a voice-first coach speaks in five Indian languages. It covers drowsiness, speed, glare, wrong-way riding and pedestrian zones.
- **After a crash:** it detects the crash and escalates to nearby riders over a Bluetooth LE mesh, then to SMS and 112.

It targets the group the theme calls highest-risk: young two-wheeler riders on long shifts under delivery-time pressure, and the pedestrians they could hit. It needs no server, no internet, no roadside hardware and no wearable. It runs on any Android 8.0+ phone with 2 GB of memory.

**Status:** 620 automated tests pass, end-to-end flows verified on Android emulators, and core sensing verified on a real phone. Technology readiness level 4 (validated in the lab). A 50-rider field pilot is the next step toward TRL 6.

## 1. Theme

**Primary theme: Theme 2, Protecting Two-Wheeler Riders and Pedestrians.** Thakaan covers all five areas the theme names:

| Theme area | What Thakaan does |
| --- | --- |
| Behaviour change among the highest-risk groups | A fitness-to-ride gate before every pickup, a spoken pull-over guard, and a speed coach that argues in seconds saved against risk of death |
| Being seen by other road users | Dusk and dark prompts for headlight and reflective clothing; low-sun glare warnings ahead and behind |
| Safe crossings | 30 km/h geofenced pedestrian zones at crossings, bus stops, schools and markets; wrong-way detection on one-way streets |
| Vehicle technology | The handlebar phone becomes the rider-assist system: sensing, inference and alerts with no new hardware |
| Rider safety gear | The reflective-clothing and white-helmet prompts, backed by a case-control study (section 7) |

**Theme 3 capabilities included:** for the same riders, Thakaan also provides crash detection, emergency alerts with a timed escalation, and a first-responder tool, "Someone is hurt".

**Road users protected:**
- App-based delivery riders on two-wheelers.
- The pedestrians around them.
- Anyone hurt on the road nearby.

**Policy alignment:** the design follows the **Safe System approach**, which assumes people make mistakes and builds the system to catch them: here, missing data never lowers a warning, and a crash starts the call for help even if the rider cannot ask. It serves the UN Decade of Action for Road Safety 2021 to 2030, whose target is to halve road deaths (SDG target 3.6).

## 2. Problem definition

Two-wheeler occupants were 46.2% of India's road deaths in 2024, and pedestrians were 20.6%. People aged 18 to 45 were 66.1% (figures from the challenge brief). App-based delivery riders sit at the centre of these groups: young, on two-wheelers, and on the road 8 to 12 hours a day under delivery-time pressure. The workforce is large and growing. NITI Aayog estimated 7.7 million gig workers in India in 2020-21, projected to reach 23.5 million by 2029-30.

Their crash risk rises with two human factors nobody measures during a shift:

- **Heat stress.** Riding at noon in an Indian summer, with a stop at every red light over hot tarmac, slowly raises body strain. Heat slows reaction time and judgement before the rider feels ill.
- **Fatigue.** Long hours and short sleep make riders drowsy, and a drowsy rider is the last to notice.

The same riders are a danger to people on foot. In 2023, two-wheelers were the vehicle that hit 28.2% of the pedestrians killed in India, more than cars (24.7%) (MoRTH, Road Accidents in India 2023). Wrong-side driving caused 5.4% of road deaths in 2022, second only to speeding (MoRTH, 2022), and a delivery rider saving a U-turn is a familiar sight.

**Problem statement:** a rider who is too hot or too tired to ride safely gets no warning and keeps riding, and if they crash, help is slow to reach them. Nothing tells a rider in a hurry when they are putting the people around them at risk.

## 3. Road users and place

- **Primary users:** app-based food, grocery and parcel delivery riders on two-wheelers in Indian cities.
- **Protected road users:** pedestrians at crossings and bus stops, children near schools, shoppers in market streets, and any crash victim near a Thakaan rider.
- **Stakeholders:**
  - delivery platforms and rider unions (deployers);
  - shift supervisors, who see levels only;
  - emergency contacts;
  - the 112 emergency response system.
- **Place:** hot, dense Indian cities. The working build carries an offline map of central Bengaluru. Any city's OpenStreetMap extract can be added with the same pipeline.
- **Deployment model:** a delivery platform or rider union offers the app to its riders as an opt-in safety feature. It runs on the rider's own Android phone.

## 4. Proposed solution

Thakaan is an Android app that runs entirely on the rider's phone, offline, with no internet permission.

### System architecture

| Layer | What runs on the phone |
| --- | --- |
| Sensing | Front camera, rear camera and torch, accelerometer, GPS, microphone, the sun's position, and weather when available |
| On-device AI | MediaPipe Face Landmarker on LiteRT (CPU) for eye closure (PERCLOS), blinks and yawns; camera photoplethysmography (PPG) for pulse, with signal-quality gates; a personalised ECTemp Kalman filter (US Army model) for the core-temperature trend; Vosk offline speech recognition for spoken answers |
| Decision engine | Multimodal sensor fusion into one four-level strain score (Cool, Warming, Strained, Danger), the Liljegren WBGT heat-stress model, the Three-Process Model of Alertness, the WHO Power Model of speed risk, and a fail-safe rule that missing data never lowers a warning |
| Geospatial | An offline OpenStreetMap road graph with Dijkstra routing, one-way rules, 1,978 pedestrian zones, and a precomputed shade map on an H3 grid |
| Voice-first interface | Spoken prompts in Hindi, Kannada, Tamil, Telugu and English through offline text-to-speech; no tap is ever needed while moving |
| Connectivity without internet | A Bluetooth LE crew mesh (3 hops), with SMS and 112 as fallbacks |
| Trust and audit | Every value labelled REAL, REPLAY or SIMULATED; a Keystore-signed, hash-chained, tamper-evident exposure log |

It acts at three moments: before, during and after a ride.

**Before a ride: a 2-minute fitness-to-ride check.** The pickup check reads four signals:
- the front camera reads the rider's eyes for drowsiness (PERCLOS, blinks, yawns);
- the rear camera and torch read the fingertip pulse (PPG);
- a Fitts' law tapping task measures psychomotor speed;
- the rider says how they feel.

These are fused with the day's heat exposure into one strain level, with an outcome for each:
- **Danger: do not ride.** There is no "ride anyway" button.
- **Strained, drowsy eyes, or a reported symptom:** rest first, with a timer.
- **Fit needs positive evidence.** If the camera cannot see the eyes, the answer is "look again", never "fit".

**While riding: a spoken pull-over guard.** The front camera reads the eyes in short windows, but not at stops, not near the drop point and not when the phone is hot. If it sees drowsy signs, or the strain level reaches Strained or Danger, the phone **says** "pull over in shade and drink water, it takes 5 minutes" in the rider's language. It never asks for a tap while the bike is moving. It repeats every minute until the rider stops, then thanks them. The ride summary counts prompts that were not followed.

**Predictive fatigue: the sleep clock.** The daily check-in asks two one-tap questions: hours slept and wake time. The app feeds these into the Three-Process Model of Alertness (Åkerstedt, Folkard and Portin, 2004), a published model used to check the shift plans of train drivers and airline crews. It predicts alertness through the day and shows "alert until about 01:15".

The model has a sleepiness line, where the paper reports brain-wave signs of sleepiness rising sharply and sometimes doubling. Once the prediction falls below it:
- the pickup check asks for a 20-minute nap;
- the ride guard says so aloud, at most every 15 minutes.

This is a fatigue-risk tool that works at night and behind visors, where the camera cannot see the eyes.

**Low-sun glare.** The app compares the sun's position with the GPS heading.
- **Riding into a low sun:** the phone says "Sun in your eyes. Slow down and keep a bigger gap".
- **Sun behind the rider:** it warns that oncoming drivers may not see them.

The 25° limit is the angle at which older drivers are dazzled, as cited by a Taiwan study of 100,411 pedestrian crashes (BMJ Open, 2019). That study found glare-related crashes more likely to kill.

**Speed coach.** Riders speed to save time, so the coach answers in time. Above 55 km/h the phone says what the speed buys and what it costs: "You are at 62. Slowing to 50 for the 4 km left costs only 56 seconds. A crash at 62 is 2.4 times as likely to kill."
The risk is the **Power Model** as WHO states it: every 1% more speed means 4% more risk of a fatal crash. 50 km/h is WHO's urban limit. The ride summary adds up the seconds that riding above 50 actually saved.

**Be seen at dusk.** When the sun drops low, and again when it is dark, the phone says once: headlight on, wear something reflective. In the BMJ's Auckland study, riders in reflective or fluorescent clothing had 37% fewer crash injuries, and riders in a white helmet 24% fewer.

**Wrong-way detection on one-way streets.** The offline map knows which streets are one-way. The phone map-matches every road within 15 m of the GPS fix against the rider's heading. It warns only when all of these hold:
- no road there allows that direction;
- a one-way street forbids it;
- the rider has gone 40 m that way.

Then it says: "Wrong way on a one-way street. People crossing are looking the other way. The legal way is about 62 seconds longer."
The 62 seconds come from routing the legal way and the free way to the drop point and subtracting. People crossing are at risk because they look toward the traffic they expect: in a study of junction crashes, drivers turning scanned the usual direction and missed cyclists coming from the other side (Summala et al., 1996). Divided roads, where two one-way carriageways run side by side, never warn.

**Geofenced 30 km/h pedestrian zones.** 1,978 zones from OpenStreetMap cover the demo area:
- 446 marked crossings;
- 107 bus stops;
- the grounds of 75 schools, active on school days only, 07:00 to 09:30 and 12:00 to 16:30;
- the market streets.

Inside a zone the speed reference drops from 50 to 30, the speed WHO asks for wherever people walk among traffic. Above 35 km/h for 3 seconds, the phone names the place and prices the risk: "Bus stop, people step out from behind the bus. Slow to 30. It costs only 2 seconds. A crash at 45 is 5 times as likely to kill as at 30."
The cost is the seconds that 30 takes over the rest of the zone. London's 20 mph zones cut road casualties by 41.9%, most for young children (Grundy et al., BMJ 2009).

**"Someone is hurt": a peer-to-peer first-responder network.** The button is on the Ride tab, the Today screen and the riding screen. It does three things:
- opens the dialler with 112 or 108 filled in;
- shows the GPS position to read to the operator;
- sends an anonymous "someone is hurt here" alert over the Bluetooth LE crew mesh.

Every Thakaan phone in range hears the alert and passes it on, up to 3 hops, for 30 minutes, with no internet. A rider who hears it sees "Someone is hurt about 600 m away" and a **Ride there** button that routes them to it.

The model is Stockholm's lay-responder dispatch, where texting volunteers within 500 m of a cardiac arrest raised bystander CPR from 48% to 62% (Ringh et al., NEJM 2015). In India the barrier is fear: three in four people said they would not help a crash victim, most for fear of the police and courts (SaveLIFE Foundation survey). So the screen also shows the helper's legal rights, in the rider's language and in English:
- No civil or criminal liability (Section 134A, Motor Vehicles Act).
- No one can force them to give their name or address.
- They are a witness only if they agree (Good Samaritan Rules, 2020).

Six first steps follow:
1. Shield them with the bike.
2. Call 112.
3. Leave the helmet on.
4. Press on any bleeding.
5. Move them only away from fire or traffic.
6. Give them nothing to eat or drink.

**After a crash: automatic crash detection and a timed help escalation.** The phone asks aloud "are you OK?" when three things happen in order:
- the rider was moving at 15 km/h or more;
- the phone feels a hard impact (3 g);
- the rider is still stopped 8 seconds later.

What happens next depends on the answer:
- **"I'm OK", then standing up and walking:** nothing more happens.
- **No answer:** it alerts the rider's crew nearby over Bluetooth (no internet needed) and the supervisor at once. About a minute later it offers an SMS with the location to the emergency contact, and shows 112.
- **"I'm OK" but not getting up:** it asks the crew first, then the supervisor and the SMS if nobody comes.

**Between rides:** strain-aware routing. At Strained or Danger, routes favour shaded roads and add a water stop, with the extra minutes shown. Drink and rest reminders are spoken.

## 5. Novelty

**How it compares with existing approaches:**

| Existing approach | What it misses | Thakaan |
| --- | --- | --- |
| Helmets, ABS, airbag vests | They protect in a crash but do not stop impaired riding | Stops the ride before it starts |
| Driver-monitoring systems in cars | They need extra hardware and are not available to riders | Uses the camera already in the rider's pocket |
| Phone and watch crash detection | Built for car crashes or for a wearer lying still | Uses the bike's speed, so a hurt rider who moves is still caught |
| Speed-limit apps | Know posted limits but not where people walk, and give no reason to slow | 30 km/h pedestrian zones, with the cost given in seconds |

**What is new:**

1. **Fitness-to-ride judged from the rider's body.** Helmets, ABS and speed alerts protect against the road. Thakaan uses multimodal sensing on the phone the rider already carries to judge whether they are fit to be on the road at all.
2. **A positive-evidence gate.** The app has to see the rider's eyes and a non-strained level before it says "fit".
3. **Voice-first, eyes-on-road interaction.** Every prompt during a ride is spoken, with its time cost, in the rider's language. Nothing needs a look or a tap while moving.
4. **Crash detection that does not need the rider to lie still.** Fall detectors on phones and watches usually wait for stillness. A hurt rider who is conscious moves, and needs the question most. Thakaan uses the bike's speed instead.
5. **Fail-safe by design.** Losing information (no GPS, no face, no pulse) can never lower a warning. A property-based test checks this rule on 1,500 randomly generated shifts with information removed or corrupted.
6. **Predictive warnings that need no camera.** The sleep clock predicts sleepiness from sleep and the time of day with a published fatigue model. The glare warning works from the sun's position. Neither needs to see the rider's face.
7. **A behavioural nudge aimed at the real reason for risk.** A rider speeds to save time, so the speed coach answers in time: the seconds saved against how much likelier a crash is to kill.
8. **Pedestrian protection with no roadside infrastructure.** The wrong-way and pedestrian-zone warnings need no hardware on the road. The one-way rules and the zones are in the offline map, and the voice reaches the one person who can slow down.
9. **Peer-to-peer emergency response without internet.** The "Someone is hurt" alert goes to other riders, who are on the road all shift, phone to phone over Bluetooth LE. It carries the legal protections that answer the main reason people in the SaveLIFE survey gave for not stopping.
10. **Edge AI with privacy by design.** The app has no internet permission. Pulse, face and voice never leave the phone, and a supervisor sees only the level. This follows the data-minimisation principle of India's Digital Personal Data Protection Act, 2023.

## 6. Road safety impact

**Theory of change.** Thakaan stops or slows a rider at the moment they are measured as impaired, or are riding fast where people walk, and calls help after a crash. Fewer impaired-riding minutes, lower speeds in pedestrian zones and faster help should mean fewer and less severe crashes for riders and pedestrians. The pilot is designed to test that last step.

**Impact pathways:**
- **Fewer impaired-riding minutes.** Riders at Danger are stopped before they start. Riders who become drowsy or strained mid-ride are told to stop.
- **Lower speeds where people walk.** Every pass above 35 km/h through a crossing, bus stop, school or market zone is spoken to once and counted. The ride summary also counts wrong-way stretches, so a platform can see both fall.
- **More bystanders who stop.** Anyone hurt on the road, rider or pedestrian, can get a nearby rider and a 112 call within a minute, and the helper carries their rights on screen.
- **Faster help after a crash.** If a crash leaves the rider unable to call, the phone alerts the crew, the supervisor and the emergency contact (by SMS) within about a minute.
- **Measurable behaviour change.** The app records how often riders pulled over when told to, which a platform can act on. For example, a platform could stop penalising a rider for a rest the app asked for.

**Measurement framework (KPIs for the pilot):**

| Indicator | Type | Source |
| --- | --- | --- |
| Share of pull-over prompts followed within 60 s | Leading, behaviour | Ride summary |
| Minutes ridden at Strained or Danger, per shift | Leading, exposure | Shift log |
| Seconds above 35 km/h inside pedestrian zones, per 100 km | Leading, behaviour | Ride summary |
| Wrong-way metres per 100 km | Leading, behaviour | Ride summary |
| Time from crash to the first alert sent | Leading, response | Event log |
| Near misses and crashes, against a matched group | Outcome | Pilot survey and platform incident data |

**Scalability.**
- **Cost per rider:** close to zero. There is no server, data plan or new hardware.
- **Reach:** it runs on budget phones, so a rider does not need a recent phone to use it. Delivery riders are part of the gig workforce NITI Aayog projects at 23.5 million by 2029-30.
- **Language:** five languages ship today, and more can be added through the same offline voice pipeline.

We have not yet shown that Thakaan reduces crashes. That needs the pilot in section 8.

## 7. Evidence

### Research base: heat, fatigue, speed, visibility and bystanders

- Motorcycle crash attendances in Sabzevar, Iran (2011 to 2017) rose on hot and extremely hot days, with heat giving the largest risk estimates. About 11% of attendances were attributed to non-optimal temperatures. *Environmental Science and Pollution Research*, 2022. https://link.springer.com/10.1007/s11356-022-21151-8
- Across 272 Latin American cities (2000 to 2019), road deaths were 1.16 times as likely on very hot days and 1.18 times on extremely hot days. SALURBAL, Drexel University, 2025. https://drexel.edu/lac/media/news/2025/October/heat-road-mortality/
- In Jinan, China, high temperatures were associated with road deaths over the following days, most strongly for motorcycle occupants. https://pmc.ncbi.nlm.nih.gov/articles/PMC11074458
- In a large US naturalistic driving study, the driver was drowsy (measured by eye closure, PERCLOS) in 9.5% of crashes. The study covered car drivers; we found no rider-specific figure. AAA Foundation for Traffic Safety. https://aaafoundation.org/prevalence-drowsy-driving-crashes-estimates-large-scale-naturalistic-driving-study/
- In a study of 100,411 pedestrian crashes in Taiwan (2003 to 2016), 13,355 involved sun glare, and those were more likely to be fatal. *BMJ Open*, 2019. https://pmc.ncbi.nlm.nih.gov/articles/PMC6720250/
- The Three-Process Model of Alertness predicts sleepiness from sleep and the body clock. It was validated on truck drivers, train drivers and lab subjects. Åkerstedt, Folkard and Portin, *Aviation, Space, and Environmental Medicine*, 2004. https://pubmed.ncbi.nlm.nih.gov/15018267/
- Every 1% increase in mean speed produces a 4% increase in fatal crash risk (the Power Model). WHO road traffic injuries fact sheet. https://www.who.int/news-room/fact-sheets/detail/road-traffic-injuries
- In a case-control study of 463 crashed and 1,233 control riders in Auckland, motorcycle riders wearing reflective or fluorescent clothing had a 37% lower risk of crash injury, and those with a white helmet a 24% lower risk. Wells et al., *BMJ*, 2004. https://pubmed.ncbi.nlm.nih.gov/14742349/
- Two-wheelers were the impacting vehicle for 28.2% of pedestrian deaths in India in 2023. Pedestrians were 20.4% of road deaths that year. MoRTH, Road Accidents in India 2023. https://morth.nic.in/sites/default/files/Road-Accident-in-India-2023-Publications.pdf
- At junctions, drivers turning scanned the usual direction of traffic and missed cyclists coming from the other side. Summala et al., *Accident Analysis and Prevention*, 1996. https://pubmed.ncbi.nlm.nih.gov/8703272/
- London's 20 mph zones reduced road casualties by 41.9%, with the largest effect for young children and for those killed or seriously injured. Grundy et al., *BMJ*, 2009. https://pubmed.ncbi.nlm.nih.gov/20007666/
- Dispatching lay volunteers by phone to cardiac arrests within 500 m raised bystander CPR from 48% to 62%. Ringh et al., *NEJM*, 2015. https://pubmed.ncbi.nlm.nih.gov/26061836/
- 74% of people surveyed in seven Indian cities were unwilling to help a road crash victim, most for fear of police and court procedures. SaveLIFE Foundation, 2013. https://www.grsproadsafety.org/survey-in-india-reveals-that-3-out-of-4-bystanders-would-not-help-an-injured-road-crash-victim/
- Good Samaritan protection: a Good Samaritan is not liable for civil or criminal action for injury or death of the victim (Section 134A, Motor Vehicles Act 1988, inserted 2019). No one can compel them to disclose their name or address (Good Samaritan Rules, G.S.R. 594(E), 29 September 2020). https://pib.gov.in/PressReleasePage.aspx?PRID=1660551
- NITI Aayog estimated 7.7 million gig workers in India in 2020-21, projected to reach 23.5 million by 2029-30. *India's Booming Gig and Platform Economy*, 2022. https://www.niti.gov.in/sites/default/files/2022-06/25th_June_Final_Report_27062022.pdf
- In a 2025 survey of 1,000 Indian platform workers in 10 cities, 27% reported a traffic accident and 62% a near miss. This survey is self-reported and not peer-reviewed. https://trak.in/stories/27-gig-workers-encounter-accidents-25-work-more-than-70-hrs-week/

### Verification and validation of the build

- 620 automated tests pass, including the fail-safe property-based test. Each feature has its own tests:

  | Feature | Tests |
  | --- | --- |
  | Pull-over guard | 10 |
  | Sleep clock | 8: checked against the paper's worked values |
  | Glare warning | 7 |
  | Speed coach | 6: checked against WHO's 1%-to-4% figure |
  | Dusk reminder | 5 |
  | Crash detection | 10: crash, pothole, hard braking, short stop, lost GPS, a phone dropped while parked, and a full crash through the shift engine |
  | Wrong-way warning | 12: legal routes across the real map that never warn, and a real one-way street ridden backwards that does |
  | Pedestrian zones | 8 |
  | Hurt alert and rights card | 6 |

- **Pedestrian features, end to end on two Android 14 emulators** with GPS fed point by point:
  - a ride the wrong way down a real one-way street, with the spoken warning and the 62-second legal cost;
  - a pass through a bus-stop zone at 45 km/h, with a banner and a spoken warning;
  - the ride summary counting both;
  - Call 112 opening the dialler;
  - a hurt alert sent from one emulator and received by the other over emulated Bluetooth, whose **Ride there** set the route.
- **Crash response, end to end on an Android emulator:**
  - setup, sensing and offline routing;
  - a simulated fall with no answer: crew and supervisor alerted, then SMS and 112 offered at about one minute;
  - "I'm OK" without getting up: crew asked.
- **Low-end device test, on an Android 8.0 emulator with 2 GB of memory and 2 cores:** setup, sensing, the fall check through to the alarm, the pickup check and a ride, with no crash.
- **Real phone, earlier:**
  - the strain level;
  - the core-temperature filter, against its 7 published reference vectors;
  - offline routing;
  - the collapse countdown;
  - the safety checks.

### Limitations and failure modes (stated plainly)

- **No accuracy figure exists** for crash detection or drowsiness. The thresholds are design values, not tuned on real riders or real crashes.
- **Night, rain and helmets:** the eye reading needs a visible face in usable light.
  - At night, behind a tinted or fogged visor, or in rain, it often cannot read the eyes. Then there is no eye-based drowsiness warning, though it never wrongly says "fit".
  - The sleep clock still warns, but only if the rider answered the sleep questions.
  - Its parameters are group averages, not fitted to the rider.
- **Phone placement:**
  - A phone falling off its mount at speed looks like a crash. This gives one false prompt, cancelled with a tap.
  - The crash rule misses a crash under 15 km/h, or one with no GPS fix just before it.
- **Speed numbers:**
  - The Power Model was fitted to mean speeds on whole roads, and fits highways better than city streets.
  - The app knows no posted limits, only WHO's 50 km/h.
  - The Auckland figures are associations, not a measured effect of a vest.
- **Wrong way:** about half of the one-way length on the demo map (51.5 of 104.4 km) can warn. Next to a parallel road or the other carriageway, the phone cannot tell which road the rider is on, so it stays silent.
- **Pedestrian zones:**
  - They are only as complete as OpenStreetMap, and many crossings and bus stops are not mapped.
  - School hours are a fixed guess.
  - The radii are design values.
- **Hurt alert:**
  - It reaches only Thakaan phones with the crew mesh on, within Bluetooth range plus 3 relays.
  - It was tested between two emulators, not two phones on a street.
  - The first steps are general first aid, not medical advice.
- **Rural roads:** the offline map is city-only, and GPS speed is less reliable with poor sky view.
- **Translations:** the Hindi, Kannada, Tamil and Telugu lines need review by native speakers.

## 8. Feasibility

**Built and running:** the code is in the repository, with a README to build and run it. Everything shown in the demo video runs from the repository.

**Technology stack:**

| Part | Technology |
| --- | --- |
| App | Kotlin and Jetpack Compose, Android 8.0+ (API 26), 32-bit and 64-bit ARM |
| On-device models | MediaPipe Face Landmarker on LiteRT, on the CPU only; no NPU, GPU or cloud model needed |
| Speech | Vosk offline recognition; Android offline text-to-speech in five languages |
| Heat stress | Liljegren WBGT through a native C library (NDK) |
| Maps and routing | OpenStreetMap graph with Dijkstra routing; zones and one-way rules built offline |
| Peer network | Bluetooth LE crew mesh; SMS fallback |
| Optional | Wear OS watch companion |

**Running cost after the pilot:** no server and no data plan. Upkeep is the app itself and yearly map updates per city.

**Who deploys it:** a delivery platform or rider union, as an opt-in safety feature. Riders keep their data, and the platform sees only levels. The platform gets the ride-summary counts (prompts followed, speeding in pedestrian zones, wrong-way metres) as a safety record it can act on.

**Rollout plan:**
1. **Calibration before the pilot:**
   - staged drops of a mounted phone and logged rides over potholes and speed breakers, to set the crash thresholds;
   - drowsiness readings from riders at the end of long shifts.
2. **Field pilot:** about 50 riders for 4 weeks in one city, against a matched group, measured on the KPIs in section 6.
3. **Platform integration:** deliver Thakaan as an opt-in feature inside a platform's rider app, with the fitness-to-ride level available to dispatch, so a rider at Danger is not offered a new order.
4. **City scale-up:** add each city's OpenStreetMap extract and pedestrian zones, and the languages its riders speak.

**Risks and mitigations:**

| Risk | Mitigation |
| --- | --- |
| False crash alarms | A spoken "are you OK" countdown and a one-tap cancel before anyone is alerted |
| Distraction while riding | Voice only at speed; never a tap; prompts rate-limited |
| Riders ignoring prompts | Time-cost framing, a count in the ride summary, and platform policy not to penalise rests |
| Privacy concerns | No internet permission; raw signals never leave the phone; supervisors see levels only |
| Low-end phones | Every model on the CPU; tested on an Android 8.0, 2 GB emulator |

## 9. Team

Team Bhole Chature: Arush Kumar Jain (team leader), Naman Bhandari and Bhavya Garg.

- **Already built:** the heat-strain engine, sensing and routing.
- **Added for this challenge:** the road-safety features listed in the README under "What is new for this challenge".
- **Credits:** every dataset, model and library used is credited in the repository's README and `docs/`.
