package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ProfilService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.util.PasswordUtil;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

/**
 * Mon profil (profil.php, updateProfil.php, renouvellement.php) : informations, modification,
 * changement du mot de passe. En mode « expiré », seul le changement de mot de passe est proposé.
 */
class ProfilModerne extends ScrollPane {

    private final ProfilService profilService = new ProfilService();
    private final AuthService authService = new AuthService();
    private final CadreModerne cadre;

    ProfilModerne(CadreModerne cadre, boolean expire) {
        this.cadre = cadre;
        VBox page = new VBox(24);
        page.setPadding(new Insets(36, 44, 36, 44));
        page.getChildren().add(Ui.entete(Ui.label("Mon profil", "titre-page"),
                Ui.label(Session.getRole() + " · " + Session.getRaisonSociale(), "sous-titre")));

        if (expire) {
            Label bandeau = Ui.label("Votre mot de passe a expiré. Veuillez en définir un nouveau pour continuer.",
                    "bandeau-alerte");
            bandeau.setMaxWidth(Double.MAX_VALUE);
            page.getChildren().addAll(bandeau, carteMotDePasse(true));
        } else {
            HBox cartes = new HBox(24, carteInformations(), carteMotDePasse(false));
            cartes.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
            page.getChildren().add(cartes);
        }
        setContent(page);
        setFitToWidth(true);
    }

    private VBox carteInformations() {
        TextField nom = new TextField(Session.getNom());
        TextField prenom = new TextField(Session.getPrenom());
        TextField email = new TextField(Session.getEmail());

        GridPane grille = new GridPane();
        grille.setHgap(16);
        grille.setVgap(14);
        grille.add(Ui.champ("Prénom", prenom), 0, 0);
        grille.add(Ui.champ("Nom", nom), 1, 0);
        grille.add(Ui.champ("Email", email), 0, 1, 2, 1);
        grille.add(Ui.champ("Auto-école", Ui.label(Session.getRaisonSociale(), "texte-fort")), 0, 2, 2, 1);

        Button valider = Ui.bouton("Enregistrer", "bouton-principal", Feather.CHECK);
        valider.setOnAction(e -> {
            try {
                profilService.modifierMesInformations(nom.getText(), prenom.getText(), email.getText());
                cadre.rafraichirIdentite();
                Alertes.info("Vos informations ont été enregistrées.");
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });
        VBox carte = Ui.carte("Mes informations", grille, valider);
        carte.setMinWidth(320);
        return carte;
    }

    private VBox carteMotDePasse(boolean expire) {
        PasswordField nouveau = new PasswordField();
        nouveau.setPromptText("Minimum 12 caractères");
        PasswordField confirmation = new PasswordField();
        confirmation.setPromptText("Répétez le mot de passe");
        Label force = Ui.label("", "badge");
        force.setVisible(false);
        nouveau.textProperty().addListener((obs, ancien, val) -> {
            force.setVisible(!val.isEmpty());
            force.setText("Force : " + PasswordUtil.libelleForce(val));
        });
        Label regle = Ui.label("Au moins 12 caractères, avec une minuscule, une majuscule, un chiffre "
                + "et un caractère spécial.", "texte-secondaire");
        regle.setWrapText(true);

        Button valider = Ui.bouton("Changer le mot de passe", "bouton-principal", Feather.LOCK);
        valider.setDefaultButton(expire);
        valider.setOnAction(e -> {
            try {
                authService.changerMotDePasse(nouveau.getText(), confirmation.getText());
                Alertes.info("Mot de passe modifié avec succès !");
                nouveau.clear();
                confirmation.clear();
                if (expire) {
                    cadre.renouvellementTermine();
                }
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });
        VBox carte = Ui.carte("Mot de passe", regle, Ui.champ("Nouveau mot de passe", nouveau),
                Ui.champ("Confirmer le mot de passe", confirmation), force, valider);
        carte.setMinWidth(320);
        return carte;
    }
}
