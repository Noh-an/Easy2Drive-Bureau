package fr.easy2drive.gestion.service;

/** Erreur métier dont le message est destiné à l'utilisateur. */
public class ServiceException extends Exception {
    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
