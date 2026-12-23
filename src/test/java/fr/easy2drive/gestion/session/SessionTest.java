package fr.easy2drive.gestion.session;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Utilisateur connecté (équivalent de $_SESSION). */
class SessionTest {

    @AfterEach
    void fermer() {
        Session.fermer();
    }

    @Test
    void ouvrirMemoriseLUtilisateur() {
        Session.ouvrir(7, "Martin", "Alice", "alice@dijon.fr", Session.ROLE_DIRECTEUR, "Auto-école Dijon", 3);
        assertTrue(Session.estOuverte());
        assertEquals(7, Session.getIdUtilisateur());
        assertEquals(3, Session.getIdAutoEcole());
        assertEquals("Alice Martin", Session.getIdentite());
        assertEquals("alice@dijon.fr", Session.getEmail());
        assertEquals("Auto-école Dijon", Session.getRaisonSociale());
        assertEquals(Session.ROLE_DIRECTEUR, Session.getRole());
    }

    @Test
    void seulLeDirecteurEstDirecteur() {
        Session.ouvrir(1, "N", "P", "e@x.fr", Session.ROLE_DIRECTEUR, "AE", 1);
        assertTrue(Session.estDirecteur());
        Session.ouvrir(2, "N", "P", "e@x.fr", Session.ROLE_FORMATEUR, "AE", 1);
        assertFalse(Session.estDirecteur());
        Session.ouvrir(3, "N", "P", "e@x.fr", Session.ROLE_ELEVE, "AE", 1);
        assertFalse(Session.estDirecteur());
    }

    @Test
    void fermerEffaceTout() {
        Session.ouvrir(7, "Martin", "Alice", "alice@dijon.fr", Session.ROLE_DIRECTEUR, "AE", 3);
        Session.fermer();
        assertFalse(Session.estOuverte());
        assertFalse(Session.estDirecteur());
        assertNull(Session.getRole());
        assertNull(Session.getNom());
    }

    @Test
    void sansConnexionLesIdentifiantsSontInaccessibles() {
        assertThrows(IllegalStateException.class, Session::exigerConnexion);
        assertThrows(IllegalStateException.class, Session::getIdUtilisateur);
        assertThrows(IllegalStateException.class, Session::getIdAutoEcole);
    }

    @Test
    void exigerConnexionPasseSiConnecte() {
        Session.ouvrir(1, "N", "P", "e@x.fr", Session.ROLE_ELEVE, "AE", 1);
        assertDoesNotThrow(Session::exigerConnexion);
    }

    @Test
    void majIdentiteChangeNomPrenomEmail() {
        Session.ouvrir(1, "Martin", "Alice", "alice@dijon.fr", Session.ROLE_ELEVE, "AE", 1);
        Session.majIdentite("Dupont", "Jean", "jean@dijon.fr");
        assertEquals("Jean Dupont", Session.getIdentite());
        assertEquals("jean@dijon.fr", Session.getEmail());
        assertEquals(1, Session.getIdUtilisateur());
    }
}
