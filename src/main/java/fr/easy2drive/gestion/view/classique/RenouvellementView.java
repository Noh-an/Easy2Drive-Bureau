package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.util.PasswordUtil;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Modification / renouvellement du mot de passe (vue/renouvellement.php). */
public class RenouvellementView extends VBox {

    private final AuthService authService = new AuthService();

    public RenouvellementView(MainView main, boolean expire) {
        setSpacing(10);

        if (expire) {
            getChildren().add(new Label("Votre mot de passe a expiré. Veuillez en définir un nouveau pour continuer."));
        }

        PasswordField nouveau = new PasswordField();
        nouveau.setPromptText("Minimum 12 caractères");
        PasswordField confirmation = new PasswordField();
        confirmation.setPromptText("Répétez le mot de passe");
        Label force = new Label();
        nouveau.textProperty().addListener((obs, ancien, val) ->
                force.setText(val.isEmpty() ? "" : "Force du mot de passe : " + PasswordUtil.libelleForce(val)));

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(8);
        grille.addRow(0, new Label("Nouveau mot de passe"), nouveau);
        grille.addRow(1, new Label("Confirmer le mot de passe"), confirmation);

        Button valider = new Button("Valider");
        valider.setDefaultButton(true);
        valider.setOnAction(e -> {
            try {
                authService.changerMotDePasse(nouveau.getText(), confirmation.getText());
                Alertes.info("Mot de passe modifié avec succès !");
                main.renouvellementTermine();
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });

        getChildren().addAll(new Label("Modification du mot de passe"), grille, force, valider);
    }
}
