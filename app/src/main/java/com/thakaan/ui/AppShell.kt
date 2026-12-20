package com.thakaan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thakaan.settings.WorkType
import com.thakaan.shift.CheckStepId
import com.thakaan.shift.QuickCheckPlan

private enum class Tab(val label: String, val glyph: Glyph) {
    RIDE("Ride", Glyph.RIDE), TODAY("Today", Glyph.TODAY), CHECK("Check", Glyph.CHECK), ROUTE("Route", Glyph.ROUTE), REPORT("Report", Glyph.REPORT),
}

private enum class Page { SETTINGS, QUICK, FACE, FACE_LIVE, SAFETY, DIAGNOSTICS, PICKUP_CHECK, RIDING, HURT }

/**
 * The app frame: four tabs with a bottom bar (Ride, Today, Route, Report for delivery partners; Today, Check, Route, Report for everyone else), and everything else pushed on top as a page with a
 * back stack, so back from Diagnostics returns to Settings and back from Settings returns to the tab you were on. The bottom
 * bar hides while a page is open so a check in progress is never one stray tap from leaving.
 */
@Composable
fun AppShell(
    running: Boolean,
    recording: Boolean,
    replaying: Boolean,
    onToggleHub: () -> Unit,
    onToggleRecord: () -> Unit,
    onReplay: (Float) -> Unit,
    workType: WorkType,
    onWorkType: (WorkType) -> Unit,
) {
    val tabs = if (workType.rides) listOf(Tab.RIDE, Tab.TODAY, Tab.ROUTE, Tab.REPORT) else listOf(Tab.TODAY, Tab.CHECK, Tab.ROUTE, Tab.REPORT)
    var chosenTab by rememberSaveable { mutableStateOf<Tab?>(null) }
    val tab = chosenTab?.takeIf { it in tabs } ?: tabs.first()
    val ride = remember { RideSession() }
    var stack by remember { mutableStateOf(listOf<Page>()) }
    fun push(p: Page) { stack = stack + p }
    fun pop() { stack = stack.dropLast(1) }
    BackHandler(enabled = stack.isNotEmpty()) { pop() }

    when (stack.lastOrNull()) {
        Page.SETTINGS -> SettingsScreen(
            running = running, recording = recording, replaying = replaying, onToggleRecord = onToggleRecord, onReplay = onReplay, workType = workType, onWorkType = onWorkType,
            onOpenSafety = { push(Page.SAFETY) }, onOpenDiagnostics = { push(Page.DIAGNOSTICS) }, onOpenFaceLive = { push(Page.FACE_LIVE) }, onBack = ::pop,
        )
        Page.QUICK -> QuickCheckScreen(onBack = ::pop, workType = workType)
        Page.PICKUP_CHECK -> QuickCheckScreen(onBack = ::pop, workType = workType, onResult = { ride.checkDone(it); pop() })
        Page.RIDING -> RidingPage(ride, onFinished = ::pop, onRest = { ride.startRest(it); pop() })
        Page.FACE -> FaceCheckScreen(onBack = ::pop)
        Page.FACE_LIVE -> FaceLiveScreen(onBack = ::pop)
        Page.SAFETY -> SafetyScreen(onBack = ::pop)
        Page.DIAGNOSTICS -> DiagnosticsScreen(onBack = ::pop)
        Page.HURT -> HurtScreen(com.thakaan.shift.ShiftRuntime.engine?.position, hurtLang(androidx.compose.ui.platform.LocalContext.current), onBack = ::pop)
        null -> ThakaanTheme {
            Scaffold(
                containerColor = Ink.ground,
                bottomBar = { RoadTabBar(tabs, tab) { chosenTab = it } },
            ) { inner ->
                Box(Modifier.fillMaxSize().padding(inner)) {
                    when (tab) {
                        Tab.RIDE -> RideTab(ride, running, onToggleHub, onStartCheck = { push(Page.PICKUP_CHECK) }, onStartRide = { push(Page.RIDING) }, onOpenSettings = { push(Page.SETTINGS) }, onHurt = { push(Page.HURT) })
                        Tab.TODAY -> HomeScreen(running = running, replaying = replaying, workType = workType, onToggleHub = onToggleHub, onOpenSettings = { push(Page.SETTINGS) }, onOpenQuickCheck = { push(Page.QUICK) }, onHurt = { push(Page.HURT) })
                        Tab.CHECK -> CheckScreen(workType = workType, onQuick = { push(Page.QUICK) }, onFace = { push(Page.FACE) })
                        Tab.ROUTE -> ChhayaScreen(onBack = null)
                        Tab.REPORT -> ShiftReportScreen(onBack = null)
                    }
                }
            }
        }
    }
}

/**
 * The tab bar is the road: an asphalt strip along the bottom. The tab you are on is road-marking yellow, bold, with a
 * lane dash under it, so it is marked by colour, weight and shape. Each tab is at least 56 dp tall and says what it is.
 */
@Composable
private fun RoadTabBar(tabs: List<Tab>, current: Tab, onPick: (Tab) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Ink.asphalt).navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp)) {
        tabs.forEach { t ->
            val on = t == current
            val c = if (on) Ink.yellow else Ink.subOnAsphalt
            Column(
                Modifier.weight(1f).defaultMinSize(minHeight = 56.dp)
                    .selectable(selected = on, role = androidx.compose.ui.semantics.Role.Tab, onClick = { onPick(t) }),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                GlyphIcon(t.glyph, c)
                Text(t.label, fontSize = 13.sp, fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Medium, color = c, modifier = Modifier.padding(top = 2.dp))
                Box(Modifier.padding(top = 3.dp).width(18.dp).height(3.dp).background(if (on) Ink.yellow else Color.Transparent))
            }
        }
    }
}

/** The Check tab: the checks a worker can run, the quick one first. */
@Composable
private fun CheckScreen(workType: WorkType, onQuick: () -> Unit, onFace: () -> Unit) {
    ThakaanTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PageHeader("Check", null)
                LaneRule()
                AppCard {
                    Text("Quick check", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text(quickCheckBlurb(workType) + " A step you skip is marked skipped, never guessed.", fontSize = 15.sp, color = Ink.sub)
                    Text("Set for: ${workType.label}. Change this in Settings.", fontSize = 13.sp, color = Ink.sub)
                    PrimaryAction("Start quick check", onClick = onQuick)
                }
                AppCard {
                    Text("Face check", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("About 40 seconds with the front camera: your eyes and your pulse. Take off any helmet, goggles or cap first. The camera pictures stay in memory and are never saved.", fontSize = 15.sp, color = Ink.sub)
                    SecondaryAction("Start face check", onClick = onFace)
                }
                Text("These checks support the level; they never set it alone. Heat-strain wellbeing tool, not a medical device.", fontSize = 12.sp, color = Ink.sub, modifier = Modifier.padding(horizontal = 4.dp))
            }
        }
    }
}

/** One line saying what this kind of work's Quick check contains and how long it takes. */
internal fun quickCheckBlurb(w: WorkType): String {
    val names = QuickCheckPlan(false, w).steps.map {
        when (it) {
            CheckStepId.FINGERTIP -> "fingertip pulse"
            CheckStepId.FACE -> "face check"
            CheckStepId.TREMOR -> "hand hold"
            CheckStepId.TAPPING -> "tapping"
            CheckStepId.SPEECH -> "a spoken number"
            CheckStepId.SYMPTOMS -> "how you feel"
        }
    }
    return names.joinToString(", ").replaceFirstChar { it.uppercase() } + ". About ${QuickCheckPlan.approxSeconds(w)} seconds."
}

/** The worker's language for the hurt screen; Hindi when no profile is saved, as on the riding page. */
fun hurtLang(ctx: android.content.Context): com.thakaan.risk.Lang =
    com.thakaan.settings.PrefsProfileStore(ctx).load()?.language ?: com.thakaan.risk.Lang.HI
