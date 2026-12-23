package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.dao.UtilisateurDao;
import fr.easy2drive.gestion.session.Session;

import java.sql.Connection;
import java.sql.SQLException;

/** Modification de ses propres informations (updateProfil.php). */
public class ProfilService {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    public void modifierMesInformations(String nom, String prenom, String email) throws ServiceException {
        Session.exigerConnexion();
        String n = Validation.obligatoire(nom, "Nom");
        String p = Validation.obligatoire(prenom, "Prénom");
        String e = Validation.email(email);
        try (Connection c = Database.getConnection()) {
            int lignes = utilisateurDao.modifier(c, Session.getIdUtilisateur(), n, p, e, Session.getIdAutoEcole());
            if (lignes == 0) {
                throw new ServiceException("Compte introuvable.");
            }
        } catch (SQLException ex) {
            throw Validation.traduire("Erreur lors de la mise à jour : ", ex);
        }
        Session.majIdentite(n, p, e);
        LogService.log("MODIFICATION", "Utilisateur");
    }
}
