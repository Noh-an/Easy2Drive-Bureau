package fr.easy2drive.gestion.config;

import fr.easy2drive.gestion.session.Session;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Connexions JDBC à devdb (équivalent de modele/Database.php + database.cfg).
 * <p>
 * Comme le PHP, le compte MySQL dépend du rôle de l'utilisateur connecté
 * (comptes définis dans DOC-SLAM/SQL/devdb/v0/privilege.sql) :
 * <ul>
 *   <li>pas de session, et tout accès à MotDePasse : compte « auth » (cpt_auth) ;</li>
 *   <li>Directeur : cpt_dir ; Formateur : cpt_for ; Eleve : cpt_ele ;</li>
 *   <li>autre rôle : compte « auth » (compte par défaut du PHP).</li>
 * </ul>
 * <p>
 * Ouvrir une connexion MySQL coûte cher (réseau, authentification, TLS) : une connexion est donc
 * ouverte une seule fois par compte puis réutilisée. Les appelants la ferment toujours avec
 * try-with-resources, mais ce {@code close()} ne ferme pas la connexion : il annule une transaction
 * restée ouverte et remet l'autocommit, puis la connexion retourne dans le cache. Une connexion
 * coupée (serveur redémarré, délai d'inactivité) est détectée et rouverte au prochain appel.
 * Les connexions réelles sont fermées par {@link #fermerConnexions()} (déconnexion, arrêt de l'application).
 * L'application n'accède à la base que depuis le thread JavaFX : une connexion n'est jamais partagée
 * entre deux threads.
 */
public final class Database {

    private static final String FICHIER = "/db.properties";
    /** Délai, en secondes, du test de validité d'une connexion du cache. */
    private static final int DELAI_VALIDITE = 2;
    private static Properties proprietes;
    /** Connexions ouvertes, par compte (« auth », « directeur »… ou « rgpd »). */
    private static final Map<String, Connection> ouvertes = new HashMap<>();

    private Database() {
    }

    private static synchronized Properties proprietes() {
        if (proprietes == null) {
            try (InputStream in = Database.class.getResourceAsStream(FICHIER)) {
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

    /** Ouvre une vraie connexion. */
    @FunctionalInterface
    interface Ouverture {
        Connection ouvrir() throws SQLException;
    }

    private static Connection ouvrir(String compte) throws SQLException {
        return partagee(compte, () -> ouvrirReelle(compte));
    }

    /**
     * Connexion du cache pour {@code cle}, ouverte avec {@code ouverture} si elle n'existe pas
     * ou n'est plus valide. L'appelant la « ferme » comme d'habitude.
     */
    static synchronized Connection partagee(String cle, Ouverture ouverture) throws SQLException {
        Connection c = ouvertes.get(cle);
        if (c == null || !estValide(c)) {
            fermerSansErreur(c);
            ouvertes.remove(cle);
            c = ouverture.ouvrir();
            ouvertes.put(cle, c);
        }
        return nonFermable(c);
    }

    /** Ferme toutes les connexions du cache (déconnexion, arrêt de l'application). */
    public static synchronized void fermerConnexions() {
        ouvertes.values().forEach(Database::fermerSansErreur);
        ouvertes.clear();
    }

    private static boolean estValide(Connection c) {
        try {
            return c.isValid(DELAI_VALIDITE);
        } catch (SQLException e) {
            return false;
        }
    }

    private static void fermerSansErreur(Connection c) {
        if (c == null) {
            return;
        }
        try {
            c.close();
        } catch (SQLException e) {
            // connexion déjà coupée : rien à faire
        }
    }

    /**
     * Enveloppe de la connexion dont {@code close()} la remet en état (rollback d'une transaction
     * non terminée, autocommit) au lieu de la fermer. Les autres méthodes sont transmises telles quelles.
     */
    private static Connection nonFermable(Connection reelle) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, methode, args) -> {
                    switch (methode.getName()) {
                        case "close" -> {
                            if (!reelle.getAutoCommit()) {
                                reelle.rollback();
                                reelle.setAutoCommit(true);
                            }
                            return null;
                        }
                        case "isClosed" -> {
                            return reelle.isClosed();
                        }
                        case "equals" -> {
                            return proxy == args[0];
                        }
                        case "hashCode" -> {
                            return System.identityHashCode(proxy);
                        }
                        default -> {
                            try {
                                return methode.invoke(reelle, args);
                            } catch (InvocationTargetException e) {
                                throw e.getCause();
                            }
                        }
                    }
                });
    }

    private static Connection ouvrirReelle(String compte) throws SQLException {
        Properties p = proprietes();
        String user = p.getProperty("db." + compte + ".user");
        if (user == null) {
            throw new IllegalStateException("db." + compte + ".user manquant dans db.properties.");
        }
        return DriverManager.getConnection(p.getProperty("db.url"), user,
                p.getProperty("db." + compte + ".password", ""));
    }

    /** Connexion avec le compte correspondant au rôle de la session. L'appelant la ferme. */
    public static Connection getConnection() throws SQLException {
        if (!Session.estOuverte()) {
            return ouvrir("auth");
        }
        String role = Session.getRole();
        if (Session.ROLE_DIRECTEUR.equals(role)) {
            return ouvrir("directeur");
        }
        if (Session.ROLE_FORMATEUR.equals(role)) {
            return ouvrir("formateur");
        }
        if (Session.ROLE_ELEVE.equals(role)) {
            return ouvrir("eleve");
        }
        return ouvrir("auth");
    }

    /** Connexion du compte « auth » : authentification et table MotDePasse (seul compte autorisé). */
    public static Connection getConnexionAuthentification() throws SQLException {
        return ouvrir("auth");
    }
}
