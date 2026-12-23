package fr.easy2drive.gestion.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

import java.util.Optional;

/** Boîtes de dialogue standard. */
public final class Alertes {

    /** Feuille de style de l'IHM courante (null pour l'IHM classique). */
    private static String feuilleDeStyle;

    private Alertes() {
    }

    /** Appelé par l'IHM au moment d'appliquer son thème. */
    public static void setFeuilleDeStyle(String url) {
        feuilleDeStyle = url;
    }

    /** Applique la feuille de style courante à une boîte de dialogue. */
    public static void styler(DialogPane pane) {
        if (feuilleDeStyle != null) {
            pane.getStylesheets().add(feuilleDeStyle);
        }
    }

    public static void info(String message) {
        afficher(Alert.AlertType.INFORMATION, "Information", message);
    }

    public static void erreur(String message) {
        afficher(Alert.AlertType.ERROR, "Erreur", message);
    }

    public static boolean confirmer(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        styler(a.getDialogPane());
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    private static void afficher(Alert.AlertType type, String titre, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setTitle(titre);
        a.setHeaderText(null);
        styler(a.getDialogPane());
        a.showAndWait();
    }
}
