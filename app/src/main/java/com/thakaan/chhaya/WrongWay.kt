package com.thakaan.chhaya

import com.thakaan.risk.Lang
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Riding against a one-way street. People crossing a one-way street look only the way traffic is meant to come from: road users
 * scan where the usual danger is and miss the rarer one (Summala et al., Accident Analysis & Prevention 28(2), 1996, on drivers
 * missing cyclists from the unexpected side). Driving on the wrong side was the deadliest traffic violation in India after
 * speeding: 5.4% of road deaths in 2022 (MoRTH, Road Accidents in India 2022), and food delivery riders' wrong-way riding goes
 * with red-light running in field studies.
 *
 * The rider is matched to the nearest road within [MATCH_M]; on a one-way road, a heading within [WRONG_DEG] of the forbidden
 * direction for [WARN_AFTER_M] of riding is a wrong-way stretch. It is said once per stretch, at most every [QUIET_SEC]. A missing
 * one-way tag in OpenStreetMap means silence, never a false warning; so does a missing GPS fix or heading.
 */
class WrongWayDetector(private val g: RoadGraph) {
    /** Stretches ridden the wrong way this ride, and their length. */
    var stretches = 0
        private set
    var wrongM = 0.0
        private set

    private var stretchM = 0.0
    private var lastWrongT: Double? = null
    private var lastSaid: Double? = null
    private var saidThisStretch = false
    private var lastT: Double? = null

    /** Returns true at the moment a wrong-way stretch should be announced. */
    fun onTick(tSec: Double, lat: Double, lon: Double, headingDeg: Double?, speedMs: Double?): Boolean {
        val dt = lastT?.let { (tSec - it).coerceIn(0.0, 5.0) } ?: 0.0
        lastT = tSec
        val wrong = headingDeg != null && speedMs != null && speedMs >= MOVING_MS && isWrongWay(lat, lon, headingDeg)
        if (!wrong) {
            val lw = lastWrongT
            if (lw != null && tSec - lw > END_SEC) { stretchM = 0.0; saidThisStretch = false; lastWrongT = null }
            return false
        }
        lastWrongT = tSec
        val step = speedMs!! * dt
        stretchM += step; wrongM += step
        if (saidThisStretch || stretchM < WARN_AFTER_M) return false
        saidThisStretch = true; stretches++
        val last = lastSaid
        if (last != null && tSec - last < QUIET_SEC) return false
        lastSaid = tSec
        return true
    }

    /**
     * Wrong only when a one-way road within [MATCH_M] forbids this heading and no road within [MATCH_M] allows it: a divided road
     * is drawn as two one-way lines a few metres apart, and the rider on the correct side must never be told off.
     */
    fun isWrongWay(lat: Double, lon: Double, headingDeg: Double): Boolean {
        val hits = g.edgeHitsWithin(lat, lon, MATCH_M)
        var forbidden = false
        for (h in hits) {
            val ow = g.edgeOneway[h.edge]
            val along = angleBetween(headingDeg, h.bearingUv)
            when {
                ow == 0 -> if (along <= 90.0 - WRONG_DEG || along >= 90.0 + WRONG_DEG) return false
                ow > 0 -> if (along < 90.0) return false else if (along >= 180.0 - WRONG_DEG) forbidden = true
                else -> if (along > 90.0) return false else if (along <= WRONG_DEG) forbidden = true
            }
        }
        return forbidden
    }

    companion object {
        const val MATCH_M = 15.0
        const val WRONG_DEG = 45.0
        const val WARN_AFTER_M = 40.0
        const val END_SEC = 15.0
        const val QUIET_SEC = 120.0
        const val MOVING_MS = 2.0

        fun angleBetween(a: Double, b: Double): Double { val d = abs(((a - b) % 360.0 + 360.0) % 360.0); return if (d > 180.0) 360.0 - d else d }
    }
}

/**
 * The honest price of riding legally: the fastest legal time to the drop point minus the fastest time if one-way rules did not
 * exist, both at the graph's road speeds. It is computed only when a warning is about to be said.
 */
class LegalWay(private val g: RoadGraph) {
    private val undirected: Array<IntArray> by lazy {
        val lists = Array(g.nodeCount) { ArrayList<Int>() }
        for (e in 0 until g.edgeCount) { lists[g.edgeU[e]] += e; lists[g.edgeV[e]] += e }
        Array(g.nodeCount) { lists[it].toIntArray() }
    }

    private fun sec(e: Int) = g.edgeLenM[e] / (g.edgeSpeedKmh[e] / 3.6)

    private fun dijkstra(src: Int, dst: Int, legal: Boolean): Double? {
        val dist = DoubleArray(g.nodeCount) { Double.MAX_VALUE }
        val pq = PriorityQueue<Pair<Double, Int>>(compareBy { it.first })
        dist[src] = 0.0; pq.add(0.0 to src)
        while (pq.isNotEmpty()) {
            val (d, n) = pq.poll()
            if (d > dist[n]) continue
            if (n == dst) return d
            if (legal) g.forOut(n) { a ->
                val m = g.arcTo[a]; val nd = d + sec(g.arcEdge[a])
                if (nd < dist[m]) { dist[m] = nd; pq.add(nd to m) }
            } else for (e in undirected[n]) {
                val m = if (g.edgeU[e] == n) g.edgeV[e] else g.edgeU[e]; val nd = d + sec(e)
                if (nd < dist[m]) { dist[m] = nd; pq.add(nd to m) }
            }
        }
        return null
    }

    /** Extra seconds the legal way takes from here to [to]; null if either way cannot be found. */
    fun extraSec(from: Pair<Double, Double>, to: Pair<Double, Double>): Int? {
        val s = g.nearestNode(from.first, from.second); val t = g.nearestNode(to.first, to.second)
        val legal = dijkstra(s, t, true) ?: return null
        val free = dijkstra(s, t, false) ?: return null
        return (legal - free).coerceAtLeast(0.0).roundToInt()
    }
}

/** The wrong-way lines, with the legal way's time cost. Non-English wording needs a native speaker's review. */
object WrongWayLines {
    fun line(extraSec: Int?, lang: Lang): String {
        val cost = extraSec ?: -1
        return when (lang) {
            Lang.EN -> "Wrong way on a one-way street. People crossing are looking the other way. " +
                if (cost < 0) "Turn back when it is safe." else if (cost < 5) "The legal way costs no extra time." else "The legal way is about $cost seconds longer."
            Lang.HI -> "आप वन-वे में उल्टी दिशा में हैं। सड़क पार करने वाले दूसरी तरफ़ देख रहे हैं। " +
                if (cost < 0) "सुरक्षित होने पर वापस मुड़ें।" else if (cost < 5) "सही रास्ते में कोई ज़्यादा समय नहीं लगेगा।" else "सही रास्ता सिर्फ़ $cost सेकंड लंबा है।"
            Lang.KN -> "ನೀವು ಏಕಮುಖ ರಸ್ತೆಯಲ್ಲಿ ವಿರುದ್ಧ ದಿಕ್ಕಿನಲ್ಲಿದ್ದೀರಿ. ರಸ್ತೆ ದಾಟುವವರು ಬೇರೆ ಕಡೆ ನೋಡುತ್ತಿದ್ದಾರೆ. " +
                if (cost < 0) "ಸುರಕ್ಷಿತವಾದಾಗ ಹಿಂತಿರುಗಿ." else if (cost < 5) "ಸರಿಯಾದ ದಾರಿಗೆ ಹೆಚ್ಚು ಸಮಯ ಬೇಡ." else "ಸರಿಯಾದ ದಾರಿ ಕೇವಲ $cost ಸೆಕೆಂಡ್ ಹೆಚ್ಚು."
            Lang.TA -> "நீங்கள் ஒருவழிச் சாலையில் எதிர்த்திசையில் செல்கிறீர்கள். சாலையைக் கடப்பவர்கள் வேறு பக்கம் பார்க்கிறார்கள். " +
                if (cost < 0) "பாதுகாப்பானபோது திரும்புங்கள்." else if (cost < 5) "சரியான வழிக்கு கூடுதல் நேரம் இல்லை." else "சரியான வழி $cost வினாடிகள் மட்டுமே அதிகம்."
            Lang.TE -> "మీరు వన్-వే రోడ్డులో వ్యతిరేక దిశలో ఉన్నారు. రోడ్డు దాటేవారు వేరే వైపు చూస్తున్నారు. " +
                if (cost < 0) "సురక్షితంగా ఉన్నప్పుడు వెనక్కి తిరగండి." else if (cost < 5) "సరైన దారికి అదనపు సమయం పట్టదు." else "సరైన దారి కేవలం $cost సెకన్లు ఎక్కువ."
        }
    }
}
