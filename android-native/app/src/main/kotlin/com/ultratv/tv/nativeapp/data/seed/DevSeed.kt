/*
 * Graine de développement — source Xtream Codes figée au build, créée automatiquement au premier lancement.
 *
 * © 2026 Larkin
 * larkin.connect@protonmail.com
 * https://www.linkedin.com/in/larkin-delivers-ai-value/
 *
 * Ajoutée au fork par Larkin — le code d'origine du projet (MIT) n'est pas modifié.
 */

package com.ultratv.tv.nativeapp.data.seed

import com.ultratv.tv.nativeapp.BuildConfig
import com.ultratv.tv.nativeapp.data.repo.ProviderRepository
import com.ultratv.tv.nativeapp.data.sync.SyncCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Graine de développement : une source Xtream Codes est créée toute seule au premier lancement —
 * aucun formulaire, aucune saisie.
 *
 * Les valeurs viennent de [BuildConfig.XTREAM_DEV_SERVER] et consorts, renseignées par le type de build
 * « debug » depuis `local.properties` (clés `xtream.dev.*`). Elles restent VIDES dans un APK « release » :
 * un APK publié ne peut donc jamais embarquer les identifiants d'un contributeur.
 *
 * ⚠ SÉCURITÉ — le mot de passe est une CONSTANTE compilée : il est extractible de l'APK par quiconque le
 * possède. C'est accepté et voulu pour ce build de test ; c'est la raison pour laquelle la graine n'existe
 * que dans le type de build « debug ».
 *
 * Le serveur est utilisé TEL QUEL (avec son schéma) : le client Xtream y-appelle `/player_api.php` sans
 * jamais deviner le protocole. Une valeur sans schéma serait rejetée par OkHttp.
 *
 * @see ProviderRepository.addXtream — le chemin d'écriture utilisé (le même que « Ajouter et synchroniser »).
 *
 * Ajoutée au fork par Larkin — le code d'origine du projet (MIT) n'est pas modifié.
 * © 2026 Larkin — larkin.connect@protonmail.com — https://www.linkedin.com/in/larkin-delivers-ai-value/
 */
@Singleton
class DevSeed @Inject constructor(
    private val provider: ProviderRepository,
    private val sync: SyncCoordinator,
) {

    /** Adresse du serveur Xtream, avec son schéma (`https://…`). */
    val server: String get() = BuildConfig.XTREAM_DEV_SERVER.trim()

    /** Identifiant Xtream. */
    val username: String get() = BuildConfig.XTREAM_DEV_USERNAME.trim()

    /** Mot de passe Xtream (secret : jamais journalisé). */
    val password: String get() = BuildConfig.XTREAM_DEV_PASSWORD

    /** Nom affiché de la source. */
    val name: String get() = BuildConfig.XTREAM_DEV_NAME.trim().ifBlank { "Xtream" }

    /** Vrai si les trois valeurs sont présentes : sinon l'assistant de premier lancement continue normalement. */
    val configured: Boolean get() = server.isNotBlank() && username.isNotBlank() && password.isNotBlank()

    /**
     * Crée la source de la graine, une seule fois.
     *
     * - une source existe déjà (n'importe quel type) → rien n'est fait ;
     * - sinon la source Xtream est créée par le MÊME chemin que « Ajouter et synchroniser »
     *   ([ProviderRepository.addXtream]), elle devient la source active, et la synchro est demandée.
     *
     * @return l'identifiant de la source créée, ou `null` si rien n'a été fait.
     */
    suspend fun seedIfNeeded(): Long? = withContext(Dispatchers.IO) {
        if (!configured) return@withContext null
        // Une source existe déjà (désactivée comprise) : on ne touche à rien.
        if (provider.observeAllProviders().first().isNotEmpty()) return@withContext null
        val id = provider.addXtream(name, server, username, password)
        // Source unique : elle devient la source active (comme « Ajouter et synchroniser » dans les Réglages).
        provider.setDefault(id)
        sync.request(id, force = true)
        id
    }
}
