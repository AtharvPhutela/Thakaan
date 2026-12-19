package com.thakaan.ride

import com.thakaan.exposure.Sun
import com.thakaan.risk.Lang
import kotlin.math.acos
import kotlin.math.cos

/** Where the low sun is relative to the way the rider is going. */
enum class GlareSide { AHEAD, BEHIND }

/**
 * Low-sun glare. With the sun within [GLARE_DEG] of the line of travel and above the horizon:
 * - [GlareSide.AHEAD]: the rider rides into the sun, and so do the drivers behind them;
 * - [GlareSide.BEHIND]: oncoming drivers face the sun and may not see the rider, above all when they turn across.
 *
 * The 25 degree limit is the angle at which a 60-year-old driver is dazzled (19 degrees at 40), from Jurado-Piña and Pardillo
 * Mayora, as cited by Ma et al., BMJ Open 2019 (e028350), whose study of 100,411 pedestrian crashes in Taiwan found glare-related
 * crashes more likely to be fatal. The angle between the sun and a horizontal line of sight is acos(cos(elevation) cos(azimuth
 * difference)), so a sun higher than 25 degrees can never glare.
 */
object SunGlare {
    const val GLARE_DEG = 25.0

    fun angleDeg(sun: Sun, headingDeg: Double): Double {
        val el = Math.toRadians(sun.elevationDeg)
        val daz = Math.toRadians(sun.azimuthDeg - headingDeg)
        return Math.toDegrees(acos((cos(el) * cos(daz)).coerceIn(-1.0, 1.0)))
    }

    fun side(sun: Sun, headingDeg: Double): GlareSide? {
        if (sun.elevationDeg <= 0.0) return null
        return when {
            angleDeg(sun, headingDeg) <= GLARE_DEG -> GlareSide.AHEAD
            angleDeg(sun, headingDeg + 180.0) <= GLARE_DEG -> GlareSide.BEHIND
            else -> null
        }
    }
}

/**
 * Says a glare warning once when it starts while the rider is moving, then not again for [QUIET_SEC] (a road that bends in and out
 * of the sun must not nag). Stopped riders hear nothing; with no speed reading there is no heading, so nothing is said either.
 */
class GlareWarner {
    private var lastSaid: Double? = null
    private var lastSide: GlareSide? = null

    fun onTick(tSec: Double, speedMs: Double?, sun: Sun?, headingDeg: Double?): GlareSide? {
        if (sun == null || headingDeg == null || speedMs == null || speedMs < RideGuard.MOVING_MS) return null
        val side = SunGlare.side(sun, headingDeg)
        val prev = lastSide
        lastSide = side
        if (side == null || side == prev) return null
        val last = lastSaid
        if (last != null && tSec - last < QUIET_SEC) return null
        lastSaid = tSec
        return side
    }

    companion object { const val QUIET_SEC = 600.0 }
}

/** The glare lines. Each states its time cost, as every alert must. Non-English wording needs a native speaker's review. */
object GlareLines {
    private val ahead = mapOf(
        Lang.EN to "Sun in your eyes. Slow down and keep a bigger gap. Drivers behind you are blinded too. It costs less than a minute.",
        Lang.HI to "धूप सीधे आँखों में है। धीरे चलें और आगे वाली गाड़ी से दूरी बढ़ाएँ। पीछे वाले ड्राइवर भी चौंधिया रहे हैं। इसमें एक मिनट से कम लगेगा।",
        Lang.KN to "ಬಿಸಿಲು ನೇರವಾಗಿ ಕಣ್ಣಿಗೆ ಬೀಳುತ್ತಿದೆ. ನಿಧಾನವಾಗಿ ಹೋಗಿ, ಹೆಚ್ಚು ಅಂತರ ಇಡಿ. ಹಿಂದಿನ ಚಾಲಕರಿಗೂ ಕಣ್ಣು ಕುಕ್ಕುತ್ತಿದೆ. ಇದಕ್ಕೆ ಒಂದು ನಿಮಿಷಕ್ಕಿಂತ ಕಡಿಮೆ ಬೇಕು.",
        Lang.TA to "வெயில் நேராக கண்ணில் படுகிறது. மெதுவாகச் சென்று அதிக இடைவெளி விடுங்கள். பின்னால் வரும் ஓட்டுநர்களுக்கும் கண் கூசுகிறது. இதற்கு ஒரு நிமிடத்திற்கும் குறைவாக ஆகும்.",
        Lang.TE to "ఎండ నేరుగా కళ్లలో పడుతోంది. నెమ్మదిగా వెళ్లి ఎక్కువ దూరం ఉంచండి. వెనుక ఉన్న డ్రైవర్లకూ కళ్లు మిరుమిట్లు గొలుపుతున్నాయి. దీనికి ఒక నిమిషం కంటే తక్కువ పడుతుంది.",
    )
    private val behind = mapOf(
        Lang.EN to "Low sun behind you. Oncoming drivers may not see you, so take turns slowly. It costs less than a minute.",
        Lang.HI to "धूप पीछे से है। सामने से आने वाले ड्राइवर शायद आपको न देख पाएँ, मोड़ पर धीरे चलें। इसमें एक मिनट से कम लगेगा।",
        Lang.KN to "ಬಿಸಿಲು ಹಿಂದಿನಿಂದ ಇದೆ. ಎದುರಿನಿಂದ ಬರುವ ಚಾಲಕರಿಗೆ ನೀವು ಕಾಣದಿರಬಹುದು, ತಿರುವುಗಳಲ್ಲಿ ನಿಧಾನವಾಗಿ ಹೋಗಿ. ಇದಕ್ಕೆ ಒಂದು ನಿಮಿಷಕ್ಕಿಂತ ಕಡಿಮೆ ಬೇಕು.",
        Lang.TA to "வெயில் பின்னால் இருக்கிறது. எதிரே வரும் ஓட்டுநர்கள் உங்களைப் பார்க்காமல் போகலாம், திருப்பங்களில் மெதுவாகச் செல்லுங்கள். இதற்கு ஒரு நிமிடத்திற்கும் குறைவாக ஆகும்.",
        Lang.TE to "ఎండ వెనుక నుంచి ఉంది. ఎదురుగా వచ్చే డ్రైవర్లు మిమ్మల్ని చూడకపోవచ్చు, మలుపుల వద్ద నెమ్మదిగా వెళ్లండి. దీనికి ఒక నిమిషం కంటే తక్కువ పడుతుంది.",
    )

    fun line(side: GlareSide, lang: Lang): String = (if (side == GlareSide.AHEAD) ahead else behind).getValue(lang)
}
