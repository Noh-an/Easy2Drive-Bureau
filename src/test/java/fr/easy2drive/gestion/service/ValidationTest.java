package fr.easy2drive.gestion.service;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Contrôles de saisie communs aux services. */
class ValidationTest {

    @Test
    void obligatoireRetireLesEspaces() throws ServiceException {
        assertEquals("Dupont", Validation.obligatoire("  Dupont  ", "Nom"));
    }

    @Test
    void obligatoireRefuseVideEtNull() {
        ServiceException e = assertThrows(ServiceException.class, () -> Validation.obligatoire("   ", "Nom"));
        assertTrue(e.getMessage().contains("Nom"));
        assertThrows(ServiceException.class, () -> Validation.obligatoire(null, "Nom"));
    }

    @Test
    void emailValide() throws ServiceException {
        assertEquals("jean@dijon.fr", Validation.email(" jean@dijon.fr "));
    }

    @Test
    void emailInvalide() {
        assertThrows(ServiceException.class, () -> Validation.email("jean"));
        assertThrows(ServiceException.class, () -> Validation.email("jean@dijon"));
        assertThrows(ServiceException.class, () -> Validation.email("je an@dijon.fr"));
        assertThrows(ServiceException.class, () -> Validation.email(""));
    }

    @Test
    void facultatifRemplaceNullParVide() {
        assertEquals("", Validation.facultatif(null));
        assertEquals("Dijon", Validation.facultatif(" Dijon "));
    }

    @Test
    void traduireExpliqueLesDoublons() {
        ServiceException e = Validation.traduire("Erreur : ",
                new SQLIntegrityConstraintViolationException("Duplicate entry", "23000", 1062));
        assertTrue(e.getMessage().contains("valeur unique"));
    }

    @Test
    void traduireGardeLeMessageDesAutresErreurs() {
        ServiceException e = Validation.traduire("Erreur : ", new SQLException("connexion perdue"));
        assertEquals("Erreur : connexion perdue", e.getMessage());
    }
}
