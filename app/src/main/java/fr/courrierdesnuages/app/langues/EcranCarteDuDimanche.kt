package fr.courrierdesnuages.app.langues

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.courrierdesnuages.app.cartes.rememberAtlasMonde
import fr.courrierdesnuages.app.data.Profil
import fr.courrierdesnuages.app.italien.RectoCarte
import fr.courrierdesnuages.app.monde.RectoMonde
import fr.courrierdesnuages.app.monde.carteMonde
import fr.courrierdesnuages.app.ui.AppViewModel
import fr.courrierdesnuages.app.ui.composants.BarreRetour
import fr.courrierdesnuages.app.ui.composants.BoutonPrincipal
import fr.courrierdesnuages.app.ui.composants.Etincelles
import fr.courrierdesnuages.app.ui.composants.PetiteCartePostale
import fr.courrierdesnuages.app.ui.theme.Andika
import fr.courrierdesnuages.app.ui.theme.Encre
import fr.courrierdesnuages.app.ui.theme.EncreDouce
import kotlinx.coroutines.delay

/**
 * Le dimanche, jour des récompenses : le pigeon voyageur (italien) ou Mister Owl (anglais) arrive,
 * annonce le résultat de la semaine, puis la carte postale apparaît et se retourne.
 */
@Composable
fun EcranCarteDuDimanche(vm: AppViewModel, profil: Profil, langue: Langue, lundi: String) {
    val messager = messagerDe(langue)
    var idCarte by remember { mutableStateOf<String?>(null) }
    var verifie by remember { mutableStateOf(false) }
    // Le pourcentage annoncé : celui du moment où la carte arrive.
    val pourcentage = remember(lundi, langue) { vm.bilanDeLaSemaine(profil, langue, lundi).pourcentage }
    LaunchedEffect(langue, lundi) {
        idCarte = vm.recevoirCarteDuDimanche(profil, langue, lundi)
        verifie = true
    }
    Column(Modifier.fillMaxSize()) {
        BarreRetour("Ta carte de la semaine", onRetour = { vm.retour() })
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val id = idCarte
            when {
                !verifie -> Unit
                id == null -> {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Pas de carte à recevoir pour cette semaine.",
                        style = MaterialTheme.typography.titleMedium,
                        color = EncreDouce,
                        textAlign = TextAlign.Center,
                    )
                }
                else -> {
                    AnnonceCarteDeLaSemaine(messager, pourcentage) { m ->
                        when (langue) {
                            Langue.ITALIEN -> vm.carte(id)?.let { RectoCarte(it, m) }
                            Langue.ANGLAIS -> carteMonde(id)?.let { RectoMonde(it, rememberAtlasMonde(), m) }
                        }
                    }
                    Text(
                        "${messager.nom} t'apporte ${messager.recompense} : 5 séances ou plus, et au moins 90 % de réussite cette semaine.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Encre,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    BoutonPrincipal(
                        texte = "Voir ma carte",
                        onClick = { vm.voirCarteDuDimanche(profil, langue, id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * L'annonce : le messager arrive de la gauche, dit le pourcentage de la semaine dans une bulle,
 * puis la carte arrive de dos et se retourne sur son recto.
 */
@Composable
fun AnnonceCarteDeLaSemaine(messager: Messager, pourcentage: Int, recto: @Composable (Modifier) -> Unit) {
    val arrivee = remember { Animatable(0f) }
    val bulle = remember { Animatable(0f) }
    val retournement = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        arrivee.animateTo(1f, tween(1100, easing = LinearOutSlowInEasing))
        bulle.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        delay(500)
        retournement.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    val vol = rememberInfiniteTransition(label = "vol")
    val bascule by vol.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "bascule",
    )
    BoxWithConstraints(Modifier.fillMaxWidth().height(176.dp)) {
        val largeurImage = 150.dp
        val xFin = (maxWidth - largeurImage) / 2 - 56.dp
        val x = -largeurImage + (xFin + largeurImage) * arrivee.value
        Image(
            painterResource(messager.image),
            contentDescription = messager.nom,
            modifier = Modifier
                .offset { IntOffset(x.roundToPx(), (30.dp + 5.dp * bascule).roundToPx()) }
                .size(width = largeurImage, height = 132.dp),
        )
        BulleDeParole(
            "$pourcentage % de réussite cette semaine !",
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp)
                .widthIn(max = 190.dp)
                .graphicsLayer {
                    val p = bulle.value
                    scaleX = p
                    scaleY = p
                    alpha = p.coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0.1f, 1f)
                },
        )
    }
    Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
        val p = retournement.value
        if (p >= 1f) Etincelles(Modifier.width(320.dp).height(230.dp), graine = 5)
        // La carte arrive de dos, puis se retourne : à mi-chemin, on voit son recto.
        val angle = 180f * (1f - p)
        val couche = Modifier
            .width(280.dp)
            .graphicsLayer {
                alpha = if (p <= 0f) 0f else 1f
                rotationY = if (angle > 90f) angle - 180f else angle
                scaleX = 0.5f + 0.5f * p
                scaleY = 0.5f + 0.5f * p
                cameraDistance = 16f * density
            }
        if (angle > 90f) {
            PetiteCartePostale(couche.height(182.dp))
        } else {
            recto(couche)
        }
    }
}

/** Une bulle de bande dessinée, la pointe en bas à gauche (vers le messager). */
@Composable
private fun BulleDeParole(texte: String, modifier: Modifier = Modifier) {
    Box(modifier) {
        Column {
            Box(
                Modifier
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(2.dp, Encre, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    texte,
                    style = TextStyle(fontFamily = Andika, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Encre),
                    textAlign = TextAlign.Center,
                )
            }
            Canvas(Modifier.padding(start = 22.dp).size(20.dp, 14.dp)) {
                val pointe = Path().apply {
                    moveTo(0f, -2f)
                    lineTo(size.width, -2f)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(pointe, Color.White)
                drawLine(Encre, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 2.dp.toPx())
                drawLine(Encre, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 2.dp.toPx())
            }
        }
    }
}
