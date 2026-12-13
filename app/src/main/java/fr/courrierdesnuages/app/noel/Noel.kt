package fr.courrierdesnuages.app.noel

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * La surcouche de Noël (demandée par le parent le 13 décembre 2026) : de la neige derrière les
 * écrans, une guirlande, un bonnet sur les avatars et la couronne de l'Avent sur l'accueil de
 * l'enfant. Rien ne change dans le fonctionnement : ce n'est que du décor, sans pendant les séances.
 * Elle s'affiche du 1er décembre 2026 au 2 janvier 2027 inclus.
 */
object Noel {

    val DEBUT: LocalDate = LocalDate.of(2026, 12, 1)
    val FIN: LocalDate = LocalDate.of(2027, 1, 2)

    /** Le décor de Noël est là ce jour-là. */
    fun actif(jour: LocalDate): Boolean = !jour.isBefore(DEBUT) && !jour.isAfter(FIN)

    /** Le Noël de la saison de [jour] : celui de décembre, même début janvier. */
    private fun noelDe(jour: LocalDate): LocalDate =
        LocalDate.of(if (jour.monthValue == 1) jour.year - 1 else jour.year, 12, 25)

    /** Le premier dimanche de l'Avent : trois semaines avant le dernier dimanche qui précède Noël. */
    fun premierDimancheDeLAvent(noel: LocalDate): LocalDate {
        var dimanche = noel.minusDays(1)
        while (dimanche.dayOfWeek != DayOfWeek.SUNDAY) dimanche = dimanche.minusDays(1)
        return dimanche.minusWeeks(3)
    }

    /** Les bougies allumées sur la couronne : une de plus chaque dimanche de l'Avent, les quatre à Noël. */
    fun bougiesAllumees(jour: LocalDate): Int {
        val noel = noelDe(jour)
        if (!jour.isBefore(noel)) return 4
        val premier = premierDimancheDeLAvent(noel)
        if (jour.isBefore(premier)) return 0
        return (ChronoUnit.DAYS.between(premier, jour) / 7 + 1).toInt().coerceIn(0, 4)
    }

    /** La bougie blanche du milieu, allumée à partir de la veille de Noël. */
    fun bougieDeNoel(jour: LocalDate): Boolean = !jour.isBefore(noelDe(jour).minusDays(1))

    /** Le petit mot du jour, sous la couronne. */
    fun message(jour: LocalDate): String {
        val jours = ChronoUnit.DAYS.between(jour, noelDe(jour))
        return when {
            jour.monthValue == 1 -> "Bonne et sainte année ${jour.year} !"
            jours > 1 -> "Temps de l'Avent : plus que $jours jours avant Noël !"
            jours == 1L -> "C'est la veille de Noël !"
            else -> "Joyeux Noël !"
        }
    }
}
