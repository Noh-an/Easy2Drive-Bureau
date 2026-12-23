package fr.easy2drive.gestion.view.moderne;

import atlantafx.base.theme.PrimerLight;
import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Ihm;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * IHM moderne, d'après les maquettes : menu latéral, thème AtlantaFX (PrimerLight) redirigé vers la
 * palette Easy2Drive (css/easy2drive.css), police Inter, icônes Feather (Ikonli).
 */
public class IhmModerne implements Ihm {

    public static final String CODE = "moderne";

    private static final String[] POLICES = {
            "Inter-Regular.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf", "Inter-Bold.ttf"};
    private static boolean policesChargees;

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public String libelleBascule() {
        return "Interface classique";
    }

    @Override
    public double largeur() {
        return 1360;
    }

    @Override
    public double hauteur() {
        return 860;
    }

    @Override
    public void appliquerTheme(Scene scene) {
        chargerPolices();
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        String feuille = feuilleDeStyle();
        scene.getStylesheets().setAll(feuille);
        Alertes.setFeuilleDeStyle(feuille);
    }

    @Override
    public Parent ecranConnexion(App app) {
        return new ConnexionModerne(app);
    }

    @Override
    public Parent ecranPrincipal(App app) {
        return new CadreModerne(app);
    }

    static String feuilleDeStyle() {
        URL url = IhmModerne.class.getResource("/css/easy2drive.css");
        if (url == null) {
            throw new IllegalStateException("css/easy2drive.css introuvable.");
        }
        return url.toExternalForm();
    }

    /** Enregistre les polices Inter embarquées (une seule fois). */
    private static synchronized void chargerPolices() {
        if (policesChargees) {
            return;
        }
        for (String police : POLICES) {
            try (InputStream in = IhmModerne.class.getResourceAsStream("/fonts/" + police)) {
                if (in != null) {
                    Font.loadFont(in, 14);
                }
            } catch (IOException e) {
                // Police absente : JavaFX utilise la police système, l'application reste utilisable.
            }
        }
        policesChargees = true;
    }
}
