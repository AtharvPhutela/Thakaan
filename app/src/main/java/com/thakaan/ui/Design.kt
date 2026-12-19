package com.thakaan.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.thakaan.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thakaan.risk.Level
import kotlin.math.cos
import kotlin.math.sin

/**
 * The look of the app is the road a rider is on, the same language as the pitch deck: road-paint ground, asphalt ink, and
 * road-marking yellow as the one accent, kept for the action to take next and the tab you are on. Overpass is drawn from
 * highway signage, so it stays readable at a glance in direct sun. Level colour is never the only cue: every level also
 * has a shape and a word. Numbers use tabular figures so they do not jitter as they update.
 */
object Ink {
    val ground = Color(0xFFF4F0E6)      // road paint
    val card = Color(0xFFFBF9F3)        // the white of a kilometre stone, one step lighter than the ground
    val ink = Color(0xFF191917)         // asphalt
    val sub = Color(0xFF55524B)         // 7.0:1 on the ground
    val line = Color(0xFFD8D2C4)
    val accent = Color(0xFF191917)      // filled controls are asphalt; yellow is reserved, see [yellow]
    val accentSoft = Color(0xFFFBEFC7)  // a yellow wash for "worth knowing" notes
    val yellow = Color(0xFFF2B705)      // road marking: the next action and the current tab, never body text
    val asphalt = Color(0xFF191917)
    val onAsphalt = Color(0xFFF4F0E6)
    val subOnAsphalt = Color(0xFFB9B4A8)
    val warnBg = Color(0xFFFBEFC7)
    val warnInk = Color(0xFF7A4F00)
    val alertBg = Color(0xFFFBE4E0)
    val alertInk = Color(0xFF9B0000)
    val okInk = Color(0xFF1B7F3B)
    val route = Color(0xFF191917)       // a route is drawn as asphalt with a yellow centre line
}

@OptIn(ExperimentalTextApi::class)
private fun overpass(w: Int) = Font(R.font.overpass, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

/** Overpass, a variable font, at the weights the app uses. Glyphs it lacks (Devanagari, Tamil...) fall back to the system font. */
val Overpass = FontFamily(overpass(400), overpass(500), overpass(600), overpass(700), overpass(800), overpass(900))

private val ThakaanColors = lightColorScheme(
    primary = Ink.asphalt, onPrimary = Ink.onAsphalt,
    primaryContainer = Ink.accentSoft, onPrimaryContainer = Ink.ink,
    secondaryContainer = Color(0xFFE5DFD2), onSecondaryContainer = Ink.ink, // slider tracks and similar: neutral, not the yellow wash
    background = Ink.ground, onBackground = Ink.ink,
    surface = Ink.card, onSurface = Ink.ink, onSurfaceVariant = Ink.sub,
    surfaceVariant = Ink.card, outline = Color(0xFF8A857A), outlineVariant = Ink.line, // outline 3.6:1 on a card: switch and field edges must be visible
)

private val ThakaanType = Typography().let { t ->
    fun TextStyle.o() = copy(fontFamily = Overpass)
    Typography(
        displayLarge = t.displayLarge.o(), displayMedium = t.displayMedium.o(), displaySmall = t.displaySmall.o(),
        headlineLarge = t.headlineLarge.o(), headlineMedium = TextStyle(fontFamily = Overpass, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),
        headlineSmall = t.headlineSmall.o(),
        titleLarge = TextStyle(fontFamily = Overpass, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold),
        titleMedium = TextStyle(fontFamily = Overpass, fontSize = 18.sp, fontWeight = FontWeight.Bold), titleSmall = t.titleSmall.o(),
        bodyLarge = TextStyle(fontFamily = Overpass, fontSize = 17.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = Overpass, fontSize = 15.sp, lineHeight = 21.sp), bodySmall = t.bodySmall.o(),
        labelLarge = TextStyle(fontFamily = Overpass, fontSize = 17.sp, fontWeight = FontWeight.Bold),
        labelMedium = t.labelMedium.o(), labelSmall = t.labelSmall.o(),
    )
}

/** Three radii: 8 for small marks, 12 for controls, 16 for blocks. Nothing is a pill except the provenance tag. */
private val ThakaanShapes = Shapes(
    small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp),
)

@Composable
fun ThakaanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ThakaanColors, typography = ThakaanType, shapes = ThakaanShapes, content = content)
}

/**
 * The lane marking: yellow dashes on a strip of asphalt, the deck's divider. It sits under the title of each main tab,
 * once per screen, so the app reads as the road and not as a generic list of cards.
 */
@Composable
fun LaneRule(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(10.dp).background(Ink.asphalt, RoundedCornerShape(3.dp))) {
        val dash = 22.dp.toPx(); val gap = 14.dp.toPx(); val h = 3.dp.toPx(); val y = (size.height - h) / 2
        var x = 8.dp.toPx()
        while (x < size.width - 8.dp.toPx()) { drawRect(Ink.yellow, Offset(x, y), Size(minOf(dash, size.width - 8.dp.toPx() - x), h)); x += dash + gap }
    }
}

/** A dashed rule between rows, as on the deck's fact lists. Lighter than a box, and it keeps a list a list. */
@Composable
fun DashRule(modifier: Modifier = Modifier, color: Color = Ink.line) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        val d = 6.dp.toPx(); val g = 5.dp.toPx(); var x = 0f
        while (x < size.width) { drawRect(color, Offset(x, 0f), Size(minOf(d, size.width - x), size.height)); x += d + g }
    }
}

/** Tabular figures: digits keep their width, so a counter does not shift the text next to it. */
val Tabular = TextStyle(fontFeatureSettings = "tnum")

/**
 * A block on the page: kilometre-stone white, no border, radius 16. A block that carries a state (alert, warning, level)
 * passes a [tint] and a [border] in that state's colour, so a border always means something.
 */
@Composable
fun AppCard(modifier: Modifier = Modifier, tint: Color = Ink.card, border: Color? = null, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val base = modifier.fillMaxWidth().background(tint, shape).let { m -> if (border != null) m.border(BorderStroke(2.dp, border), shape) else m }
    val clickable = if (onClick != null) base.clickable(onClick = onClick) else base
    Column(clickable.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

@Composable
fun SectionLabel(text: String) {
    Text(text, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink.sub, modifier = Modifier.padding(start = 4.dp, top = 12.dp))
}

/** One reading as a row: what it is on the left, the number on the right, a dashed rule under it. */
@Composable
fun ReadingRow(label: String, value: String, note: String? = null, last: Boolean = false) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 16.sp, color = Ink.ink, fontWeight = FontWeight.SemiBold)
                if (note != null) Text(note, fontSize = 13.sp, color = Ink.sub)
            }
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink.ink, style = Tabular)
        }
        if (!last) DashRule()
    }
}

/**
 * The action to take next: road-marking yellow with asphalt text (10:1), at least 56 dp tall for a gloved or sweaty thumb.
 * One per screen. [danger] is the alarm red with white text, for answering an alarm or calling for help.
 */
@Composable
fun PrimaryAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, danger: Boolean = false) {
    val bg = if (!enabled) Ink.line else if (danger) Ink.alertInk else Ink.yellow
    val fg = if (!enabled) Ink.sub else if (danger) Color.White else Ink.ink
    Box(
        modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).background(bg, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick, role = androidx.compose.ui.semantics.Role.Button).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = fg, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold) }
}

/** The second choice on a screen: an asphalt outline, no fill. [danger] outlines it in alarm red. */
@Composable
fun SecondaryAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, danger: Boolean = false) {
    val c = if (!enabled) Ink.sub else if (danger) Ink.alertInk else Ink.ink
    Box(
        modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
            .border(BorderStroke(2.dp, if (enabled) c else Ink.line), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick, role = androidx.compose.ui.semantics.Role.Button).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = c, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

/** A row in a settings list: title, optional second line, chevron. */
@Composable
fun ListRow(title: String, subtitle: String? = null, onClick: () -> Unit, enabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 60.dp).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) Ink.ink else Ink.sub)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = Ink.sub)
        }
        Canvas(Modifier.size(14.dp)) {
            val p = Path().apply { moveTo(size.width * 0.3f, size.height * 0.1f); lineTo(size.width * 0.8f, size.height * 0.5f); lineTo(size.width * 0.3f, size.height * 0.9f) }
            drawPath(p, Ink.sub, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

enum class Glyph { TODAY, CHECK, ROUTE, REPORT, GEAR, BACK, RIDE }

/** Line icons drawn in code (the project carries no icon library). 24 dp box, 2 dp strokes, round caps. */
@Composable
fun GlyphIcon(g: Glyph, tint: Color, modifier: Modifier = Modifier.size(24.dp)) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val st = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (g) {
            Glyph.TODAY -> { // a gauge arc with a needle
                drawArc(tint, 150f, 240f, false, Offset(w * 0.1f, h * 0.12f), Size(w * 0.8f, h * 0.8f), style = st)
                drawLine(tint, Offset(w * 0.5f, h * 0.52f), Offset(w * 0.7f, h * 0.32f), st.width, StrokeCap.Round)
            }
            Glyph.CHECK -> { // a pulse line
                val p = Path().apply { moveTo(w * 0.05f, h * 0.55f); lineTo(w * 0.3f, h * 0.55f); lineTo(w * 0.42f, h * 0.2f); lineTo(w * 0.6f, h * 0.85f); lineTo(w * 0.72f, h * 0.55f); lineTo(w * 0.95f, h * 0.55f) }
                drawPath(p, tint, style = st)
            }
            Glyph.ROUTE -> { // a winding path ending in a pin
                val p = Path().apply { moveTo(w * 0.15f, h * 0.85f); cubicTo(w * 0.15f, h * 0.55f, w * 0.55f, h * 0.7f, w * 0.55f, h * 0.45f) }
                drawPath(p, tint, style = st)
                drawCircle(tint, w * 0.13f, Offset(w * 0.7f, h * 0.28f), style = st)
            }
            Glyph.REPORT -> { // three bars
                drawLine(tint, Offset(w * 0.2f, h * 0.85f), Offset(w * 0.2f, h * 0.5f), st.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.85f), Offset(w * 0.5f, h * 0.2f), st.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.8f, h * 0.85f), Offset(w * 0.8f, h * 0.65f), st.width, StrokeCap.Round)
            }
            Glyph.GEAR -> {
                drawCircle(tint, w * 0.17f, Offset(w / 2, h / 2), style = st)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    drawLine(tint, Offset(w / 2 + (w * 0.30f * cos(a)).toFloat(), h / 2 + (h * 0.30f * sin(a)).toFloat()), Offset(w / 2 + (w * 0.42f * cos(a)).toFloat(), h / 2 + (h * 0.42f * sin(a)).toFloat()), st.width, StrokeCap.Round)
                }
                drawCircle(tint, w * 0.30f, Offset(w / 2, h / 2), style = st)
            }
            Glyph.RIDE -> { // a scooter: two wheels and a body
                drawCircle(tint, w * 0.14f, Offset(w * 0.22f, h * 0.72f), style = st)
                drawCircle(tint, w * 0.14f, Offset(w * 0.78f, h * 0.72f), style = st)
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.72f); lineTo(w * 0.42f, h * 0.45f); lineTo(w * 0.64f, h * 0.45f); lineTo(w * 0.78f, h * 0.72f)
                    moveTo(w * 0.42f, h * 0.45f); lineTo(w * 0.36f, h * 0.28f); lineTo(w * 0.50f, h * 0.28f)
                }
                drawPath(p, tint, style = st)
            }
            Glyph.BACK -> {
                val p = Path().apply { moveTo(w * 0.62f, h * 0.15f); lineTo(w * 0.25f, h * 0.5f); lineTo(w * 0.62f, h * 0.85f) }
                drawPath(p, tint, style = st)
            }
        }
    }
}

/** Round icon button with a 48 dp hit area. */
@Composable
fun IconAction(g: Glyph, description: String, onClick: () -> Unit) {
    // The description is the button's spoken label for TalkBack; without it the gear and back arrow were unlabelled.
    Box(
        Modifier.size(48.dp).clickable(onClick = onClick, onClickLabel = description, role = androidx.compose.ui.semantics.Role.Button)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { GlyphIcon(g, Ink.ink) }
}

/** Top bar for pushed screens: back arrow and a title. */
@Composable
fun PageHeader(title: String, onBack: (() -> Unit)?, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (onBack != null) IconAction(Glyph.BACK, "Back", onBack)
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink.ink, modifier = Modifier.weight(1f).padding(start = if (onBack == null) 4.dp else 0.dp))
        trailing()
    }
}

/**
 * The strain gauge: a track, a level-coloured arc that eases to its new value, and the level written as shape + word
 * (colour is never the only cue). [idle] draws an empty track and a calm "Ready" for when nothing is being sensed.
 */
@Composable
fun StrainGauge(tss: Int, level: Level, idle: Boolean = false, modifier: Modifier = Modifier) {
    val sweep by animateFloatAsState(if (idle) 0f else 270f * tss.coerceIn(0, 100) / 100f, tween(600), label = "gauge")
    Box(modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.TopCenter) {
      Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(230.dp)) {
            val stroke = 26.dp.toPx(); val inset = stroke / 2
            val arc = Size(size.width - stroke, size.height - stroke)
            drawArc(Color(0x1F191917), 135f, 270f, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
            if (sweep > 0.5f) drawArc(level.color, 135f, sweep, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (idle) {
                Text("Ready", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Ink.sub)
                Text("not sensing", fontSize = 16.sp, color = Ink.sub)
            } else {
                Text("${level.shape} ${level.word}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = level.color)
                Text("Strain $tss", fontSize = 20.sp, color = Ink.ink, style = Tabular, fontWeight = FontWeight.Medium)
            }
        }
      }
    }
}

/** Equal-width choices in one track (radius 12 = inner 9 + 3 padding, so the corners nest). The chosen one is asphalt. At least 44 dp tall. */
@Composable
fun Segmented(options: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    Row(
        modifier.fillMaxWidth().background(Ink.card, RoundedCornerShape(12.dp)).border(BorderStroke(1.dp, Ink.line), RoundedCornerShape(12.dp)).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).defaultMinSize(minHeight = 44.dp).background(if (on) Ink.asphalt else Color.Transparent, RoundedCornerShape(9.dp)).clickable(role = androidx.compose.ui.semantics.Role.Tab) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) { Text(label, fontSize = 14.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, color = if (on) Ink.onAsphalt else Ink.ink, maxLines = 1) }
        }
    }
}

/** A choice in a scrolling row (the map layers). The chosen one is asphalt with paint text. At least 44 dp tall. */
@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.defaultMinSize(minHeight = 44.dp).background(if (selected) Ink.asphalt else Ink.card, shape)
            .border(BorderStroke(1.dp, if (selected) Ink.asphalt else Ink.line), shape).clickable(onClick = onClick, role = androidx.compose.ui.semantics.Role.Tab).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, fontSize = 15.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Ink.onAsphalt else Ink.ink) }
}
