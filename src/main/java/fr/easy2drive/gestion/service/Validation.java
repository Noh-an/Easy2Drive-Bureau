package fr.easy2drive.gestion.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.regex.Pattern;

/** Contrôles de saisie (équivalent des attributs HTML required / type="email" du PHP). */
final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Validation() {
    }

    static String obligatoire(String valeur, String champ) throws ServiceException {
        if (valeur == null || valeur.isBlank()) {
            throw new ServiceException("Le champ « " + champ + " » est obligatoire.");
        }
        return valeur.trim();
    }

    static String email(String valeur) throws ServiceException {
        String v = obligatoire(valeur, "Email");
        if (!EMAIL.matcher(v).matches()) {
            throw new ServiceException("L'adresse email n'est pas valide.");
        }
        return v;
    }

    static String facultatif(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }

    /** Traduit une erreur SQL en message lisible. */
    static ServiceException traduire(String prefixe, SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException || e.getErrorCode() == 1062) {
            return new ServiceException(prefixe
                    + "une valeur unique est déjà utilisée (login, email, NEPH ou numéro d'autorisation).", e);
        }
        return new ServiceException(prefixe + e.getMessage(), e);
    }
}
