package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.dao.EleveDao;
import fr.easy2drive.gestion.dao.FormateurDao;
import fr.easy2drive.gestion.dao.MotDePasseDao;
import fr.easy2drive.gestion.dao.UtilisateurDao;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Gestion des élèves et formateurs (gestion.php, updateUser.php, updateFormateur.php, delete.php).
 * Réservée au Directeur ; toujours limitée à l'auto-école de la session.
 */
public class GestionService {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final EleveDao eleveDao = new EleveDao();
    private final FormateurDao formateurDao = new FormateurDao();
    private final MotDePasseDao motDePasseDao = new MotDePasseDao();

    private static void exigerDirecteur() throws ServiceException {
        if (!Session.estDirecteur()) {
            throw new ServiceException("Accès réservé au directeur.");
        }
    }

    public List<Eleve> listerEleves() throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            return eleveDao.listerParAutoEcole(c, Session.getIdAutoEcole());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du chargement des élèves : " + e.getMessage(), e);
        }
    }

    public List<Formateur> listerFormateurs() throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            return formateurDao.listerParAutoEcole(c, Session.getIdAutoEcole());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du chargement des formateurs : " + e.getMessage(), e);
        }
    }

    /** add_eleve() : Utilisateur + Eleve + MotDePasse dans une seule transaction. */
    public void ajouterEleve(String nom, String prenom, String login, String email, String mdp,
                             Eleve infos) throws ServiceException {
        exigerDirecteur();
        String n = Validation.obligatoire(nom, "Nom");
        String p = Validation.obligatoire(prenom, "Prénom");
        String l = Validation.obligatoire(login, "Login");
        String m = Validation.obligatoire(mdp, "Mot de passe");
        String e = Validation.email(email);
        if (infos.getDateNaissance() == null) {
            throw new ServiceException("Le champ « Date de naissance » est obligatoire.");
        }
        infos.setRue(Validation.facultatif(infos.getRue()));
        infos.setCodePostal(Validation.facultatif(infos.getCodePostal()));
        infos.setVille(Validation.facultatif(infos.getVille()));
        infos.setNeph(Validation.facultatif(infos.getNeph()));
        String hash = PasswordUtil.hacher(m);
        int idAuto = Session.getIdAutoEcole();
        int id;
        try {
            id = Transactions.executer(c -> {
                int nouvelId = utilisateurDao.inserer(c, n, p, l, e, idAuto);
                eleveDao.inserer(c, nouvelId, infos);
                return nouvelId;
            });
        } catch (SQLException ex) {
            throw Validation.traduire("Erreur lors de l'ajout : ", ex);
        }
        enregistrerMotDePasse(id, hash);
        LogService.log("AJOUT", "Eleve");
    }

    /**
     * INSERT INTO MotDePasse avec le compte « auth » (seul compte autorisé, comme en PHP).
     * Deux comptes = deux connexions : pas de transaction commune possible. Si l'insertion échoue,
     * on supprime l'utilisateur créé (CASCADE) pour ne jamais laisser un compte sans mot de passe.
     */
    private void enregistrerMotDePasse(int uId, String hash) throws ServiceException {
        try (Connection c = Database.getConnexionAuthentification()) {
            motDePasseDao.inserer(c, uId, hash);
        } catch (SQLException ex) {
            String annulation;
            try (Connection c = Database.getConnection()) {
                utilisateurDao.supprimer(c, uId, Session.getIdAutoEcole());
                annulation = "L'inscription a été annulée.";
            } catch (SQLException ex2) {
                annulation = "ATTENTION : l'utilisateur n° " + uId + " a été créé sans mot de passe "
                        + "et n'a pas pu être supprimé (" + ex2.getMessage() + ").";
            }
            throw new ServiceException("Erreur lors de l'enregistrement du mot de passe : "
                    + ex.getMessage() + "\n" + annulation, ex);
        }
    }

    /** add_formateur() : Utilisateur + Formateur + MotDePasse ; le numéro est préfixé « AUTH- » comme en PHP. */
    public void ajouterFormateur(String nom, String prenom, String login, String email, String mdp,
                                 String numAutorisation) throws ServiceException {
        exigerDirecteur();
        String n = Validation.obligatoire(nom, "Nom");
        String p = Validation.obligatoire(prenom, "Prénom");
        String l = Validation.obligatoire(login, "Login");
        String m = Validation.obligatoire(mdp, "Mot de passe");
        String e = Validation.email(email);
        String num = "AUTH-" + Validation.obligatoire(numAutorisation, "Numéro d'autorisation");
        String hash = PasswordUtil.hacher(m);
        int idAuto = Session.getIdAutoEcole();
        int id;
        try {
            id = Transactions.executer(c -> {
                int nouvelId = utilisateurDao.inserer(c, n, p, l, e, idAuto);
                formateurDao.inserer(c, nouvelId, num);
                return nouvelId;
            });
        } catch (SQLException ex) {
            throw Validation.traduire("Erreur lors de l'ajout : ", ex);
        }
        enregistrerMotDePasse(id, hash);
        LogService.log("AJOUT", "Formateur");
    }

    /** Charge un utilisateur de l'auto-école pour pré-remplir le formulaire de modification. */
    public Utilisateur charger(int uId) throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            Utilisateur u = utilisateurDao.trouverParId(c, uId, Session.getIdAutoEcole());
            if (u == null) {
                throw new ServiceException("Utilisateur introuvable dans votre auto-école.");
            }
            return u;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du chargement : " + e.getMessage(), e);
        }
    }

    /** update_user() / update_formateur() : nom, prénom, email. */
    public void modifier(int uId, String nom, String prenom, String email) throws ServiceException {
        exigerDirecteur();
        String n = Validation.obligatoire(nom, "Nom");
        String p = Validation.obligatoire(prenom, "Prénom");
        String e = Validation.email(email);
        try (Connection c = Database.getConnection()) {
            if (utilisateurDao.modifier(c, uId, n, p, e, Session.getIdAutoEcole()) == 0) {
                throw new ServiceException("Utilisateur introuvable dans votre auto-école.");
            }
        } catch (SQLException ex) {
            throw Validation.traduire("Erreur lors de la mise à jour : ", ex);
        }
        if (uId == Session.getIdUtilisateur()) {
            Session.majIdentite(n, p, e);
        }
        LogService.log("MODIFICATION", "Utilisateur");
    }

    /**
     * Archive un élève (RG-04) : il disparaît des listes, du planning à saisir et du tableau de bord, mais
     * toutes ses données (identité, coordonnées, leçons) sont conservées. Le trigger de la base journalise
     * l'opération dans la table Archivage. Réservé au Directeur et limité à son auto-école.
     */
    public void archiverEleve(int uId) throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            if (eleveDao.archiver(c, uId, Session.getIdAutoEcole()) == 0) {
                throw new ServiceException("Élève introuvable dans votre auto-école, ou déjà archivé.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'archivage de l'élève : " + e.getMessage(), e);
        }
        LogService.log("ARCHIVAGE", "Eleve");
    }

    /**
     * Réactive un élève archivé (retour de l'élève) : il réapparaît dans les listes ; son état de formation
     * redevient EN_COURS ou A_ATTRIBUER selon qu'il a un formateur référent. Journalisé par le trigger.
     */
    public void desarchiverEleve(int uId) throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            if (eleveDao.desarchiver(c, uId, Session.getIdAutoEcole()) == 0) {
                throw new ServiceException("Élève archivé introuvable dans votre auto-école.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la réactivation de l'élève : " + e.getMessage(), e);
        }
        LogService.log("DESARCHIVAGE", "Eleve");
    }

    /** Élèves archivés de l'auto-école, avec la date de leur archivage. */
    public List<Eleve> listerElevesArchives() throws ServiceException {
        exigerDirecteur();
        try (Connection c = Database.getConnection()) {
            return eleveDao.listerArchives(c, Session.getIdAutoEcole());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du chargement des élèves archivés : " + e.getMessage(), e);
        }
    }

    /**
     * delete_user() : suppression définitive, comme en PHP. Les lignes MotDePasse, Eleve et Formateur
     * partent par les ON DELETE CASCADE de la base (export_v0.sql).
     * Correction : la FK Eleve.eIdFormateur est aussi en CASCADE ; supprimer un formateur effacerait la fiche
     * Eleve de tous ses élèves. On détache donc d'abord ses élèves (eIdFormateur = NULL).
     */
    public void supprimer(int uId) throws ServiceException {
        exigerDirecteur();
        if (uId == Session.getIdUtilisateur()) {
            throw new ServiceException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        int idAuto = Session.getIdAutoEcole();
        try {
            Transactions.executer(c -> {
                if (utilisateurDao.trouverParId(c, uId, idAuto) == null) {
                    throw new ServiceException("Utilisateur introuvable dans votre auto-école.");
                }
                LogService.log("SUPPRESSION", "Utilisateur");
                eleveDao.detacherDuFormateur(c, uId);
                utilisateurDao.supprimer(c, uId, idAuto);
                return null;
            });
        } catch (SQLException ex) {
            throw Validation.traduire("Erreur lors de la suppression : ", ex);
        }
    }
}
