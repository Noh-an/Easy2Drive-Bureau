package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ServiceException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

/** Écran de connexion de l'IHM moderne. */
class ConnexionModerne extends StackPane {

    private final AuthService authService = new AuthService();

    ConnexionModerne(App app) {
        TextField login = new TextField();
        login.setPromptText("Votre identifiant");
        PasswordField motDePasse = new PasswordField();
        motDePasse.setPromptText("Votre mot de passe");
        Label erreur = Ui.label("", "message-erreur");
        erreur.setWrapText(true);

        Button seConnecter = Ui.bouton("Se connecter", "bouton-principal", Feather.LOG_IN);
        seConnecter.setDefaultButton(true);
        seConnecter.setMaxWidth(Double.MAX_VALUE);
        seConnecter.setOnAction(e -> {
            erreur.setText("");
            try {
                if (authService.connecter(login.getText(), motDePasse.getText())) {
                    app.afficherPrincipal();
                } else {
                    erreur.setText("Identifiants incorrects.");
                    motDePasse.clear();
                    motDePasse.requestFocus();
                }
            } catch (ServiceException ex) {
                erreur.setText(ex.getMessage());
            }
        });

        VBox logo = new VBox(Logo.complet(52));
        logo.setAlignment(Pos.CENTER);
        logo.setPadding(new Insets(0, 0, 12, 0));

        VBox carte = new VBox(logo,
                Ui.label("Connexion", "titre-section"),
                Ui.label("Espace de gestion de votre auto-école", "sous-titre"),
                Ui.champ("Login", login),
                Ui.champ("Mot de passe", motDePasse),
                erreur,
                seConnecter);
        carte.getStyleClass().add("carte-connexion");
        carte.setMaxWidth(440);
        carte.setMaxHeight(USE_PREF_SIZE);

        Button bascule = new Button(app.libelleBascule());
        bascule.getStyleClass().add("bouton-lien");
        bascule.setOnAction(e -> app.basculerIhm());

        VBox centre = new VBox(16, carte, bascule);
        centre.setAlignment(Pos.CENTER);
        getChildren().add(centre);
        setPadding(new Insets(24));
    }
}
