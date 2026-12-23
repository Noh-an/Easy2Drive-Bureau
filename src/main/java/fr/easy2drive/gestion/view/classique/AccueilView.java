package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.session.Session;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Accueil selon le rôle (vue/accueil.php). */
public class AccueilView extends VBox {

    public AccueilView(MainView main) {
        setSpacing(10);
        String role = Session.getRole();
        if (Session.ROLE_DIRECTEUR.equals(role)) {
            getChildren().addAll(new Label("Espace Directeur"),
                    new Label("Gérez les élèves et formateurs de votre auto-école."));
        } else if (Session.ROLE_FORMATEUR.equals(role)) {
            getChildren().addAll(new Label("Espace Formateur"),
                    new Label("Bienvenue dans votre espace formateur."));
        } else {
            getChildren().addAll(new Label("Espace Élève"),
                    new Label("Bienvenue dans votre espace élève."));
        }
    }
}
