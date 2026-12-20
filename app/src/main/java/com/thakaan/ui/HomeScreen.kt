package com.thakaan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thakaan.core.Provenance
import com.thakaan.risk.AlertLadder
import com.thakaan.risk.Lang
import com.thakaan.risk.Level
import com.thakaan.shift.ShiftRuntime
import com.thakaan.shift.CheckSchedule
import com.thakaan.risk.Outlook
import com.thakaan.risk.OutlookBand
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.compositeOver
import kotlinx.coroutines.delay

/**
 * Today: the one screen a worker looks at. The level is the hero (colour, shape and word), then the one-line reason, then
 * four numbers, then the quick check. Everything for developers and demos (record, replay, diagnostics, labs, raw sensor
 * streams) lives in Settings. Until sensing starts the dial is empty and says so; it no longer shows a made-up level.
 */
@Composable
fun HomeScreen(
    running: Boolean,
    replaying: Boolean,
    workType: com.thakaan.settings.WorkType,
    onToggleHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuickCheck: () -> Unit,
    onHurt: () -> Unit = {},
) {
    ThakaanTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val snap by ShiftRuntime.snapshot.collectAsStateWithLifecycle()
            val s = snap
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Thakaan", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink.ink, modifier = Modifier.weight(1f).padding(start = 4.dp))
                    if (s != null) ProvenanceChip(s.provenance)
                    IconAction(Glyph.GEAR, "Settings", onOpenSettings)
                }

                LaneRule()
                if (s != null) CollapseBanner(s)
                HurtNearbyBanner()

                if (replaying) AppCard(tint = Ink.accentSoft, border = Ink.warnInk) {
                    Text("Replaying a recorded shift. Nothing on this screen is live.", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink.ink)
                }

                val level = s?.level ?: Level.COOL
                AppCard(tint = if (s != null) lerp(Ink.card, level.color, 0.06f) else Ink.card, border = if (s != null) level.color else null) {
                    StrainGauge(tss = s?.tss ?: 0, level = level, idle = s == null)
                    if (s != null) {
                        val noPulse = "no fresh heart reading"
                        val reasons = s.drivers.filter { !it.equals(noPulse, true) }
                        val headline = (s.forecastHeadline ?: AlertLadder.plan(level, Lang.EN).bannerText ?: reasons.firstOrNull() ?: if (s.drivers.any { it.equals(noPulse, true) }) "Do a quick check to read your pulse" else "Holding steady").replaceFirstChar { it.uppercase() }
                        Text(headline, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Ink.ink)
                        reasons.filter { it.replaceFirstChar { c -> c.uppercase() } != headline }.take(3).forEach { Text("•  $it", fontSize = 15.sp, color = Ink.sub) }
                    } else {
                        Text(if (replaying) "Replay is running." else "Your level appears here once sensing starts.", fontSize = 17.sp, color = Ink.sub)
                    }
                }

                if (running) SecondaryAction("Stop sensing", onClick = onToggleHub)
                else PrimaryAction("Start sensing", onClick = onToggleHub, enabled = !replaying)

                if (s != null) {
                    s.outlook?.let { OutlookCard(it, s.level) }
                    SectionLabel("Today so far")
                    Column(Modifier.padding(horizontal = 4.dp)) {
                        ReadingRow("Sun", "%.0f min".format(s.sunDoseMin))
                        ReadingRow("Since your last rest", "%.0f min".format(s.minutesSinceRest))
                        ReadingRow("Water", waterText(s.hydrationText), note = "fluid deficit")
                        ReadingRow("Heat index", s.wbgtC?.let { "%.0f".format(it) } ?: "unknown", note = if (s.wbgtC == null) "counted as hot" else "weather and sun", last = s.airDoseText.isEmpty())
                        if (s.airDoseText.isNotEmpty()) Column(Modifier.padding(vertical = 10.dp)) {
                            Text("Air", fontSize = 16.sp, color = Ink.ink, fontWeight = FontWeight.SemiBold)
                            Text(s.airDoseText, fontSize = 15.sp, color = Ink.sub)
                        }
                    }
                    s.rainCue?.let { cue -> AppCard(tint = Ink.accentSoft) { Text(cue, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink.ink) } }
                }

                if (!workType.rides) {
                    if (s != null) CheckDueCard(s.level, workType, onOpenQuickCheck)
                    else AppCard {
                        Text("Quick check", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(quickCheckBlurb(workType), fontSize = 15.sp, color = Ink.sub)
                        PrimaryAction("Start quick check", onClick = onOpenQuickCheck)
                    }
                }

                SecondaryAction("Someone is hurt", onClick = onHurt, danger = true)
                Text("Heat-strain wellbeing tool, not a medical device. Levels are not temperatures.", fontSize = 12.sp, color = Ink.sub, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
            }
        }
    }
}

@Composable
fun ProvenanceChip(p: Provenance) {
    // A real state, not decoration: is this number from the sensors, a recording, or made up for a demo? REAL is quiet;
    // the two that are not live are yellow on asphalt so nobody mistakes them for a live reading.
    val live = p == Provenance.REAL
    Box(Modifier.background(if (live) Color.Transparent else Ink.asphalt, RoundedCornerShape(6.dp)).border(1.5.dp, Ink.asphalt, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(p.name, color = if (live) Ink.ink else Ink.yellow, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** "0.0 to 0.0%" reads as noise: a range that rounds to one value is shown as that value, otherwise as a range. Never narrows the range. */
private fun waterText(raw: String): String {
    val m = Regex("""(-?\d+(?:\.\d+)?) to (-?\d+(?:\.\d+)?)%""").find(raw) ?: return raw.ifBlank { "unknown" }
    val lo = m.groupValues[1].toDouble(); val hi = m.groupValues[2].toDouble()
    return if (kotlin.math.abs(hi - lo) < 0.5) "%.0f%%".format(hi) else "%.0f to %.0f%%".format(lo, hi)
}

/** The next 20 minutes: the chance of reaching Strained, what is pushing it, and the one thing to do. */
@Composable
private fun OutlookCard(o: Outlook, level: Level) {
    val color = when (o.band) { OutlookBand.LOW -> Level.COOL.color; OutlookBand.MODERATE -> Level.WARMING.color; OutlookBand.HIGH -> Level.STRAINED.color }
    val already = level >= Level.STRAINED
    AppCard(tint = color.copy(alpha = 0.06f).compositeOver(Ink.card), border = color) {
        Text("The next ${o.horizonMin} minutes", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink.sub)
        if (!already) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${o.strainedPct}%", fontSize = 46.sp, fontWeight = FontWeight.Black, color = color, style = Tabular)
            Column {
                Text("chance of reaching Strained", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink.ink)
                Text("${o.band.word} risk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
            }
        }
        Text(o.advice, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink.ink)
        o.reasons.forEach { Text("•  $it", fontSize = 14.sp, color = Ink.sub) }
    }
}

/** When the next check is due, from the last check and the level (hotter means sooner). Due now turns amber. */
@Composable
private fun CheckDueCard(level: Level, workType: com.thakaan.settings.WorkType, onCheck: () -> Unit) {
    var nowSec by remember { mutableLongStateOf(System.currentTimeMillis() / 1000) }
    LaunchedEffect(Unit) { while (true) { delay(15_000); nowSec = System.currentTimeMillis() / 1000 } }
    val due = CheckSchedule.dueInSec(ShiftRuntime.lastCheckEpochSec, nowSec, level)
    if (due <= 0) AppCard(tint = Ink.warnBg, border = Ink.warnInk) {
        Text("Check due now", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink.warnInk)
        Text(quickCheckBlurb(workType), fontSize = 15.sp, color = Ink.ink)
        PrimaryAction("Start check", onClick = onCheck)
    } else AppCard {
        Text(CheckSchedule.dueText(due), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(quickCheckBlurb(workType), fontSize = 15.sp, color = Ink.sub)
        SecondaryAction("Check now", onClick = onCheck)
    }
}

/** The "Are you OK?" countdown, and the alarm once it runs out, with the one button that answers it. Shown on every screen a worker can be on. */
@Composable
internal fun CollapseBanner(s: com.thakaan.shift.ShiftSnapshot) {
    val engine = ShiftRuntime.engine
    when {
        s.collapseAlarm -> AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
            Text("Alarm: help is being called", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink.alertInk)
            EscalationLines(s)
            PrimaryAction("Someone is with me, stop the alarm", onClick = { engine?.resolveCollapse() }, danger = true)
        }
        s.collapseSecondsLeft > 0 -> AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
            Text("Are you OK? Say haan or tap. ${s.collapseSecondsLeft} s", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink.alertInk, style = Tabular)
            PrimaryAction("I'm OK", onClick = { engine?.confirmSafe() }, danger = true)
        }
        // Get-Up Vote: the words were heard, now the body gets its say.
        s.collapseStage == "verifying" -> AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
            Text("Good. Now stand up and walk a few steps.", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink.alertInk)
            PrimaryAction("I need help", onClick = { engine?.reportHurt() }, danger = true)
        }
        s.collapseStage == "buddy_check" -> AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
            Text(s.escalation?.text ?: "Asking your crew to check on you", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink.alertInk)
            EscalationLines(s)
            PrimaryAction("Someone is here", onClick = { engine?.resolveCollapse() }, danger = true)
        }
    }
}

/**
 * Who has been asked, and the SMS button once the ladder offers it. The SMS opens the phone's own messaging app with the
 * text filled in; it is sent only when the worker or a bystander taps send there. 112 is shown, never dialled.
 */
@Composable
private fun EscalationLines(s: com.thakaan.shift.ShiftSnapshot) {
    val e = s.escalation ?: return
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val asked = e.asked.joinToString(", ") { when (it) { com.thakaan.risk.Rung.CREW -> "crew"; com.thakaan.risk.Rung.SUPERVISOR -> "supervisor"; com.thakaan.risk.Rung.SMS -> "SMS" } }
    Text("Asked: $asked", fontSize = 16.sp, color = Ink.alertInk)
    if (e.smsReady && e.coming == null) {
        val profile = remember { com.thakaan.settings.PrefsProfileStore(ctx).load() }
        val contact = profile?.emergencyContact.orEmpty()
        val pos = ShiftRuntime.engine?.position
        val sms = com.thakaan.motion.SmsPreview.of(
            profile?.name?.ifBlank { null } ?: "A worker", ShiftRuntime.engine?.countdown?.trigger ?: com.thakaan.motion.CollapseKind.SLUMP,
            pos?.first, pos?.second, listOfNotNull(contact.ifBlank { null }),
        )
        SecondaryAction(if (contact.isBlank()) "Write an SMS for help" else "Send SMS to $contact", onClick = {
            val i = android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:" + sms.toNumbers.joinToString(";")))
                .putExtra("sms_body", sms.body).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            try { ctx.startActivity(i) } catch (_: Exception) {}
        })
        Text("Emergency: 112", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink.alertInk)
    }
}
