package fr.easy2drive.gestion;

import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Base commune des tests qui touchent la base de données.
 * <p>
 * Avant chaque test, la base H2 en mémoire (src/test/resources/db.properties) est vidée puis recréée
 * avec schema-test.sql : deux auto-écoles, chacune avec un directeur, un formateur, un élève et une leçon.
 * Les tests sont donc indépendants les uns des autres. La vraie base devdb n'est jamais touchée.
 */
public abstract class BaseDeTest {

    /** Mot de passe de tous les comptes du jeu d'essai. */
    protected static final String MDP = "Test1234!";
    private static final String HASH = PasswordUtil.hacher(MDP);

    // Jeu d'essai (schema-test.sql)
    protected static final int AE_DIJON = 1;
    protected static final int AE_BEAUNE = 2;
    protected static final int DIR_DIJON = 1;
    protected static final int FOR_DIJON = 2;
    protected static final int ELE_DIJON = 3;
    protected static final int DIR_BEAUNE = 4;
    protected static final int FOR_BEAUNE = 5;
    protected static final int ELE_BEAUNE = 6;
    protected static final int LECON_DIJON = 1;
    protected static final int LECON_BEAUNE = 2;

    @BeforeEach
    void recreerLaBase() throws SQLException {
        Session.fermer();
        try (Connection c = connexionAdmin(); Statement st = c.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("RUNSCRIPT FROM 'classpath:/schema-test.sql' CHARSET 'UTF-8'");
            // Tous les comptes : mot de passe MDP, renouvelé aujourd'hui (donc non expiré).
            st.execute("INSERT INTO MotDePasse (mIdUtilisateur, mMdp, mDateRenouvellement) "
                    + "SELECT uId, '" + HASH + "', CURRENT_DATE FROM Utilisateur");
        }
    }

    @AfterEach
    void fermerLaSession() {
        Session.fermer();
    }

    // ------------------------------------------------------------ sessions

    protected static void connecterDirecteurDijon() {
        Session.ouvrir(DIR_DIJON, "Martin", "Alice", "alice@dijon.fr", Session.ROLE_DIRECTEUR,
                "Auto-école Dijon", AE_DIJON);
    }

    protected static void connecterDirecteurBeaune() {
        Session.ouvrir(DIR_BEAUNE, "Durand", "David", "david@beaune.fr", Session.ROLE_DIRECTEUR,
                "Auto-école Beaune", AE_BEAUNE);
    }

    protected static void connecterFormateurDijon() {
        Session.ouvrir(FOR_DIJON, "Bernard", "Bruno", "bruno@dijon.fr", Session.ROLE_FORMATEUR,
                "Auto-école Dijon", AE_DIJON);
    }

    protected static void connecterEleveDijon() {
        Session.ouvrir(ELE_DIJON, "Petit", "Chloé", "chloe@dijon.fr", Session.ROLE_ELEVE,
                "Auto-école Dijon", AE_DIJON);
    }

    // ------------------------------------------------------------ lecture directe de la base

    /** Exécute une requête de comptage (SELECT COUNT(*) …) et retourne le nombre. */
    protected static int compter(String sql, Object... parametres) throws SQLException {
        Object v = valeur(sql, parametres);
        return v == null ? 0 : ((Number) v).intValue();
    }

    /** Première colonne de la première ligne, ou null s'il n'y a pas de ligne. */
    protected static Object valeur(String sql, Object... parametres) throws SQLException {
        try (Connection c = connexionAdmin(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        }
    }

    /** Exécute une modification directe (préparer un cas de test). */
    protected static void executer(String sql, Object... parametres) throws SQLException {
        try (Connection c = connexionAdmin(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                ps.setObject(i + 1, parametres[i]);
            }
            ps.executeUpdate();
        }
    }

    /** Connexion avec le compte auth, qui a créé la base H2 et en est administrateur. */
    private static Connection connexionAdmin() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = BaseDeTest.class.getResourceAsStream("/db.properties")) {
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return DriverManager.getConnection(p.getProperty("db.url"),
                p.getProperty("db.auth.user"), p.getProperty("db.auth.password"));
    }
}
