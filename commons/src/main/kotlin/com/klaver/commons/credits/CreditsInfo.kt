package com.klaver.commons.credits

import android.content.Context

/**
 * Ce qu'affiche l'écran « Crédits et licences » d'une app ([com.klaver.commons.activities.CreditsActivity]) :
 * le nom de l'app, son avis de copyright, sa licence (texte complet lisible hors ligne), le lien vers ses
 * sources s'il existe, et les composants repris ou utilisés, chacun avec sa licence et son avis.
 *
 * Les textes (licences, avis) sont des fichiers des assets de l'app, lus seulement quand on les ouvre.
 */
data class CreditsInfo(
    val appName: String,
    /** « Copyright © … » */
    val copyright: String,
    /** D'où vient l'app (« Notes est un fork de NotallyX… »), sous le copyright ; `null` : rien. */
    val origin: String? = null,
    /** La licence de l'app. */
    val license: CreditsLicense,
    /** L'adresse des sources ; vide : pas de ligne « Code source ». */
    val sourceUrl: String = "",
    val components: List<CreditsComponent>,
)

/** Une licence : son nom, et le chemin de son texte complet dans les assets (`null` : pas de texte). */
data class CreditsLicense(val name: String, val textAsset: String?)

/**
 * Un composant repris ou utilisé : bibliothèque, modèle, police, icônes…
 *
 * [noticeAsset] : le texte à montrer avec la licence (le NOTICE d'un composant sous Apache 2.0, les lignes
 * de copyright d'une licence BSD ou MIT), dans les assets.
 */
data class CreditsComponent(
    val id: String,
    val name: String,
    val author: String,
    val url: String,
    val licenses: List<CreditsLicense>,
    val noticeAsset: String? = null,
)

/**
 * À implémenter par l'`Application` d'une app qui montre l'écran « Crédits et licences »
 * ([com.klaver.commons.activities.BaseSimpleActivity.startCreditsActivity]). Une app qui ne l'implémente pas
 * n'a pas l'écran : rien ne lui est imposé.
 */
interface CreditsProvider {
    fun credits(context: Context): CreditsInfo
}
