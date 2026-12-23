package fr.easy2drive.gestion.model;

import java.time.LocalDate;

/**
 * Anomalie de planning ou dossier qui demande une action du secrétariat (tableau de bord).
 *
 * @param type        catégorie, voir les constantes
 * @param date        date concernée (leçon ou inscription), peut être null
 * @param description texte affiché à l'utilisateur
 */
public record Anomalie(String type, LocalDate date, String description) {

    /** Deux leçons déjà enregistrées se chevauchent (même élève ou même formateur). */
    public static final String CHEVAUCHEMENT = "Chevauchement";
    /** Élève inscrit depuis longtemps qui n'a encore aucune leçon. */
    public static final String SANS_LECON = "Élève sans leçon";
}
