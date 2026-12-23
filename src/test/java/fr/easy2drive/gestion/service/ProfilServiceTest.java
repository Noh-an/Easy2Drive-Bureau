package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.session.Session;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Modification de ses propres informations (updateProfil.php). */
class ProfilServiceTest extends BaseDeTest {

    private final ProfilService service = new ProfilService();

    @Test
    void modifierSesInformations() throws ServiceException, SQLException {
        connecterEleveDijon();
        service.modifierMesInformations(" Dupont ", "Jean", "jean@dijon.fr");

        assertEquals("Dupont", valeur("SELECT uNom FROM Utilisateur WHERE uId = ?", ELE_DIJON));
        assertEquals("jean@dijon.fr", valeur("SELECT uEmail FROM Utilisateur WHERE uId = ?", ELE_DIJON));
        assertEquals("Jean Dupont", Session.getIdentite(), "l'en-tête « Bonjour, … » est mis à jour");
    }

    @Test
    void chaqueRolePeutModifierSonProfil() throws ServiceException, SQLException {
        connecterFormateurDijon();
        service.modifierMesInformations("Bernard", "Bruno", "nouveau@dijon.fr");
        assertEquals("nouveau@dijon.fr", valeur("SELECT uEmail FROM Utilisateur WHERE uId = ?", FOR_DIJON));
    }

    @Test
    void neModifieQueSonPropreCompte() throws ServiceException, SQLException {
        connecterEleveDijon();
        service.modifierMesInformations("Dupont", "Jean", "jean@dijon.fr");
        assertEquals("Martin", valeur("SELECT uNom FROM Utilisateur WHERE uId = ?", DIR_DIJON));
    }

    @Test
    void champsObligatoires() {
        connecterEleveDijon();
        assertThrows(ServiceException.class, () -> service.modifierMesInformations("", "Jean", "jean@dijon.fr"));
        assertThrows(ServiceException.class, () -> service.modifierMesInformations("Dupont", " ", "jean@dijon.fr"));
    }

    @Test
    void emailInvalideRefuse() throws SQLException {
        connecterEleveDijon();
        assertThrows(ServiceException.class, () -> service.modifierMesInformations("Dupont", "Jean", "pas-un-email"));
        assertEquals("chloe@dijon.fr", valeur("SELECT uEmail FROM Utilisateur WHERE uId = ?", ELE_DIJON));
    }

    @Test
    void emailDejaUtiliseRefuse() {
        connecterEleveDijon();
        ServiceException e = assertThrows(ServiceException.class,
                () -> service.modifierMesInformations("Petit", "Chloé", "alice@dijon.fr"));
        assertTrue(e.getMessage().contains("valeur unique"));
        assertEquals("Chloé Petit", Session.getIdentite(), "la session n'est pas modifiée en cas d'échec");
    }

    @Test
    void sansConnexionImpossible() {
        assertThrows(IllegalStateException.class,
                () -> service.modifierMesInformations("Dupont", "Jean", "jean@dijon.fr"));
    }
}
