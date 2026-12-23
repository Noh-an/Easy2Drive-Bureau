package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Lecon;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Archivage et réactivation des élèves (RG-04, RP-13). Le journal Archivage est alimenté par le trigger
 * (en test : TriggerArchivageH2, même règle que trg_eleve_archivage en MySQL).
 */
class ArchivageServiceTest extends BaseDeTest {

    private final GestionService service = new GestionService();

    private static boolean archive(int idEleve) throws SQLException {
        Object v = valeur("SELECT eArchivage FROM Eleve WHERE eIdUtilisateur = ?", idEleve);
        return Boolean.TRUE.equals(v) || (v instanceof Number n && n.intValue() == 1);
    }

    private static Object etat(int idEleve) throws SQLException {
        return valeur("SELECT eEtat FROM Eleve WHERE eIdUtilisateur = ?", idEleve);
    }

    private static int journal(int idEleve, String action) throws SQLException {
        return compter("SELECT COUNT(*) FROM Archivage WHERE arIdEleve = ? AND arAction = ?", idEleve, action);
    }

    // ------------------------------------------------------------ archiver

    @Test
    void reserveAuDirecteur() {
        connecterFormateurDijon();
        assertThrows(ServiceException.class, () -> service.archiverEleve(ELE_DIJON));
        assertThrows(ServiceException.class, () -> service.desarchiverEleve(ELE_DIJON));
        assertThrows(ServiceException.class, service::listerElevesArchives);
    }

    @Test
    void archiverUnEleve() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);

        assertTrue(archive(ELE_DIJON));
        assertEquals("TERMINE", etat(ELE_DIJON));
        assertTrue(service.listerEleves().isEmpty(), "il disparaît de la liste des élèves actifs");
        assertEquals(List.of(ELE_DIJON), service.listerElevesArchives().stream().map(Eleve::getId).toList());
    }

    @Test
    void lArchivageEstJournaliseAvecLeFormateurReferent() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        assertEquals(1, journal(ELE_DIJON, "ARCHIVAGE"));
        assertEquals(FOR_DIJON, compter("SELECT arIdFormateur FROM Archivage WHERE arIdEleve = ?", ELE_DIJON),
                "le formateur référent du moment est conservé (v3 enregistrait NULL)");
        assertNotNull(valeur("SELECT arDate FROM Archivage WHERE arIdEleve = ?", ELE_DIJON));
    }

    @Test
    void toutesLesDonneesSontConservees() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        assertEquals("Petit", valeur("SELECT uNom FROM Utilisateur WHERE uId = ?", ELE_DIJON));
        assertEquals("NEPH-3", valeur("SELECT eNEPH FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON));
        assertEquals("3 rue C", valeur("SELECT eRue FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON));
        assertEquals(FOR_DIJON, compter("SELECT eIdFormateur FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON));
        assertEquals(1, compter("SELECT COUNT(*) FROM MotDePasse WHERE mIdUtilisateur = ?", ELE_DIJON));
        assertEquals(1, compter("SELECT COUNT(*) FROM Lecon WHERE lIdEleve = ?", ELE_DIJON), "ses leçons restent");
    }

    @Test
    void listeDesArchivesAvecDateEtReferent() throws ServiceException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        Eleve e = service.listerElevesArchives().get(0);
        assertEquals("Chloé Petit", e.getIdentite());
        assertEquals("Auto-école Dijon", e.getRaisonSociale());
        assertEquals("Bruno Bernard", e.getNomCompletFormateur());
        assertEquals("TERMINE", e.getEtat());
        assertEquals(LocalDate.now(), e.getDateArchivage().toLocalDate());
        assertEquals(1, e.getNombreLecons());
    }

    @Test
    void archiverDeuxFoisRefuse() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        assertThrows(ServiceException.class, () -> service.archiverEleve(ELE_DIJON));
        assertEquals(1, journal(ELE_DIJON, "ARCHIVAGE"), "pas de deuxième ligne de journal");
    }

    @Test
    void archiverHorsDeSonAutoEcoleRefuse() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.archiverEleve(ELE_BEAUNE));
        assertFalse(archive(ELE_BEAUNE));
    }

    @Test
    void archiverUnFormateurRefuse() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.archiverEleve(FOR_DIJON));
    }

    @Test
    void archivesDeSonAutoEcoleSeulement() throws ServiceException {
        connecterDirecteurBeaune();
        service.archiverEleve(ELE_BEAUNE);
        connecterDirecteurDijon();
        assertTrue(service.listerElevesArchives().isEmpty());
    }

    // ------------------------------------------------------------ réactiver

    @Test
    void reactiverUnEleve() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        service.desarchiverEleve(ELE_DIJON);

        assertFalse(archive(ELE_DIJON));
        assertEquals("EN_COURS", etat(ELE_DIJON), "il a un formateur référent");
        assertEquals(1, journal(ELE_DIJON, "REACTIVATION"));
        assertEquals(1, service.listerEleves().size(), "il revient dans la liste des élèves");
        assertTrue(service.listerElevesArchives().isEmpty());
    }

    @Test
    void reactiverSansReferentDonneAAttribuer() throws ServiceException, SQLException {
        executer("UPDATE Eleve SET eIdFormateur = NULL WHERE eIdUtilisateur = ?", ELE_DIJON);
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        service.desarchiverEleve(ELE_DIJON);
        assertEquals("A_ATTRIBUER", etat(ELE_DIJON));
    }

    @Test
    void reactiverUnEleveActifRefuse() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.desarchiverEleve(ELE_DIJON));
    }

    @Test
    void reactiverHorsDeSonAutoEcoleRefuse() throws ServiceException, SQLException {
        connecterDirecteurBeaune();
        service.archiverEleve(ELE_BEAUNE);
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.desarchiverEleve(ELE_BEAUNE));
        assertTrue(archive(ELE_BEAUNE));
    }

    @Test
    void historiqueCompletDuDossier() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        service.desarchiverEleve(ELE_DIJON);
        service.archiverEleve(ELE_DIJON);
        assertEquals(2, journal(ELE_DIJON, "ARCHIVAGE"));
        assertEquals(1, journal(ELE_DIJON, "REACTIVATION"));
    }

    @Test
    void lesAutresModificationsNeSontPasJournalisees() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.modifier(ELE_DIJON, "Petit", "Chloé", "chloe2@dijon.fr");
        executer("UPDATE Eleve SET eIdFormateur = NULL WHERE eIdUtilisateur = ?", ELE_DIJON);
        assertEquals(0, compter("SELECT COUNT(*) FROM Archivage"));
    }

    // ------------------------------------------------------------ effets sur le reste

    @Test
    void pasDeLeconPourUnEleveArchive() throws ServiceException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        Lecon l = new Lecon();
        l.setIdEleve(ELE_DIJON);
        l.setIdFormateur(FOR_DIJON);
        l.setDate(LocalDate.of(2026, 12, 1));
        l.setHeureDebut(LocalTime.of(10, 0));
        l.setDuree(60);
        ServiceException e = assertThrows(ServiceException.class, () -> new LeconService().ajouter(l));
        assertTrue(e.getMessage().contains("archivé"));
    }

    @Test
    void supprimerUnEleveArchive() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        service.supprimer(ELE_DIJON); // v3 : refusé par la clé étrangère RESTRICT
        assertEquals(0, compter("SELECT COUNT(*) FROM Eleve WHERE eIdUtilisateur = ?", ELE_DIJON));
        assertEquals(0, compter("SELECT COUNT(*) FROM Archivage WHERE arIdEleve = ?", ELE_DIJON),
                "son journal part avec lui");
    }

    @Test
    void supprimerLeFormateurReferentDUnArchive() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.archiverEleve(ELE_DIJON);
        service.supprimer(FOR_DIJON);
        assertTrue(archive(ELE_DIJON), "l'élève archivé est conservé");
        assertEquals(1, journal(ELE_DIJON, "ARCHIVAGE"), "la ligne de journal est conservée");
        assertNull(valeur("SELECT arIdFormateur FROM Archivage WHERE arIdEleve = ?", ELE_DIJON),
                "le formateur disparu est remplacé par NULL dans le journal");
    }
}
