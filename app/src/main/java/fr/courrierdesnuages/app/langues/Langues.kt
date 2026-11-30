package fr.courrierdesnuages.app.langues

import fr.courrierdesnuages.app.data.CARTES_ITALIE
import fr.courrierdesnuages.app.data.CARTES_MONDE
import fr.courrierdesnuages.app.data.Matiere
import fr.courrierdesnuages.app.data.Mots
import fr.courrierdesnuages.app.data.REVISIONS_ANGLAIS
import fr.courrierdesnuages.app.data.REVISIONS_ITALIEN
import fr.courrierdesnuages.app.data.Seance
import fr.courrierdesnuages.app.italien.CarteGagnee
import fr.courrierdesnuages.app.italien.Semaines
import java.time.LocalDate
import kotlin.math.floor
import kotlin.random.Random

/**
 * Les langues étrangères. Elles marchent toutes de la même façon (des mots jour par jour, communs
 * aux enfants, et une carte postale pour une semaine sans faute) ; chacune a son messager et son album.
 */
enum class Langue(
    val matiere: String,
    /** « Italien », « Anglais ». */
    val nom: String,
    /** « d'italien », « d'anglais » : « les mots d'italien ». */
    val deLaLangue: String,
    /** « italien », « anglais » : « le mot italien ». */
    val adjectif: String,
    /** La collection des semaines de mots dans la base. */
    val collectionSemaines: String,
    /** La collection des mots à revoir de chaque enfant. */
    val collectionRevisions: String,
    /** La collection des cartes postales gagnées par chaque enfant. */
    val collectionCartes: String,
    /** Écrit sur la tuile de l'accueil. */
    val symbole: String,
    /** Les touches d'accents du clavier. */
    val accents: List<String>,
) {
    ITALIEN(Matiere.ITALIEN, "Italien", "d'italien", "italien", "italien", REVISIONS_ITALIEN, CARTES_ITALIE, "Ciao", listOf("à", "è", "é", "ì", "ò", "ù")),
    ANGLAIS(Matiere.ANGLAIS, "Anglais", "d'anglais", "anglais", "anglais", REVISIONS_ANGLAIS, CARTES_MONDE, "Hello", emptyList());

    companion object {
        fun depuisMatiere(matiere: String): Langue? = entries.firstOrNull { it.matiere == matiere }
    }
}

/** Comment l'enfant répond pour un mot, au choix du parent. */
enum class ModeReponse(val cle: String, val nom: String, val explication: String) {
    VIGNETTES("vignettes", "Vignettes", "choisir parmi 4 mots de la semaine"),
    TRADUCTION("traduction", "Écrire", "écrire le mot au clavier"),
    LETTRES("lettres", "Lettres", "remettre les lettres dans l'ordre");

    companion object {
        fun depuisCle(cle: String?): ModeReponse = entries.firstOrNull { it.cle == cle } ?: VIGNETTES
    }
}

/** Un mot de vocabulaire : le français affiché, la traduction à trouver, et la façon de la trouver. */
data class MotLangue(val francais: String, val traduction: String, val mode: ModeReponse = ModeReponse.VIGNETTES) {
    /** La forme enregistrée dans les séances : « le chat|il gatto ». */
    val code: String get() = "${Mots.normaliser(francais)}|${Mots.normaliser(traduction)}"

    val complet: Boolean get() = francais.isNotBlank() && traduction.isNotBlank()

    companion object {
        fun lire(code: String, mode: ModeReponse = ModeReponse.VIGNETTES): MotLangue? {
            val morceaux = code.split('|')
            return if (morceaux.size == 2) MotLangue(morceaux[0], morceaux[1], mode) else null
        }
    }
}

/** Au plus 10 mots par jour. */
const val MOTS_PAR_JOUR = 10

/** Les signes que l'enfant ne peut pas taper : le clavier n'a que les lettres, l'apostrophe et le tiret. */
private val PONCTUATION = Regex("[.,;:!?¡¿…\"«»“”()\\[\\]]")

/** Une réponse sans la ponctuation que le clavier n'a pas : « How are you? » devient « How are you ». */
fun sansPonctuation(texte: String): String = Mots.normaliser(texte.replace(PONCTUATION, " "))

/** Les façons de dire acceptées : « Hi / Hello » en donne deux, sans ponctuation. */
val MotLangue.variantes: List<String>
    get() = traduction.split('/').map { sansPonctuation(it) }.filter { it.isNotEmpty() }
        .ifEmpty { listOf(Mots.normaliser(traduction)) }

/** Ce que l'enfant écrit ou reconstitue avec les lettres : la première façon de dire, sans ponctuation. */
val MotLangue.aEcrire: String get() = variantes.first()

/**
 * Juste si la saisie est l'une des façons de dire (« My name is » pour « My name is… », « Hi » ou
 * « Hello » pour « Hi / Hello »). Les accents comptent, pas les majuscules ni la ponctuation.
 */
fun MotLangue.accepte(saisie: String): Boolean {
    val propre = sansPonctuation(saisie)
    return variantes.any { Mots.identiques(propre, it) }
}

/**
 * Les mots d'une semaine, jour par jour (1 = lundi … 7 = dimanche), communs aux trois enfants.
 * [lundi] au format 2026-11-16.
 */
data class SemaineLangue(val lundi: String, val jours: Map<Int, List<MotLangue>>) {
    fun motsDuJour(numero: Int): List<MotLangue> = jours[numero].orEmpty().filter { it.complet }

    /** Tous les mots de la semaine, du lundi au dimanche, sans doublon. */
    val tous: List<MotLangue> get() = (1..7).flatMap { motsDuJour(it) }.distinctBy { it.code }

    /** La façon de répondre choisie pour un mot de la semaine. */
    fun mode(code: String): ModeReponse? = tous.firstOrNull { it.code == code }?.mode
}

/** Le bilan d'une semaine de langue : séances terminées, mots faits et points obtenus. */
data class BilanSemaine(val seances: Int, val mots: Int, val points: Double) {
    /** Le pourcentage de réussite, arrondi en dessous (89,6 % s'affiche 89 %, comme il ne suffit pas). */
    val pourcentage: Int get() = if (mots == 0) 0 else floor(points * 100.0 / mots + 1e-9).toInt()
    val assezDeSeances: Boolean get() = seances >= RecompenseLangue.SEANCES_POUR_LA_CARTE
    val assezDeReussite: Boolean get() = mots > 0 && points + 1e-9 >= RecompenseLangue.REUSSITE_POUR_LA_CARTE * mots

    /** La carte postale du dimanche est gagnée. */
    val carteGagnee: Boolean get() = assezDeSeances && assezDeReussite
}

object RecompenseLangue {

    /**
     * Les mots de la séance d'un jour : ceux du jour, ceux des jours d'avant dans la semaine qui n'ont
     * pas encore été travaillés (un soir sans séance n'est pas une faute : ses mots attendent), et ceux
     * qui n'ont pas été sus du premier coup, qui reviennent.
     */
    fun motsDuSoir(
        semaine: SemaineLangue?,
        jour: LocalDate,
        seancesDeLaSemaine: List<Seance>,
        aRevoir: List<MotLangue>,
    ): List<MotLangue> {
        val numero = Semaines.numeroDuJour(jour)
        val travailles = seancesDeLaSemaine.flatMap { s -> s.resultats.map { it.mot } }.toSet()
        val duJour = semaine?.motsDuJour(numero).orEmpty()
        val enAttente = if (semaine == null) {
            emptyList()
        } else {
            (1 until numero).flatMap { semaine.motsDuJour(it) }.filter { it.code !in travailles }
        }
        val vus = HashSet<String>()
        return (duJour + enAttente + aRevoir).filter { vus.add(it.code) }
    }

    /** Pour la carte du dimanche : au moins 5 séances dans la semaine (décidé le 30 novembre)… */
    const val SEANCES_POUR_LA_CARTE = 5

    /** … et au moins 90 % de réussite sur les mots de la semaine qui ont été faits. */
    const val REUSSITE_POUR_LA_CARTE = 0.9

    /** La première semaine de la carte du dimanche : les semaines d'avant ont eu la règle de la semaine sans faute. */
    const val PREMIERE_SEMAINE_DU_DIMANCHE = "2026-11-30"

    /**
     * Le bilan d'une semaine de langue, du lundi au dimanche : les séances terminées (une par jour au
     * plus), et les mots de la semaine déjà faits avec les points de la première fois où chacun a été
     * demandé. Un mot pas encore fait ne compte pas ; les mots à revoir des semaines d'avant non plus.
     */
    fun bilan(semaine: SemaineLangue?, seancesDeLaSemaine: List<Seance>): BilanSemaine {
        val mots = semaine?.tous?.map { it.code }?.toSet().orEmpty()
        val premiereFois = LinkedHashMap<String, Double>()
        for (s in seancesDeLaSemaine.sortedBy { it.soir }) {
            for (r in s.resultats) if (r.mot in mots) premiereFois.putIfAbsent(r.mot, r.points)
        }
        val seances = seancesDeLaSemaine.filter { it.terminee }.map { it.soir }.toSet().size
        return BilanSemaine(seances, premiereFois.size, premiereFois.values.sum())
    }

    /** Le dimanche est le jour des récompenses : la carte d'une semaine se reçoit à partir de son dimanche. */
    fun dimancheVenu(lundi: String, aujourdhui: LocalDate): Boolean =
        runCatching { !aujourdhui.isBefore(LocalDate.parse(lundi).plusDays(6)) }.getOrDefault(false)

    /**
     * Les semaines dont la carte peut se recevoir aujourd'hui : la semaine en cours le dimanche, et
     * la semaine d'avant (pour un enfant qui n'a pas ouvert l'appli dimanche).
     */
    fun semainesARecompenser(aujourdhui: LocalDate): List<String> {
        val lundi = Semaines.lundi(aujourdhui)
        val avant = lundi.minusWeeks(1).toString()
        val semaines = if (dimancheVenu(lundi.toString(), aujourdhui)) listOf(avant, lundi.toString()) else listOf(avant)
        return semaines.filter { it >= PREMIERE_SEMAINE_DU_DIMANCHE }
    }

    /** Une carte au hasard parmi celles que l'enfant n'a pas encore. */
    fun <T> tirer(toutes: List<T>, id: (T) -> String, gagnees: List<CarteGagnee>, hasard: Random = Random.Default): T? {
        val dejaLa = gagnees.map { it.idCarte }.toSet()
        return toutes.filter { id(it) !in dejaLa }.randomOrNull(hasard)
    }
}
