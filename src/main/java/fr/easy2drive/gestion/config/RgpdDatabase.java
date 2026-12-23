package fr.easy2drive.gestion.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class RgpdDatabase {

    private static final String FICHIER = "/db.properties";
    private static Properties proprietes;

    private RgpdDatabase() {
    }

    private static synchronized Properties proprietes() {
        if (proprietes == null) {
            try (InputStream in = RgpdDatabase.class.getResourceAsStream(FICHIER)) {
                if (in == null) {
                    throw new IllegalStateException(
                            "Fichier db.properties introuvable dans src/main/resources "
                                    + "(copiez db.properties.example en db.properties).");
                }
                Properties p = new Properties();
                p.load(in);
                proprietes = p;
            } catch (IOException e) {
                throw new IllegalStateException("Lecture de db.properties impossible : " + e.getMessage(), e);
            }
        }
        return proprietes;
    }

    private static Connection ouvrir(String compte) throws SQLException {
        Properties p = proprietes();
        String user = p.getProperty("db." + compte + ".user");
        if (user == null) {
            throw new IllegalStateException("db." + compte + ".user manquant dans db.properties.");
        }
        
        // On prend db.rgpd.url en priorité, sinon db.url
        String url = p.getProperty("db.rgpd.url", p.getProperty("db.url"));
        String password = p.getProperty("db." + compte + ".password", "");
        
        // Connexion réutilisée, comme celles de Database.
        return Database.partagee(compte, () -> DriverManager.getConnection(url, user, password));
    }

    public static Connection getConnexionLog() throws SQLException {
        return ouvrir("rgpd");
    }
}