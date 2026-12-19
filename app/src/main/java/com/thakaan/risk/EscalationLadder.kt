package com.thakaan.risk

/** Who can be asked to come, in the order the ladder climbs. */
enum class Rung {
    /** Paired crew over the Bluetooth mesh: the nearest people, no network needed. */
    CREW,
    /** The supervisor console: the worker's status carries a "needs a check" reason. */
    SUPERVISOR,
    /** An SMS the worker or a bystander sends from the phone's own messaging app. Never sent without a tap. */
    SMS,
}

enum class EscalationReason {
    /** The worker said fine but the body did not agree (Get-Up Vote CHECK): one person should look. */
    CHECK,
    /** No answer to the countdown, or the worker asked for help: everyone who can come should be asked now. */
    ALARM,
}

enum class Answer { COMING, CANNOT }

data class EscalationRules(
    /** CHECK: how long the crew has to answer before the supervisor is asked too. */
    val checkCrewMs: Long = 120_000,
    /** CHECK: how long before an SMS is offered. */
    val checkSmsMs: Long = 300_000,
    /** ALARM: crew and supervisor are asked together; the SMS is offered after this. */
    val alarmSmsMs: Long = 60_000,
    /** Someone said they are coming but the worker still has not been reached: ask the next rung. */
    val arrivalMs: Long = 600_000,
)

/** What the screen shows: who has been asked, who is coming, and whether the SMS is ready to send. */
class EscalationView(val asked: List<Rung>, val coming: Rung?, val smsReady: Boolean, val text: String)

/**
 * Who is asked, in what order, after a collapse. Fixed rules decide (no model is involved), and every path ends with a
 * person: silence from one rung is a timeout that moves to the next, never "all clear". Emergency services are never
 * dialled automatically; the screen shows 112 and the SMS step needs a human tap.
 *
 * Pure state, driven by [tick] and [onAnswer] with the same clock the shift engine uses, so it replays deterministically.
 */
class EscalationLadder(
    val reason: EscalationReason,
    private val startMs: Long,
    private val rules: EscalationRules = EscalationRules(),
) {
    private val asked = LinkedHashSet<Rung>()
    private val declined = HashSet<Rung>()
    var coming: Rung? = null
        private set
    private var comingAtMs = 0L
    var smsReady = false
        private set

    /** Advance the clock. Returns the rungs that should be asked now (the caller sends the mesh request or flags the
     *  console); each rung is returned once. */
    @Synchronized fun tick(nowMs: Long): List<Rung> {
        val dt = nowMs - startMs
        val due = ArrayList<Rung>()
        fun ask(r: Rung) { if (asked.add(r)) due += r }

        val stillWaiting = coming == null || nowMs - comingAtMs >= rules.arrivalMs
        if (coming != null && !stillWaiting) return emptyList()
        if (coming != null && stillWaiting) { declined += coming!!; coming = null } // promised but never arrived

        when (reason) {
            EscalationReason.CHECK -> {
                ask(Rung.CREW)
                if (dt >= rules.checkCrewMs || Rung.CREW in declined) ask(Rung.SUPERVISOR)
                if (dt >= rules.checkSmsMs || (Rung.CREW in declined && Rung.SUPERVISOR in declined)) ask(Rung.SMS)
            }
            EscalationReason.ALARM -> {
                ask(Rung.CREW); ask(Rung.SUPERVISOR)
                if (dt >= rules.alarmSmsMs || (Rung.CREW in declined && Rung.SUPERVISOR in declined)) ask(Rung.SMS)
            }
        }
        if (Rung.SMS in due) smsReady = true
        return due
    }

    /** A helper answered: COMING stops the climb (until [EscalationRules.arrivalMs] passes); CANNOT moves on at once. */
    @Synchronized fun onAnswer(rung: Rung, answer: Answer, nowMs: Long) {
        if (rung !in asked) return
        when (answer) {
            Answer.COMING -> if (coming == null) { coming = rung; comingAtMs = nowMs }
            Answer.CANNOT -> declined += rung
        }
    }

    @Synchronized fun view(): EscalationView {
        val text = when {
            coming == Rung.CREW -> "A crew mate is coming"
            coming == Rung.SUPERVISOR -> "Your supervisor is coming"
            smsReady -> "No one has answered yet. Send the SMS, or call 112"
            Rung.SUPERVISOR in asked -> "Asking your crew and supervisor"
            else -> "Asking your crew to check on you"
        }
        return EscalationView(asked.toList(), coming, smsReady, text)
    }
}
