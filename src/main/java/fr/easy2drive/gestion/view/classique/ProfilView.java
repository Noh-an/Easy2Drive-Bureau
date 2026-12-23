package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.session.Session;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Mon profil (vue/profil.php). */
public class ProfilView extends VBox {

    public ProfilView(MainView main) {
        setSpacing(10);

        Button modifierMdp = new Button("Modifier le mot de passe");
        modifierMdp.setOnAction(e -> main.afficherRenouvellement(false));
        Button modifierInfos = new Button("Modifier vos informations");
        modifierInfos.setOnAction(e -> main.afficherModificationProfil());

        getChildren().addAll(
                new Label("Profil de " + Session.getIdentite()),
                new Label("Prénom : " + Session.getPrenom()),
                new Label("Nom : " + Session.getNom()),
                new Label("Email : " + Session.getEmail()),
                new Label("Auto-école : " + Session.getRaisonSociale()),
                modifierMdp,
                modifierInfos);
    }
}
