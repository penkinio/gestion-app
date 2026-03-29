package com.gestion.mcpserver.prompts;


import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestionPrompts {

    // ===== ABONNEMENT =====

    @McpPrompt(name = "analyser_abonnement",
            description = "Analyse complète d'un abonnement : statut, risques, recommandations")
    public List<Object> analyserAbonnement(
            @McpToolParam(description = "UUID de l'abonnement à analyser", required = true) String abonnementId,
            @McpToolParam(description = "Contexte supplémentaire (optionnel)", required = false) String contexte
    ) {
        String text = """
                Analyse l'abonnement %s en utilisant les tools disponibles.
                %s
                
                Fournis une analyse structurée :
                1. 📋 Résumé complet (statut, plan, fréquence, dates clés)
                2. ⚠️  Risques identifiés (retards, résiliation imminente, impayés)
                3. 💡 Recommandations d'actions prioritaires
                4. ⭐ Score de fidélité client estimé (0-100) avec justification
                """.formatted(
                abonnementId,
                contexte != null ? "Contexte additionnel : " + contexte : ""
        );
        return List.of(userMessage(text));
    }

    @McpPrompt(name = "detecter_risques_resiliation",
            description = "Détecte les abonnements à risque de résiliation")
    public List<Object> detecterRisques(
            @McpToolParam(description = "Seuil de risque de 0 à 100 (défaut: 70)", required = false) String seuil
    ) {
        String text = """
                Utilise les tools disponibles pour identifier les abonnements à risque de résiliation.
                Seuil de risque : %s/100
                
                Pour chaque abonnement à risque, fournis :
                1. 🆔 Identifiant et client concerné
                2. 📉 Score de risque calculé et facteurs contributeurs
                3. 🚨 Signaux d'alarme (retards répétés, baisse d'usage, réclamations)
                4. 🛡️ Plan d'action de rétention personnalisé
                """.formatted(seuil != null ? seuil : "70");
        return List.of(userMessage(text));
    }

    // ===== CLIENT =====

    @McpPrompt(name = "analyser_client_360",
            description = "Vue à 360° d'un client : profil, valeur, risques, opportunités")
    public List<Object> analyserClient360(
            @McpToolParam(description = "UUID du client à analyser", required = true) String clientId
    ) {
        String text = """
                Effectue une analyse 360° du client %s via les tools disponibles.
                
                1. 👤 Profil complet (ancienneté, coordonnées, historique)
                2. 💰 Valeur client : LTV estimé, ARR/MRR contribution
                3. 📊 Historique paiements et incidents (retards, rejets)
                4. 📦 Abonnements actifs et historique des changements de plan
                5. 🎯 Opportunités upsell / cross-sell identifiées
                6. ⚠️  Risques et actions préventives recommandées
                """.formatted(clientId);
        return List.of(userMessage(text));
    }

    // ===== PLAN =====

    @McpPrompt(name = "recommander_plan_optimal",
            description = "Recommande le plan tarifaire optimal pour un client")
    public List<Object> recommanderPlan(
            @McpToolParam(description = "UUID du client", required = true) String clientId
    ) {
        String text = """
                Analyse le profil du client %s et recommande le plan le plus adapté.
                Utilise les tools get_client, get_abonnements_client et list_plans.
                
                1. 🔎 Analyse des besoins actuels et de l'usage observé
                2. 📊 Comparaison des plans disponibles (fonctionnalités, prix)
                3. ✅ Plan recommandé avec justification détaillée
                4. 💰 Impact financier estimé (client et entreprise)
                5. 🔄 Plans alternatifs avec avantages/inconvénients
                6. 📅 Timing et stratégie de migration recommandés
                """.formatted(clientId);
        return List.of(userMessage(text));
    }

    // ===== PAIEMENT =====

    @McpPrompt(name = "analyser_sante_financiere",
            description = "Analyse la santé financière des paiements sur une période")
    public List<Object> analyserSanteFinanciere(
            @McpToolParam(description = "Période au format YYYY-MM (ex: 2024-03)", required = true) String periode
    ) {
        String text = """
                Effectue une analyse complète de la santé financière pour la période %s.
                Utilise les tools list_paiements et statistiques_paiements.
                
                1. 📊 Taux de succès/échec des paiements par méthode
                2. 💳 Répartition et tendances par canal de paiement
                3. ⚠️  Incidents détectés (rejets répétés, tentatives de fraude)
                4. 📈 Tendances vs période précédente
                5. 🎯 Recommandations pour améliorer le taux de recouvrement
                6. 🔔 Clients nécessitant une relance urgente
                """.formatted(periode);
        return List.of(userMessage(text));
    }

    // ===== FACTURATION =====

    @McpPrompt(name = "rapport_facturation_mensuel",
            description = "Génère le rapport de facturation complet d'un mois")
    public List<Object> rapportFacturationMensuel(
            @McpToolParam(description = "Période au format YYYY-MM", required = true) String periode
    ) {
        String text = """
                Génère le rapport de facturation complet pour %s.
                Utilise les tools list_factures et rapport_facturation.
                
                1. 💵 Chiffre d'affaires total facturé (HT et TTC)
                2. 📋 Répartition par plan tarifaire et fréquence
                3. 🔴 Factures impayées : montants et clients concernés
                4. 📉 Avoirs et remises accordés avec justification
                5. 📊 Comparaison avec les 3 mois précédents (tendance)
                6. 🎯 Prévisions pour le mois suivant
                7. ⚡ Actions urgentes recommandées (relances, renouvellements)
                """.formatted(periode);
        return List.of(userMessage(text));
    }

    // ===== NOTIFICATION =====

    @McpPrompt(name = "strategie_engagement_client",
            description = "Définit la stratégie d'engagement et notification optimale")
    public List<Object> strategieEngagement(
            @McpToolParam(description = "Segment cible : ACTIF, EXPIRE, PROMO, ALL", required = false) String segment,
            @McpToolParam(description = "Objectif : RETENTION, UPSELL, REACTIVATION", required = false) String objectif
    ) {
        String text = """
                Définis une stratégie de notification optimale.
                Segment : %s | Objectif : %s
                Utilise list_notifications pour analyser l'historique.
                
                1. 📬 Canaux recommandés (EMAIL / SMS / PUSH) par priorité et segment
                2. ⏰ Timing optimal des envois (heure, jour, fréquence)
                3. 📝 Contenu et ton recommandés selon le segment et l'objectif
                4. 🔄 Séquence de relances automatisées
                5. 📊 KPIs à mesurer (taux d'ouverture, clic, conversion, opt-out)
                6. 🎯 Prochaine campagne recommandée avec contenu suggéré
                """.formatted(
                segment != null ? segment : "tous les clients",
                objectif != null ? objectif : "engagement général"
        );
        return List.of(userMessage(text));
    }

    // ===== HELPER =====
    private static java.util.Map<String, Object> userMessage(String text) {
        return java.util.Map.of(
                "role", "user",
                "content", text
        );
    }
}