package com.thakaan.chhaya

import com.thakaan.ride.SpeedCost
import com.thakaan.risk.Lang
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Where people on foot mix with traffic. Order is priority: a school zone outranks a crossing inside it. */
enum class ZoneKind { SCHOOL, MARKET, CROSSING, BUS_STOP }

class Zone(val kind: ZoneKind, val lat: Double, val lon: Double, val radiusM: Double, val name: String)

/**
 * Pedestrian zones from tools/chhaya/build_zones.py (data (c) OpenStreetMap contributors, ODbL): schools, marked crossings, bus
 * stops, markets and pedestrian streets, each a circle. WHO asks for 30 km/h wherever people walking mix with traffic
 * (Streets for Life, 2021); London's 20 mph zones cut road casualties by 41.9%, most of all for young children (Grundy et al.,
 * BMJ 2009). School zones count only on school days at school-run times.
 */
class PedZones(json: String) {
    val zones: List<Zone>
    private val grid = HashMap<Long, MutableList<Zone>>()

    init {
        val a = JSONObject(json).getJSONArray("zones")
        zones = (0 until a.length()).mapNotNull { i ->
            val o = a.getJSONObject(i)
            val k = when (o.getString("t")) { "school" -> ZoneKind.SCHOOL; "market" -> ZoneKind.MARKET; "crossing" -> ZoneKind.CROSSING; "bus_stop" -> ZoneKind.BUS_STOP; else -> null }
                ?: return@mapNotNull null
            Zone(k, o.getDouble("lat"), o.getDouble("lon"), o.getDouble("r"), o.optString("name", ""))
        }
        for (z in zones) {
            val span = (z.radiusM / 111_320.0 / CELL).toInt() + 1
            val cy = cell(z.lat); val cx = cell(z.lon)
            for (dy in -span..span) for (dx in -span..span) grid.getOrPut(key(cy + dy, cx + dx)) { ArrayList() } += z
        }
    }

    /** The highest-priority zone the point is inside, or null. [minuteOfDay] and [dayOfWeek] (Calendar.SUNDAY = 1) gate school zones. */
    fun at(lat: Double, lon: Double, minuteOfDay: Int, dayOfWeek: Int): Zone? {
        val k = cos(Math.toRadians(lat))
        val school = schoolRun(minuteOfDay, dayOfWeek)
        var best: Zone? = null
        for (z in grid[key(cell(lat), cell(lon))] ?: return null) {
            if (z.kind == ZoneKind.SCHOOL && !school) continue
            val dy = (z.lat - lat) * 111_320.0; val dx = (z.lon - lon) * 111_320.0 * k
            if (sqrt(dx * dx + dy * dy) > z.radiusM) continue
            if (best == null || z.kind.ordinal < best.kind.ordinal) best = z
        }
        return best
    }

    private fun cell(d: Double) = Math.floor(d / CELL).toLong()
    private fun key(y: Long, x: Long) = y * 1_000_000L + x

    companion object {
        private const val CELL = 0.002

        /** School days are Monday to Saturday; the runs are 07:00 to 09:30 and 12:00 to 16:30, covering morning and afternoon shifts. */
        fun schoolRun(minuteOfDay: Int, dayOfWeek: Int): Boolean =
            dayOfWeek != Calendar.SUNDAY && (minuteOfDay in 7 * 60..9 * 60 + 30 || minuteOfDay in 12 * 60..16 * 60 + 30)
    }
}

class PedSay(val kind: ZoneKind, val kmh: Int, val secondsCost: Int, val riskRatio: Double)

/**
 * Inside a pedestrian zone the speed coach's reference drops from 50 to [REF_KMH]. Above [TRIGGER_KMH] for [HOLD_SEC] it speaks
 * once for that pass through the zone, with what slowing to 30 costs over the rest of the zone and how much likelier a crash at
 * this speed is to kill, by the same Power Model as [SpeedCost]. At most every [QUIET_SEC]. No speed reading, no zone, no words.
 */
class PedZoneCoach {
    private var fastSince: Double? = null
    private var saidThisPass = false
    private var lastInZone: Double? = null
    private var lastSaid: Double? = null

    /** Passes through a zone above the trigger speed this ride. */
    var fastPasses = 0
        private set

    fun onTick(tSec: Double, speedMs: Double?, zone: Zone?, aheadInZoneM: Double): PedSay? {
        if (zone == null) {
            val l = lastInZone
            if (l != null && tSec - l > PASS_GAP_SEC) { saidThisPass = false; lastInZone = null }
            fastSince = null
            return null
        }
        lastInZone = tSec
        if (speedMs == null) { fastSince = null; return null }
        val kmh = speedMs * 3.6
        if (kmh <= TRIGGER_KMH) { fastSince = null; return null }
        val since = fastSince ?: tSec.also { fastSince = it }
        if (tSec - since < HOLD_SEC || saidThisPass) return null
        saidThisPass = true; fastPasses++
        val last = lastSaid
        if (last != null && tSec - last < QUIET_SEC) return null
        lastSaid = tSec
        val cost = SpeedCost.secondsSaved(aheadInZoneM.coerceAtLeast(MIN_AHEAD_M), kmh, REF_KMH)
        return PedSay(zone.kind, kmh.roundToInt(), cost.roundToInt().coerceAtLeast(1), (kmh / REF_KMH).pow(SpeedCost.FATAL_EXPONENT))
    }

    companion object {
        const val REF_KMH = 30.0
        const val TRIGGER_KMH = 35.0
        const val HOLD_SEC = 3.0
        const val PASS_GAP_SEC = 20.0
        const val QUIET_SEC = 60.0
        const val MIN_AHEAD_M = 50.0
        const val MAX_AHEAD_M = 500.0

        /** Metres of [nav] ahead of [progressM] that stay inside some zone, walked in 10 m steps up to [MAX_AHEAD_M]. */
        fun aheadInZone(nav: NavRoute, progressM: Double, zones: PedZones, minuteOfDay: Int, dayOfWeek: Int): Double {
            var m = 0.0
            while (m < MAX_AHEAD_M && progressM + m < nav.totalM) {
                val (la, lo) = nav.pointAt(progressM + m)
                if (zones.at(la, lo, minuteOfDay, dayOfWeek) == null) break
                m += 10.0
            }
            return m
        }
    }
}

/** The pedestrian-zone lines. Each names the place, the time cost of slowing to 30 and the risk. Non-English wording needs review. */
object PedLines {
    fun line(s: PedSay, lang: Lang): String {
        val x = "%.0f".format(java.util.Locale.ROOT, s.riskRatio)
        val where = when (lang) {
            Lang.EN -> when (s.kind) { ZoneKind.SCHOOL -> "School zone, children crossing."; ZoneKind.MARKET -> "Market street, people on foot."; ZoneKind.CROSSING -> "Pedestrian crossing."; ZoneKind.BUS_STOP -> "Bus stop, people step out from behind the bus." }
            Lang.HI -> when (s.kind) { ZoneKind.SCHOOL -> "स्कूल ज़ोन, बच्चे सड़क पार करते हैं।"; ZoneKind.MARKET -> "बाज़ार की सड़क, लोग पैदल हैं।"; ZoneKind.CROSSING -> "पैदल क्रॉसिंग।"; ZoneKind.BUS_STOP -> "बस स्टॉप, लोग बस के पीछे से निकलते हैं।" }
            Lang.KN -> when (s.kind) { ZoneKind.SCHOOL -> "ಶಾಲಾ ವಲಯ, ಮಕ್ಕಳು ರಸ್ತೆ ದಾಟುತ್ತಾರೆ."; ZoneKind.MARKET -> "ಮಾರುಕಟ್ಟೆ ರಸ್ತೆ, ಜನ ನಡೆಯುತ್ತಿದ್ದಾರೆ."; ZoneKind.CROSSING -> "ಪಾದಚಾರಿ ದಾಟುವ ಸ್ಥಳ."; ZoneKind.BUS_STOP -> "ಬಸ್ ನಿಲ್ದಾಣ, ಜನ ಬಸ್ಸಿನ ಹಿಂದಿನಿಂದ ಬರುತ್ತಾರೆ." }
            Lang.TA -> when (s.kind) { ZoneKind.SCHOOL -> "பள்ளி மண்டலம், குழந்தைகள் சாலையைக் கடக்கிறார்கள்."; ZoneKind.MARKET -> "சந்தைத் தெரு, மக்கள் நடக்கிறார்கள்."; ZoneKind.CROSSING -> "பாதசாரி கடக்கும் இடம்."; ZoneKind.BUS_STOP -> "பேருந்து நிறுத்தம், மக்கள் பேருந்தின் பின்னால் இருந்து வருவார்கள்." }
            Lang.TE -> when (s.kind) { ZoneKind.SCHOOL -> "స్కూల్ జోన్, పిల్లలు రోడ్డు దాటుతారు."; ZoneKind.MARKET -> "మార్కెట్ వీధి, ప్రజలు నడుస్తున్నారు."; ZoneKind.CROSSING -> "పాదచారుల క్రాసింగ్."; ZoneKind.BUS_STOP -> "బస్ స్టాప్, ప్రజలు బస్సు వెనుక నుంచి వస్తారు." }
        }
        val rest = when (lang) {
            Lang.EN -> "Slow to 30. It costs only ${s.secondsCost} seconds. A crash at ${s.kmh} is $x times as likely to kill as at 30."
            Lang.HI -> "30 पर धीमे चलें। इसमें सिर्फ़ ${s.secondsCost} सेकंड लगेंगे। ${s.kmh} पर टक्कर में जान जाने का ख़तरा 30 के मुक़ाबले $x गुना है।"
            Lang.KN -> "30ಕ್ಕೆ ನಿಧಾನಿಸಿ. ಕೇವಲ ${s.secondsCost} ಸೆಕೆಂಡ್ ಹೆಚ್ಚು. ${s.kmh}ರಲ್ಲಿ ಅಪಘಾತದಲ್ಲಿ ಸಾವಿನ ಅಪಾಯ 30ಕ್ಕಿಂತ $x ಪಟ್ಟು."
            Lang.TA -> "30க்கு மெதுவாகுங்கள். ${s.secondsCost} வினாடிகள் மட்டுமே அதிகம். ${s.kmh}இல் விபத்தில் உயிரிழப்பு அபாயம் 30ஐ விட $x மடங்கு."
            Lang.TE -> "30కి నెమ్మదించండి. కేవలం ${s.secondsCost} సెకన్లు ఎక్కువ. ${s.kmh}లో ప్రమాదంలో ప్రాణాపాయం 30 కంటే $x రెట్లు."
        }
        return "$where $rest"
    }

    /** The short label for the banner on the riding screen. */
    fun label(kind: ZoneKind): String = when (kind) {
        ZoneKind.SCHOOL -> "School zone: 30"; ZoneKind.MARKET -> "Market street: 30"; ZoneKind.CROSSING -> "Crossing: 30"; ZoneKind.BUS_STOP -> "Bus stop: 30"
    }
}
