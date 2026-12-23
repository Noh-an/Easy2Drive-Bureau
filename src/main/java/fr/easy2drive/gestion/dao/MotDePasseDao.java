package fr.easy2drive.gestion.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/** Accès à la table MotDePasse. */
public class MotDePasseDao {

    /** INSERT INTO MotDePasse (mIdUtilisateur, mMdp). mDateRenouvellement reste NULL, comme en PHP. */
    public void inserer(Connection c, int uId, String hash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO MotDePasse (mIdUtilisateur, mMdp) VALUES (?, ?)")) {
            ps.setInt(1, uId);
            ps.setString(2, hash);
            ps.executeUpdate();
        }
    }

    /** UPDATE MotDePasse SET mMdp = ?, mDateRenouvellement = CURRENT_DATE(). */
    public int modifier(Connection c, int uId, String hash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE MotDePasse SET mMdp = ?, mDateRenouvellement = CURRENT_DATE() WHERE mIdUtilisateur = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, uId);
            return ps.executeUpdate();
        }
    }

    /**
     * SELECT mDateRenouvellement. Optional vide = pas de ligne ou date NULL.
     */
    public Optional<LocalDate> dateRenouvellement(Connection c, int uId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT mDateRenouvellement FROM MotDePasse WHERE mIdUtilisateur = ?")) {
            ps.setInt(1, uId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Date d = rs.getDate(1);
                return d == null ? Optional.empty() : Optional.of(d.toLocalDate());
            }
        }
    }
}
