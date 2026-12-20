# Road Safety Innovation Challenge 2027: submission

Theme 2, Protecting Two-Wheeler Riders and Pedestrians. Submissions close 20 December 2026, 11:59 PM IST.

| Deliverable | File | State |
|---|---|---|
| Idea submission (required) | [`Thakaan Idea.pdf`](Thakaan%20Idea.pdf), source [`Idea.md`](Idea.md) | Ready |
| Pitch deck (11 slides) | [`Thakaan Pitch Deck.pdf`](Thakaan%20Pitch%20Deck.pdf), printed from [`deck.html`](deck.html); screenshots in [`shots/`](shots/) are from the app on an emulator | Ready |
| Proof of concept | This repository as a ZIP on Google Drive, with the top-level README. It installs on any Android 8.0+ phone (32-bit or 64-bit) | Zip and upload |
| Demo video (2 min max) | Record on a phone, script below | Not recorded |

To rebuild the deck after editing `deck.html`, print it from Edge or Chrome: `msedge --headless --no-pdf-header-footer --print-to-pdf="Thakaan Pitch Deck.pdf" deck.html`. The fonts (Overpass and Noto Sans Devanagari, SIL Open Font License) and the street photos (Unsplash License; photographers Zoshua Colah, Adhitya Sibikumar, Nik and Atharva Tulsi) are in [`assets/`](assets/), so it prints the same on any machine.

## Demo video script (about 2 minutes)

Record the phone screen with sound on, so the spoken prompts are heard. Everything shown must run from this repository.

1. **0:00 to 0:15, the problem.** One line over the Today screen: delivery riders ride 8 to 12 hours in the heat, and heat and tiredness raise crash risk before they feel it.
2. **0:15 to 0:45, before a ride.** Ride tab, set a drop point, start the pickup check. Show the verdict screen: rest first at Strained, "Do not ride" at Danger. To reach those levels on camera, record a hot afternoon beforehand (Settings, Demo tools, Record this shift), then use Replay 20x, and say aloud that it is a replay.
3. **0:45 to 1:15, while riding.** Start a simulated ride (marked SIMULATED). With the level at Strained, the phone says "The heat is getting to you. Pull over in shade and drink water. It takes 5 minutes." The language is chosen during setup, so record a second take on a phone set up in Hindi to show the same prompt in Hindi.
4. **1:15 to 1:45, a crash.** On a real phone mounted on a bike, riding at 15 km/h or more on an empty road: a hard knock on the phone, then stop. The phone asks "are you OK?". Do not answer: crew and supervisor are asked, then the SMS button and 112 appear.
5. **1:45 to 2:00, limits.** One line: no accuracy figure yet, night and visors hide the eyes, a pilot is next.

The crash rule needs GPS speed of 15 km/h or more before the knock, so step 4 needs a real ride or a GPS replay. If neither is possible, show the fall countdown from the Today screen instead and say so.
