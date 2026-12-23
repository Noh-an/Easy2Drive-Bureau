package fr.easy2drive.gestion;

import fr.easy2drive.gestion.config.Database;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.view.Ihm;
import fr.easy2drive.gestion.view.classique.IhmClassique;
import fr.easy2drive.gestion.view.moderne.IhmModerne;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.prefs.Preferences;

/**
 * Point d'entrée (équivalent de index.php : ouvre l'écran de connexion).
 * <p>
 * Gère les deux IHM (classique et moderne) : elles partagent les services, la session et la base ;
 * {@link #basculerIhm()} passe de l'une à l'autre sans déconnecter l'utilisateur. Le dernier choix
 * est mémorisé dans les préférences de l'utilisateur du poste.
 */
public class App extends Application {

    private static final String PREFERENCE_IHM = "ihm";

    private final Preferences preferences = Preferences.userNodeForPackage(App.class);
    private Stage stage;
    private Ihm ihm;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("Easy2Drive Gestion");
        ihm = IhmClassique.CODE.equals(preferences.get(PREFERENCE_IHM, IhmModerne.CODE))
                ? new IhmClassique() : new IhmModerne();
        afficherConnexion();
        stage.show();
    }

    public void afficherConnexion() {
        changer(ihm.ecranConnexion(this));
    }

    public void afficherPrincipal() {
        changer(ihm.ecranPrincipal(this));
    }

    /** Passe à l'autre IHM en restant sur le même écran (connexion ou principal). */
    public void basculerIhm() {
        ihm = ihm instanceof IhmClassique ? new IhmModerne() : new IhmClassique();
        preferences.put(PREFERENCE_IHM, ihm.code());
        if (Session.estOuverte()) {
            afficherPrincipal();
        } else {
            afficherConnexion();
        }
    }

    /** Libellé du bouton de bascule de l'IHM courante. */
    public String libelleBascule() {
        return ihm.libelleBascule();
    }

    private void changer(Parent racine) {
        boolean premiereFois = stage.getScene() == null;
        double l = premiereFois ? ihm.largeur() : stage.getScene().getWidth();
        double h = premiereFois ? ihm.hauteur() : stage.getScene().getHeight();
        Scene scene = new Scene(racine, l, h);
        ihm.appliquerTheme(scene);
        stage.setScene(scene);
    }

    /** Fermeture de la fenêtre : les connexions gardées ouvertes sont fermées. */
    @Override
    public void stop() {
        Database.fermerConnexions();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
