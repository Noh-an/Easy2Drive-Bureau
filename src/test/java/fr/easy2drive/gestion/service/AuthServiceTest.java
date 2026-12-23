package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.session.Session;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Connexion, déconnexion, expiration et renouvellement du mot de passe. */
class AuthServiceTest extends BaseDeTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 11, 12);
    private static final String NOUVEAU_MDP = "Nouveau#Mdp2026";

    private final AuthService service = new AuthService();

    // ------------------------------------------------------------ connexion

    @Test
    void connexionDuDirecteur() throws ServiceException {
        assertTrue(service.connecter("dir1", MDP));
        assertTrue(Session.estOuverte());
        assertEquals(DIR_DIJON, Session.getIdUtilisateur());
        assertEquals(Session.ROLE_DIRECTEUR, Session.getRole());
        assertEquals(AE_DIJON, Session.getIdAutoEcole());
        assertEquals("Auto-école Dijon", Session.getRaisonSociale());
        assertEquals("Alice Martin", Session.getIdentite());
    }

    @Test
    void leRoleEstDeduitDeLaBase() throws ServiceException {
        assertTrue(service.connecter("for1", MDP));
        assertEquals(Session.ROLE_FORMATEUR, Session.getRole());
        assertTrue(service.connecter("ele2", MDP));
        assertEquals(Session.ROLE_ELEVE, Session.getRole());
        assertEquals(AE_BEAUNE, Session.getIdAutoEcole());
    }

    @Test
    void mauvaisMotDePasseRefuse() throws ServiceException {
        assertFalse(service.connecter("dir1", "mauvais"));
        assertFalse(Session.estOuverte());
    }

    @Test
    void loginInconnuRefuse() throws ServiceException {
        assertFalse(service.connecter("personne", MDP));
        assertFalse(Session.estOuverte());
    }

    @Test
    void champsVidesRefuses() throws ServiceException {
        assertFalse(service.connecter("", MDP));
        assertFalse(service.connecter(null, MDP));
        assertFalse(service.connecter("dir1", ""));
        assertFalse(service.connecter("dir1", null));
    }

    @Test
    void compteSansMotDePasseRefuse() throws ServiceException, SQLException {
        executer("DELETE FROM MotDePasse WHERE mIdUtilisateur = ?", DIR_DIJON);
        assertFalse(service.connecter("dir1", MDP));
    }

    @Test
    void deconnexionFermeLaSession() throws ServiceException {
        service.connecter("dir1", MDP);
        service.deconnecter();
        assertFalse(Session.estOuverte());
    }

    // ------------------------------------------------------------ expiration (règle pure)

    @Test
    void sansDateLeMotDePasseEstExpire() {
        assertTrue(AuthService.estExpire(null, AUJOURDHUI));
    }

    @Test
    void expireAuBoutDe90Jours() {
        assertFalse(AuthService.estExpire(AUJOURDHUI.minusDays(89), AUJOURDHUI));
        assertTrue(AuthService.estExpire(AUJOURDHUI.minusDays(90), AUJOURDHUI));
        assertTrue(AuthService.estExpire(AUJOURDHUI.minusDays(200), AUJOURDHUI));
    }

    // ------------------------------------------------------------ expiration (lue en base)

    @Test
    void motDePasseRenouveleAujourdhuiNonExpire() throws ServiceException {
        connecterDirecteurDijon();
        assertFalse(service.motDePasseExpire());
    }

    @Test
    void motDePasseVieuxDe100JoursExpire() throws ServiceException, SQLException {
        executer("UPDATE MotDePasse SET mDateRenouvellement = ? WHERE mIdUtilisateur = ?",
                Date.valueOf(LocalDate.now().minusDays(100)), DIR_DIJON);
        connecterDirecteurDijon();
        assertTrue(service.motDePasseExpire());
    }

    @Test
    void motDePasseJamaisRenouveleExpire() throws ServiceException, SQLException {
        executer("UPDATE MotDePasse SET mDateRenouvellement = NULL WHERE mIdUtilisateur = ?", DIR_DIJON);
        connecterDirecteurDijon();
        assertTrue(service.motDePasseExpire());
    }

    // ------------------------------------------------------------ renouvellement

    @Test
    void changerMotDePasse() throws ServiceException, SQLException {
        executer("UPDATE MotDePasse SET mDateRenouvellement = NULL WHERE mIdUtilisateur = ?", DIR_DIJON);
        connecterDirecteurDijon();

        service.changerMotDePasse(NOUVEAU_MDP, NOUVEAU_MDP);

        assertFalse(service.motDePasseExpire(), "la date de renouvellement est mise à aujourd'hui");
        service.deconnecter();
        assertFalse(service.connecter("dir1", MDP), "l'ancien mot de passe ne marche plus");
        assertTrue(service.connecter("dir1", NOUVEAU_MDP), "le nouveau mot de passe marche");
    }

    @Test
    void leNouveauMotDePasseEstHacheEnBase() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.changerMotDePasse(NOUVEAU_MDP, NOUVEAU_MDP);
        String hash = (String) valeur("SELECT mMdp FROM MotDePasse WHERE mIdUtilisateur = ?", DIR_DIJON);
        assertTrue(hash.startsWith("$2y$10$"));
    }

    @Test
    void confirmationDifferenteRefusee() {
        connecterDirecteurDijon();
        ServiceException e = assertThrows(ServiceException.class,
                () -> service.changerMotDePasse(NOUVEAU_MDP, "Autre#Mdp2026"));
        assertTrue(e.getMessage().contains("ne correspondent pas"));
    }

    @Test
    void motDePasseTropSimpleRefuse() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.changerMotDePasse("simple", "simple"));
    }

    @Test
    void changerSansLigneMotDePasseRefuse() throws SQLException {
        executer("DELETE FROM MotDePasse WHERE mIdUtilisateur = ?", DIR_DIJON);
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.changerMotDePasse(NOUVEAU_MDP, NOUVEAU_MDP));
    }
}
