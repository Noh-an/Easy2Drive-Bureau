package fr.easy2drive.gestion.dao;

import fr.easy2drive.gestion.model.Lecon;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès à la table Lecon. Lecon n'a pas de colonne auto-école : on la retrouve par le formateur
 * (Utilisateur.uIdAutoEcole). Chaque requête filtre sur l'auto-école de la session.
 */
public class LeconDao {

    /** Lecture d'une leçon avec l'identité de l'élève (ue) et du formateur (uf). */
    private static final String SELECT = "SELECT l.lId, l.lIdEleve, l.lIdFormateur, l.lDate, l.lHeureDebut, l.lDuree, "
            + "ue.uPrenom AS ePrenom, ue.uNom AS eNom, uf.uPrenom AS fPrenom, uf.uNom AS fNom "
            + "FROM Lecon l "
            + "JOIN Utilisateur ue ON ue.uId = l.lIdEleve "
            + "JOIN Utilisateur uf ON uf.uId = l.lIdFormateur "
            + "WHERE uf.uIdAutoEcole = ? ";

    /** Condition « la leçon appartient à l'auto-école » pour UPDATE et DELETE. */
    private static final String DE_L_AUTO_ECOLE =
            " AND lIdFormateur IN (SELECT uId FROM Utilisateur WHERE uIdAutoEcole = ?)";

    /** Toutes les leçons de l'auto-école, par date et heure. */
    public List<Lecon> listerParAutoEcole(Connection c, int idAutoEcole) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY l.lDate, l.lHeureDebut")) {
            ps.setInt(1, idAutoEcole);
            return lire(ps);
        }
    }

    /** Leçons d'une journée qui concernent cet élève ou ce formateur (contrôle des chevauchements). */
    public List<Lecon> listerDuJour(Connection c, int idAutoEcole, LocalDate date, int idEleve, int idFormateur)
            throws SQLException {
        String sql = SELECT + "AND l.lDate = ? AND (l.lIdEleve = ? OR l.lIdFormateur = ?) ORDER BY l.lHeureDebut";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAutoEcole);
            ps.setDate(2, Date.valueOf(date));
            ps.setInt(3, idEleve);
            ps.setInt(4, idFormateur);
            return lire(ps);
        }
    }

    /**
     * Leçons de l'auto-école selon des critères facultatifs (null = pas de filtre) :
     * période [du, au] incluse, élève, formateur. Triées par date et heure.
     * Sert au planning (jour, semaine, élève, formateur), à la recherche et au tableau de bord.
     */
    public List<Lecon> rechercher(Connection c, int idAutoEcole, LocalDate du, LocalDate au,
                                  Integer idEleve, Integer idFormateur) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        List<Object> parametres = new ArrayList<>();
        parametres.add(idAutoEcole);
        if (du != null) {
            sql.append("AND l.lDate >= ? ");
            parametres.add(Date.valueOf(du));
        }
        if (au != null) {
            sql.append("AND l.lDate <= ? ");
            parametres.add(Date.valueOf(au));
        }
        if (idEleve != null) {
            sql.append("AND l.lIdEleve = ? ");
            parametres.add(idEleve);
        }
        if (idFormateur != null) {
            sql.append("AND l.lIdFormateur = ? ");
            parametres.add(idFormateur);
        }
        sql.append("ORDER BY l.lDate, l.lHeureDebut");
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            return lire(ps);
        }
    }

    private static List<Lecon> lire(PreparedStatement ps) throws SQLException {
        List<Lecon> liste = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Lecon l = new Lecon();
                l.setId(rs.getInt("lId"));
                l.setIdEleve(rs.getInt("lIdEleve"));
                l.setIdFormateur(rs.getInt("lIdFormateur"));
                l.setDate(rs.getDate("lDate").toLocalDate());
                l.setHeureDebut(rs.getTime("lHeureDebut").toLocalTime());
                l.setDuree(rs.getInt("lDuree"));
                l.setIdentiteEleve(rs.getString("ePrenom") + " " + rs.getString("eNom"));
                l.setIdentiteFormateur(rs.getString("fPrenom") + " " + rs.getString("fNom"));
                liste.add(l);
            }
        }
        return liste;
    }

    /** INSERT INTO Lecon ; lId est en AUTO_INCREMENT. Retourne l'identifiant créé. */
    public int inserer(Connection c, Lecon l) throws SQLException {
        String sql = "INSERT INTO Lecon (lIdEleve, lIdFormateur, lDate, lHeureDebut, lDuree) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, l);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (!cles.next()) {
                    throw new SQLException("Identifiant de la leçon non retourné.");
                }
                return cles.getInt(1);
            }
        }
    }

    /** Modifie une leçon de l'auto-école. Retourne 0 si elle n'existe pas dans cette auto-école. */
    public int modifier(Connection c, Lecon l, int idAutoEcole) throws SQLException {
        String sql = "UPDATE Lecon SET lIdEleve = ?, lIdFormateur = ?, lDate = ?, lHeureDebut = ?, lDuree = ? "
                + "WHERE lId = ?" + DE_L_AUTO_ECOLE;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, l);
            ps.setInt(6, l.getId());
            ps.setInt(7, idAutoEcole);
            return ps.executeUpdate();
        }
    }

    /** Supprime une leçon de l'auto-école. Retourne 0 si elle n'existe pas dans cette auto-école. */
    public int supprimer(Connection c, int idLecon, int idAutoEcole) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM Lecon WHERE lId = ?" + DE_L_AUTO_ECOLE)) {
            ps.setInt(1, idLecon);
            ps.setInt(2, idAutoEcole);
            return ps.executeUpdate();
        }
    }

    /** Paramètres 1 à 5 communs à INSERT et UPDATE. */
    private static void remplir(PreparedStatement ps, Lecon l) throws SQLException {
        ps.setInt(1, l.getIdEleve());
        ps.setInt(2, l.getIdFormateur());
        ps.setDate(3, Date.valueOf(l.getDate()));
        ps.setTime(4, Time.valueOf(l.getHeureDebut()));
        ps.setInt(5, l.getDuree());
    }
}
