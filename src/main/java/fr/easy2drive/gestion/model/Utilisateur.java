package fr.easy2drive.gestion.model;

/** Utilisateur (table Utilisateur, jointe à AutoEcole pour la raison sociale). */
public class Utilisateur {

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String login;
    private String raisonSociale;

    public Utilisateur() {
    }

    public Utilisateur(int id, String nom, String prenom, String email, String raisonSociale) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.raisonSociale = raisonSociale;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }

    public String getIdentite() { return prenom + " " + nom; }
}
