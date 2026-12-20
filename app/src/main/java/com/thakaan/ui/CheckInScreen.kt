package com.thakaan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The daily check-in (#28): slept, ate, unwell, hours of sleep and wake time. One tap each, nothing typed, every answer optional.
 * A skip stores all-unknown, and unknown never counts as a benign cause. Never blocks the job: Skip is always there. The two sleep
 * answers start the sleep clock ([com.thakaan.body.SleepClock]).
 */
@Composable
fun CheckInScreen(onAnswer: (sleptWell: Boolean?, ate: Boolean?, unwell: Boolean?, sleptHours: Int?, wokeAtMin: Int?) -> Unit) {
    ThakaanTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            var slept by remember { mutableStateOf<Boolean?>(null) }
            var ate by remember { mutableStateOf<Boolean?>(null) }
            var unwell by remember { mutableStateOf<Boolean?>(null) }
            var hours by remember { mutableStateOf<Int?>(null) }
            var woke by remember { mutableStateOf<Int?>(null) }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Today's check-in", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text("A few taps. It stays on this phone.", fontSize = 16.sp, color = Ink.sub)
                Question("Did you sleep well last night?", slept) { slept = it }
                Question("Have you eaten today?", ate) { ate = it }
                Question("Do you feel unwell right now?", unwell) { unwell = it }
                Choice("How many hours did you sleep?", listOf(3, 4, 5, 6, 7, 8).map { (if (it == 8) "8+" else "$it") to it }, hours) { hours = it }
                Choice("When did you wake up?", listOf(4, 5, 6, 7, 8, 9, 10, 11).map { "%d am".format(it) to it * 60 } + listOf("12 pm" to 12 * 60, "2 pm" to 14 * 60, "4 pm" to 16 * 60, "6 pm" to 18 * 60), woke) { woke = it }
                Text("Your sleep and wake time tell the sleep clock when tiredness will catch up with you, even at night when the camera cannot see your eyes.", fontSize = 14.sp, color = Ink.sub)
                PrimaryAction("Done", onClick = { onAnswer(slept, ate, unwell, hours, woke) })
                SecondaryAction("Skip", onClick = { onAnswer(null, null, null, null, null) })
            }
        }
    }
}

@Composable
private fun Question(text: String, value: Boolean?, set: (Boolean?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, fontSize = 20.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Yes" to true, "No" to false).forEach { (label, v) ->
                val on = value == v
                val mod = Modifier.weight(1f).height(56.dp)
                // Tapping the chosen answer again clears it, so "unknown" is always reachable.
                if (on) Button(onClick = { set(null) }, mod) { Text("✓ $label", fontSize = 20.sp) }
                else OutlinedButton(onClick = { set(v) }, mod) { Text(label, fontSize = 20.sp) }
            }
        }
    }
}

/** A row of one-tap answers, wrapped four to a line. Tapping the chosen answer again clears it. */
@Composable
private fun <T> Choice(text: String, options: List<Pair<String, T>>, value: T?, set: (T?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, fontSize = 20.sp)
        options.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, v) ->
                    val mod = Modifier.weight(1f).height(52.dp)
                    if (value == v) Button(onClick = { set(null) }, mod) { Text("\u2713 $label", fontSize = 16.sp) }
                    else OutlinedButton(onClick = { set(v) }, mod) { Text(label, fontSize = 16.sp) }
                }
                repeat(4 - row.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
