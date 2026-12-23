package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Ihm;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;

/** IHM d'origine : écrans simples, style JavaFX par défaut (Modena), sans feuille de style. */
public class IhmClassique implements Ihm {

    public static final String CODE = "classique";

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String libelleBascule() {
        return "Nouvelle interface";
    }

    @Override
    public double largeur() {
        return 1000;
    }

    @Override
    public double hauteur() {
        return 720;
    }

    @Override
    public void appliquerTheme(Scene scene) {
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        scene.getStylesheets().clear();
        Alertes.setFeuilleDeStyle(null);
    }

    @Override
    public Parent ecranConnexion(App app) {
        return new LoginView(app);
    }

    @Override
    public Parent ecranPrincipal(App app) {
        return new MainView(app);
    }
}
