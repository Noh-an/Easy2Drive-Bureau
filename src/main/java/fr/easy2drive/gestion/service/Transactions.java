package fr.easy2drive.gestion.service;

import fr.easy2drive.gestion.config.Database;

import java.sql.Connection;
import java.sql.SQLException;

/** Exécute un bloc dans une transaction (commit si succès, rollback sinon). */
final class Transactions {

    @FunctionalInterface
    interface Travail<T> {
        T executer(Connection c) throws SQLException, ServiceException;
    }

    private Transactions() {
    }

    static <T> T executer(Travail<T> travail) throws SQLException, ServiceException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                T r = travail.executer(c);
                c.commit();
                return r;
            } catch (SQLException | ServiceException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
