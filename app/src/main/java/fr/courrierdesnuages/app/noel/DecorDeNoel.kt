package fr.courrierdesnuages.app.noel

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import fr.courrierdesnuages.app.data.Avatar
import fr.courrierdesnuages.app.ui.theme.Encre
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val ROUGE_BONNET = Color(0xFFD63B2F)
private val ROUGE_FONCE = Color(0xFFA92B22)
private val FOURRURE = Color.White
private val GRIS_FOURRURE = Color(0xFFDDE1EA)
private val VERT_HOUX = Color(0xFF2E8B57)
private val VERT_FONCE = Color(0xFF1F6B42)
private val VERTS_SAPIN = listOf(Color(0xFF2E8B57), Color(0xFF3FA06A), Color(0xFF1F6B42))
private val BAIE = Color(0xFFD63B2F)
private val VIOLET = Color(0xFF7B4FA6)
private val ROSE = Color(0xFFE58FB8)
private val CIRE_BLANCHE = Color(0xFFFFFDF5)
private val FLAMME = Color(0xFFFFD95E)
private val COEUR_FLAMME = Color(0xFFF39A1E)
private val LUEUR = Color(0xFFFFE08A)
private val FIL = Color(0xFF2F5D3A)
private val AMPOULES = listOf(Color(0xFFE4572E), Color(0xFFF3C13A), Color(0xFF3BB273), Color(0xFF2E86AB))

// ---------- La neige, derrière les écrans ----------

private class Flocon(
    val x: Float,
    val y: Float,
    val vitesse: Float,
    val rayon: Float,
    val balancement: Float,
    val periode: Float,
    val phase: Float,
    val opacite: Float,
)

private val FLOCONS: List<Flocon> = Random(12).let { r ->
    List(42) {
        Flocon(
            x = r.nextFloat(),
            y = r.nextFloat(),
            vitesse = 0.035f + 0.045f * r.nextFloat(),
            rayon = 1.5f + 2f * r.nextFloat(),
            balancement = 0.01f + 0.02f * r.nextFloat(),
            periode = 3f + 3f * r.nextFloat(),
            phase = r.nextFloat(),
            opacite = 0.6f + 0.35f * r.nextFloat(),
        )
    }
}

/** La neige qui tombe doucement ; [temps] en secondes. Dessinée derrière le contenu de l'écran. */
fun DrawScope.dessinerNeige(temps: Float) {
    val marge = 8.dp.toPx()
    for (f in FLOCONS) {
        val y = ((f.y + temps * f.vitesse) % 1f) * (size.height + 2 * marge) - marge
        val x = (f.x + f.balancement * sin(2f * PI.toFloat() * (temps / f.periode + f.phase))) * size.width
        drawCircle(Color.White.copy(alpha = f.opacite), f.rayon.dp.toPx(), Offset(x, y))
    }
}

// ---------- Le bonnet et le brin de houx des avatars ----------

/** Un décor de tête : bonnet (ou brin de houx), centre de la bande de fourrure, largeur, inclinaison. */
private class Coiffe(val bonnet: Boolean, val x: Float, val y: Float, val largeur: Float, val angle: Float)

/** Sur les dessins des avatars (384 sur 384). Le lapin a un brin de houx : ses longues oreilles gênent le bonnet. */
private val COIFFES_AVATARS = mapOf(
    Avatar.HERISSON to Coiffe(true, 193f, 258f, 52f, -8f),
    Avatar.SOURIS to Coiffe(true, 192f, 156f, 46f, -8f),
    Avatar.OURS to Coiffe(true, 195f, 196f, 50f, -8f),
    Avatar.RENARD to Coiffe(true, 185f, 134f, 44f, -6f),
    Avatar.CHOUETTE to Coiffe(true, 219f, 157f, 46f, -8f),
    Avatar.LAPIN to Coiffe(false, 206f, 184f, 30f, 0f),
    Avatar.TORTUE to Coiffe(true, 205f, 160f, 30f, -10f),
    Avatar.ECUREUIL to Coiffe(true, 203f, 213f, 44f, -8f),
)

/** Sur les bustes des pilotes du hangar (160 sur 160). */
private val COIFFES_PILOTES = mapOf(
    Avatar.HERISSON to Coiffe(true, 76f, 52f, 46f, -8f),
    Avatar.SOURIS to Coiffe(true, 79f, 60f, 44f, -8f),
    Avatar.OURS to Coiffe(true, 80f, 62f, 46f, -8f),
    Avatar.RENARD to Coiffe(true, 80f, 55f, 42f, -6f),
    Avatar.CHOUETTE to Coiffe(true, 80f, 59f, 46f, -8f),
    Avatar.LAPIN to Coiffe(false, 80f, 58f, 28f, 0f),
    Avatar.TORTUE to Coiffe(true, 80f, 58f, 44f, -8f),
    Avatar.ECUREUIL to Coiffe(true, 81f, 61f, 42f, -8f),
)

/** Le bonnet (ou le houx) d'un avatar, par-dessus son dessin de départ (même taille que le dessin). */
@Composable
fun CoiffeDeNoelAvatar(avatar: Avatar, modifier: Modifier = Modifier) {
    val c = COIFFES_AVATARS[avatar] ?: return
    Canvas(modifier) { dessinerCoiffe(c, size.width / 384f) }
}

/** Le bonnet (ou le houx) d'un pilote du hangar, par-dessus son buste (même place, même taille). */
@Composable
fun CoiffeDeNoelPilote(avatar: Avatar, modifier: Modifier = Modifier) {
    val c = COIFFES_PILOTES[avatar] ?: return
    Canvas(modifier) { dessinerCoiffe(c, size.width / 160f) }
}

private fun DrawScope.dessinerCoiffe(c: Coiffe, echelle: Float) {
    val centre = Offset(c.x * echelle, c.y * echelle)
    if (c.bonnet) bonnetDeNoel(centre, c.largeur * echelle, c.angle) else brinDeHoux(centre, c.largeur * echelle, c.angle)
}

/** Un bonnet de Noël : bande de fourrure centrée en [centre], large de [largeur], pointe tombant à droite. */
fun DrawScope.bonnetDeNoel(centre: Offset, largeur: Float, angle: Float) {
    val s = largeur
    withTransform({
        translate(centre.x, centre.y)
        rotate(angle, pivot = Offset.Zero)
    }) {
        val cone = Path().apply {
            moveTo(-0.46f * s, -0.06f * s)
            cubicTo(-0.40f * s, -0.72f * s, 0.12f * s, -1.02f * s, 0.54f * s, -0.80f * s)
            cubicTo(0.74f * s, -0.70f * s, 0.82f * s, -0.52f * s, 0.76f * s, -0.34f * s)
            cubicTo(0.66f * s, -0.40f * s, 0.58f * s, -0.52f * s, 0.40f * s, -0.56f * s)
            cubicTo(0.46f * s, -0.38f * s, 0.48f * s, -0.22f * s, 0.46f * s, -0.06f * s)
            close()
        }
        drawPath(cone, ROUGE_BONNET)
        val pli = Path().apply {
            moveTo(-0.10f * s, -0.10f * s)
            cubicTo(-0.06f * s, -0.50f * s, 0.14f * s, -0.74f * s, 0.40f * s, -0.78f * s)
            cubicTo(0.20f * s, -0.66f * s, 0.06f * s, -0.44f * s, 0.06f * s, -0.10f * s)
            close()
        }
        drawPath(pli, ROUGE_FONCE, alpha = 0.35f)
        val bande = Size(1.12f * s, 0.30f * s)
        val coinBande = Offset(-0.56f * s, -0.15f * s)
        drawRoundRect(FOURRURE, coinBande, bande, CornerRadius(0.15f * s))
        drawRoundRect(GRIS_FOURRURE, coinBande, bande, CornerRadius(0.15f * s), style = Stroke(0.03f * s))
        val pompon = Offset(0.78f * s, -0.33f * s)
        drawCircle(FOURRURE, 0.15f * s, pompon)
        drawCircle(GRIS_FOURRURE, 0.15f * s, pompon, style = Stroke(0.03f * s))
    }
}

/** Un brin de houx : deux feuilles dentelées et trois baies, centré en [centre], large de [largeur]. */
fun DrawScope.brinDeHoux(centre: Offset, largeur: Float, angle: Float) {
    val s = largeur
    withTransform({
        translate(centre.x, centre.y)
        rotate(angle, pivot = Offset.Zero)
    }) {
        for (sens in listOf(-1f, 1f)) {
            // Le bord du haut puis celui du bas, festonnés entre cinq pointes.
            val n = 4
            val haut = List(n + 1) { k ->
                val t = k / n.toFloat()
                Offset(sens * (0.06f + 0.46f * t), -0.20f * sin(PI.toFloat() * t) - 0.02f)
            }
            val bas = List(n + 1) { k ->
                val t = (n - k) / n.toFloat()
                Offset(sens * (0.06f + 0.46f * t), 0.16f * sin(PI.toFloat() * t) + 0.02f)
            }
            val feuille = Path().apply {
                moveTo(haut[0].x * s, haut[0].y * s)
                festons(haut, 0.07f, s)
                festons(bas, -0.07f, s)
                close()
            }
            drawPath(feuille, VERT_HOUX)
            drawPath(feuille, VERT_FONCE, style = Stroke(0.025f * s))
        }
        for ((x, y) in listOf(-0.06f to -0.06f, 0.07f to -0.04f, 0f to 0.08f)) {
            drawCircle(BAIE, 0.10f * s, Offset(x * s, y * s))
        }
    }
}

/** Relie les [points] (en unités de [s]) par des arcs creusés de [creux] vers l'intérieur de la feuille. */
private fun Path.festons(points: List<Offset>, creux: Float, s: Float) {
    for (i in 0 until points.size - 1) {
        val a = points[i]
        val b = points[i + 1]
        if (i == 0) lineTo(a.x * s, a.y * s)
        val c = Offset((a.x + b.x) / 2, (a.y + b.y) / 2 + creux)
        // La courbe quadratique (a, c, b) écrite en cubique : mêmes points, mêmes tangentes.
        cubicTo(
            (a.x + 2f / 3f * (c.x - a.x)) * s, (a.y + 2f / 3f * (c.y - a.y)) * s,
            (b.x + 2f / 3f * (c.x - b.x)) * s, (b.y + 2f / 3f * (c.y - b.y)) * s,
            b.x * s, b.y * s,
        )
    }
}

// ---------- La guirlande lumineuse ----------

/** Une guirlande d'ampoules de couleur, accrochée en trois festons, qui scintillent. */
@Composable
fun Guirlande(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "guirlande")
    val phase by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "scintillement",
    )
    Canvas(modifier.fillMaxWidth().height(30.dp)) {
        val festons = 3
        val haut = 4.dp.toPx()
        val creux = 22.dp.toPx()
        var i = 0
        for (k in 0 until festons) {
            val x0 = size.width * k / festons
            val x1 = size.width * (k + 1) / festons
            val xm = (x0 + x1) / 2
            // Le feston : une parabole (en courbe de Bézier cubique) entre deux points d'attache.
            val fil = Path().apply {
                moveTo(x0, haut)
                cubicTo(x0 + (xm - x0) * 2f / 3f, haut + (creux - haut) * 2f / 3f, x1 - (x1 - xm) * 2f / 3f, haut + (creux - haut) * 2f / 3f, x1, haut)
            }
            drawPath(fil, FIL, style = Stroke(1.6.dp.toPx()))
            val ampoules = 4
            for (j in 0 until ampoules) {
                val u = (j + 0.5f) / ampoules
                val x = (1 - u) * (1 - u) * x0 + 2 * (1 - u) * u * xm + u * u * x1
                val y = (1 - u) * (1 - u) * haut + 2 * (1 - u) * u * creux + u * u * haut
                val couleur = AMPOULES[i % AMPOULES.size]
                val eclat = 0.55f + 0.45f * (0.5f + 0.5f * sin(2f * PI.toFloat() * (phase + i * 0.37f)))
                drawRoundRect(FIL, Offset(x - 2.2.dp.toPx(), y - 1.dp.toPx()), Size(4.4.dp.toPx(), 4.dp.toPx()), CornerRadius(1.dp.toPx()))
                drawOval(couleur.copy(alpha = eclat), Offset(x - 3.6.dp.toPx(), y + 2.8.dp.toPx()), Size(7.2.dp.toPx(), 10.4.dp.toPx()))
                drawOval(Color.White.copy(alpha = 0.6f * eclat), Offset(x - 2.2.dp.toPx(), y + 4.7.dp.toPx()), Size(2.dp.toPx(), 3.6.dp.toPx()))
                i++
            }
        }
    }
}

// ---------- La couronne de l'Avent ----------

/**
 * La couronne de l'Avent : quatre bougies (trois violettes, la troisième rose, celle du dimanche de
 * Gaudete), une de plus allumée chaque dimanche ; la bougie blanche du milieu à partir de la veille de Noël.
 */
@Composable
fun CouronneDeLAvent(jour: LocalDate, modifier: Modifier = Modifier) {
    val allumees = Noel.bougiesAllumees(jour)
    val blanche = Noel.bougieDeNoel(jour)
    val t = rememberInfiniteTransition(label = "flammes")
    val vacille by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "vacille",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val u = w / 120f
        val cx = w / 2
        val cy = h * 0.66f
        val rx = w * 0.38f
        val ry = h * 0.20f
        // L'ordre d'allumage : devant à gauche, derrière à gauche, derrière à droite (la rose), devant à droite.
        val places = listOf(140f to VIOLET, 235f to VIOLET, 305f to ROSE, 40f to VIOLET)

        fun anneau(debut: Float, fin: Float) {
            val n = 30
            for (k in 0 until n) {
                val th = Math.toRadians((debut + (fin - debut) * (k + 0.5f) / n).toDouble())
                val x = cx + rx * cos(th).toFloat()
                val y = cy + ry * sin(th).toFloat()
                val tangente = Math.toDegrees(atan2(ry * cos(th), -rx * sin(th))).toFloat()
                listOf(-6f to 30f, 6f to -30f, -2f to 12f, 2f to -12f, 0f to 0f).forEachIndexed { j, (dr, da) ->
                    brin(
                        Offset(x + dr * u * cos(th).toFloat(), y + dr * u * sin(th).toFloat() * 0.55f),
                        tangente + da,
                        15f * u,
                        VERTS_SAPIN[(k + j) % VERTS_SAPIN.size],
                    )
                }
            }
            for (k in 0 until 5) {
                val th = Math.toRadians((debut + (fin - debut) * (k + 0.5f) / 5).toDouble())
                drawCircle(BAIE, 2.6f * u, Offset(cx + rx * cos(th).toFloat() * 1.02f, cy + ry * sin(th).toFloat() * 1.15f))
            }
        }

        fun bougie(x: Float, y: Float, hauteur: Float, largeur: Float, cire: Color, allumee: Boolean, decalage: Float) {
            val hb = hauteur * u
            val lb = largeur * u
            drawRoundRect(cire, Offset(x - lb / 2, y - hb), Size(lb, hb), CornerRadius(2f * u))
            if (cire == CIRE_BLANCHE) drawRoundRect(Color(0xFFE6DCC3), Offset(x - lb / 2, y - hb), Size(lb, hb), CornerRadius(2f * u), style = Stroke(0.8f * u))
            drawOval(Color.White.copy(alpha = 0.35f), Offset(x - lb / 2, y - hb - 1.6f * u), Size(lb, 3.2f * u))
            drawLine(Color(0xFF3A2E2A), Offset(x, y - hb), Offset(x, y - hb - 3f * u), strokeWidth = 1.2f * u)
            if (!allumee) return
            val fy = y - hb - 3f * u
            // La flamme vacille un peu, chacune à son rythme ; celle de la bougie de Noël est un peu plus grande.
            val v = sin(2f * PI.toFloat() * (vacille + decalage))
            val f = if (cire == CIRE_BLANCHE) 12f / 11f else 1f
            val hf = (11f + 1.2f * v) * f * u
            drawCircle(LUEUR.copy(alpha = 0.35f), 6.5f * f * u, Offset(x, fy - 5f * u))
            val flamme = Path().apply {
                moveTo(x + 0.6f * v * u, fy - hf)
                cubicTo(x + 4.5f * f * u, fy - hf * 0.45f, x + 3.5f * f * u, fy, x, fy)
                cubicTo(x - 3.5f * f * u, fy, x - 4.5f * f * u, fy - hf * 0.45f, x + 0.6f * v * u, fy - hf)
                close()
            }
            drawPath(flamme, FLAMME)
            val coeur = Path().apply {
                moveTo(x, fy - 6f * u)
                cubicTo(x + 2f * u, fy - 3f * u, x + 1.6f * u, fy, x, fy)
                cubicTo(x - 1.6f * u, fy, x - 2f * u, fy - 3f * u, x, fy - 6f * u)
                close()
            }
            drawPath(coeur, COEUR_FLAMME)
        }

        fun place(angle: Float) = Math.toRadians(angle.toDouble()).let { Offset(cx + rx * cos(it).toFloat(), cy + ry * sin(it).toFloat()) }

        // Derrière d'abord, puis le devant de la couronne, puis les bougies de devant.
        anneau(180f, 360f)
        places.forEachIndexed { i, (angle, cire) ->
            if (sin(Math.toRadians(angle.toDouble())) < 0) {
                val p = place(angle)
                bougie(p.x, p.y, 24f, 9f, cire, i < allumees, i * 0.27f)
            }
        }
        if (blanche) bougie(cx, cy - ry * 0.15f, 30f, 10f, CIRE_BLANCHE, true, 0.5f)
        anneau(0f, 180f)
        places.forEachIndexed { i, (angle, cire) ->
            if (sin(Math.toRadians(angle.toDouble())) >= 0) {
                val p = place(angle)
                bougie(p.x, p.y, 26f, 9f, cire, i < allumees, i * 0.27f)
            }
        }
    }
}

/** Un brin de sapin de la couronne : un losange allongé. */
private fun DrawScope.brin(centre: Offset, angle: Float, longueur: Float, couleur: Color) {
    val a = Math.toRadians(angle.toDouble())
    val dx = (cos(a) * longueur / 2).toFloat()
    val dy = (sin(a) * longueur / 2).toFloat()
    val nx = (-sin(a) * longueur * 0.22f).toFloat()
    val ny = (cos(a) * longueur * 0.22f).toFloat()
    val p = Path().apply {
        moveTo(centre.x - dx, centre.y - dy)
        lineTo(centre.x + nx, centre.y + ny)
        lineTo(centre.x + dx, centre.y + dy)
        lineTo(centre.x - nx, centre.y - ny)
        close()
    }
    drawPath(p, couleur)
}

/** Sur l'accueil de l'enfant : la couronne de l'Avent et le petit mot du jour. */
@Composable
fun CarteDeNoel(jour: LocalDate, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.88f),
        contentColor = Encre,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            CouronneDeLAvent(jour, Modifier.size(width = 108.dp, height = 76.dp))
            Spacer(Modifier.width(8.dp))
            Text(Noel.message(jour), style = MaterialTheme.typography.titleMedium, color = Encre, modifier = Modifier.weight(1f))
        }
    }
}
