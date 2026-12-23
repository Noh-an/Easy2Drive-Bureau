package fr.easy2drive.gestion.model;

/** Résultat de la requête getCredentials (database.cfg). */
public record Identifiants(int id, String hash, String nom, String prenom, String email,
                           String raisonSociale, int idAutoEcole, String role) {
}
