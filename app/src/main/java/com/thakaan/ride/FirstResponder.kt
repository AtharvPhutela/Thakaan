package com.thakaan.ride

import com.thakaan.risk.Lang

/**
 * What a rider who stops for a hurt stranger needs on one screen. Three in four Indians hesitate to help a road crash victim,
 * and most of them for fear of the police and the courts (SaveLIFE Foundation survey), so the rights come with the steps.
 *
 * The rights are from Section 134A of the Motor Vehicles Act 1988 (inserted by the 2019 amendment, gazette text) and the Good
 * Samaritan rules, G.S.R. 594(E) of 29 September 2020 (as the Ministry's press release of 1 October 2020 states them).
 * The steps are plain first aid for a road crash; they are not medical advice and do not replace the operator on 112.
 * Non-English wording needs review by native speakers.
 */
object FirstResponder {
    const val EMERGENCY = "112"
    const val AMBULANCE = "108"

    /** Where the rights come from, shown under the card so police or hospital staff can look them up. */
    const val SOURCE = "Motor Vehicles Act 1988, Section 134A; Good Samaritan Rules, G.S.R. 594(E), 29 Sep 2020"

    fun steps(lang: Lang): List<String> = when (lang) {
        Lang.EN -> listOf(
            "Park so your bike shields them from traffic. Hazard lights on.",
            "Call 112. Say where you are and how many people are hurt.",
            "Do not take their helmet off.",
            "Press hard on any bleeding with a clean cloth.",
            "Move them only if fire or traffic is about to reach them.",
            "Give them nothing to eat or drink.",
        )
        Lang.HI -> listOf(
            "बाइक ऐसे खड़ी करें कि ट्रैफ़िक से उनकी आड़ बने। हैज़र्ड लाइट चालू करें।",
            "112 पर कॉल करें। बताएँ आप कहाँ हैं और कितने लोग घायल हैं।",
            "उनका हेलमेट न उतारें।",
            "खून बह रहा हो तो साफ़ कपड़े से ज़ोर से दबाएँ।",
            "उन्हें तभी हिलाएँ जब आग या ट्रैफ़िक उन तक पहुँचने वाला हो।",
            "उन्हें खाने या पीने को कुछ न दें।",
        )
        Lang.KN -> listOf(
            "ಟ್ರಾಫಿಕ್‌ನಿಂದ ಅವರಿಗೆ ಮರೆಯಾಗುವಂತೆ ಬೈಕ್ ನಿಲ್ಲಿಸಿ. ಹ್ಯಾಜರ್ಡ್ ಲೈಟ್ ಆನ್ ಮಾಡಿ.",
            "112ಕ್ಕೆ ಕರೆ ಮಾಡಿ. ನೀವು ಎಲ್ಲಿದ್ದೀರಿ, ಎಷ್ಟು ಜನ ಗಾಯಗೊಂಡಿದ್ದಾರೆ ಎಂದು ಹೇಳಿ.",
            "ಅವರ ಹೆಲ್ಮೆಟ್ ತೆಗೆಯಬೇಡಿ.",
            "ರಕ್ತಸ್ರಾವವಿದ್ದರೆ ಶುದ್ಧ ಬಟ್ಟೆಯಿಂದ ಗಟ್ಟಿಯಾಗಿ ಒತ್ತಿ.",
            "ಬೆಂಕಿ ಅಥವಾ ಟ್ರಾಫಿಕ್ ಅವರ ಬಳಿ ಬರುತ್ತಿದ್ದರೆ ಮಾತ್ರ ಅವರನ್ನು ಸರಿಸಿ.",
            "ತಿನ್ನಲು ಅಥವಾ ಕುಡಿಯಲು ಏನೂ ಕೊಡಬೇಡಿ.",
        )
        Lang.TA -> listOf(
            "போக்குவரத்திலிருந்து அவர்களை மறைக்கும்படி பைக்கை நிறுத்துங்கள். ஹசார்ட் விளக்கை இயக்குங்கள்.",
            "112ஐ அழையுங்கள். நீங்கள் எங்கே இருக்கிறீர்கள், எத்தனை பேர் காயமடைந்தனர் என்று சொல்லுங்கள்.",
            "அவர்களின் ஹெல்மெட்டை கழற்ற வேண்டாம்.",
            "இரத்தம் வழிந்தால் சுத்தமான துணியால் அழுத்திப் பிடியுங்கள்.",
            "தீ அல்லது வாகனம் அவர்களை நெருங்கினால் மட்டுமே நகர்த்துங்கள்.",
            "சாப்பிடவோ குடிக்கவோ எதுவும் கொடுக்க வேண்டாம்.",
        )
        Lang.TE -> listOf(
            "ట్రాఫిక్ నుంచి వారికి అడ్డుగా ఉండేలా బైక్ ఆపండి. హజార్డ్ లైట్లు వేయండి.",
            "112కి కాల్ చేయండి. మీరు ఎక్కడ ఉన్నారు, ఎంత మంది గాయపడ్డారు చెప్పండి.",
            "వారి హెల్మెట్ తీయకండి.",
            "రక్తం కారుతుంటే శుభ్రమైన గుడ్డతో గట్టిగా నొక్కండి.",
            "మంటలు లేదా వాహనాలు వారి దగ్గరకు వస్తుంటేనే వారిని కదిలించండి.",
            "తినడానికి లేదా తాగడానికి ఏమీ ఇవ్వకండి.",
        )
    }

    fun rightsTitle(lang: Lang): String = when (lang) {
        Lang.EN -> "Your rights as a Good Samaritan"
        Lang.HI -> "गुड समैरिटन के रूप में आपके अधिकार"
        Lang.KN -> "ಗುಡ್ ಸಮರಿಟನ್ ಆಗಿ ನಿಮ್ಮ ಹಕ್ಕುಗಳು"
        Lang.TA -> "நல்ல சமாரியராக உங்கள் உரிமைகள்"
        Lang.TE -> "గుడ్ సమారిటన్‌గా మీ హక్కులు"
    }

    fun rights(lang: Lang): List<String> = when (lang) {
        Lang.EN -> listOf(
            "You are not liable, civil or criminal, for the victim's injury or death caused by anything you did or failed to do while helping. (Section 134A)",
            "No police officer or anyone else can make you give your name, address or other personal details. You may give them if you choose.",
            "You are a witness only if you agree to be one.",
            "You must be treated with respect, whatever your religion, nationality, caste or sex.",
            "Every hospital, public or private, must display these rights.",
        )
        Lang.HI -> listOf(
            "मदद करते समय आपने जो किया या नहीं किया, उससे पीड़ित की चोट या मौत के लिए आप पर कोई दीवानी या आपराधिक कार्रवाई नहीं होगी। (धारा 134A)",
            "कोई पुलिस अधिकारी या कोई और आपको अपना नाम, पता या दूसरी निजी जानकारी देने पर मजबूर नहीं कर सकता। चाहें तो आप दे सकते हैं।",
            "आप गवाह तभी बनेंगे जब आप ख़ुद मानें।",
            "धर्म, राष्ट्रीयता, जाति या लिंग कुछ भी हो, आपसे सम्मान से पेश आना होगा।",
            "हर सरकारी और निजी अस्पताल को ये अधिकार लगाकर दिखाने होंगे।",
        )
        Lang.KN -> listOf(
            "ಸಹಾಯ ಮಾಡುವಾಗ ನೀವು ಮಾಡಿದ ಅಥವಾ ಮಾಡದ ಯಾವುದರಿಂದಲೂ ಸಂತ್ರಸ್ತರ ಗಾಯ ಅಥವಾ ಸಾವಿಗೆ ನಿಮ್ಮ ಮೇಲೆ ಸಿವಿಲ್ ಅಥವಾ ಕ್ರಿಮಿನಲ್ ಕ್ರಮ ಇಲ್ಲ. (ಸೆಕ್ಷನ್ 134A)",
            "ಯಾವ ಪೊಲೀಸ್ ಅಧಿಕಾರಿ ಅಥವಾ ಬೇರೆ ಯಾರೂ ನಿಮ್ಮ ಹೆಸರು, ವಿಳಾಸ ಅಥವಾ ವೈಯಕ್ತಿಕ ವಿವರ ಕೊಡಲು ಒತ್ತಾಯಿಸುವಂತಿಲ್ಲ. ಬೇಕಾದರೆ ನೀವು ಕೊಡಬಹುದು.",
            "ನೀವು ಒಪ್ಪಿದರೆ ಮಾತ್ರ ಸಾಕ್ಷಿಯಾಗುತ್ತೀರಿ.",
            "ಧರ್ಮ, ರಾಷ್ಟ್ರೀಯತೆ, ಜಾತಿ ಅಥವಾ ಲಿಂಗ ಏನೇ ಇರಲಿ, ನಿಮ್ಮನ್ನು ಗೌರವದಿಂದ ನಡೆಸಿಕೊಳ್ಳಬೇಕು.",
            "ಪ್ರತಿ ಸರ್ಕಾರಿ ಮತ್ತು ಖಾಸಗಿ ಆಸ್ಪತ್ರೆ ಈ ಹಕ್ಕುಗಳನ್ನು ಪ್ರದರ್ಶಿಸಬೇಕು.",
        )
        Lang.TA -> listOf(
            "உதவும்போது நீங்கள் செய்ததாலோ செய்யாததாலோ பாதிக்கப்பட்டவரின் காயம் அல்லது மரணத்துக்கு உங்கள் மீது சிவில் அல்லது குற்ற நடவடிக்கை இல்லை. (பிரிவு 134A)",
            "எந்த காவல் அதிகாரியும் வேறு யாரும் உங்கள் பெயர், முகவரி அல்லது தனிப்பட்ட விவரங்களைத் தர வற்புறுத்த முடியாது. விரும்பினால் நீங்கள் தரலாம்.",
            "நீங்கள் ஒப்புக்கொண்டால் மட்டுமே சாட்சி.",
            "மதம், தேசியம், சாதி அல்லது பாலினம் எதுவானாலும் உங்களை மரியாதையுடன் நடத்த வேண்டும்.",
            "ஒவ்வொரு அரசு மற்றும் தனியார் மருத்துவமனையும் இந்த உரிமைகளைக் காட்சிப்படுத்த வேண்டும்.",
        )
        Lang.TE -> listOf(
            "సహాయం చేసేటప్పుడు మీరు చేసినదానివల్ల లేదా చేయనిదానివల్ల బాధితుడి గాయం లేదా మరణానికి మీపై సివిల్ లేదా క్రిమినల్ చర్య ఉండదు. (సెక్షన్ 134A)",
            "ఏ పోలీసు అధికారి గానీ మరెవరైనా గానీ మీ పేరు, చిరునామా లేదా వ్యక్తిగత వివరాలు ఇవ్వమని బలవంతం చేయలేరు. మీకు ఇష్టమైతే ఇవ్వవచ్చు.",
            "మీరు ఒప్పుకుంటేనే సాక్షి అవుతారు.",
            "మతం, జాతీయత, కులం లేదా లింగం ఏదైనా మిమ్మల్ని గౌరవంగా చూడాలి.",
            "ప్రతి ప్రభుత్వ, ప్రైవేట్ ఆసుపత్రి ఈ హక్కులను ప్రదర్శించాలి.",
        )
    }

    /** "12.97123, 77.60123": what to read to the 112 operator when there is no street name to hand. */
    fun place(lat: Double, lon: Double): String = "%.5f, %.5f".format(java.util.Locale.ROOT, lat, lon)

    /** "about 600 m away" for a hurt report heard over the mesh, rounded to 100 m; null distance means no position here. */
    fun distance(m: Double?): String = when {
        m == null -> "nearby"
        m < 100 -> "less than 100 m away"
        m < 1000 -> "about ${(Math.round(m / 100) * 100)} m away"
        else -> "about %.1f km away".format(java.util.Locale.ROOT, m / 1000)
    }
}
