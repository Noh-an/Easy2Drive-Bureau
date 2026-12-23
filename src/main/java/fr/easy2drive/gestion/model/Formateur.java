package fr.easy2drive.gestion.model;

/** Formateur (table Formateur). */
public class Formateur extends Utilisateur {

    private String numeroAutorisation;

    // Informations croisées sur les élèves associés (hors archivés)
    private int nbEleves;
    private String nomsEleves;

    public String getNumeroAutorisation() { return numeroAutorisation; }
    public void setNumeroAutorisation(String numeroAutorisation) { this.numeroAutorisation = numeroAutorisation; }

    public int getNbEleves() { return nbEleves; }
    public void setNbEleves(int nbEleves) { this.nbEleves = nbEleves; }

    public String getNomsEleves() {
        return (nomsEleves == null || nomsEleves.isBlank()) ? "Aucun" : nomsEleves;
    }
    public void setNomsEleves(String nomsEleves) { this.nomsEleves = nomsEleves; }
}
