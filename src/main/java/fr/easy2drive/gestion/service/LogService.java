package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.RgpdDatabase;
import fr.easy2drive.gestion.session.Session;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;

/**
 * Service de journalisation RGPD des actions utilisateurs dans la table Evenement.
 */
public final class LogService {

    private LogService() {
    }

    /**
     * Enregistre un événement dans la base de logs bdRgpdLog.
     * Cette méthode ne bloque jamais l'application en cas d'échec SQL.
     *
     * @param login      identifiant ou email de l'utilisateur
     * @param typeEvent  type d'action (CONNEXION, DECONNEXION, AJOUT, MODIFICATION, SUPPRESSION...)
     * @param tableCible table concernée (Eleve, Formateur, Lecon, MotDePasse...)
     */
    public static void log(String login, String typeEvent, String tableCible) {
        String sql = "INSERT INTO Evenement (loginUser, ipUser, typeEvent, tableCible, date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = RgpdDatabase.getConnexionLog();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String utilisateur = (login != null && !login.isBlank()) ? login : "anonyme";

            ps.setString(1, utilisateur);
            ps.setString(2, getIpUtilisateur());
            ps.setString(3, typeEvent);
            ps.setString(4, tableCible);
            ps.setDate(5, Date.valueOf(LocalDate.now()));

            ps.executeUpdate();

        } catch (Exception e) {
            // Un échec de log ne doit jamais empêcher l'utilisateur d'utiliser l'application
            System.err.println("[RGPD WARN] Échec d'enregistrement du log : " + e.getMessage());
        }
    }

    /**
     * Surcharge pratique qui prend automatiquement l'utilisateur connecté en session.
     * Très utile lors des ajouts / modifications / suppressions dans l'application.
     */
    public static void log(String typeEvent, String tableCible) {
        String login = "inconnu";
        if (Session.estOuverte()) {
            login = Session.getEmail() != null ? Session.getEmail() : Session.getIdentite();
        }
        log(login, typeEvent, tableCible);
    }

    /**
     * Récupère l'adresse IP locale de la machine hôte.
     * Tronque à 16 caractères max pour respecter VARCHAR(16) de la colonne ipUser.
     */
    private static String getIpUtilisateur() {
        try {
            String ip = InetAddress.getLocalHost().getHostAddress();
            if (ip != null) {
                // Si l'IP dépasse 16 caractères (ex: IPv6 longue), on la tronque
                return ip.length() > 16 ? ip.substring(0, 16) : ip;
            }
        } catch (UnknownHostException e) {
            // Si la résolution échoue
        }
        return "127.0.0.1";
    }
}