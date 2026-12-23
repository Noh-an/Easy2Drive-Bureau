package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Modification d'un élève (vue/updateUser.php) ou d'un formateur (vue/updateFormateur.php). */
public class UtilisateurFormView extends VBox {

    private final GestionService service = new GestionService();

    public UtilisateurFormView(MainView main, int uId, boolean formateur) {
        setSpacing(10);
        String retour = formateur ? GestionView.FORMATEURS : GestionView.ELEVES;

        TextField nom = new TextField();
        TextField prenom = new TextField();
        TextField email = new TextField();
        try {
            Utilisateur u = service.charger(uId);
            nom.setText(u.getNom());
            prenom.setText(u.getPrenom());
            email.setText(u.getEmail());
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }

        GridPane grille = new GridPane();
        grille.setHgap(10);
        grille.setVgap(8);
        grille.addRow(0, new Label("Nom"), nom);
        grille.addRow(1, new Label("Prénom"), prenom);
        grille.addRow(2, new Label("Email"), email);

        Button valider = new Button("Valider les modifications");
        valider.setOnAction(e -> {
            try {
                service.modifier(uId, nom.getText(), prenom.getText(), email.getText());
                main.rafraichirEntete();
                main.afficherGestion(retour);
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });

        getChildren().addAll(new Label(formateur ? "Modifier un formateur" : "Modifier des informations"),
                grille, valider);
    }
}
