package fr.easy2drive.gestion;

import org.h2.api.Trigger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Équivalent, pour la base de test H2, du trigger MySQL {@code trg_eleve_archivage}
 * (docs/DOC-SLAM/SQL/devdb/v4/archivage_v4.sql). H2 n'exécute pas les triggers écrits en SQL :
 * il appelle une classe Java. La règle est la même :
 * <ul>
 *   <li>eArchivage passe à 1 : ligne « ARCHIVAGE » dans Archivage, avec le formateur référent ;</li>
 *   <li>eArchivage repasse à 0 : ligne « REACTIVATION ».</li>
 * </ul>
 * À garder identique au script SQL : si le trigger MySQL change, changer cette classe.
 */
public class TriggerArchivageH2 implements Trigger {

    /** Position des colonnes de Eleve dans schema-test.sql. */
    private static final int ID_ELEVE = 0;
    private static final int ID_FORMATEUR = 7;
    private static final int ARCHIVAGE = 8;

    @Override
    public void fire(Connection c, Object[] avant, Object[] apres) throws SQLException {
        boolean etaitArchive = archive(avant[ARCHIVAGE]);
        boolean estArchive = archive(apres[ARCHIVAGE]);
        if (etaitArchive == estArchive) {
            return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Archivage (arIdEleve, arIdFormateur, arAction, arDate) VALUES (?, ?, ?, CURRENT_TIMESTAMP)")) {
            ps.setObject(1, apres[ID_ELEVE]);
            ps.setObject(2, apres[ID_FORMATEUR]);
            ps.setString(3, estArchive ? "ARCHIVAGE" : "REACTIVATION");
            ps.executeUpdate();
        }
    }

    private static boolean archive(Object valeur) {
        if (valeur instanceof Boolean b) {
            return b;
        }
        return valeur instanceof Number n && n.intValue() == 1;
    }
}
