package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.dao.EleveDao;
import fr.easy2drive.gestion.dao.LeconDao;
import fr.easy2drive.gestion.model.Anomalie;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.TableauDeBord;
import fr.easy2drive.gestion.session.Session;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tableau de bord (exigence 4) : synthèse de l'activité de l'auto-école, réservée au Directeur.
 * Les indicateurs sont recalculés à chaque appel, à partir des données courantes.
 */
public class TableauDeBordService {

    /** Seuil, en jours, des indicateurs « sans leçon depuis » et « inscrit sans leçon ». */
    static final int SEUIL_JOURS = 30;
    /** Nombre de prochaines leçons affichées. */
    static final int NOMBRE_PROCHAINES = 10;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final LeconDao leconDao = new LeconDao();
    private final EleveDao eleveDao = new EleveDao();

    public TableauDeBord charger() throws ServiceException {
        return charger(LocalDate.now());
    }

    /** Calcule le tableau de bord à la date {@code jour} (paramètre pour les tests). */
    public TableauDeBord charger(LocalDate jour) throws ServiceException {
        if (!Session.estDirecteur()) {
            throw new ServiceException("Accès réservé au directeur.");
        }
        int idAuto = Session.getIdAutoEcole();
        try (Connection c = Database.getConnection()) {
            List<Lecon> aVenir = leconDao.rechercher(c, idAuto, jour, null, null, null);
            List<Eleve> eleves = eleveDao.listerSuivi(c, idAuto, jour);

            List<Lecon> duJour = aVenir.stream().filter(l -> l.getDate().equals(jour)).toList();
            List<Lecon> prochaines = aVenir.stream().filter(l -> l.getDate().isAfter(jour))
                    .limit(NOMBRE_PROCHAINES).toList();
            List<Eleve> sansReferent = eleves.stream().filter(e -> e.getIdFormateur() == null).toList();
            List<Eleve> sansLecon = eleves.stream().filter(e -> sansLeconDepuis(e, jour)).toList();

            List<Anomalie> anomalies = new ArrayList<>(chevauchements(aVenir));
            anomalies.addAll(inscritsSansLecon(eleves, jour));
            anomalies.sort(Comparator.comparing(Anomalie::date, Comparator.nullsLast(Comparator.naturalOrder())));

            return new TableauDeBord(jour, duJour, prochaines, sansReferent, sansLecon, anomalies);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du calcul du tableau de bord : " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------ règles (statiques, testées sans base)

    /**
     * Élève qui n'a suivi aucune leçon depuis au moins {@link #SEUIL_JOURS} jours : sa dernière leçon
     * date d'au moins 30 jours, ou il n'en a jamais suivi. Les élèves inscrits depuis moins de 30 jours
     * ne sont pas comptés : ils n'ont pas encore eu le temps de commencer.
     */
    static boolean sansLeconDepuis(Eleve e, LocalDate jour) {
        LocalDate limite = jour.minusDays(SEUIL_JOURS);
        if (e.getDerniereLecon() != null) {
            return !e.getDerniereLecon().isAfter(limite);
        }
        return e.getDateInscription() == null || !e.getDateInscription().isAfter(limite);
    }

    /** Anomalie : élève inscrit depuis plus de 30 jours qui n'a aucune leçon, ni passée ni prévue. */
    static List<Anomalie> inscritsSansLecon(List<Eleve> eleves, LocalDate jour) {
        LocalDate limite = jour.minusDays(SEUIL_JOURS);
        return eleves.stream()
                .filter(e -> e.getNombreLecons() == 0)
                .filter(e -> e.getDateInscription() != null && e.getDateInscription().isBefore(limite))
                .map(e -> new Anomalie(Anomalie.SANS_LECON, e.getDateInscription(),
                        e.getIdentite() + " est inscrit(e) depuis le " + e.getDateInscription().format(FORMAT_DATE)
                                + " et n'a aucune leçon planifiée."))
                .toList();
    }

    /**
     * Anomalie : deux leçons enregistrées se chevauchent pour le même élève ou le même formateur.
     * Cela ne peut pas arriver depuis l'application (RG-01, RG-02), mais peut venir d'une saisie
     * faite ailleurs (espace Pro, SQL). Une anomalie par paire de leçons.
     * Les leçons doivent être triées par date (ordre de LeconDao.rechercher).
     */
    static List<Anomalie> chevauchements(List<Lecon> lecons) {
        List<Anomalie> anomalies = new ArrayList<>();
        for (int i = 0; i < lecons.size(); i++) {
            Lecon a = lecons.get(i);
            for (int j = i + 1; j < lecons.size() && lecons.get(j).getDate().equals(a.getDate()); j++) {
                Lecon b = lecons.get(j);
                boolean memePersonne = a.getIdEleve() == b.getIdEleve() || a.getIdFormateur() == b.getIdFormateur();
                if (memePersonne && LeconService.chevauchent(a, b)) {
                    String qui = a.getIdFormateur() == b.getIdFormateur()
                            ? "le formateur " + a.getIdentiteFormateur()
                            : "l'élève " + a.getIdentiteEleve();
                    anomalies.add(new Anomalie(Anomalie.CHEVAUCHEMENT, a.getDate(),
                            "Deux leçons se chevauchent pour " + qui + " le " + a.getDate().format(FORMAT_DATE)
                                    + " (" + a.getHeureDebut() + " – " + a.getHeureFin() + " et "
                                    + b.getHeureDebut() + " – " + b.getHeureFin() + ")."));
                }
            }
        }
        return anomalies;
    }
}
