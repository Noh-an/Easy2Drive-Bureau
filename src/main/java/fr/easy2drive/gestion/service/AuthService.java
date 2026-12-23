package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.dao.MotDePasseDao;
import fr.easy2drive.gestion.dao.UtilisateurDao;
import fr.easy2drive.gestion.model.Identifiants;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/** Connexion, expiration et renouvellement du mot de passe (sessionFonctions.php / databaseFonctions.php). */
public class AuthService {

    private static final int DUREE_VALIDITE_JOURS = 90;

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final MotDePasseDao motDePasseDao = new MotDePasseDao();

    /** validate_session_authentication() : ouvre la Session si les identifiants sont corrects. */
    public boolean connecter(String login, String motDePasse) throws ServiceException {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            return false;
        }
        try (Connection c = Database.getConnexionAuthentification()) {
            Identifiants id = utilisateurDao.trouverIdentifiants(c, login);
            if (id == null || !PasswordUtil.verifier(motDePasse, id.hash())) {
                return false;
            }
            Session.ouvrir(id.id(), id.nom(), id.prenom(), id.email(), id.role(),
                    id.raisonSociale(), id.idAutoEcole());
            
            LogService.log(login, "CONNEXION", "Utilisateur");

            return true;
        } catch (SQLException e) {
            throw new ServiceException("Connexion à la base impossible : " + e.getMessage(), e);
        }
    }

    /** passwordExpired() : pas de date = expiré ; expiré si aujourd'hui >= date + 90 jours. */
    public boolean motDePasseExpire() throws ServiceException {
        try (Connection c = Database.getConnexionAuthentification()) {
            Optional<LocalDate> date = motDePasseDao.dateRenouvellement(c, Session.getIdUtilisateur());
            return estExpire(date.orElse(null), LocalDate.now());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la lecture du mot de passe : " + e.getMessage(), e);
        }
    }

    static boolean estExpire(LocalDate dateRenouvellement, LocalDate aujourdhui) {
        if (dateRenouvellement == null) {
            return true;
        }
        return !aujourdhui.isBefore(dateRenouvellement.plusDays(DUREE_VALIDITE_JOURS));
    }

    /** Traitement du formulaire de renouvellement.php. */
    public void changerMotDePasse(String nouveau, String confirmation) throws ServiceException {
        if (nouveau == null || !nouveau.equals(confirmation)) {
            throw new ServiceException("Les mots de passe saisis ne correspondent pas.");
        }
        if (!PasswordUtil.respecteComplexite(nouveau)) {
            throw new ServiceException("Le mot de passe doit contenir au moins 12 caractères, une minuscule, "
                    + "une majuscule, un chiffre et un caractère spécial.");
        }
        String hash = PasswordUtil.hacher(nouveau);
        try (Connection c = Database.getConnexionAuthentification()) {
            int n = motDePasseDao.modifier(c, Session.getIdUtilisateur(), hash);
            if (n == 0) {
                throw new ServiceException("Aucun mot de passe enregistré pour ce compte.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification : " + e.getMessage(), e);
        }
        LogService.log("MODIFICATION", "MotDePasse");
    }

    /** logout.php */
    public void deconnecter() {
        LogService.log("DECONNEXION", "Utilisateur");
        Session.fermer();
        Database.fermerConnexions();
    }
}
