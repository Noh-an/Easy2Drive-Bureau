package fr.easy2drive.gestion.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Élève (table Eleve). Les informations du formateur référent sont remplies par EleveDao.listerParAutoEcole,
 * les champs de suivi par EleveDao.listerSuivi (tableau de bord).
 */
public class Eleve extends Utilisateur {

    private LocalDate dateNaissance;
    private String rue;
    private String codePostal;
    private String ville;
    private String neph;
    /** Formateur référent ; null s'il n'y en a pas. */
    private Integer idFormateur;

    // Informations du formateur référent
    private String nomFormateur;
    private String prenomFormateur;
    private String emailFormateur;
    private String numeroAutorisationFormateur;
    private boolean archivage;

    // Archivage (EleveDao.listerArchives)
    /** État de formation : A_ATTRIBUER, EN_COURS ou TERMINE (colonne eEtat). */
    private String etat;
    /** Date du dernier archivage, lue dans le journal Archivage. */
    private LocalDateTime dateArchivage;

    // Suivi (tableau de bord)
    private LocalDate dateInscription;
    private LocalDate derniereLecon;
    private int nombreLecons;

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    public String getRue() { return rue; }
    public void setRue(String rue) { this.rue = rue; }
    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getNeph() { return neph; }
    public void setNeph(String neph) { this.neph = neph; }
    public Integer getIdFormateur() { return idFormateur; }
    public void setIdFormateur(Integer idFormateur) { this.idFormateur = idFormateur; }

    public String getNomFormateur() { return nomFormateur; }
    public void setNomFormateur(String nomFormateur) { this.nomFormateur = nomFormateur; }
    public String getPrenomFormateur() { return prenomFormateur; }
    public void setPrenomFormateur(String prenomFormateur) { this.prenomFormateur = prenomFormateur; }
    public String getEmailFormateur() { return emailFormateur; }
    public void setEmailFormateur(String emailFormateur) { this.emailFormateur = emailFormateur; }
    public String getNumeroAutorisationFormateur() { return numeroAutorisationFormateur; }
    public void setNumeroAutorisationFormateur(String numeroAutorisationFormateur) { this.numeroAutorisationFormateur = numeroAutorisationFormateur; }
    public boolean isArchivage() { return archivage; }
    public void setArchivage(boolean archivage) { this.archivage = archivage; }

    /** Nom complet du formateur référent ou "Non assigné" si non renseigné. */
    public String getNomCompletFormateur() {
        if ((nomFormateur == null || nomFormateur.isBlank()) && (prenomFormateur == null || prenomFormateur.isBlank())) {
            return "Non assigné";
        }
        String p = prenomFormateur != null ? prenomFormateur : "";
        String n = nomFormateur != null ? nomFormateur : "";
        return (p + " " + n).trim();
    }

    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public LocalDateTime getDateArchivage() { return dateArchivage; }
    public void setDateArchivage(LocalDateTime dateArchivage) { this.dateArchivage = dateArchivage; }

    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }
    /** Date de la dernière leçon suivie ; null si aucune. */
    public LocalDate getDerniereLecon() { return derniereLecon; }
    public void setDerniereLecon(LocalDate derniereLecon) { this.derniereLecon = derniereLecon; }
    /** Nombre total de leçons, passées et à venir. */
    public int getNombreLecons() { return nombreLecons; }
    public void setNombreLecons(int nombreLecons) { this.nombreLecons = nombreLecons; }
}
