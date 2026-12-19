package com.thakaan.ride

import com.thakaan.exposure.Sun
import com.thakaan.risk.Lang

/** How much daylight there is, from the sun's elevation: civil twilight is the sun between 0 and 6 degrees below the horizon. */
enum class Light { DAY, LOW, DARK }

/**
 * Be seen. In the Auckland case-control study of 463 crashed and 1,233 control motorcycle riders (Wells et al., BMJ 2004;
 * 328:857), riders wearing any reflective or fluorescent clothing had a 37% lower risk of a crash injury (adjusted odds ratio
 * 0.63), and riders with a white helmet a 24% lower risk than those with a black one. It is a case-control study: an association,
 * not a measured effect of a vest on one rider.
 *
 * Other drivers fail to see riders most when the light goes, so the app speaks once when a ride starts in low light or darkness,
 * and once more if the light drops during the ride. It never repeats while the light stays the same.
 */
object BeSeen {
    /** The sun 6 degrees above the horizon: the low light of early morning and evening. */
    const val LOW_SUN_DEG = 6.0
    /** The end of civil twilight. */
    const val DARK_DEG = -6.0

    fun light(sun: Sun): Light = when {
        sun.elevationDeg > LOW_SUN_DEG -> Light.DAY
        sun.elevationDeg > DARK_DEG -> Light.LOW
        else -> Light.DARK
    }
}

class BeSeenAdvisor {
    private var said: Light? = null

    /** Returns the light level to speak about, or null. Only while moving, and only when it is darker than anything said so far. */
    fun onTick(speedMs: Double?, sun: Sun?): Light? {
        if (sun == null || speedMs == null || speedMs < RideGuard.MOVING_MS) return null
        val now = BeSeen.light(sun)
        if (now == Light.DAY) return null
        val prev = said
        if (prev != null && now.ordinal <= prev.ordinal) return null
        said = now
        return now
    }
}

/** The be-seen lines. Each states its time cost. Non-English wording needs a native speaker's review. */
object BeSeenLines {
    private val low = mapOf(
        Lang.EN to "The light is fading. Switch your headlight on and wear something reflective. Riders in reflective or fluorescent clothing had about a third fewer crash injuries. It takes a few seconds.",
        Lang.HI to "रोशनी कम हो रही है। हेडलाइट चालू करें और कुछ चमकने वाला पहनें। चमकीले या रिफ्लेक्टिव कपड़े पहनने वाले सवारों को लगभग एक तिहाई कम चोटें लगीं। इसमें कुछ सेकंड लगेंगे।",
        Lang.KN to "ಬೆಳಕು ಕಡಿಮೆಯಾಗುತ್ತಿದೆ. ಹೆಡ್‌ಲೈಟ್ ಹಾಕಿ, ಹೊಳೆಯುವ ಬಟ್ಟೆ ಧರಿಸಿ. ಪ್ರತಿಫಲಿಸುವ ಬಟ್ಟೆ ಧರಿಸಿದ ಸವಾರರಿಗೆ ಸುಮಾರು ಮೂರನೇ ಒಂದು ಭಾಗ ಕಡಿಮೆ ಗಾಯಗಳಾದವು. ಇದಕ್ಕೆ ಕೆಲವು ಸೆಕೆಂಡ್ ಸಾಕು.",
        Lang.TA to "வெளிச்சம் குறைகிறது. ஹெட்லைட்டை போடுங்கள், ஒளிரும் உடை அணியுங்கள். ஒளிரும் உடை அணிந்த ஓட்டுநர்களுக்கு சுமார் மூன்றில் ஒரு பங்கு குறைவான காயங்கள். இதற்கு சில வினாடிகள் போதும்.",
        Lang.TE to "వెలుతురు తగ్గుతోంది. హెడ్‌లైట్ వేసి, మెరిసే దుస్తులు వేసుకోండి. మెరిసే దుస్తులు వేసుకున్న రైడర్లకు సుమారు మూడో వంతు తక్కువ గాయాలయ్యాయి. దీనికి కొన్ని సెకన్లు చాలు.",
    )
    private val dark = mapOf(
        Lang.EN to "It is dark now. Headlight on, and wear something reflective so drivers see you. It takes a few seconds.",
        Lang.HI to "अब अँधेरा है। हेडलाइट चालू करें और कुछ चमकने वाला पहनें ताकि ड्राइवर आपको देख सकें। इसमें कुछ सेकंड लगेंगे।",
        Lang.KN to "ಈಗ ಕತ್ತಲಾಗಿದೆ. ಹೆಡ್‌ಲೈಟ್ ಹಾಕಿ, ಚಾಲಕರಿಗೆ ಕಾಣುವಂತೆ ಹೊಳೆಯುವ ಬಟ್ಟೆ ಧರಿಸಿ. ಇದಕ್ಕೆ ಕೆಲವು ಸೆಕೆಂಡ್ ಸಾಕು.",
        Lang.TA to "இப்போது இருட்டாகிவிட்டது. ஹெட்லைட்டை போடுங்கள், ஓட்டுநர்கள் பார்க்கும்படி ஒளிரும் உடை அணியுங்கள். இதற்கு சில வினாடிகள் போதும்.",
        Lang.TE to "ఇప్పుడు చీకటిగా ఉంది. హెడ్‌లైట్ వేసి, డ్రైవర్లకు కనిపించేలా మెరిసే దుస్తులు వేసుకోండి. దీనికి కొన్ని సెకన్లు చాలు.",
    )

    fun line(light: Light, lang: Lang): String = (if (light == Light.DARK) dark else low).getValue(lang)

    /** The card on the pickup page. */
    const val CARD = "Be seen. In a study of Auckland motorcycle riders (BMJ 2004), those in reflective or fluorescent clothing had 37% fewer crash injuries, and those in a white helmet 24% fewer."
}
