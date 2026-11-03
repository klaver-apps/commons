package com.klaver.commons.models

import java.io.Serializable

/**
 * Contenu de l'écran À propos pour une app qui n'est pas publiée par Fossify (apps Klaver).
 *
 * Sans configuration, [com.klaver.commons.activities.AboutActivity] garde le comportement de Fossify (liens
 * GitHub, Reddit et Telegram de Fossify, dons, contributeurs, politique de confidentialité fossify.org).
 * Avec une configuration, chaque lien n'apparaît que s'il est renseigné ou activé ici.
 *
 * @param repositoryUrl dépôt du code source (problèmes connus, partage) ; null pour masquer ces entrées
 * @param privacyPolicyUrl page de la politique de confidentialité ; null pour masquer l'entrée
 * @param contactEmail adresse de contact ; null ou vide pour masquer l'entrée « Nous écrire »
 * @param showSocial affiche la section sociale de Fossify (GitHub, Reddit, Telegram)
 * @param showDonations affiche l'entrée de dons à Fossify
 * @param showContributors affiche l'écran des contributeurs de Fossify
 */
data class AboutConfig(
    val repositoryUrl: String? = null,
    val privacyPolicyUrl: String? = null,
    val contactEmail: String? = null,
    val showSocial: Boolean = false,
    val showDonations: Boolean = false,
    val showContributors: Boolean = false,
) : Serializable
