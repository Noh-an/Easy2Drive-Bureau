package fr.easy2drive.gestion.session;

/**
 * Utilisateur connecté. Équivalent de $_SESSION['user'] dans le PHP :
 * id, nom, prenom, email, role, autoEcole (raison sociale), idautoEcole.
 */
public final class Session {

    public static final String ROLE_DIRECTEUR = "Directeur";
    public static final String ROLE_FORMATEUR = "Formateur";
    public static final String ROLE_ELEVE = "Eleve";

    private static int idUtilisateur;
    private static String nom;
    private static String prenom;
    private static String email;
    private static String role;
    private static String raisonSociale;
    private static int idAutoEcole;
    private static boolean ouverte;

    private Session() {
    }

    public static void ouvrir(int id, String nomU, String prenomU, String emailU,
                              String roleU, String raison, int idAuto) {
        idUtilisateur = id;
        nom = nomU;
        prenom = prenomU;
        email = emailU;
        role = roleU;
        raisonSociale = raison;
        idAutoEcole = idAuto;
        ouverte = true;
    }

    /** Équivalent de session_destroy(). */
    public static void fermer() {
        idUtilisateur = 0;
        nom = null;
        prenom = null;
        email = null;
        role = null;
        raisonSociale = null;
        idAutoEcole = 0;
        ouverte = false;
    }

    /** Met à jour l'identité après modification du profil. */
    public static void majIdentite(String nomU, String prenomU, String emailU) {
        nom = nomU;
        prenom = prenomU;
        email = emailU;
    }

    /** Lève une exception si personne n'est connecté (garde de introPage.php). */
    public static void exigerConnexion() {
        if (!ouverte) {
            throw new IllegalStateException("Aucun utilisateur connecté.");
        }
    }

    public static boolean estOuverte() { return ouverte; }
    public static boolean estDirecteur() { return ouverte && ROLE_DIRECTEUR.equals(role); }
    public static int getIdUtilisateur() { exigerConnexion(); return idUtilisateur; }
    public static int getIdAutoEcole() { exigerConnexion(); return idAutoEcole; }
    public static String getNom() { return nom; }
    public static String getPrenom() { return prenom; }
    public static String getEmail() { return email; }
    public static String getRole() { return role; }
    public static String getRaisonSociale() { return raisonSociale; }
    public static String getIdentite() { return prenom + " " + nom; }
}
