package fr.easy2drive.gestion.config;

import fr.easy2drive.gestion.BaseDeTest;
import fr.easy2drive.gestion.session.Session;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Choix du compte MySQL selon le rôle (comme modele/Database.php). */
class DatabaseTest extends BaseDeTest {

    private static String compteUtilise(Connection c) throws SQLException {
        try (Connection conn = c; Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT CURRENT_USER()")) {
            rs.next();
            return rs.getString(1).toLowerCase();
        }
    }

    @Test
    void sansSessionOnUtiliseLeCompteAuth() throws SQLException {
        assertEquals("cpt_auth", compteUtilise(Database.getConnection()));
    }

    @Test
    void directeurUtiliseCptDir() throws SQLException {
        connecterDirecteurDijon();
        assertEquals("cpt_dir", compteUtilise(Database.getConnection()));
    }

    @Test
    void formateurUtiliseCptFor() throws SQLException {
        connecterFormateurDijon();
        assertEquals("cpt_for", compteUtilise(Database.getConnection()));
    }

    @Test
    void eleveUtiliseCptEle() throws SQLException {
        connecterEleveDijon();
        assertEquals("cpt_ele", compteUtilise(Database.getConnection()));
    }

    @Test
    void roleInconnuUtiliseLeCompteAuth() throws SQLException {
        Session.ouvrir(99, "X", "Y", "x@y.fr", "Utilisateur", "Auto-école Dijon", AE_DIJON);
        assertEquals("cpt_auth", compteUtilise(Database.getConnection()));
    }

    @Test
    void laTableMotDePasseSeLitToujoursAvecCptAuth() throws SQLException {
        connecterDirecteurDijon();
        assertEquals("cpt_auth", compteUtilise(Database.getConnexionAuthentification()));
    }
}
