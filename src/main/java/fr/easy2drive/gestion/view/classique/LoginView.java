package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ServiceException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Écran de connexion (vue/login.php). */
public class LoginView extends VBox {

    private final AuthService authService = new AuthService();

    public LoginView(App app) {
        setSpacing(10);
        setPadding(new Insets(20));

        Label titre = new Label("Easy2Drive - Connectez-vous à votre espace");
        Label erreur = new Label();

        TextField login = new TextField();
        login.setPromptText("Votre identifiant");
        PasswordField motDePasse = new PasswordField();

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(10);
        grille.addRow(0, new Label("Login"), login);
        grille.addRow(1, new Label("Mot de passe"), motDePasse);

        Button seConnecter = new Button("Se connecter");
        seConnecter.setDefaultButton(true);
        seConnecter.setOnAction(e -> {
            erreur.setText("");
            try {
                if (authService.connecter(login.getText(), motDePasse.getText())) {
                    app.afficherPrincipal();
                } else {
                    erreur.setText("Identifiants incorrects.");
                    motDePasse.clear();
                }
            } catch (ServiceException ex) {
                erreur.setText(ex.getMessage());
            }
        });

        Button bascule = new Button(app.libelleBascule());
        bascule.setOnAction(e -> app.basculerIhm());

        getChildren().addAll(titre, grille, seConnecter, erreur, bascule);
    }
}
