package fr.courrierdesnuages.app.hangar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.courrierdesnuages.app.data.Avatar
import fr.courrierdesnuages.app.son.Sons
import fr.courrierdesnuages.app.ui.composants.Etincelles
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val OR_PIECE = Color(0xFFE0A93B)
private val OR_FONCE = Color(0xFFB07F22)
private val BOIS = Color(0xFFB07A45)
private val BOIS_FONCE = Color(0xFF8A5A32)

/**
 * La fin d'une séance de maths récompensée : le facteur de l'enfant arrive dans son engin avec une
 * caisse ; elle s'ouvre, et les pièces en sortent une à une pour filer dans le hangar.
 */
@Composable
fun AnnoncePieces(avatar: Avatar, engin: Engin?, nombre: Int, sons: Sons, modifier: Modifier = Modifier) {
    val arrivee = remember { Animatable(0f) }
    val ouverture = remember { Animatable(0f) }
    val vols = remember(nombre) { List(nombre) { Animatable(0f) } }
    var rangees by remember { mutableIntStateOf(0) }
    LaunchedEffect(nombre) {
        arrivee.animateTo(1f, tween(1100, easing = LinearOutSlowInEasing))
        ouverture.animateTo(1f, tween(380))
        coroutineScope {
            vols.forEachIndexed { i, vol ->
                launch {
                    delay(i * 500L)
                    vol.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
                    rangees += 1
                    sons.coupDeTampon()
                }
            }
        }
    }
    val balancement = rememberInfiniteTransition(label = "balancement")
    val bascule by balancement.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "bascule",
    )

    BoxWithConstraints(modifier.fillMaxWidth().height(260.dp)) {
        val largeur = maxWidth
        val taille = 116.dp
        val xFin = largeur * 0.06f
        val yFacteur = 8.dp
        // Le hangar, à droite : les pièces y entrent par la porte.
        val largeurHangar = 104.dp
        val hauteurHangar = 92.dp
        val xHangar = largeur - largeurHangar - 8.dp
        val yHangar = 150.dp

        Canvas(
            Modifier
                .offset(x = xHangar, y = yHangar)
                .size(largeurHangar, hauteurHangar),
        ) { dessinerHangar(lueur = if (rangees > 0) 1f else 0f) }
        if (rangees == nombre) {
            Etincelles(
                Modifier
                    .offset(x = xHangar - 30.dp, y = yHangar - 40.dp)
                    .size(largeurHangar + 60.dp, hauteurHangar + 60.dp),
                graine = 11,
            )
        }

        // Le facteur dans son engin (ou son dessin de départ), qui arrive de la gauche en se balançant.
        val xFacteur = -taille + (xFin + taille) * arrivee.value
        Box(
            Modifier
                .offset { IntOffset(xFacteur.roundToPx(), (yFacteur + 4.dp * bascule).roundToPx()) }
                .size(taille),
        ) {
            if (engin != null) {
                PiloteEnEngin(avatar, engin, Modifier.fillMaxSize())
            } else {
                Image(painterResource(avatar.image), contentDescription = null, modifier = Modifier.fillMaxSize())
            }
        }
        // La caisse, pendue sous le facteur par une corde.
        val xCaisse = xFacteur + taille / 2 - 24.dp
        val yCaisse = yFacteur + taille + 22.dp
        Canvas(
            Modifier
                .offset { IntOffset(xCaisse.roundToPx(), (yFacteur + taille - 14.dp + 4.dp * bascule).roundToPx()) }
                .size(48.dp, 76.dp),
        ) {
            val milieu = size.width / 2
            drawLine(Color(0xFF6B6F80), Offset(milieu, 0f), Offset(milieu, 36.dp.toPx()), strokeWidth = 1.6.dp.toPx())
            dessinerCaisse(Offset(0f, 36.dp.toPx()), Size(size.width, 34.dp.toPx()), ouverture.value)
        }

        // Les pièces : elles sortent de la caisse et filent en arc jusqu'à la porte du hangar.
        vols.forEachIndexed { i, vol ->
            val p = vol.value
            if (p <= 0f || p >= 1f) return@forEachIndexed
            val x0 = xCaisse + 24.dp
            val y0 = yCaisse + 10.dp
            val x1 = xHangar + largeurHangar / 2
            val y1 = yHangar + hauteurHangar - 26.dp
            val xc = (x0 + x1) / 2
            val yc = 10.dp
            val u = 1f - p
            val x = x0 * (u * u) + xc * (2 * u * p) + x1 * (p * p)
            val y = y0 * (u * u) + yc * (2 * u * p) + y1 * (p * p)
            Canvas(
                Modifier
                    .offset { IntOffset((x - 17.dp).roundToPx(), (y - 17.dp).roundToPx()) }
                    .size(34.dp)
                    .graphicsLayer {
                        rotationZ = 360f * p + i * 30f
                        scaleX = 1f - 0.45f * p
                        scaleY = 1f - 0.45f * p
                    },
            ) { dessinerRouage() }
        }
    }
}

/** Une pièce du hangar : un rouage doré. */
private fun DrawScope.dessinerRouage() {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension / 2
    for (k in 0 until 8) {
        rotate(k * 45f, c) {
            drawRect(OR_FONCE, topLeft = Offset(c.x - r * 0.16f, c.y - r), size = Size(r * 0.32f, r * 0.4f))
        }
    }
    drawCircle(OR_PIECE, r * 0.74f, c)
    drawCircle(OR_FONCE, r * 0.74f, c, style = Stroke(r * 0.08f))
    drawCircle(Color.White, r * 0.26f, c)
    drawCircle(OR_FONCE, r * 0.26f, c, style = Stroke(r * 0.07f))
}

/** La caisse en bois ; son couvercle s'ouvre avec [ouverture] (0 : fermée, 1 : ouverte). */
private fun DrawScope.dessinerCaisse(coin: Offset, taille: Size, ouverture: Float) {
    drawRect(BOIS, topLeft = coin, size = taille)
    for (k in 1..2) {
        val y = coin.y + taille.height * k / 3f
        drawLine(BOIS_FONCE, Offset(coin.x, y), Offset(coin.x + taille.width, y), strokeWidth = 1.5.dp.toPx())
    }
    drawRect(BOIS_FONCE, topLeft = coin, size = taille, style = Stroke(2.dp.toPx()))
    // Le couvercle tourne autour de sa charnière, à gauche.
    rotate(-55f * ouverture, Offset(coin.x, coin.y)) {
        drawRect(BOIS_FONCE, topLeft = Offset(coin.x - 2.dp.toPx(), coin.y - 6.dp.toPx()), size = Size(taille.width + 4.dp.toPx(), 6.dp.toPx()))
    }
}

/** Le hangar des engins : un toit arrondi et une grande porte, qui s'éclaire quand les pièces arrivent. */
private fun DrawScope.dessinerHangar(lueur: Float) {
    val w = size.width
    val h = size.height
    val toit = h * 0.42f
    drawRect(Color(0xFFC9D0E3), topLeft = Offset(0f, toit), size = Size(w, h - toit))
    val arc = Path().apply {
        moveTo(0f, toit)
        cubicTo(0f, -toit * 0.15f, w, -toit * 0.15f, w, toit)
        close()
    }
    drawPath(arc, Color(0xFF8A93AD))
    for (k in 1..3) {
        val x = w * k / 4f
        drawLine(Color(0xFF6F7896), Offset(x, toit * 0.25f), Offset(x, toit), strokeWidth = 1.5.dp.toPx())
    }
    val porteL = w * 0.5f
    val porteH = (h - toit) * 0.78f
    val porteX = (w - porteL) / 2
    val porteY = h - porteH
    drawRect(Color(0xFF44527A), topLeft = Offset(porteX, porteY), size = Size(porteL, porteH))
    if (lueur > 0f) drawRect(Color(0xFFFFE08A).copy(alpha = 0.55f * lueur), topLeft = Offset(porteX, porteY), size = Size(porteL, porteH))
    for (k in 1..3) {
        val y = porteY + porteH * k / 4f
        drawLine(Color(0xFF2E3A59).copy(alpha = 0.5f), Offset(porteX, y), Offset(porteX + porteL, y), strokeWidth = 1.dp.toPx())
    }
    drawRect(Color(0xFF6F7896), topLeft = Offset(0f, toit), size = Size(w, h - toit), style = Stroke(1.5.dp.toPx()))
    // Une petite étoile dorée au fronton.
    val c = Offset(w / 2, toit * 0.55f)
    val r = toit * 0.18f
    val etoile = Path().apply {
        for (k in 0 until 10) {
            val a = Math.toRadians((-90 + k * 36).toDouble())
            val rr = if (k % 2 == 0) r else r * 0.45f
            val x = c.x + (rr * cos(a)).toFloat()
            val y = c.y + (rr * sin(a)).toFloat()
            if (k == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(etoile, OR_PIECE)
}
