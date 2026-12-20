# Collapse: evidence and false alarms

Why Thakaan does not trust a bare "haan" after a collapse, and what the collapse path is tuned against. Read this with `app/src/main/java/com/thakaan/motion/Collapse.kt`, `GetUpVote.kt` and `RideCrash.kt`, and `risk/EscalationLadder.kt`.

## 1. The two-exit problem

After a fall, almost every device offers two exits: **"I'm OK"** (nothing happens) or **"emergency"** (siren, call, ambulance). A person who is hurt but proud, scared of losing a day's pay, or unwilling to make a fuss takes the first exit, and the device believes them.

Heat makes this worse. Heat strain attacks judgement before the body gives up, so a worker who is slumped against a wall in the sun may say "haan" and mean nothing by it.

| Evidence | What it shows | Source |
|---|---|---|
| Alarms unused | In a cohort of people living alone, 80% (113/141) of falls where they could not get up had the alarm **not used**; 97% of long lies had an unused alarm. A reason given: fear of being taken into hospital | Fleming and Brayne, BMJ 2008 |
| Cost of a long lie | 11 of 20 people who lay on the floor for over an hour died within a year | Wild, Nayak and Isaacs, BMJ 1981 |
| Device logic | A granted patent claim sends no alert "if a response to the prompt is received", where the response can be a single touch | Apple, US12100282B2, claim 11 |
| Moving is not standing | Filmed real-world falls show people **moving** on the floor; a rule that calls only when someone is perfectly still misses them | Vlaeyen et al., 2013 |
| False alarms teach people to ignore alerts | A false alarm that becomes a public event makes the next real one easier to dismiss, and people stop wearing the device | User reports on vendor forums and caregiver communities |
| False-trigger budget | A wearable fall detector that is lived with should stay at or below about one false trigger per 40 waking hours | Kangas et al. |

## 2. What follows for Thakaan

1. **A third exit.** Between "nothing" and "alarm" there is "ask a crew buddy to check". That is the **CHECK** tier of the Get-Up Vote: the worker said fine, but the phone could not see the body agree.
2. **The words are one vote.** After a "haan" or a tap, the phone watches for 60 s: does the worker move like someone who got up (steps), is the phone back upright on the body, and did they answer quickly? A voter with no data abstains, and an abstention counts as "not up".
3. **Hotter means stricter.** At Strained or Danger, two body votes are needed to clear; at Cool or Warming, one is enough.
4. **A phone put down is not a person going down.** If the phone was spun, dropped or left lying flat, the tier is **UNKNOWN** and nobody is alerted; the worker is asked again.
5. **Never auto-dial emergency services.** Thakaan gets a person to commit. On an alarm (no answer, or "help"), crew and supervisor are asked at once and an SMS the worker or a bystander sends is offered at 60 s. On a CHECK, the crew is asked first, the supervisor at 2 minutes and the SMS at 5 minutes. 112 is shown, never dialled.
6. **Silence is never safety.** No answer to the countdown goes straight to the alarm; an escalation step that nobody acknowledges times out to the next person.
7. **A road crash takes the same path.** A crash while riding (`RideCrash.kt`) does not wait for the body to lie still, because a hurt rider who is conscious still moves. It starts the same spoken countdown, and everything after it is the same.

## 3. Tuning targets for `CollapseRules`

| Parameter | Current | Test it against |
|---|---|---|
| Impact threshold | 25 m/s² | Drops onto a mat from standing and from a bike seat |
| Stillness | std ≤ 0.03 m/s² for 8 s | Lying still vs. breathing with the phone in a chest pocket |
| Movement that cancels | std > 0.08 m/s² | Sitting down on a kerb, getting off a bike, waving an arm while lying down (the moving-arm case must **not** cancel) |
| False triggers | not yet measured | ≤ 1 per 40 waking hours; report night shifts separately |

**Road-crash rules (`RideCrashRules`).**

| Parameter | Current | Test it against |
|---|---|---|
| Riding speed before the impact | 15 km/h or more in the 5 s before | Staged drops of a mounted phone at walking pace and at riding speed |
| Impact threshold | 29.4 m/s² (3 g) | Potholes, speed breakers and hard braking on logged rides (braking stays well under 1 g) |
| Stop after the impact | under 1 m/s within 5 s, still not riding 8 s after | A rider who rides on after a pothole; a phone face down under a bike that loses its GPS fix |
| Known false trigger | the phone falling off its mount at speed | Mount types used by delivery riders |
| Known misses | under 15 km/h; no GPS fix just before the impact | Slow tip-overs (the collapse detector covers falls at a stop) |

## 4. Limits

- None of these numbers come from outdoor workers in Indian heat. The cohort studies are on older adults living alone.
- The road-crash thresholds are design values; no real crash, staged drop or logged ride has been run yet.
- The Get-Up Vote thresholds (6 steps, 15 s upright, 4 s reply) are starting points, not measured values.
- Thakaan is a heat-strain wellbeing tool, not a medical device.
