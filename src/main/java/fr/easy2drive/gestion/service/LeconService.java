package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.dao.EleveDao;
import fr.easy2drive.gestion.dao.FormateurDao;
import fr.easy2drive.gestion.dao.LeconDao;
import fr.easy2drive.gestion.dao.UtilisateurDao;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.session.Session;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Gestion des leçons (v2, table Lecon) : consulter, ajouter, modifier, supprimer.
 * Réservée au Directeur ; toujours limitée à l'auto-école de la session.
 * Une leçon ne peut pas en chevaucher une autre du même élève ou du même formateur.
 */
public class LeconService {

    /** Fin de journée en minutes : une leçon ne déborde pas sur le lendemain. */
    private static final int MINUTES_PAR_JOUR = 24 * 60;
    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("H:mm");
    /** Erreur MySQL « clé étrangère invalide » (élève ou formateur inexistant). */
    private static final int ERREUR_CLE_ETRANGERE = 1452;

    private final LeconDao leconDao = new LeconDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final FormateurDao formateurDao = new FormateurDao();
    private final EleveDao eleveDao = new EleveDao();

    private static void exigerDirecteur() throws ServiceException {
        if (!Session.estDirecteur()) {
            throw new ServiceException("Accès réservé au directeur.");
        }
    }

    public List<Lecon> lister() throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            return leconDao.listerParAutoEcole(c, Session.getIdAutoEcole());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du chargement des leçons : " + e.getMessage(), e);
        }
    }

    /**
     * Leçons selon des critères facultatifs (null = tous) : période incluse, élève, formateur.
     * Sert au planning (jour, semaine, élève, formateur) et à la recherche.
     */
    public List<Lecon> rechercher(LocalDate du, LocalDate au, Integer idEleve, Integer idFormateur)
            throws ServiceException {
        exigerDirecteur();
        if (du != null && au != null && au.isBefore(du)) {
            throw new ServiceException("La date de fin de la période est avant la date de début.");
        }
        try (Connection c = Database.getConnection()) {
            return leconDao.rechercher(c, Session.getIdAutoEcole(), du, au, idEleve, idFormateur);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la recherche des leçons : " + e.getMessage(), e);
        }
    }

    /**
     * Formateurs de l'auto-école disponibles sur un créneau (RG-03) : aucune de leurs leçons ne le chevauche.
     * {@code idLeconIgnoree} est la leçon en cours de modification (0 pour une création) : elle ne compte pas.
     */
    public List<Formateur> formateursDisponibles(LocalDate date, LocalTime debut, int duree, int idLeconIgnoree)
            throws ServiceException {
        exigerDirecteur();
        if (date == null || debut == null || duree <= 0) {
            throw new ServiceException("Choisissez une date, une heure de début et une durée.");
        }
        int idAuto = Session.getIdAutoEcole();
        try (Connection c = Database.getConnection()) {
            Lecon creneau = new Lecon();
            creneau.setId(idLeconIgnoree);
            creneau.setDate(date);
            creneau.setHeureDebut(debut);
            creneau.setDuree(duree);
            return disponibles(formateurDao.listerParAutoEcole(c, idAuto),
                    leconDao.rechercher(c, idAuto, date, date, null, null), creneau);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la recherche des formateurs : " + e.getMessage(), e);
        }
    }

    public void ajouter(Lecon l) throws ServiceException {
        exigerDirecteur();
        valider(l);
        int idAuto = Session.getIdAutoEcole();
        try {
            Transactions.executer(c -> {
                controlerAvantEcriture(c, l, idAuto);
                l.setId(leconDao.inserer(c, l));
                return null;
            });
        } catch (SQLException ex) {
            throw traduire("Erreur lors de l'ajout de la leçon : ", ex);
        }
        LogService.log("AJOUT", "Lecon");
    }

    public void modifier(Lecon l) throws ServiceException {
        exigerDirecteur();
        valider(l);
        int idAuto = Session.getIdAutoEcole();
        try {
            Transactions.executer(c -> {
                controlerAvantEcriture(c, l, idAuto);
                if (leconDao.modifier(c, l, idAuto) == 0) {
                    throw new ServiceException("Leçon introuvable dans votre auto-école.");
                }
                return null;
            });
        } catch (SQLException ex) {
            throw traduire("Erreur lors de la modification de la leçon : ", ex);
        }
        LogService.log("MODIFICATION", "Lecon");
    }

    public void supprimer(int idLecon) throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            if (leconDao.supprimer(c, idLecon, Session.getIdAutoEcole()) == 0) {
                throw new ServiceException("Leçon introuvable dans votre auto-école.");
            }
        } catch (SQLException ex) {
            throw traduire("Erreur lors de la suppression de la leçon : ", ex);
        }
        LogService.log("SUPPRESSION", "Lecon");
    }

    /** Élève et formateur de l'auto-école, puis absence de chevauchement ce jour-là. */
    private void controlerAvantEcriture(Connection c, Lecon l, int idAuto) throws SQLException, ServiceException {
        if (utilisateurDao.trouverParId(c, l.getIdEleve(), idAuto) == null) {
            throw new ServiceException("Élève introuvable dans votre auto-école.");
        }
        if (eleveDao.estArchive(c, l.getIdEleve())) {
            throw new ServiceException("Cet élève est archivé : réactivez son dossier avant de lui planifier une leçon.");
        }
        if (utilisateurDao.trouverParId(c, l.getIdFormateur(), idAuto) == null) {
            throw new ServiceException("Formateur introuvable dans votre auto-école.");
        }
        List<Lecon> duJour = leconDao.listerDuJour(c, idAuto, l.getDate(), l.getIdEleve(), l.getIdFormateur());
        Optional<Lecon> conflit = premierConflit(l, duJour);
        if (conflit.isPresent()) {
            Lecon autre = conflit.get();
            String qui = autre.getIdFormateur() == l.getIdFormateur()
                    ? "le formateur " + autre.getIdentiteFormateur()
                    : "l'élève " + autre.getIdentiteEleve();
            throw new ServiceException("Ce créneau chevauche une autre leçon de " + qui + " ("
                    + autre.getHeureDebut() + " – " + autre.getHeureFin() + ").");
        }
    }

    private static ServiceException traduire(String prefixe, SQLException e) {
        if (e.getErrorCode() == ERREUR_CLE_ETRANGERE) {
            return new ServiceException(prefixe + "l'élève ou le formateur choisi n'existe pas.", e);
        }
        return new ServiceException(prefixe + e.getMessage(), e);
    }

    // ------------------------------------------------------------ règles (statiques, testées sans base)

    /** Champs obligatoires, durée positive, leçon terminée avant minuit. */
    static void valider(Lecon l) throws ServiceException {
        if (l.getIdEleve() <= 0) {
            throw new ServiceException("Veuillez choisir un élève.");
        }
        if (l.getIdFormateur() <= 0) {
            throw new ServiceException("Veuillez choisir un formateur.");
        }
        if (l.getDate() == null) {
            throw new ServiceException("Le champ « Date » est obligatoire.");
        }
        if (l.getHeureDebut() == null) {
            throw new ServiceException("Le champ « Heure de début » est obligatoire.");
        }
        if (l.getDuree() <= 0) {
            throw new ServiceException("La durée doit être supérieure à 0 minute.");
        }
        if (debut(l) + l.getDuree() > MINUTES_PAR_JOUR) {
            throw new ServiceException("La leçon doit se terminer avant minuit.");
        }
    }

    /** Deux leçons le même jour se chevauchent si chacune commence avant la fin de l'autre. */
    static boolean chevauchent(Lecon a, Lecon b) {
        return a.getDate().equals(b.getDate())
                && debut(a) < debut(b) + b.getDuree()
                && debut(b) < debut(a) + a.getDuree();
    }

    /**
     * Première leçon existante en conflit : même élève ou même formateur, et créneau qui chevauche.
     * La leçon elle-même (même id, cas d'une modification) est ignorée.
     */
    static Optional<Lecon> premierConflit(Lecon nouvelle, List<Lecon> existantes) {
        return existantes.stream()
                .filter(e -> e.getId() != nouvelle.getId())
                .filter(e -> e.getIdEleve() == nouvelle.getIdEleve() || e.getIdFormateur() == nouvelle.getIdFormateur())
                .filter(e -> chevauchent(nouvelle, e))
                .findFirst();
    }

    /** Formateurs dont aucune leçon du jour ne chevauche le créneau (la leçon du créneau elle-même est ignorée). */
    static List<Formateur> disponibles(List<Formateur> formateurs, List<Lecon> leconsDuJour, Lecon creneau) {
        return formateurs.stream()
                .filter(f -> leconsDuJour.stream()
                        .noneMatch(l -> l.getIdFormateur() == f.getId() && l.getId() != creneau.getId()
                                && chevauchent(l, creneau)))
                .toList();
    }

    /** Lit une heure saisie « 9:00 » ou « 14:30 ». */
    public static LocalTime lireHeure(String saisie) throws ServiceException {
        String v = Validation.obligatoire(saisie, "Heure de début");
        try {
            return LocalTime.parse(v, FORMAT_HEURE);
        } catch (DateTimeParseException e) {
            throw new ServiceException("L'heure de début doit être au format HH:MM (par exemple 14:30).");
        }
    }

    /** Lit une durée saisie en minutes. */
    public static int lireDuree(String saisie) throws ServiceException {
        String v = Validation.obligatoire(saisie, "Durée");
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ServiceException("La durée doit être un nombre de minutes (par exemple 60).");
        }
    }

    /** Heure de début en minutes depuis minuit (évite le passage de minuit de LocalTime). */
    private static int debut(Lecon l) {
        return l.getHeureDebut().getHour() * 60 + l.getHeureDebut().getMinute();
    }
}
