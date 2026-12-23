package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.model.Anomalie;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.TableauDeBord;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tableau de bord (exigence 4) : règles sans base, puis calcul sur la base de test. */
class TableauDeBordServiceTest extends BaseDeTest {

    /** Jour des leçons du jeu d'essai. */
    private static final LocalDate JOUR = LocalDate.of(2026, 11, 20);

    private final TableauDeBordService service = new TableauDeBordService();

    private static Eleve eleve(LocalDate inscription, LocalDate derniereLecon, int nombreLecons) {
        Eleve e = new Eleve();
        e.setPrenom("Chloé");
        e.setNom("Petit");
        e.setDateInscription(inscription);
        e.setDerniereLecon(derniereLecon);
        e.setNombreLecons(nombreLecons);
        return e;
    }

    private static Lecon lecon(int id, int eleve, int formateur, LocalDate date, String debut, int duree) {
        Lecon l = new Lecon();
        l.setId(id);
        l.setIdEleve(eleve);
        l.setIdFormateur(formateur);
        l.setDate(date);
        l.setHeureDebut(LocalTime.parse(debut));
        l.setDuree(duree);
        l.setIdentiteEleve("Élève " + eleve);
        l.setIdentiteFormateur("Formateur " + formateur);
        return l;
    }

    /** Insère une leçon directement en base, sans passer par les contrôles du service. */
    private static void insererLecon(int eleve, int formateur, LocalDate date, String debut, int duree)
            throws SQLException {
        executer("INSERT INTO Lecon (lIdEleve, lIdFormateur, lDate, lHeureDebut, lDuree) VALUES (?, ?, ?, ?, ?)",
                eleve, formateur, Date.valueOf(date), debut, duree);
    }

    private static void inscritLe(int eleve, LocalDate date) throws SQLException {
        executer("UPDATE Eleve SET eDateInscription = ? WHERE eIdUtilisateur = ?", Date.valueOf(date), eleve);
    }

    // ------------------------------------------------------------ règle « sans leçon depuis 30 jours »

    @Test
    void derniereLeconIlYA30JoursCompte() {
        assertTrue(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusYears(1), JOUR.minusDays(30), 5), JOUR));
        assertTrue(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusYears(1), JOUR.minusDays(90), 5), JOUR));
    }

    @Test
    void derniereLeconRecenteNeComptePas() {
        assertFalse(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusYears(1), JOUR.minusDays(29), 5), JOUR));
        assertFalse(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusYears(1), JOUR, 5), JOUR));
    }

    @Test
    void jamaisDeLeconCompteSeulementSiInscritDepuis30Jours() {
        assertTrue(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusDays(30), null, 0), JOUR));
        assertFalse(TableauDeBordService.sansLeconDepuis(eleve(JOUR.minusDays(5), null, 0), JOUR),
                "un élève qui vient de s'inscrire n'est pas signalé");
    }

    // ------------------------------------------------------------ règle « inscrit sans aucune leçon »

    @Test
    void inscritDepuisPlusDe30JoursSansLeconEstUneAnomalie() {
        List<Anomalie> a = TableauDeBordService.inscritsSansLecon(List.of(eleve(JOUR.minusDays(31), null, 0)), JOUR);
        assertEquals(1, a.size());
        assertEquals(Anomalie.SANS_LECON, a.get(0).type());
        assertTrue(a.get(0).description().contains("Chloé Petit"));
    }

    @Test
    void inscritDepuis30JoursExactementOuAvecUneLeconNestPasUneAnomalie() {
        assertTrue(TableauDeBordService.inscritsSansLecon(List.of(eleve(JOUR.minusDays(30), null, 0)), JOUR).isEmpty());
        assertTrue(TableauDeBordService.inscritsSansLecon(
                List.of(eleve(JOUR.minusDays(90), null, 1)), JOUR).isEmpty(), "une leçon prévue suffit");
    }

    // ------------------------------------------------------------ règle « chevauchements en base »

    @Test
    void chevauchementDuMemeFormateurDetecte() {
        List<Anomalie> a = TableauDeBordService.chevauchements(List.of(
                lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 19, 6, JOUR, "09:30", 60)));
        assertEquals(1, a.size());
        assertEquals(Anomalie.CHEVAUCHEMENT, a.get(0).type());
        assertTrue(a.get(0).description().contains("formateur"));
    }

    @Test
    void chevauchementDuMemeEleveDetecte() {
        List<Anomalie> a = TableauDeBordService.chevauchements(List.of(
                lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 18, 7, JOUR, "09:45", 60)));
        assertEquals(1, a.size());
        assertTrue(a.get(0).description().contains("élève"));
    }

    @Test
    void pasDAnomalieSansChevauchementOuEntrePersonnesDifferentes() {
        assertTrue(TableauDeBordService.chevauchements(List.of(
                lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 18, 6, JOUR, "10:00", 60))).isEmpty());
        assertTrue(TableauDeBordService.chevauchements(List.of(
                lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 19, 7, JOUR, "09:00", 60))).isEmpty());
        assertTrue(TableauDeBordService.chevauchements(List.of(
                lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 18, 6, JOUR.plusDays(1), "09:00", 60))).isEmpty());
    }

    // ------------------------------------------------------------ avec la base

    @Test
    void reserveAuDirecteur() {
        connecterFormateurDijon();
        assertThrows(ServiceException.class, () -> service.charger(JOUR));
        connecterEleveDijon();
        assertThrows(ServiceException.class, () -> service.charger(JOUR));
    }

    @Test
    void leconsDuJourDeSonAutoEcoleSeulement() throws ServiceException {
        connecterDirecteurDijon();
        TableauDeBord t = service.charger(JOUR);
        assertEquals(JOUR, t.jour());
        assertEquals(1, t.leconsDuJour().size(), "la leçon de Beaune le même jour n'apparaît pas");
        Lecon l = t.leconsDuJour().get(0);
        assertEquals(LECON_DIJON, l.getId());
        assertEquals("Chloé Petit", l.getIdentiteEleve());
        assertEquals("Bruno Bernard", l.getIdentiteFormateur());
    }

    @Test
    void leconsDuJourTrieesParHeure() throws ServiceException, SQLException {
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR, "07:30:00", 60);
        connecterDirecteurDijon();
        List<Lecon> duJour = service.charger(JOUR).leconsDuJour();
        assertEquals(LocalTime.of(7, 30), duJour.get(0).getHeureDebut());
        assertEquals(LocalTime.of(9, 0), duJour.get(1).getHeureDebut());
    }

    @Test
    void prochainesLeconsAPartirDeDemain() throws ServiceException, SQLException {
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR.plusDays(1), "10:00:00", 60);
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR.plusDays(3), "10:00:00", 60);
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR.minusDays(2), "10:00:00", 60); // passée
        connecterDirecteurDijon();
        List<Lecon> prochaines = service.charger(JOUR).prochainesLecons();
        assertEquals(2, prochaines.size(), "ni la leçon du jour ni la leçon passée");
        assertEquals(JOUR.plusDays(1), prochaines.get(0).getDate());
    }

    @Test
    void prochainesLeconsLimiteesA10() throws ServiceException, SQLException {
        for (int i = 1; i <= 12; i++) {
            insererLecon(ELE_DIJON, FOR_DIJON, JOUR.plusDays(i), "10:00:00", 60);
        }
        connecterDirecteurDijon();
        assertEquals(TableauDeBordService.NOMBRE_PROCHAINES, service.charger(JOUR).prochainesLecons().size());
    }

    @Test
    void elevesSansReferent() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        assertTrue(service.charger(JOUR).elevesSansReferent().isEmpty());
        executer("UPDATE Eleve SET eIdFormateur = NULL WHERE eIdUtilisateur IN (?, ?)", ELE_DIJON, ELE_BEAUNE);
        List<Eleve> sansReferent = service.charger(JOUR).elevesSansReferent();
        assertEquals(1, sansReferent.size(), "l'élève de Beaune n'apparaît pas");
        assertEquals(ELE_DIJON, sansReferent.get(0).getId());
    }

    @Test
    void elevesSansLeconDepuis30Jours() throws ServiceException, SQLException {
        inscritLe(ELE_DIJON, JOUR.minusYears(1));
        connecterDirecteurDijon();
        // Dernière leçon le 20/11 : 20 jours plus tard, rien ; 35 jours plus tard, l'élève est signalé.
        assertTrue(service.charger(JOUR.plusDays(20)).elevesSansLeconRecente().isEmpty());
        List<Eleve> sansLecon = service.charger(JOUR.plusDays(35)).elevesSansLeconRecente();
        assertEquals(1, sansLecon.size());
        assertEquals(JOUR, sansLecon.get(0).getDerniereLecon());
    }

    @Test
    void anomalieChevauchementEnBase() throws ServiceException, SQLException {
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR, "09:30:00", 60);   // chevauche la leçon de 9h00
        insererLecon(ELE_BEAUNE, FOR_BEAUNE, JOUR, "09:30:00", 60); // idem à Beaune
        connecterDirecteurDijon();
        List<Anomalie> anomalies = service.charger(JOUR).anomalies();
        assertEquals(1, anomalies.size(), "seule l'anomalie de Dijon est visible");
        assertEquals(Anomalie.CHEVAUCHEMENT, anomalies.get(0).type());
    }

    @Test
    void lesChevauchementsPassesNeSontPasSignales() throws ServiceException, SQLException {
        insererLecon(ELE_DIJON, FOR_DIJON, JOUR, "09:30:00", 60);
        connecterDirecteurDijon();
        assertTrue(service.charger(JOUR.plusDays(1)).anomalies().isEmpty());
    }

    @Test
    void anomalieInscritSansLecon() throws ServiceException, SQLException {
        executer("DELETE FROM Lecon WHERE lId = ?", LECON_DIJON);
        inscritLe(ELE_DIJON, JOUR.minusDays(60));
        connecterDirecteurDijon();
        List<Anomalie> anomalies = service.charger(JOUR).anomalies();
        assertEquals(1, anomalies.size());
        assertEquals(Anomalie.SANS_LECON, anomalies.get(0).type());
        assertTrue(anomalies.get(0).description().contains("Chloé Petit"));
    }

    @Test
    void lesElevesArchivesNeSontPasSignales() throws ServiceException, SQLException {
        executer("UPDATE Eleve SET eIdFormateur = NULL, eArchivage = 1 WHERE eIdUtilisateur = ?", ELE_DIJON);
        executer("DELETE FROM Lecon WHERE lId = ?", LECON_DIJON);
        inscritLe(ELE_DIJON, JOUR.minusDays(60));
        connecterDirecteurDijon();
        TableauDeBord t = service.charger(JOUR);
        assertTrue(t.elevesSansReferent().isEmpty());
        assertTrue(t.elevesSansLeconRecente().isEmpty());
        assertTrue(t.anomalies().isEmpty());
    }

    @Test
    void aucuneAnomalieSurLeJeuDEssai() throws ServiceException {
        connecterDirecteurDijon();
        assertTrue(service.charger(JOUR).anomalies().isEmpty());
    }
}
