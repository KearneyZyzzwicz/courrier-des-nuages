package fr.courrierdesnuages.app.dictee

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import fr.courrierdesnuages.app.son.Sons
import fr.courrierdesnuages.app.ui.composants.Etincelles
import fr.courrierdesnuages.app.ui.composants.PetiteCartePostale
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * La fin d'une dictée récompensée : le Petit Avion traverse l'écran avec sa banderole
 * (« 2 cartes de France ! ») et lâche les cartes, qui tombent en tournoyant devant l'enfant.
 */
@Composable
fun AnnonceCartesFrance(nombre: Int, sons: Sons, modifier: Modifier = Modifier) {
    val texte = if (nombre > 1) "$nombre cartes de France !" else "Une carte de France !"
    val chutes = remember(nombre) { List(nombre) { Animatable(0f) } }
    var posees by remember { mutableStateOf(false) }
    LaunchedEffect(nombre) {
        // L'avion ralentit au milieu de l'écran au bout de 0,7 s : c'est là qu'il lâche les cartes.
        delay(750)
        coroutineScope {
            chutes.forEachIndexed { i, chute ->
                launch {
                    delay(i * 300L)
                    chute.animateTo(1f, tween(1300, easing = FastOutSlowInEasing))
                }
            }
        }
        posees = true
        sons.coupDeTampon()
    }
    // Si l'enfant quitte l'écran pendant le passage, le moteur s'arrête aussi.
    DisposableEffect(Unit) { onDispose { sons.arreterMoteur() } }
    Box(modifier.fillMaxWidth().height(320.dp)) {
        PassageAvion(
            mot = texte,
            passage = 1,
            onDebut = { sons.demarrerMoteur() },
            onFini = { sons.arreterMoteur() },
            modifier = Modifier.align(Alignment.TopCenter),
        )
        if (posees) {
            Etincelles(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(150.dp))
        }
        chutes.forEachIndexed { i, chute ->
            val ecart = when {
                nombre == 1 -> 0f
                i == 0 -> -56f
                else -> 56f
            }
            val inclinaison = when {
                nombre == 1 -> -4f
                i == 0 -> -9f
                else -> 8f
            }
            PetiteCartePostale(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 104.dp)
                    .size(width = 104.dp, height = 72.dp)
                    .graphicsLayer {
                        val p = chute.value
                        alpha = (p * 5f).coerceAtMost(1f)
                        translationX = (ecart * p).dp.toPx()
                        translationY = (136 * p).dp.toPx()
                        rotationZ = inclinaison - 540f * (1f - p)
                        rotationY = 720f * (1f - p)
                        cameraDistance = 14f * density
                        scaleX = 0.55f + 0.45f * p
                        scaleY = 0.55f + 0.45f * p
                    },
            )
        }
    }
}
