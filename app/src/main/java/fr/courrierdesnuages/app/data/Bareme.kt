package fr.courrierdesnuages.app.data

/**
 * Le barème des récompenses du français et des maths (demandé par le parent le 30 novembre 2026) :
 * une médaille d'or rapporte 2 cartes de France ou 2 pièces du hangar, une médaille d'argent ou de
 * bronze en rapporte 1. Avant, seul l'or rapportait 1 carte ou 1 pièce : les séances d'avant gardent
 * ce qu'elles ont rapporté.
 */
object Bareme {

    /** Premier soir du nouveau barème. */
    const val DEBUT = "2026-11-30"

    /** Les cartes (français) ou les pièces (maths) que rapporte une séance qui compte du soir [soir]. */
    fun recompenses(medaille: Medaille, soir: String): Int = when {
        soir < DEBUT -> if (medaille == Medaille.OR) 1 else 0
        medaille == Medaille.OR -> 2
        medaille == Medaille.ARGENT || medaille == Medaille.BRONZE -> 1
        else -> 0
    }

    /**
     * Les pièces du hangar en plus de celle que vaut chaque médaille d'or : le hangar compte les
     * médailles d'or, plus ces pièces-là.
     */
    fun piecesEnPlus(medaille: Medaille, soir: String): Int =
        recompenses(medaille, soir) - if (medaille == Medaille.OR) 1 else 0
}
