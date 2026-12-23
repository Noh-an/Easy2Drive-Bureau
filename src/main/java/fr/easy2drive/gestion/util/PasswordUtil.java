package fr.easy2drive.gestion.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Hachage compatible avec PHP password_hash(PASSWORD_DEFAULT) / password_verify (bcrypt $2y$).
 */
public final class PasswordUtil {

    private static final int COUT_BCRYPT = 10;

    private static final Pattern MINUSCULE = Pattern.compile("[a-z]");
    private static final Pattern MAJUSCULE = Pattern.compile("[A-Z]");
    private static final Pattern CHIFFRE = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL = Pattern.compile("\\W");

    private PasswordUtil() {
    }

    /** Équivalent de password_verify(). Retourne false pour un hash absent ou non bcrypt. */
    public static boolean verifier(String motDePasse, String hash) {
        if (motDePasse == null || hash == null || hash.length() < 7) {
            return false;
        }
        String h = hash;
        if (h.startsWith("$2y$") || h.startsWith("$2b$")) {
            h = "$2a$" + h.substring(4);
        }
        if (!h.startsWith("$2a$")) {
            return false;
        }
        try {
            return BCrypt.checkpw(motDePasse, h);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            return false; // hash mal formé
        }
    }

    /** Équivalent de password_hash($mdp, PASSWORD_DEFAULT) : produit un hash $2y$. */
    public static String hacher(String motDePasse) {
        String h = BCrypt.hashpw(motDePasse, BCrypt.gensalt(COUT_BCRYPT));
        return "$2y$" + h.substring(4);
    }

    /**
     * Équivalent exact de verifUpdatePassword() (sessionFonctions.php) :
     * au moins 12 octets ET minuscule ET majuscule ET chiffre ET caractère spécial.
     */
    public static boolean respecteComplexite(String mdp) {
        if (mdp == null) {
            return false;
        }
        int pointsLong = mdp.getBytes(StandardCharsets.UTF_8).length >= 12 ? 1 : 0;
        int pointsComp = 0;
        if (MINUSCULE.matcher(mdp).find()) pointsComp += 1;
        if (MAJUSCULE.matcher(mdp).find()) pointsComp += 2;
        if (CHIFFRE.matcher(mdp).find()) pointsComp += 3;
        if (SPECIAL.matcher(mdp).find()) pointsComp += 4;
        return pointsLong * pointsComp == 10;
    }

    /** Libellé de force, comme la jauge JS de renouvellement.php. */
    public static String libelleForce(String val) {
        if (val == null || val.isEmpty()) {
            return "";
        }
        int score = 0;
        if (val.length() >= 12) score++;
        if (MINUSCULE.matcher(val).find()) score++;
        if (MAJUSCULE.matcher(val).find()) score++;
        if (CHIFFRE.matcher(val).find()) score++;
        if (SPECIAL.matcher(val).find()) score++;
        String[] niveaux = {"Très faible", "Faible", "Moyen", "Fort", "Très fort"};
        return niveaux[Math.max(0, Math.min(score - 1, 4))];
    }
}
