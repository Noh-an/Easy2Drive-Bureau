package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.session.Session;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Gestion des élèves et formateurs par le directeur (gestion.php, updateUser.php, delete.php). */
class GestionServiceTest extends BaseDeTest {

    private final GestionService service = new GestionService();
    private final AuthService auth = new AuthService();

    private static Eleve infosEleve() {
        Eleve e = new Eleve();
        e.setDateNaissance(LocalDate.of(2007, 3, 15));
        e.setRue("10 rue D");
        e.setCodePostal("21000");
        e.setVille("Dijon");
        e.setNeph("");
        return e;
    }

    private static int idParLogin(String login) throws SQLException {
        Object id = valeur("SELECT uId FROM Utilisateur WHERE uLogin = ?", login);
        return id == null ? 0 : ((Number) id).intValue();
    }

    // ------------------------------------------------------------ accès

    @Test
    void reserveAuDirecteur() {
        connecterFormateurDijon();
        assertThrows(ServiceException.class, service::listerEleves);
        assertThrows(ServiceException.class, service::listerFormateurs);
        assertThrows(ServiceException.class, () -> service.supprimer(ELE_DIJON));
        connecterEleveDijon();
        assertThrows(ServiceException.class, () -> service.modifier(ELE_DIJON, "A", "B", "a@b.fr"));
    }

    // ------------------------------------------------------------ listes

    @Test
    void listeDesElevesDeSonAutoEcoleSeulement() throws ServiceException {
        connecterDirecteurDijon();
        List<Eleve> eleves = service.listerEleves();
        assertEquals(1, eleves.size());
        assertEquals(ELE_DIJON, eleves.get(0).getId());
        assertEquals("Auto-école Dijon", eleves.get(0).getRaisonSociale());
    }

    @Test
    void listeDesFormateursDeSonAutoEcoleSeulement() throws ServiceException {
        connecterDirecteurBeaune();
        List<Formateur> formateurs = service.listerFormateurs();
        assertEquals(1, formateurs.size());
        assertEquals(FOR_BEAUNE, formateurs.get(0).getId());
        assertEquals("AUTH-555", formateurs.get(0).getNumeroAutorisation());
    }

    @Test
    void listeDesElevesAvecLeurFormateurReferent() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        Eleve e = service.listerEleves().get(0);
        assertEquals("Bruno Bernard", e.getNomCompletFormateur());
        assertEquals("AUTH-111", e.getNumeroAutorisationFormateur());
        executer("UPDATE Eleve SET eIdFormateur = NULL WHERE eIdUtilisateur = ?", ELE_DIJON);
        assertEquals("Non assigné", service.listerEleves().get(0).getNomCompletFormateur());
    }

    @Test
    void lesElevesArchivesNApparaissentPas() throws ServiceException, SQLException {
        executer("UPDATE Eleve SET eArchivage = 1 WHERE eIdUtilisateur = ?", ELE_DIJON);
        connecterDirecteurDijon();
        assertTrue(service.listerEleves().isEmpty());
        assertEquals(0, service.listerFormateurs().get(0).getNbEleves(), "un élève archivé n'est plus compté");
    }

    @Test
    void listeDesFormateursAvecLeursEleves() throws ServiceException {
        connecterDirecteurDijon();
        Formateur f = service.listerFormateurs().get(0);
        assertEquals(1, f.getNbEleves());
        assertEquals("Chloé Petit", f.getNomsEleves());
    }

    // ------------------------------------------------------------ ajout d'un élève

    @Test
    void ajouterUnEleve() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.ajouterEleve("Roux", "Hugo", "hroux", "hugo@dijon.fr", "Hugo#2026abcd", infosEleve());

        int id = idParLogin("hroux");
        assertTrue(id > 0);
        assertEquals(AE_DIJON, compter("SELECT uIdAutoEcole FROM Utilisateur WHERE uId = ?", id),
                "l'élève est rattaché à l'auto-école du directeur");
        assertEquals(1, compter("SELECT COUNT(*) FROM Eleve WHERE eIdUtilisateur = ?", id));
        assertEquals(1, compter("SELECT COUNT(*) FROM MotDePasse WHERE mIdUtilisateur = ?", id));
        assertEquals(2, service.listerEleves().size());

        Session.fermer();
        assertTrue(auth.connecter("hroux", "Hugo#2026abcd"), "le nouvel élève peut se connecter");
        assertEquals(Session.ROLE_ELEVE, Session.getRole());
    }

    @Test
    void ajoutEleveChampsObligatoires() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("", "Hugo", "hroux", "hugo@dijon.fr", "x", infosEleve()));
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "", "hugo@dijon.fr", "x", infosEleve()));
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "hroux", "hugo@dijon.fr", "", infosEleve()));
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "hroux", "pas-un-email", "x", infosEleve()));
        Eleve sansDate = infosEleve();
        sansDate.setDateNaissance(null);
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "hroux", "hugo@dijon.fr", "x", sansDate));
    }

    @Test
    void loginDejaPrisRefuseSansRienEnregistrer() throws SQLException {
        connecterDirecteurDijon();
        int avant = compter("SELECT COUNT(*) FROM Utilisateur");
        ServiceException e = assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "ele1", "hugo@dijon.fr", "x", infosEleve()));
        assertTrue(e.getMessage().contains("valeur unique"));
        assertEquals(avant, compter("SELECT COUNT(*) FROM Utilisateur"), "transaction annulée");
    }

    @Test
    void nephEnDoubleRefuseEtTransactionAnnulee() throws SQLException {
        connecterDirecteurDijon();
        Eleve infos = infosEleve();
        infos.setNeph("NEPH-3"); // déjà utilisé par l'élève 3
        assertThrows(ServiceException.class,
                () -> service.ajouterEleve("Roux", "Hugo", "hroux", "hugo@dijon.fr", "x", infos));
        assertEquals(0, idParLogin("hroux"), "l'Utilisateur inséré avant l'erreur sur Eleve est annulé");
    }

    @Test
    void plusieursElevesSansNeph() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.ajouterEleve("Roux", "Hugo", "hroux", "hugo@dijon.fr", "x", infosEleve());
        service.ajouterEleve("Blanc", "Inès", "iblanc", "ines@dijon.fr", "x", infosEleve());
        assertNull(valeur("SELECT eNEPH FROM Eleve WHERE eIdUtilisateur = ?", idParLogin("iblanc")),
                "NEPH vide enregistré en NULL");
    }

    // ------------------------------------------------------------ ajout d'un formateur

    @Test
    void ajouterUnFormateurPrefixeAUTH() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.ajouterFormateur("Noir", "Jules", "jnoir", "jules@dijon.fr", "Jules#2026abcd", "777");

        int id = idParLogin("jnoir");
        assertEquals("AUTH-777", valeur("SELECT fNumeroAutorisation FROM Formateur WHERE fIdUtilisateur = ?", id));
        assertEquals(1, compter("SELECT COUNT(*) FROM MotDePasse WHERE mIdUtilisateur = ?", id));
        Session.fermer();
        assertTrue(auth.connecter("jnoir", "Jules#2026abcd"));
        assertEquals(Session.ROLE_FORMATEUR, Session.getRole());
    }

    @Test
    void numeroAutorisationObligatoireEtUnique() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class,
                () -> service.ajouterFormateur("Noir", "Jules", "jnoir", "jules@dijon.fr", "x", " "));
        assertThrows(ServiceException.class,
                () -> service.ajouterFormateur("Noir", "Jules", "jnoir", "jules@dijon.fr", "x", "111"));
    }

    // ------------------------------------------------------------ chargement et modification

    @Test
    void chargerUnUtilisateurDeSonAutoEcole() throws ServiceException {
        connecterDirecteurDijon();
        Utilisateur u = service.charger(ELE_DIJON);
        assertEquals("Chloé", u.getPrenom());
        assertEquals("ele1", u.getLogin());
    }

    @Test
    void chargerUnUtilisateurDUneAutreAutoEcoleImpossible() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.charger(ELE_BEAUNE));
    }

    @Test
    void modifierUnEleve() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.modifier(ELE_DIJON, "Petit", "Chloé", "chloe.petit@dijon.fr");
        assertEquals("chloe.petit@dijon.fr", valeur("SELECT uEmail FROM Utilisateur WHERE uId = ?", ELE_DIJON));
    }

    @Test
    void modifierUnUtilisateurDUneAutreAutoEcoleImpossible() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.modifier(ELE_BEAUNE, "Pirate", "X", "x@x.fr"));
        assertEquals("Moreau", valeur("SELECT uNom FROM Utilisateur WHERE uId = ?", ELE_BEAUNE));
    }

    @Test
    void seModifierSoiMemeMetAJourLaSession() throws ServiceException {
        connecterDirecteurDijon();
        service.modifier(DIR_DIJON, "Martin", "Alicia", "alice@dijon.fr");
        assertEquals("Alicia Martin", Session.getIdentite());
    }

    // ------------------------------------------------------------ suppression

    @Test
    void supprimerUnEleveSupprimeTout() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.supprimer(ELE_DIJON);
        assertEquals(0, compter("SELECT COUNT(*) FROM Utilisateur WHERE uId = ?", ELE_DIJON));
        assertEquals(0, compter("SELECT COUNT(*) FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON));
        assertEquals(0, compter("SELECT COUNT(*) FROM MotDePasse WHERE mIdUtilisateur = ?", ELE_DIJON));
        assertEquals(0, compter("SELECT COUNT(*) FROM Lecon WHERE lIdEleve = ?", ELE_DIJON), "ses leçons aussi");
    }

    @Test
    void supprimerUnFormateurGardeSesEleves() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.supprimer(FOR_DIJON);
        assertEquals(0, compter("SELECT COUNT(*) FROM Formateur WHERE fIdUtilisateur = ?", FOR_DIJON));
        assertEquals(1, compter("SELECT COUNT(*) FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON),
                "la fiche de l'élève n'est pas effacée par la cascade");
        assertNull(valeur("SELECT eIdFormateur FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON),
                "l'élève n'a plus de formateur référent");
    }

    @Test
    void neJamaisSeSupprimerSoiMeme() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.supprimer(DIR_DIJON));
        assertEquals(1, compter("SELECT COUNT(*) FROM Utilisateur WHERE uId = ?", DIR_DIJON));
    }

    @Test
    void supprimerDansUneAutreAutoEcoleImpossible() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.supprimer(ELE_BEAUNE));
        assertThrows(ServiceException.class, () -> service.supprimer(FOR_BEAUNE));
        assertEquals(1, compter("SELECT COUNT(*) FROM Utilisateur WHERE uId = ?", ELE_BEAUNE));
        assertEquals(5, compter("SELECT eIdFormateur FROM Eleve WHERE eIdUtilisateur = ?", ELE_BEAUNE),
                "les élèves de l'autre auto-école ne sont pas détachés");
    }
}
