package fr.courrierdesnuages.app.ui.composants

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Le jaune des étoiles qui scintillent autour des récompenses. */
val JauneEtoile = Color(0xFFFFD95E)

/**
 * Quelques étoiles qui scintillent autour d'une récompense qui vient d'arriver. Leur place est
 * tirée une fois pour toutes ([graine]), chacune brille à son tour.
 */
@Composable
fun Etincelles(modifier: Modifier = Modifier, nombre: Int = 10, graine: Int = 7) {
    val t = rememberInfiniteTransition(label = "etincelles")
    val phase by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing)),
        label = "phase",
    )
    val etoiles = remember(nombre, graine) {
        val r = Random(graine)
        List(nombre) { Triple(r.nextFloat(), r.nextFloat(), r.nextFloat()) }
    }
    Canvas(modifier) {
        for ((x, y, decalage) in etoiles) {
            val p = (phase + decalage) % 1f
            val eclat = sin(p * PI).toFloat()
            val rayon = size.minDimension * 0.045f * (0.35f + eclat)
            etoile(Offset(x * size.width, y * size.height), rayon, JauneEtoile.copy(alpha = eclat.coerceIn(0f, 1f)))
        }
    }
}

/** Une étoile à quatre branches. */
fun DrawScope.etoile(centre: Offset, rayon: Float, couleur: Color) {
    val r = rayon
    val c = centre
    val chemin = Path().apply {
        moveTo(c.x, c.y - r)
        lineTo(c.x + r * 0.28f, c.y - r * 0.28f)
        lineTo(c.x + r, c.y)
        lineTo(c.x + r * 0.28f, c.y + r * 0.28f)
        lineTo(c.x, c.y + r)
        lineTo(c.x - r * 0.28f, c.y + r * 0.28f)
        lineTo(c.x - r, c.y)
        lineTo(c.x - r * 0.28f, c.y - r * 0.28f)
        close()
    }
    drawPath(chemin, couleur)
}

/**
 * Une petite carte postale vue de loin (pour les animations) : le texte à gauche, le timbre et
 * l'adresse à droite. [timbre] : les couleurs du timbre, en bandes (le drapeau du pays).
 */
@Composable
fun PetiteCartePostale(modifier: Modifier = Modifier, timbre: List<Color> = listOf(Color(0xFF2F5DA8), Color.White, Color(0xFFD63B2F))) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val coin = CornerRadius(7.dp.toPx())
        drawRoundRect(Color.White, cornerRadius = coin)
        drawRoundRect(Color(0xFFC9CDD9), cornerRadius = coin, style = Stroke(1.5.dp.toPx()))
        // Le timbre, en bandes verticales, avec un liseré.
        val tx = w * 0.7f
        val ty = h * 0.12f
        val tw = w * 0.2f
        val th = h * 0.32f
        timbre.forEachIndexed { i, couleur ->
            drawRect(couleur, topLeft = Offset(tx + tw * i / timbre.size, ty), size = Size(tw / timbre.size, th))
        }
        drawRect(Color(0xFFC9CDD9), topLeft = Offset(tx, ty), size = Size(tw, th), style = Stroke(1.dp.toPx()))
        // Le trait du milieu, l'adresse et le petit mot.
        drawLine(Color(0xFFC9CDD9), Offset(w * 0.55f, h * 0.14f), Offset(w * 0.55f, h * 0.86f), strokeWidth = 1.2.dp.toPx())
        for (k in 0..2) {
            val y = h * (0.58f + k * 0.12f)
            drawLine(Color(0xFFDDE1EA), Offset(w * 0.62f, y), Offset(w * 0.92f, y), strokeWidth = 1.5.dp.toPx())
        }
        for (k in 0..3) {
            val y = h * (0.26f + k * 0.15f)
            drawLine(Color(0xFFB8C6DE), Offset(w * 0.1f, y), Offset(w * (if (k == 3) 0.34f else 0.48f), y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
