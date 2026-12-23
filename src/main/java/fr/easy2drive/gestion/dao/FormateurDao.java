package fr.easy2drive.gestion.dao;

import fr.easy2drive.gestion.model.Formateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table Formateur. */
public class FormateurDao {

    /**
     * Liste des formateurs de l'auto-école avec nombre et noms des élèves associés (hors archivés).
     */
    public List<Formateur> listerParAutoEcole(Connection c, int idAutoEcole) throws SQLException {
        String sql = "SELECT u.uId, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, f.fNumeroAutorisation, "
                + "COUNT(e.eIdUtilisateur) AS nbEleves, "
                + "GROUP_CONCAT(CONCAT(ue.uPrenom, ' ', ue.uNom) ORDER BY ue.uNom, ue.uPrenom SEPARATOR ', ') AS nomsEleves "
                + "FROM Utilisateur u "
                + "JOIN AutoEcole a ON u.uIdAutoEcole = a.aId "
                + "JOIN Formateur f ON u.uId = f.fIdUtilisateur "
                + "LEFT JOIN Eleve e ON f.fIdUtilisateur = e.eIdFormateur AND (e.eArchivage = 0 OR e.eArchivage IS NULL) "
                + "LEFT JOIN Utilisateur ue ON e.eIdUtilisateur = ue.uId "
                + "WHERE u.uIdAutoEcole = ? "
                + "GROUP BY u.uId, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, f.fNumeroAutorisation";
        List<Formateur> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAutoEcole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Formateur f = new Formateur();
                    f.setId(rs.getInt("uId"));
                    f.setNom(rs.getString("uNom"));
                    f.setPrenom(rs.getString("uPrenom"));
                    f.setEmail(rs.getString("uEmail"));
                    f.setRaisonSociale(rs.getString("aRaisonSociale"));
                    f.setNumeroAutorisation(rs.getString("fNumeroAutorisation"));
                    f.setNbEleves(rs.getInt("nbEleves"));
                    f.setNomsEleves(rs.getString("nomsEleves"));
                    liste.add(f);
                }
            }
        }
        return liste;
    }

    /** INSERT INTO Formateur (fIdUtilisateur, fNumeroAutorisation). */
    public void inserer(Connection c, int uId, String numeroAutorisation) throws SQLException {
        String sql = "INSERT INTO Formateur (fIdUtilisateur, fNumeroAutorisation) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setString(2, numeroAutorisation);
            ps.executeUpdate();
        }
    }
}
