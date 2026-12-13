package fr.courrierdesnuages.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.courrierdesnuages.app.langues.EcranCarteDuDimanche
import fr.courrierdesnuages.app.langues.EtapeLangue
import fr.courrierdesnuages.app.langues.RecompenseLangue
import fr.courrierdesnuages.app.italien.Semaines
import java.time.LocalDate
import fr.courrierdesnuages.app.calcul.EcranTriDesColis
import fr.courrierdesnuages.app.dictee.EcranDictee
import fr.courrierdesnuages.app.france.EcranAlbumFrance
import fr.courrierdesnuages.app.france.EcranCarteDepartement
import fr.courrierdesnuages.app.france.EcranEpinglerDepartement
import fr.courrierdesnuages.app.france.departement
import fr.courrierdesnuages.app.hangar.EcranHangar
import fr.courrierdesnuages.app.hangar.EcranPieceOfferte
import fr.courrierdesnuages.app.italien.EcranAlbum
import fr.courrierdesnuages.app.italien.EcranCartePostale
import fr.courrierdesnuages.app.italien.EcranEpingler
import fr.courrierdesnuages.app.langues.EcranLangue
import fr.courrierdesnuages.app.monde.EcranAlbumMonde
import fr.courrierdesnuages.app.monde.EcranCarteMonde
import fr.courrierdesnuages.app.monde.EcranEpinglerMonde
import fr.courrierdesnuages.app.monde.carteMonde
import fr.courrierdesnuages.app.noel.Noel
import fr.courrierdesnuages.app.suivi.EcranClassement
import fr.courrierdesnuages.app.suivi.EcranSuivi
import fr.courrierdesnuages.app.suivi.EcranTournee
import fr.courrierdesnuages.app.ui.composants.FondCiel
import fr.courrierdesnuages.app.ui.ecrans.EcranAccueilEnfant
import fr.courrierdesnuages.app.ui.ecrans.EcranChoixProfil
import fr.courrierdesnuages.app.ui.ecrans.EcranCodeEnfant
import fr.courrierdesnuages.app.ui.ecrans.EcranCodeParent
import fr.courrierdesnuages.app.ui.ecrans.EcranEspaceParent
import fr.courrierdesnuages.app.ui.ecrans.EcranFicheEnfant
import fr.courrierdesnuages.app.ui.ecrans.EcranNouveauCodeParent
import fr.courrierdesnuages.app.ui.ecrans.EcranRelier
import fr.courrierdesnuages.app.ui.parent.EcranCeSoir
import fr.courrierdesnuages.app.ui.parent.EcranImportLangue
import fr.courrierdesnuages.app.ui.parent.EcranLectureListe
import fr.courrierdesnuages.app.ui.parent.EcranMotsLangue
import fr.courrierdesnuages.app.ui.parent.EcranNouvelleCarte

@Composable
fun Racine(vm: AppViewModel = viewModel()) {
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.passeEnArrierePlan() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.revientAuPremierPlan() }

    val ecran = vm.ecran
    BackHandler(enabled = ecran != Ecran.Relier && ecran != Ecran.ChoixProfil) { vm.retour() }

    // La neige de Noël tombe derrière les écrans, sauf pendant les exercices, pour ne pas distraire.
    val neige = Noel.actif(LocalDate.now()) &&
        ecran !is Ecran.Dictee && ecran !is Ecran.TriDesColis && ecran !is Ecran.SeanceDeLangue
    FondCiel(neige = neige) {
        AnimatedContent(
            targetState = ecran,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "ecrans",
        ) { e ->
            AfficherEcran(vm, e)
        }
    }
}

@Composable
private fun AfficherEcran(vm: AppViewModel, e: Ecran) {
    when (e) {
        Ecran.Relier -> EcranRelier(vm)
        Ecran.ChoixProfil -> EcranChoixProfil(vm)
        is Ecran.CodeEnfant -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranCodeEnfant(vm, p)
        }
        Ecran.CodeDuParent -> EcranCodeParent(vm)
        is Ecran.NouveauCodeParent -> EcranNouveauCodeParent(vm, e.premiereFois)
        Ecran.EspaceParent -> EcranEspaceParent(vm)
        is Ecran.FicheEnfant -> {
            val p = vm.profil(e.idProfil)
            if (e.idProfil == null || p != null) EcranFicheEnfant(vm, p)
        }
        is Ecran.AccueilEnfant -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranAccueilEnfant(vm, p)
        }
        is Ecran.CeSoir -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranCeSoir(vm, p)
        }
        is Ecran.LectureListe -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranLectureListe(vm, p, e.image)
        }
        is Ecran.Dictee -> {
            val s = vm.seanceDictee
            if (s != null) {
                EcranDictee(
                    seance = s,
                    sons = vm.sons,
                    voix = vm.voix,
                    onQuitter = { vm.quitterDictee() },
                    onOuvrirCarte = { vm.ouvrirCarteDeLaDictee() },
                )
            }
        }
        is Ecran.TriDesColis -> {
            val s = vm.seanceCalcul
            if (s != null) {
                EcranTriDesColis(
                    seance = s,
                    sons = vm.sons,
                    onQuitter = { vm.quitterCalcul() },
                    onOuvrirHangar = { vm.ouvrirHangarDepuisCalcul() },
                )
            }
        }
        is Ecran.SeanceDeLangue -> {
            val s = vm.seanceLangue
            if (s != null) {
                val lundi = Semaines.lundi(LocalDate.parse(s.soir)).toString()
                val fini = s.etape == EtapeLangue.FIN && s.compte
                val bilan = if (fini) vm.bilanDeLaSemaine(s.profil, s.langue, lundi) else null
                EcranLangue(
                    seance = s,
                    sons = vm.sons,
                    bilan = bilan,
                    carteDuDimanche = bilan != null && bilan.carteGagnee && lundi >= RecompenseLangue.PREMIERE_SEMAINE_DU_DIMANCHE &&
                        RecompenseLangue.dimancheVenu(lundi, LocalDate.now()) && !vm.carteDeLaSemaineRecue(s.profil, s.langue, lundi),
                    onQuitter = { vm.quitterLangue() },
                    onCarteDuDimanche = { vm.ouvrirCarteDuDimancheDepuisLangue(lundi) },
                )
            }
        }
        is Ecran.CartePostaleVue -> {
            val p = vm.profil(e.idProfil)
            val carte = vm.carte(e.idCarte)
            if (p != null && carte != null) EcranCartePostale(vm, p, carte, e.nouvelle)
        }
        is Ecran.Epingler -> {
            val p = vm.profil(e.idProfil)
            val carte = vm.carte(e.idCarte)
            if (p != null && carte != null) EcranEpingler(vm, p, carte)
        }
        is Ecran.Album -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranAlbum(vm, p)
        }
        is Ecran.CarteDepartement -> {
            val p = vm.profil(e.idProfil)
            val d = departement(e.code)
            if (p != null && d != null) EcranCarteDepartement(vm, p, d, e.nouvelle)
        }
        is Ecran.EpinglerDepartement -> {
            val p = vm.profil(e.idProfil)
            val d = departement(e.code)
            if (p != null && d != null) EcranEpinglerDepartement(vm, p, d)
        }
        is Ecran.AlbumFrance -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranAlbumFrance(vm, p)
        }
        is Ecran.CarteMondeVue -> {
            val p = vm.profil(e.idProfil)
            val c = carteMonde(e.id)
            if (p != null && c != null) EcranCarteMonde(vm, p, c, e.nouvelle)
        }
        is Ecran.EpinglerMonde -> {
            val p = vm.profil(e.idProfil)
            val c = carteMonde(e.id)
            if (p != null && c != null) EcranEpinglerMonde(vm, p, c)
        }
        is Ecran.AlbumMonde -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranAlbumMonde(vm, p)
        }
        is Ecran.VoirHangar -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranHangar(vm, p)
        }
        is Ecran.RecompenseDeLangue -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranCarteDuDimanche(vm, p, e.langue, e.lundi)
        }
        is Ecran.PieceOfferte -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranPieceOfferte(vm, p)
        }
        is Ecran.MotsLangue -> EcranMotsLangue(vm, e.langue, e.lundi)
        is Ecran.ImportLangue -> EcranImportLangue(vm, e)
        Ecran.NouvelleCarte -> EcranNouvelleCarte(vm)
        is Ecran.VoirClassement -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranClassement(vm, p)
        }
        is Ecran.Tournee -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranTournee(vm, p)
        }
        is Ecran.Suivi -> {
            val p = vm.profil(e.idProfil)
            if (p != null) EcranSuivi(vm, p)
        }
    }
}
