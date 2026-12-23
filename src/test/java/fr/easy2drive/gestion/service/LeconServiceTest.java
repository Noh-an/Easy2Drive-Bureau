package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Lecon;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Leçons : règles (sans base) puis ajout, modification, suppression (base de test). */
class LeconServiceTest extends BaseDeTest {

    /** Jour des leçons du jeu d'essai (9h00 - 10h00 dans chaque auto-école). */
    private static final LocalDate JOUR = LocalDate.of(2026, 11, 20);

    private final LeconService service = new LeconService();

    private static Lecon lecon(int id, int eleve, int formateur, LocalDate date, String debut, int duree) {
        Lecon l = new Lecon();
        l.setId(id);
        l.setIdEleve(eleve);
        l.setIdFormateur(formateur);
        l.setDate(date);
        l.setHeureDebut(LocalTime.parse(debut));
        l.setDuree(duree);
        return l;
    }

    // ------------------------------------------------------------ chevauchements

    @Test
    void deuxCreneauxQuiSeRecouvrentSeChevauchent() {
        Lecon a = lecon(1, 18, 6, JOUR, "09:00", 60);   // 9h00 - 10h00
        Lecon b = lecon(2, 19, 6, JOUR, "09:30", 60);   // 9h30 - 10h30
        assertTrue(LeconService.chevauchent(a, b));
        assertTrue(LeconService.chevauchent(b, a));
    }

    @Test
    void uneLeconInclueDansUneAutreLaChevauche() {
        Lecon longue = lecon(1, 18, 6, JOUR, "09:00", 120);  // 9h00 - 11h00
        Lecon courte = lecon(2, 19, 6, JOUR, "09:30", 30);   // 9h30 - 10h00
        assertTrue(LeconService.chevauchent(longue, courte));
    }

    @Test
    void deuxLeconsQuiSeSuiventNeSeChevauchentPas() {
        Lecon a = lecon(1, 18, 6, JOUR, "09:00", 60);   // finit à 10h00
        Lecon b = lecon(2, 18, 6, JOUR, "10:00", 60);   // commence à 10h00
        assertFalse(LeconService.chevauchent(a, b));
    }

    @Test
    void memeHeureUnAutreJourNeChevauchePas() {
        Lecon a = lecon(1, 18, 6, JOUR, "09:00", 60);
        Lecon b = lecon(2, 18, 6, JOUR.plusDays(1), "09:00", 60);
        assertFalse(LeconService.chevauchent(a, b));
    }

    @Test
    void conflitSiLeMemeFormateurEstDejaOccupe() {
        Lecon existante = lecon(1, 18, 6, JOUR, "09:00", 60);
        Lecon nouvelle = lecon(0, 19, 6, JOUR, "09:30", 60);
        assertEquals(1, LeconService.premierConflit(nouvelle, List.of(existante)).orElseThrow().getId());
    }

    @Test
    void conflitSiLeMemeEleveEstDejaOccupe() {
        Lecon existante = lecon(1, 18, 6, JOUR, "09:00", 60);
        Lecon nouvelle = lecon(0, 18, 7, JOUR, "09:30", 60);
        assertTrue(LeconService.premierConflit(nouvelle, List.of(existante)).isPresent());
    }

    @Test
    void pasDeConflitEntreDeuxCouplesElevesFormateursDifferents() {
        Lecon existante = lecon(1, 18, 6, JOUR, "09:00", 60);
        Lecon nouvelle = lecon(0, 19, 7, JOUR, "09:00", 60);
        assertTrue(LeconService.premierConflit(nouvelle, List.of(existante)).isEmpty());
    }

    @Test
    void uneLeconModifieeNeSeBloquePasElleMeme() {
        Lecon enBase = lecon(5, 18, 6, JOUR, "09:00", 60);
        Lecon modifiee = lecon(5, 18, 6, JOUR, "09:15", 60);   // même id : on la décale de 15 min
        assertTrue(LeconService.premierConflit(modifiee, List.of(enBase)).isEmpty());
    }

    // ------------------------------------------------------------ validation

    @Test
    void uneLeconCompleteEstValide() {
        assertDoesNotThrow(() -> LeconService.valider(lecon(0, 18, 6, JOUR, "09:00", 60)));
    }

    @Test
    void champsObligatoires() {
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 0, 6, JOUR, "09:00", 60)));
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 18, 0, JOUR, "09:00", 60)));
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 18, 6, null, "09:00", 60)));
        Lecon sansHeure = lecon(0, 18, 6, JOUR, "09:00", 60);
        sansHeure.setHeureDebut(null);
        assertThrows(ServiceException.class, () -> LeconService.valider(sansHeure));
    }

    @Test
    void laDureeDoitEtrePositive() {
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 18, 6, JOUR, "09:00", 0)));
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 18, 6, JOUR, "09:00", -30)));
    }

    @Test
    void laLeconDoitFinirAvantMinuit() {
        assertDoesNotThrow(() -> LeconService.valider(lecon(0, 18, 6, JOUR, "23:00", 60)));
        assertThrows(ServiceException.class, () -> LeconService.valider(lecon(0, 18, 6, JOUR, "23:30", 60)));
    }

    @Test
    void heureDeFinCalculee() {
        assertEquals(LocalTime.of(10, 30), lecon(0, 18, 6, JOUR, "09:00", 90).getHeureFin());
    }

    // ------------------------------------------------------------ saisies

    @Test
    void lectureDeLHeure() throws ServiceException {
        assertEquals(LocalTime.of(14, 30), LeconService.lireHeure("14:30"));
        assertEquals(LocalTime.of(9, 0), LeconService.lireHeure(" 9:00 "));
        assertThrows(ServiceException.class, () -> LeconService.lireHeure("14h30"));
        assertThrows(ServiceException.class, () -> LeconService.lireHeure("25:00"));
        assertThrows(ServiceException.class, () -> LeconService.lireHeure(""));
    }

    @Test
    void lectureDeLaDuree() throws ServiceException {
        assertEquals(60, LeconService.lireDuree("60"));
        assertThrows(ServiceException.class, () -> LeconService.lireDuree("une heure"));
        assertThrows(ServiceException.class, () -> LeconService.lireDuree(""));
    }

    // ------------------------------------------------------------ avec la base

    @Test
    void reserveAuDirecteur() {
        connecterFormateurDijon();
        assertThrows(ServiceException.class, service::lister);
        assertThrows(ServiceException.class, () -> service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "14:00", 60)));
        assertThrows(ServiceException.class, () -> service.supprimer(LECON_DIJON));
    }

    @Test
    void listeDesLeconsDeSonAutoEcoleSeulement() throws ServiceException {
        connecterDirecteurDijon();
        List<Lecon> lecons = service.lister();
        assertEquals(1, lecons.size());
        Lecon l = lecons.get(0);
        assertEquals(LECON_DIJON, l.getId());
        assertEquals(LocalTime.of(9, 0), l.getHeureDebut());
        assertEquals("Chloé Petit", l.getIdentiteEleve());
        assertEquals("Bruno Bernard", l.getIdentiteFormateur());
    }

    @Test
    void ajouterUneLecon() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        Lecon l = lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "14:00", 90);
        service.ajouter(l);

        assertTrue(l.getId() > 0, "l'identifiant généré est récupéré");
        assertEquals(90, compter("SELECT lDuree FROM Lecon WHERE lId = ?", l.getId()));
        assertEquals(2, service.lister().size());
    }

    @Test
    void lesLeconsSontTrieesParDateEtHeure() throws ServiceException {
        connecterDirecteurDijon();
        service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "07:00", 60));
        service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR.minusDays(1), "15:00", 60));
        List<Lecon> lecons = service.lister();
        assertEquals(JOUR.minusDays(1), lecons.get(0).getDate());
        assertEquals(LocalTime.of(7, 0), lecons.get(1).getHeureDebut());
        assertEquals(LocalTime.of(9, 0), lecons.get(2).getHeureDebut());
    }

    @Test
    void creneauDejaPrisRefuse() throws SQLException {
        connecterDirecteurDijon();
        ServiceException e = assertThrows(ServiceException.class,
                () -> service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "09:30", 60)));
        assertTrue(e.getMessage().contains("chevauche"));
        assertEquals(1, compter("SELECT COUNT(*) FROM Lecon WHERE lIdFormateur = ?", FOR_DIJON));
    }

    @Test
    void lesLeconsDUneAutreAutoEcoleNeBloquentPas() throws ServiceException {
        // Beaune a une leçon à 9h00 le même jour : elle ne concerne ni cet élève ni ce formateur.
        connecterDirecteurDijon();
        service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "10:00", 60));
    }

    @Test
    void eleveOuFormateurDUneAutreAutoEcoleRefuse() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.ajouter(lecon(0, ELE_BEAUNE, FOR_DIJON, JOUR, "14:00", 60)));
        assertThrows(ServiceException.class, () -> service.ajouter(lecon(0, ELE_DIJON, FOR_BEAUNE, JOUR, "14:00", 60)));
    }

    @Test
    void unDirecteurNePeutPasEtreLeFormateur() {
        // L'id existe dans l'auto-école mais n'est pas un formateur : la clé étrangère le refuse.
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.ajouter(lecon(0, ELE_DIJON, DIR_DIJON, JOUR, "14:00", 60)));
    }

    @Test
    void saisieInvalideRefuseeAvantLaBase() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "14:00", 0)));
    }

    @Test
    void modifierUneLecon() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.modifier(lecon(LECON_DIJON, ELE_DIJON, FOR_DIJON, JOUR, "09:30", 45));
        assertEquals(45, compter("SELECT lDuree FROM Lecon WHERE lId = ?", LECON_DIJON));
        assertEquals("09:30", valeur("SELECT lHeureDebut FROM Lecon WHERE lId = ?", LECON_DIJON).toString().substring(0, 5));
    }

    @Test
    void modificationVersUnCreneauOccupeRefusee() throws ServiceException {
        connecterDirecteurDijon();
        Lecon autre = lecon(0, ELE_DIJON, FOR_DIJON, JOUR, "14:00", 60);
        service.ajouter(autre);
        assertThrows(ServiceException.class,
                () -> service.modifier(lecon(autre.getId(), ELE_DIJON, FOR_DIJON, JOUR, "09:15", 60)));
    }

    @Test
    void modifierUneLeconDUneAutreAutoEcoleImpossible() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class,
                () -> service.modifier(lecon(LECON_BEAUNE, ELE_DIJON, FOR_DIJON, JOUR, "16:00", 60)));
        assertEquals(ELE_BEAUNE, compter("SELECT lIdEleve FROM Lecon WHERE lId = ?", LECON_BEAUNE));
    }

    @Test
    void supprimerUneLecon() throws ServiceException, SQLException {
        connecterDirecteurDijon();
        service.supprimer(LECON_DIJON);
        assertEquals(0, compter("SELECT COUNT(*) FROM Lecon WHERE lId = ?", LECON_DIJON));
    }

    @Test
    void supprimerUneLeconDUneAutreAutoEcoleImpossible() throws SQLException {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.supprimer(LECON_BEAUNE));
        assertEquals(1, compter("SELECT COUNT(*) FROM Lecon WHERE lId = ?", LECON_BEAUNE));
    }

    // ------------------------------------------------------------ recherche (planning, critères)

    @Test
    void rechercheParPeriode() throws ServiceException {
        connecterDirecteurDijon();
        service.ajouter(lecon(0, ELE_DIJON, FOR_DIJON, JOUR.plusDays(7), "10:00", 60));
        assertEquals(1, service.rechercher(JOUR, JOUR, null, null).size(), "une seule leçon ce jour-là");
        assertEquals(2, service.rechercher(JOUR, JOUR.plusDays(7), null, null).size());
        assertEquals(1, service.rechercher(JOUR.plusDays(1), null, null, null).size(), "période ouverte");
        assertEquals(2, service.rechercher(null, null, null, null).size(), "sans critère : tout");
    }

    @Test
    void rechercheParEleveEtFormateur() throws ServiceException, SQLException {
        // Un deuxième élève à Dijon, avec une leçon.
        executer("INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole) "
                + "VALUES (50, 'ele50', 'Roux', 'Hugo', 'hugo@dijon.fr', 1)");
        executer("INSERT INTO Eleve (eIdUtilisateur, eDateNaissance, eRue, eCodePostal, eVille) "
                + "VALUES (50, '2006-01-01', 'r', '21000', 'Dijon')");
        connecterDirecteurDijon();
        service.ajouter(lecon(0, 50, FOR_DIJON, JOUR, "14:00", 60));

        assertEquals(1, service.rechercher(null, null, ELE_DIJON, null).size());
        assertEquals(1, service.rechercher(null, null, 50, null).size());
        assertEquals(2, service.rechercher(null, null, null, FOR_DIJON).size());
        assertEquals(1, service.rechercher(null, null, 50, FOR_DIJON).size(), "critères combinés");
    }

    @Test
    void rechercheNeSortJamaisDeSonAutoEcole() throws ServiceException {
        connecterDirecteurDijon();
        assertTrue(service.rechercher(null, null, ELE_BEAUNE, null).isEmpty());
        assertTrue(service.rechercher(null, null, null, FOR_BEAUNE).isEmpty());
    }

    @Test
    void periodeInverseeRefusee() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.rechercher(JOUR, JOUR.minusDays(1), null, null));
    }

    @Test
    void rechercheReserveeAuDirecteur() {
        connecterEleveDijon();
        assertThrows(ServiceException.class, () -> service.rechercher(null, null, null, null));
    }

    // ------------------------------------------------------------ formateurs disponibles (RG-03)

    @Test
    void formateurOccupeNonDisponible() throws ServiceException {
        connecterDirecteurDijon();
        assertTrue(service.formateursDisponibles(JOUR, LocalTime.of(9, 30), 60, 0).isEmpty(),
                "le seul formateur de Dijon a cours de 9h00 à 10h00");
    }

    @Test
    void formateurLibreDisponible() throws ServiceException {
        connecterDirecteurDijon();
        List<Formateur> libres = service.formateursDisponibles(JOUR, LocalTime.of(10, 0), 60, 0);
        assertEquals(1, libres.size());
        assertEquals(FOR_DIJON, libres.get(0).getId());
    }

    @Test
    void laLeconModifieeNeRendPasSonFormateurIndisponible() throws ServiceException {
        connecterDirecteurDijon();
        assertEquals(1, service.formateursDisponibles(JOUR, LocalTime.of(9, 30), 60, LECON_DIJON).size());
    }

    @Test
    void disponiblesSeulementDansSonAutoEcole() throws ServiceException {
        connecterDirecteurDijon();
        assertTrue(service.formateursDisponibles(JOUR, LocalTime.of(15, 0), 60, 0).stream()
                .noneMatch(f -> f.getId() == FOR_BEAUNE));
    }

    @Test
    void creneauIncompletRefuse() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.formateursDisponibles(null, LocalTime.of(9, 0), 60, 0));
        assertThrows(ServiceException.class, () -> service.formateursDisponibles(JOUR, LocalTime.of(9, 0), 0, 0));
    }

    @Test
    void disponiblesRegleSansBase() {
        Formateur occupe = new Formateur();
        occupe.setId(6);
        Formateur libre = new Formateur();
        libre.setId(7);
        List<Lecon> duJour = List.of(lecon(1, 18, 6, JOUR, "09:00", 60), lecon(2, 19, 7, JOUR, "11:00", 60));
        List<Formateur> resultat = LeconService.disponibles(List.of(occupe, libre), duJour,
                lecon(0, 20, 0, JOUR, "09:30", 60));
        assertEquals(List.of(libre), resultat);
    }

    @Test
    void supprimerUneLeconInexistante() {
        connecterDirecteurDijon();
        assertThrows(ServiceException.class, () -> service.supprimer(9999));
    }
}
