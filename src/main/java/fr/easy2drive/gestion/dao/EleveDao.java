package fr.easy2drive.gestion.dao;

import fr.easy2drive.gestion.model.Eleve;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table Eleve. */
public class EleveDao {

    /** Liste des élèves de l'auto-école avec les informations de leur formateur référent (hors archivés). */
    public List<Eleve> listerParAutoEcole(Connection c, int idAutoEcole) throws SQLException {
        String sql = "SELECT u.uId, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, "
                + "uf.uNom AS nomFormateur, uf.uPrenom AS prenomFormateur, "
                + "uf.uEmail AS emailFormateur, f.fNumeroAutorisation AS numeroAutorisationFormateur "
                + "FROM Utilisateur u "
                + "JOIN AutoEcole a ON u.uIdAutoEcole = a.aId "
                + "JOIN Eleve e ON u.uId = e.eIdUtilisateur "
                + "LEFT JOIN Formateur f ON f.fIdUtilisateur = e.eIdFormateur "
                + "LEFT JOIN Utilisateur uf ON uf.uId = f.fIdUtilisateur "
                + "WHERE u.uIdAutoEcole = ? "
                + "AND (e.eArchivage = 0 OR e.eArchivage IS NULL)";
        List<Eleve> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAutoEcole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Eleve e = new Eleve();
                    e.setId(rs.getInt("uId"));
                    e.setNom(rs.getString("uNom"));
                    e.setPrenom(rs.getString("uPrenom"));
                    e.setEmail(rs.getString("uEmail"));
                    e.setRaisonSociale(rs.getString("aRaisonSociale"));
                    e.setNomFormateur(rs.getString("nomFormateur"));
                    e.setPrenomFormateur(rs.getString("prenomFormateur"));
                    e.setEmailFormateur(rs.getString("emailFormateur"));
                    e.setNumeroAutorisationFormateur(rs.getString("numeroAutorisationFormateur"));
                    liste.add(e);
                }
            }
        }
        return liste;
    }

    /**
     * Élèves de l'auto-école avec les informations de suivi du tableau de bord : date d'inscription,
     * formateur référent, date de la dernière leçon suivie (au plus tard {@code aujourdhui})
     * et nombre total de leçons (passées et à venir). Les élèves archivés sont exclus, comme dans
     * {@link #listerParAutoEcole}.
     */
    public List<Eleve> listerSuivi(Connection c, int idAutoEcole, LocalDate aujourdhui) throws SQLException {
        String sql = "SELECT u.uId, u.uNom, u.uPrenom, u.uEmail, e.eDateInscription, e.eIdFormateur, "
                + "(SELECT MAX(l.lDate) FROM Lecon l WHERE l.lIdEleve = u.uId AND l.lDate <= ?) AS derniere, "
                + "(SELECT COUNT(*) FROM Lecon l WHERE l.lIdEleve = u.uId) AS nombre "
                + "FROM Utilisateur u JOIN Eleve e ON u.uId = e.eIdUtilisateur "
                + "WHERE u.uIdAutoEcole = ? AND (e.eArchivage = 0 OR e.eArchivage IS NULL) "
                + "ORDER BY u.uNom, u.uPrenom";
        List<Eleve> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(aujourdhui));
            ps.setInt(2, idAutoEcole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Eleve e = new Eleve();
                    e.setId(rs.getInt("uId"));
                    e.setNom(rs.getString("uNom"));
                    e.setPrenom(rs.getString("uPrenom"));
                    e.setEmail(rs.getString("uEmail"));
                    Date inscription = rs.getDate("eDateInscription");
                    e.setDateInscription(inscription == null ? null : inscription.toLocalDate());
                    int idFormateur = rs.getInt("eIdFormateur");
                    e.setIdFormateur(rs.wasNull() ? null : idFormateur);
                    Date derniere = rs.getDate("derniere");
                    e.setDerniereLecon(derniere == null ? null : derniere.toLocalDate());
                    e.setNombreLecons(rs.getInt("nombre"));
                    liste.add(e);
                }
            }
        }
        return liste;
    }

    /** INSERT INTO Eleve (…, eDateInscription = CURRENT_DATE(), eNEPH). */
    public void inserer(Connection c, int uId, Eleve e) throws SQLException {
        String sql = "INSERT INTO Eleve (eIdUtilisateur, eDateNaissance, eRue, eCodePostal, eVille, "
                + "eDateInscription, eNEPH) VALUES (?, ?, ?, ?, ?, CURRENT_DATE(), ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, uId);
            if (e.getDateNaissance() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(e.getDateNaissance()));
            }
            ps.setString(3, e.getRue());
            ps.setString(4, e.getCodePostal());
            ps.setString(5, e.getVille());
            // NEPH vide -> NULL (sinon conflit UNIQUE dès le 2e élève sans NEPH)
            if (e.getNeph() == null || e.getNeph().isBlank()) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, e.getNeph());
            }
            ps.executeUpdate();
        }
    }

    /** Retire le formateur référent de ses élèves (avant suppression du formateur). */
    public int detacherDuFormateur(Connection c, int idFormateur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Eleve SET eIdFormateur = NULL WHERE eIdFormateur = ?")) {
            ps.setInt(1, idFormateur);
            return ps.executeUpdate();
        }
    }
    // Changer l'état d'un élève (sans formateur, en cours, formation terminée)
    public int changerEtat(Connection c, int idEleve, String etat) throws SQLException {
        String sql = "UPDATE Eleve SET eEtat = ? WHERE eIdUtilisateur = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, etat);
            ps.setInt(2, idEleve);
            return ps.executeUpdate();
        }
    }

    /** Condition « l'élève appartient à l'auto-école » (paramètre : id de l'auto-école). */
    private static final String DE_L_AUTO_ECOLE =
            " AND eIdUtilisateur IN (SELECT uId FROM Utilisateur WHERE uIdAutoEcole = ?)";

    /**
     * Archive un élève actif de l'auto-école : eArchivage = 1 et eEtat = 'TERMINE'.
     * Le trigger trg_eleve_archivage (v4) écrit alors une ligne « ARCHIVAGE » dans le journal Archivage.
     * Retourne 0 si l'élève n'existe pas dans cette auto-école ou est déjà archivé.
     */
    public int archiver(Connection c, int idEleve, int idAutoEcole) throws SQLException {
        String sql = "UPDATE Eleve SET eEtat = 'TERMINE', eArchivage = 1 "
                + "WHERE eIdUtilisateur = ? AND (eArchivage = 0 OR eArchivage IS NULL)" + DE_L_AUTO_ECOLE;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEleve);
            ps.setInt(2, idAutoEcole);
            return ps.executeUpdate();
        }
    }

    /**
     * Réactive un élève archivé de l'auto-école : eArchivage = 0 et état de formation recalculé
     * (EN_COURS s'il a un formateur référent, A_ATTRIBUER sinon). Le trigger écrit une ligne « REACTIVATION ».
     * Retourne 0 si l'élève n'existe pas dans cette auto-école ou n'est pas archivé.
     */
    public int desarchiver(Connection c, int idEleve, int idAutoEcole) throws SQLException {
        String sql = "UPDATE Eleve SET eArchivage = 0, "
                + "eEtat = CASE WHEN eIdFormateur IS NULL THEN 'A_ATTRIBUER' ELSE 'EN_COURS' END "
                + "WHERE eIdUtilisateur = ? AND eArchivage = 1" + DE_L_AUTO_ECOLE;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEleve);
            ps.setInt(2, idAutoEcole);
            return ps.executeUpdate();
        }
    }

    /** Vrai si l'élève est archivé (faux s'il n'existe pas). */
    public boolean estArchive(Connection c, int idEleve) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT eArchivage FROM Eleve WHERE eIdUtilisateur = ?")) {
            ps.setInt(1, idEleve);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    /**
     * Élèves archivés de l'auto-école : identité, formateur référent, état, nombre de leçons et date
     * du dernier archivage (lue dans le journal). Les plus récemment archivés d'abord.
     */
    public List<Eleve> listerArchives(Connection c, int idAutoEcole) throws SQLException {
        String sql = "SELECT u.uId, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, e.eEtat, e.eIdFormateur, "
                + "uf.uNom AS nomFormateur, uf.uPrenom AS prenomFormateur, uf.uEmail AS emailFormateur, "
                + "(SELECT MAX(ar.arDate) FROM Archivage ar "
                + "  WHERE ar.arIdEleve = u.uId AND ar.arAction = 'ARCHIVAGE') AS dateArchivage, "
                + "(SELECT COUNT(*) FROM Lecon l WHERE l.lIdEleve = u.uId) AS nombre "
                + "FROM Utilisateur u "
                + "JOIN AutoEcole a ON u.uIdAutoEcole = a.aId "
                + "JOIN Eleve e ON u.uId = e.eIdUtilisateur "
                + "LEFT JOIN Utilisateur uf ON uf.uId = e.eIdFormateur "
                + "WHERE u.uIdAutoEcole = ? AND e.eArchivage = 1 "
                + "ORDER BY dateArchivage DESC, u.uNom, u.uPrenom";
        List<Eleve> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAutoEcole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Eleve e = new Eleve();
                    e.setId(rs.getInt("uId"));
                    e.setNom(rs.getString("uNom"));
                    e.setPrenom(rs.getString("uPrenom"));
                    e.setEmail(rs.getString("uEmail"));
                    e.setRaisonSociale(rs.getString("aRaisonSociale"));
                    e.setEtat(rs.getString("eEtat"));
                    int idFormateur = rs.getInt("eIdFormateur");
                    e.setIdFormateur(rs.wasNull() ? null : idFormateur);
                    e.setNomFormateur(rs.getString("nomFormateur"));
                    e.setPrenomFormateur(rs.getString("prenomFormateur"));
                    e.setEmailFormateur(rs.getString("emailFormateur"));
                    java.sql.Timestamp date = rs.getTimestamp("dateArchivage");
                    e.setDateArchivage(date == null ? null : date.toLocalDateTime());
                    e.setNombreLecons(rs.getInt("nombre"));
                    e.setArchivage(true);
                    liste.add(e);
                }
            }
        }
        return liste;
    }
}
