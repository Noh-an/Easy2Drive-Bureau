package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.service.ProfilService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Modifier ses propres informations (vue/updateProfil.php). */
public class UpdateProfilView extends VBox {

    private final ProfilService service = new ProfilService();

    public UpdateProfilView(MainView main) {
        setSpacing(10);

        TextField nom = new TextField(Session.getNom());
        TextField prenom = new TextField(Session.getPrenom());
        TextField email = new TextField(Session.getEmail());

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(8);
        grille.addRow(0, new Label("Nom"), nom);
        grille.addRow(1, new Label("Prénom"), prenom);
        grille.addRow(2, new Label("Email"), email);

        Button valider = new Button("Valider les modifications");
        valider.setOnAction(e -> {
            try {
                service.modifierMesInformations(nom.getText(), prenom.getText(), email.getText());
                main.rafraichirEntete();
                main.afficherProfil();
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });

        getChildren().addAll(new Label("Modifier des informations"), grille, valider);
    }
}
