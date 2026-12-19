package com.thakaan.settings

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Who might see something about the worker. */
enum class Audience { SUPERVISOR, CREW }

/** What they might see. Raw physiology is never on this list: it never leaves the phone at all (invariant 7). */
enum class Shared { LEVEL, REASONS, LOCATION }

/** One rule the worker set: [audience] may not see [item]. Rules only ever take sharing away. */
data class SharingRule(val audience: Audience, val item: Shared) {
    fun describe(): String = "${item.name.lowercase().replaceFirstChar { it.uppercase() }} hidden from ${audience.name.lowercase()}"
}

/** A rule heard in the worker's words, waiting for a "haan" before it applies. */
class ProposedRule(val rule: SharingRule, val allow: Boolean, val confirmText: String)

/** One decision, for the worker's own log ("what was shared, what was held back"). */
class SharingDecision(val tMillis: Long, val audience: Audience, val item: Shared, val allowed: Boolean, val why: String)

/**
 * The worker's own sharing rules, set in their words ("supervisor ko location mat dikhao", "don't share my level with the
 * crew") and checked on the phone before anything is sent to the console or the crew mesh.
 *
 * One exception, told to the worker when a rule is set: during a collapse alarm, the level and location go to whoever is
 * being asked to come, because a hidden location cannot be found. Reasons stay hidden even then.
 */
class SharingRules(initial: Set<SharingRule> = emptySet()) {
    private val denied = initial.toMutableSet()
    private val log = ArrayDeque<SharingDecision>()

    val rules: Set<SharingRule> get() = denied.toSet()
    val decisions: List<SharingDecision> get() = log.toList()

    fun allows(audience: Audience, item: Shared, alarm: Boolean = false, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val rule = SharingRule(audience, item)
        val (ok, why) = when {
            rule !in denied -> true to "no rule"
            alarm && item != Shared.REASONS -> true to "collapse alarm: needed to reach you"
            else -> false to "your rule"
        }
        log.addLast(SharingDecision(nowMillis, audience, item, ok, why)); while (log.size > 200) log.removeFirst()
        return ok
    }

    fun apply(p: ProposedRule) { if (p.allow) denied -= p.rule else denied += p.rule }

    fun clear() = denied.clear()

    companion object {
        private val supervisorWords = listOf("supervisor", "boss", "manager", "malik", "saheb", "sahab", "office", "console")
        private val crewWords = listOf("crew", "buddy", "buddies", "team", "dost", "saathi", "sathi", "friends")
        private val locationWords = listOf("location", "where i am", "kahan", "kahaan", "jagah", "position", "map")
        private val reasonWords = listOf("reason", "why", "kyun", "kyon", "wajah", "details")
        private val levelWords = listOf("level", "status", "haal", "halat", "strain")
        private val denyWords = listOf("don't", "dont", "do not", "stop", "hide", "never", "mat ", "nahi", "nahin", "band karo", "mat dikhao", "mat bhejo")
        private val allowWords = listOf("share again", "start sharing", "allow", "dikha do", "bhej do", "show again", "can see", "dekh sakte")

        /**
         * Reads a rule from the worker's words. Returns null when it cannot tell who or what is meant; the screen then
         * offers the toggles instead of guessing. Matching is plain keywords, so the result is always read back for a "haan".
         */
        fun parse(words: String): ProposedRule? {
            val t = " " + words.lowercase().replace('’', '\'') + " "
            val audience = when {
                supervisorWords.any { it in t } -> Audience.SUPERVISOR
                crewWords.any { it in t } -> Audience.CREW
                else -> return null
            }
            val item = when {
                locationWords.any { it in t } -> Shared.LOCATION
                reasonWords.any { it in t } -> Shared.REASONS
                levelWords.any { it in t } -> Shared.LEVEL
                else -> return null
            }
            val deny = denyWords.any { it in t }
            val allow = !deny && allowWords.any { it in t }
            if (!allow && !deny) return null
            val who = audience.name.lowercase(); val what = item.name.lowercase()
            val text = if (allow) "Share your $what with your $who again?"
            else "Hide your $what from your $who? During a collapse alarm your level and location are still sent so help can find you."
            return ProposedRule(SharingRule(audience, item), allow, text)
        }

        fun toJson(rules: Set<SharingRule>): String = JSONArray(rules.map { JSONObject().put("a", it.audience.name).put("i", it.item.name) }).toString()

        fun fromJson(s: String?): Set<SharingRule> = try {
            val a = JSONArray(s ?: "[]")
            (0 until a.length()).map { val o = a.getJSONObject(it); SharingRule(Audience.valueOf(o.getString("a")), Shared.valueOf(o.getString("i"))) }.toSet()
        } catch (_: Exception) { emptySet() }
    }
}

/** The worker's rules, kept on this phone only. */
object SharingStore {
    @Volatile var current: SharingRules = SharingRules()
        private set
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("thakaan_sharing", Context.MODE_PRIVATE)

    fun load(ctx: Context): SharingRules = SharingRules(SharingRules.fromJson(prefs(ctx).getString("rules", null))).also { current = it }

    fun apply(ctx: Context, p: ProposedRule) {
        current.apply(p)
        prefs(ctx).edit().putString("rules", SharingRules.toJson(current.rules)).apply()
    }
}
