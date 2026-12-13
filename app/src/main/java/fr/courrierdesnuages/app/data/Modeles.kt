package fr.courrierdesnuages.app.data

import androidx.annotation.DrawableRes
import fr.courrierdesnuages.app.R

/** Les huit facteurs du ciel. La clé est ce qui est enregistré dans la base. */
enum class Avatar(val cle: String, val nom: String, val engin: String, @param:DrawableRes val image: Int) {
    HERISSON("herisson", "Le hérisson", "en montgolfière", R.drawable.avatar_herisson),
    SOURIS("souris", "La souris", "en avion de papier", R.drawable.avatar_souris),
    OURS("ours", "L'ours", "en dirigeable", R.drawable.avatar_ours),
    RENARD("renard", "Le renard", "en biplan", R.drawable.avatar_renard),
    CHOUETTE("chouette", "La chouette", "en planeur", R.drawable.avatar_chouette),
    LAPIN("lapin", "Le lapin", "en hélicoptère à pédales", R.drawable.avatar_lapin),
    TORTUE("tortue", "La tortue", "en fusée", R.drawable.avatar_tortue),
    ECUREUIL("ecureuil", "L'écureuil", "en parapente", R.drawable.avatar_ecureuil);

    companion object {
        fun depuisCle(cle: String?): Avatar = entries.firstOrNull { it.cle == cle } ?: HERISSON
    }
}

val CLASSES = listOf("CP", "CE1", "CE2", "CM1", "CM2", "6e", "5e", "4e", "3e")

data class Profil(
    val id: String,
    val prenom: String,
    val classe: String,
    val avatar: Avatar,
    val codeEmpreinte: String,
    val codeSel: String,
    val ordre: Long,
    /** La liste de mots de la semaine, lue sur la feuille de l'école. */
    val liste: List<String> = emptyList(),
    /** Moment où la liste a été enregistrée (millisecondes). */
    val listeLe: Long = 0L,
    /** Les compteurs de l'année scolaire en cours (classement, médailles, tournée des îles). */
    val stats: StatsAnnee = StatsAnnee(),
    /** La collection de médailles par matière, toutes années confondues. */
    val medailles: Map<String, MedaillesGagnees> = emptyMap(),
    /** L'engin du hangar choisi pour le facteur (null : l'engin de départ de l'avatar). */
    val engin: String? = null,
    /** Les pièces du hangar offertes par le parent (elles s'ajoutent aux médailles d'or de maths). */
    val piecesOffertes: Long = 0,
    /** Les pièces offertes que l'enfant a déjà vues : les autres l'attendent sur son accueil. */
    val piecesOffertesVues: Long = 0,
) {
    fun medaillesDe(matiere: String): MedaillesGagnees = medailles[matiere] ?: MedaillesGagnees()
}

data class MedaillesGagnees(
    val or: Long = 0,
    val argent: Long = 0,
    val bronze: Long = 0,
    /** Maths : les pièces du hangar en plus de celle de chaque médaille d'or (barème du 30 novembre). */
    val piecesEnPlus: Long = 0,
) {
    val total: Long get() = or + argent + bronze
}

/** Points obtenus et points possibles d'une matière sur l'année scolaire, et médailles gagnées. */
data class StatsMatiere(
    val points: Double = 0.0,
    val possibles: Double = 0.0,
    val or: Long = 0,
    val argent: Long = 0,
    val bronze: Long = 0,
    /** Maths : les pièces du hangar en plus de celle de chaque médaille d'or (barème du 30 novembre). */
    val piecesEnPlus: Long = 0,
) {
    /** Le pourcentage de réussite, ou null tant qu'aucun jour n'a compté. */
    val pourcentage: Double? get() = if (possibles > 0.0) points * 100.0 / possibles else null
}

data class StatsAnnee(
    val francais: StatsMatiere = StatsMatiere(),
    val maths: StatsMatiere = StatsMatiere(),
    val italien: StatsMatiere = StatsMatiere(),
    val anglais: StatsMatiere = StatsMatiere(),
    /** Chaque mot écrit juste est une lettre livrée, chaque calcul juste un colis trié. */
    val livraisons: Long = 0,
    /** Vrai une fois les compteurs calculés à partir des séances déjà faites. */
    val calcule: Boolean = false,
) {
    fun matiere(m: String): StatsMatiere = when (m) {
        Matiere.MATHS -> maths
        Matiere.ITALIEN -> italien
        Matiere.ANGLAIS -> anglais
        else -> francais
    }
}

/** Le code parent n'est jamais enregistré en clair : seulement son empreinte. */
data class CodeParent(val empreinte: String, val sel: String)

/**
 * Ce que le parent envoie un soir à un enfant. [date] au format 2026-11-05. [avecCalculsARevoir] : le
 * parent ajoute (ou non) les calculs ratés à revoir à la séance de maths de ce soir (oui par défaut,
 * et pour les soirs envoyés avant que le choix existe).
 */
data class Soir(
    val date: String,
    val mots: List<String>,
    val tables: List<String>,
    val envoyeLe: Long,
    val avecCalculsARevoir: Boolean = true,
)

/** Résultat d'un mot dans une séance : 1, 0,5 ou 0 point. */
data class ResultatMot(val mot: String, val points: Double, val revision: Boolean)

object Matiere {
    const val FRANCAIS = "francais"
    const val MATHS = "maths"
    const val ITALIEN = "italien"
    const val ANGLAIS = "anglais"

    /** Les médailles sont pour le français et les maths ; les langues ont leurs cartes postales. */
    fun aDesMedailles(matiere: String): Boolean = matiere == FRANCAIS || matiere == MATHS
}

object EtatSeance {
    const val EN_COURS = "en_cours"
    const val TERMINEE = "terminee"
}

/** La séance qui compte pour un soir et une matière (la première de la journée). */
data class Seance(
    val soir: String,
    val matiere: String,
    val etat: String,
    val ordre: List<String>,
    val revisions: List<String>,
    val resultats: List<ResultatMot>,
    val debutLe: Long,
    val finLe: Long,
    /**
     * L'état d'avant des mots à revoir que la séance a changés en se terminant, pour pouvoir la
     * remettre à zéro. Null pour une séance finie avant que cette trace soit gardée.
     */
    val revisionsAvant: List<RevisionAvant>? = null,
    /**
     * La médaille enregistrée à la fin de la séance, avec la règle de ce moment-là : une séance
     * finie avant le changement de règle garde sa médaille.
     */
    val medailleEnregistree: Medaille? = null,
) {
    val id: String get() = idSeance(soir, matiere)
    val terminee: Boolean get() = etat == EtatSeance.TERMINEE
    val points: Double get() = resultats.sumOf { it.points }
    val fautes: Int get() = resultats.count { it.points < 1.0 }
    val medaille: Medaille get() = if (!terminee) Medaille.AUCUNE else medailleEnregistree ?: Medaille.pour(points, ordre.size)

    companion object {
        fun idSeance(soir: String, matiere: String) = "${soir}_$matiere"
    }
}

enum class Medaille(val cle: String) {
    OR("or"),
    ARGENT("argent"),
    BRONZE("bronze"),
    AUCUNE("");

    companion object {
        /**
         * Depuis le 20 novembre 2026 : or avec tous les points, argent s'il manque un point au plus,
         * bronze s'il en manque deux au plus.
         */
        fun pour(points: Double, total: Int): Medaille {
            if (total <= 0) return AUCUNE
            val manque = total - points
            return when {
                manque <= 0.001 -> OR
                manque <= 1.001 -> ARGENT
                manque <= 2.001 -> BRONZE
                else -> AUCUNE
            }
        }

        fun depuisCle(cle: String?): Medaille? = entries.firstOrNull { it.cle == cle }
    }
}

/** Un mot raté qui revient jusqu'à être réussi du premier coup deux jours de suite. */
data class Revision(
    val id: String,
    val mot: String,
    val reussitesDeSuite: Int,
    val dernierJour: String,
    /** Pour une langue : la façon de répondre choisie par le parent pour ce mot. */
    val mode: String = "",
)

/** Un mot à revoir tel qu'il était avant une séance ([avant] null : il n'existait pas). */
data class RevisionAvant(val cle: String, val avant: Revision?)

/** Écrit un nombre de points à la française : 8 ou 8,5. */
fun pointsEnTexte(points: Double): String =
    if (points % 1.0 == 0.0) points.toLong().toString() else points.toString().replace('.', ',')
