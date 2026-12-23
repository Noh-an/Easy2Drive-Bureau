package fr.easy2drive.gestion.dao;

import fr.easy2drive.gestion.model.Identifiants;
import fr.easy2drive.gestion.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Accès à la table Utilisateur. */
public class UtilisateurDao {

    /** Requête getCredentials de database.cfg, reprise à l'identique. */
    private static final String SQL_IDENTIFIANTS =
            "SELECT u.uId, m.mMdp, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, u.uIdAutoEcole, u.uDirecteur, "
                    + "(CASE WHEN u.uDirecteur = 1 THEN 'Directeur' "
                    + "      WHEN f.fIdUtilisateur IS NOT NULL THEN 'Formateur' "
                    + "      WHEN e.eIdUtilisateur IS NOT NULL THEN 'Eleve' "
                    + "      ELSE 'Utilisateur' END) AS role "
                    + "FROM Utilisateur u "
                    + "JOIN AutoEcole a ON u.uIdAutoEcole = a.aId "
                    + "LEFT JOIN Formateur f ON u.uId = f.fIdUtilisateur "
                    + "LEFT JOIN Eleve e ON u.uId = e.eIdUtilisateur "
                    + "LEFT JOIN MotDePasse m ON u.uId = m.mIdUtilisateur "
                    + "WHERE u.uLogin = ?";

    public Identifiants trouverIdentifiants(Connection c, String login) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_IDENTIFIANTS)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Identifiants(
                        rs.getInt("uId"), rs.getString("mMdp"), rs.getString("uNom"),
                        rs.getString("uPrenom"), rs.getString("uEmail"), rs.getString("aRaisonSociale"),
                        rs.getInt("uIdAutoEcole"), rs.getString("role"));
            }
        }
    }

    /** Charge un utilisateur de l'auto-école donnée (null s'il n'en fait pas partie). */
    public Utilisateur trouverParId(Connection c, int uId, int idAutoEcole) throws SQLException {
        String sql = "SELECT u.uId, u.uNom, u.uPrenom, u.uEmail, u.uLogin, a.aRaisonSociale "
                + "FROM Utilisateur u JOIN AutoEcole a ON u.uIdAutoEcole = a.aId "
                + "WHERE u.uId = ? AND u.uIdAutoEcole = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setInt(2, idAutoEcole);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Utilisateur u = new Utilisateur(rs.getInt("uId"), rs.getString("uNom"),
                        rs.getString("uPrenom"), rs.getString("uEmail"), rs.getString("aRaisonSociale"));
                u.setLogin(rs.getString("uLogin"));
                return u;
            }
        }
    }

    /** INSERT INTO Utilisateur (uNom, uPrenom, uLogin, uEmail, uIdAutoEcole). Retourne le nouvel uId. */
    public int inserer(Connection c, String nom, String prenom, String login, String email, int idAutoEcole)
            throws SQLException {
        String sql = "INSERT INTO Utilisateur (uNom, uPrenom, uLogin, uEmail, uIdAutoEcole) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, login);
            ps.setString(4, email);
            ps.setInt(5, idAutoEcole);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("Identifiant du nouvel utilisateur non retourné.");
                }
                return rs.getInt(1);
            }
        }
    }

    /** UPDATE Utilisateur SET uNom, uPrenom, uEmail, limité à l'auto-école. */
    public int modifier(Connection c, int uId, String nom, String prenom, String email, int idAutoEcole)
            throws SQLException {
        String sql = "UPDATE Utilisateur SET uNom = ?, uPrenom = ?, uEmail = ? WHERE uId = ? AND uIdAutoEcole = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, email);
            ps.setInt(4, uId);
            ps.setInt(5, idAutoEcole);
            return ps.executeUpdate();
        }
    }

    /** DELETE FROM Utilisateur, limité à l'auto-école. */
    public int supprimer(Connection c, int uId, int idAutoEcole) throws SQLException {
        String sql = "DELETE FROM Utilisateur WHERE uId = ? AND uIdAutoEcole = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setInt(2, idAutoEcole);
            return ps.executeUpdate();
        }
    }
}
