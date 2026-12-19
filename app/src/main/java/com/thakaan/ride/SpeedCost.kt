package com.thakaan.ride

import com.thakaan.risk.Lang
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * What speeding buys a delivery rider, and what it costs. Riders speed to save time, so the app puts the two numbers side by side:
 * the seconds saved on the distance left, and how much likelier a crash at that speed is to kill.
 *
 * - The reference is 50 km/h, the urban limit WHO calls good practice ("Speed management key to saving lives", 2017).
 * - The risk is Nilsson's Power Model as WHO states it in its road traffic injuries fact sheet: every 1% increase in mean speed
 *   produces a 4% increase in fatal crash risk, so fatal risk scales with (v / v0)^4.
 *
 * The Power Model was fitted to changes in mean speed on whole roads, and fits highways better than city streets (Cameron and
 * Elvik 2010). Applied to one rider's speed it is an illustration of the size of the risk, not a measured probability.
 */
object SpeedCost {
    const val URBAN_KMH = 50.0
    const val FATAL_EXPONENT = 4.0

    fun fatalRiskRatio(kmh: Double, refKmh: Double = URBAN_KMH): Double = (kmh / refKmh).pow(FATAL_EXPONENT)

    /** Seconds saved over [distM] by riding at [kmh] instead of [refKmh]; 0 at or below the reference. */
    fun secondsSaved(distM: Double, kmh: Double, refKmh: Double = URBAN_KMH): Double =
        if (kmh <= refKmh || distM <= 0.0) 0.0 else distM / (refKmh / 3.6) - distM / (kmh / 3.6)
}

/** One spoken speed nudge: the current speed, the seconds slowing to 50 would cost over the distance left, and the risk ratio. */
class SpeedSay(val kmh: Int, val secondsCost: Int, val riskRatio: Double, val distLeftKm: Double)

/**
 * Speaks once when the rider holds more than [TRIGGER_KMH] for [HOLD_SEC] seconds with at least [MIN_DIST_M] still to go, then not
 * again for [QUIET_SEC]. It also adds up, for the ride summary, the seconds that riding above 50 km/h actually saved.
 * With no speed reading it does nothing: a missing GPS fix never produces a number.
 */
class SpeedCoach {
    private var aboveSince: Double? = null
    private var lastSaid: Double? = null
    private var lastT: Double? = null

    /** Seconds gained by riding above 50 km/h so far this ride. */
    var savedSec = 0.0
        private set
    var nudges = 0
        private set

    fun onTick(tSec: Double, speedMs: Double?, distLeftM: Double): SpeedSay? {
        val dt = lastT?.let { (tSec - it).coerceIn(0.0, 5.0) } ?: 0.0
        lastT = tSec
        if (speedMs == null) { aboveSince = null; return null }
        val kmh = speedMs * 3.6
        if (kmh > SpeedCost.URBAN_KMH) savedSec += dt * (1.0 - SpeedCost.URBAN_KMH / kmh)
        if (kmh <= TRIGGER_KMH) { aboveSince = null; return null }
        val since = aboveSince ?: tSec.also { aboveSince = it }
        if (tSec - since < HOLD_SEC || distLeftM < MIN_DIST_M) return null
        val last = lastSaid
        if (last != null && tSec - last < QUIET_SEC) return null
        lastSaid = tSec; nudges++
        return SpeedSay(kmh.roundToInt(), SpeedCost.secondsSaved(distLeftM, kmh).roundToInt(), SpeedCost.fatalRiskRatio(kmh), distLeftM / 1000.0)
    }

    companion object {
        const val TRIGGER_KMH = 55.0
        const val HOLD_SEC = 8.0
        const val MIN_DIST_M = 500.0
        const val QUIET_SEC = 300.0
    }
}

/** The speed lines. The time cost is the seconds that slowing down costs, as every alert must state. Non-English wording needs a native speaker's review. */
object SpeedLines {
    fun line(s: SpeedSay, lang: Lang): String {
        val km = "%.1f".format(java.util.Locale.ROOT, s.distLeftKm)
        val x = "%.1f".format(java.util.Locale.ROOT, s.riskRatio)
        return when (lang) {
            Lang.EN -> "You are at ${s.kmh}. Slowing to 50 for the $km kilometres left costs only ${s.secondsCost} seconds. A crash at ${s.kmh} is $x times as likely to kill."
            Lang.HI -> "आप ${s.kmh} पर हैं। बचे $km किलोमीटर 50 पर चलने में सिर्फ़ ${s.secondsCost} सेकंड ज़्यादा लगेंगे। ${s.kmh} पर टक्कर में जान जाने का ख़तरा $x गुना है।"
            Lang.KN -> "ನೀವು ${s.kmh} ವೇಗದಲ್ಲಿದ್ದೀರಿ. ಉಳಿದ $km ಕಿಲೋಮೀಟರ್ 50ರಲ್ಲಿ ಹೋದರೆ ಕೇವಲ ${s.secondsCost} ಸೆಕೆಂಡ್ ಹೆಚ್ಚು. ${s.kmh}ರಲ್ಲಿ ಅಪಘಾತದಲ್ಲಿ ಸಾವಿನ ಅಪಾಯ $x ಪಟ್ಟು."
            Lang.TA -> "நீங்கள் ${s.kmh} வேகத்தில் இருக்கிறீர்கள். மீதமுள்ள $km கிலோமீட்டர் 50இல் சென்றால் ${s.secondsCost} வினாடிகள் மட்டுமே அதிகம். ${s.kmh}இல் விபத்தில் உயிரிழப்பு அபாயம் $x மடங்கு."
            Lang.TE -> "మీరు ${s.kmh} వేగంలో ఉన్నారు. మిగిలిన $km కిలోమీటర్లు 50లో వెళ్తే కేవలం ${s.secondsCost} సెకన్లు ఎక్కువ. ${s.kmh}లో ప్రమాదంలో ప్రాణాపాయం $x రెట్లు."
        }
    }
}
