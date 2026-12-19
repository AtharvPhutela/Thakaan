package com.thakaan.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thakaan.mesh.BleMesh
import com.thakaan.mesh.CrewMesh
import com.thakaan.ride.FirstResponder
import com.thakaan.risk.Lang
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The newest fix any location provider holds, when location permission was given; null otherwise. Fixes older than
 *  10 minutes are not trusted for telling an operator where you are. */
fun lastKnownPlace(ctx: Context): Pair<Double, Double>? = try {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
    lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
        ?.takeIf { System.currentTimeMillis() - it.time < 10 * 60_000L }?.let { it.latitude to it.longitude }
} catch (_: SecurityException) { null } catch (_: Exception) { null }

/** Opens the phone's dialler with [number] filled in; the rider presses call. No call permission is needed for this. */
fun dial(ctx: Context, number: String): Boolean = try {
    ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
} catch (_: Exception) { false }

/**
 * "Someone is hurt": for a rider who stops at a crash. Calls 112 or 108, tells nearby Thakaan phones over the crew mesh,
 * shows the place to read to the operator, the first steps, and the Good Samaritan rights to show police or hospital staff.
 */
@Composable
fun HurtScreen(given: Pair<Double, Double>?, lang: Lang, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var live by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val position = given ?: live ?: remember { lastKnownPlace(ctx) }
    // With no fix from the ride, listen to the phone's own location while this screen is open.
    DisposableEffect(given == null) {
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        val l = android.location.LocationListener { live = it.latitude to it.longitude }
        val on = given == null && try {
            lm.getProviders(true).filter { it != android.location.LocationManager.PASSIVE_PROVIDER }
                .onEach { lm.requestLocationUpdates(it, 2_000L, 0f, l, android.os.Looper.getMainLooper()) }.isNotEmpty()
        } catch (_: SecurityException) { false }
        onDispose { if (on) lm.removeUpdates(l) }
    }
    BackHandler(onBack = onBack)
    var meshMsg by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { CrewMesh.init(ctx) }
    fun send() {
        val p = position ?: run { meshMsg = "No location yet, so nothing was sent. Call 112."; return }
        sent = CrewMesh.reportHurt(p.first, p.second)
        meshMsg = if (sent) "Sent. Thakaan phones in Bluetooth range hear it and pass it on, up to 3 hops, for the next 30 minutes."
        else "The crew mesh could not start. Call 112."
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.all { it }) { CrewMesh.enable(ctx)?.let { meshMsg = it } ?: send() } else meshMsg = "Bluetooth permission is needed to tell riders nearby."
    }
    ThakaanTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PageHeader("Someone is hurt", onBack)
                AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
                    PrimaryAction("Call ${FirstResponder.EMERGENCY}", onClick = { if (!dial(ctx, FirstResponder.EMERGENCY)) meshMsg = "This phone cannot make calls." }, danger = true)
                    SecondaryAction("Call ${FirstResponder.AMBULANCE} ambulance", onClick = { if (!dial(ctx, FirstResponder.AMBULANCE)) meshMsg = "This phone cannot make calls." })
                    Text(
                        if (position != null) "Read this to the operator: ${FirstResponder.place(position.first, position.second)}" else "No location yet. Tell the operator the nearest landmark.",
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink.ink,
                    )
                }
                AppCard {
                    Text("Riders nearby", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Tell Thakaan phones close by that someone is hurt here. It sends the place only: no name, no phone number.", fontSize = 15.sp, color = Ink.sub)
                    PrimaryAction(if (sent) "Sent: send again" else "Ask riders nearby to help", onClick = {
                        if (CrewMesh.state.value.enabled) send()
                        else if (BleMesh.hasPermissions(ctx)) { CrewMesh.enable(ctx)?.let { meshMsg = it } ?: send() }
                        else ask.launch(BleMesh.permissions())
                    })
                    if (meshMsg.isNotEmpty()) Text(meshMsg, fontSize = 15.sp, color = if (sent) Ink.ink else Ink.alertInk)
                }
                AppCard {
                    Text("First steps", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    FirstResponder.steps(lang).forEachIndexed { i, s -> Text("${i + 1}. $s", fontSize = 16.sp, color = Ink.ink) }
                }
                AppCard(tint = Ink.accentSoft, border = Ink.accent) {
                    Text(FirstResponder.rightsTitle(lang), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink.accent)
                    Text("Show this to police or hospital staff.", fontSize = 14.sp, color = Ink.sub)
                    FirstResponder.rights(lang).forEach { Text(it, fontSize = 16.sp, color = Ink.ink) }
                    if (lang != Lang.EN) {
                        Text(FirstResponder.rightsTitle(Lang.EN), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink.accent, modifier = Modifier.padding(top = 8.dp))
                        FirstResponder.rights(Lang.EN).forEach { Text(it, fontSize = 15.sp, color = Ink.ink) }
                    }
                    Text(FirstResponder.SOURCE, fontSize = 13.sp, color = Ink.sub)
                }
            }
        }
    }
}

/**
 * Hurt reports from nearby Thakaan phones, newest first. [onGo] routes the ride there when given (the Ride tab), otherwise
 * the place opens in whatever map app the phone has.
 */
@Composable
fun HurtNearbyBanner(onGo: ((Pair<Double, Double>) -> Unit)? = null) {
    val ctx = LocalContext.current
    val st by CrewMesh.state.collectAsStateWithLifecycle()
    val now = System.currentTimeMillis() / 1000
    val fmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    st.hurt.filter { now - it.atSec < com.thakaan.mesh.MeshCodec.HURT_TTL_MIN * 60L }.take(2).forEach { h ->
        AppCard(tint = Ink.alertBg, border = Ink.alertInk) {
            Text("Someone is hurt ${FirstResponder.distance(h.distanceM)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink.alertInk)
            Text("A Thakaan rider reported it at ${fmt.format(Date(h.atSec * 1000))}. If you can get there safely, you may be first.", fontSize = 15.sp, color = Ink.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryAction(if (onGo != null) "Ride there" else "Open in maps", onClick = {
                    if (onGo != null) onGo(h.lat to h.lon)
                    else try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:${h.lat},${h.lon}?q=${h.lat},${h.lon}"))) } catch (_: Exception) {}
                }, modifier = Modifier.weight(1f), danger = true)
                SecondaryAction("Call 112", onClick = { dial(ctx, FirstResponder.EMERGENCY) }, modifier = Modifier.weight(1f))
            }
        }
    }
}
