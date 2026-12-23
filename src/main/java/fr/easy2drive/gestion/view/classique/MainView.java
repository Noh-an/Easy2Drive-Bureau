package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Fenêtre principale : barre de navigation (partielles/header.php), en-tête « Bonjour, … »
 * (partielles/introPage.php) et zone centrale où s'affichent les écrans.
 */
public class MainView extends BorderPane {

    private final App app;
    private final AuthService authService = new AuthService();

    private final Label bonjour = new Label();
    private final Label roleAutoEcole = new Label();
    private final Button accueil = new Button("Accueil");
    private final Button profil = new Button("Mon profil");
    private final Button gestion = new Button("Gestion");
    private final Button deconnexion = new Button("Déconnexion");

    public MainView(App app) {
        this.app = app;
        Session.exigerConnexion();

        accueil.setOnAction(e -> afficherAccueil());
        profil.setOnAction(e -> afficherProfil());
        gestion.setOnAction(e -> afficherGestion(null));
        deconnexion.setOnAction(e -> {
            authService.deconnecter();
            app.afficherConnexion();
        });
        Button bascule = new Button(app.libelleBascule());
        bascule.setOnAction(e -> app.basculerIhm());

        HBox barre = new HBox(10, new Label("Easy2Drive"), new Label("[" + Session.getRaisonSociale() + "]"),
                accueil, profil);
        if (Session.estDirecteur()) {
            barre.getChildren().add(gestion); // « Gestion » réservé au Directeur
        }
        barre.getChildren().addAll(deconnexion, bascule);

        VBox haut = new VBox(5, barre, bonjour, roleAutoEcole);
        haut.setPadding(new Insets(10));
        setTop(haut);
        rafraichirEntete();

        demarrer();
    }

    /** Premier écran : renouvellement si le mot de passe a expiré, tableau de bord pour le Directeur. */
    private void demarrer() {
        afficherAccueil();
        if (Session.estDirecteur() && !accueil.isDisabled()) {
            afficherGestion(null);
        }
    }

    /** Met à jour « Bonjour, Prénom Nom » (après modification du profil). */
    public void rafraichirEntete() {
        bonjour.setText("Bonjour, " + Session.getIdentite());
        roleAutoEcole.setText(Session.getRole() + " · " + Session.getRaisonSociale());
    }

    private void afficher(Node contenu) {
        ScrollPane defilement = new ScrollPane(contenu);
        defilement.setFitToWidth(true);
        defilement.setPadding(new Insets(10));
        setCenter(defilement);
    }

    /** Bloque la navigation tant que le mot de passe expiré n'a pas été renouvelé. */
    private void bloquerNavigation(boolean bloquer) {
        accueil.setDisable(bloquer);
        profil.setDisable(bloquer);
        gestion.setDisable(bloquer);
    }

    /** accueil.php : contrôle d'expiration puis accueil selon le rôle. */
    public void afficherAccueil() {
        try {
            if (authService.motDePasseExpire()) {
                afficherRenouvellement(true);
                return;
            }
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
        bloquerNavigation(false);
        afficher(new AccueilView(this));
    }

    public void afficherGestion(String categorie) {
        if (!Session.estDirecteur()) {
            Alertes.erreur("Accès réservé au directeur.");
            return;
        }
        GestionOngletsView.Onglet onglet = categorie == null
                ? GestionOngletsView.Onglet.TABLEAU_DE_BORD : GestionOngletsView.Onglet.UTILISATEURS;
        afficher(new GestionOngletsView(this, onglet, categorie));
    }

    public void afficherModification(int uId, boolean formateur) {
        afficher(new UtilisateurFormView(this, uId, formateur));
    }

    public void afficherProfil() {
        afficher(new ProfilView(this));
    }

    public void afficherModificationProfil() {
        afficher(new UpdateProfilView(this));
    }

    public void afficherRenouvellement(boolean expire) {
        bloquerNavigation(expire);
        afficher(new RenouvellementView(this, expire));
    }

    /** Appelé après un renouvellement réussi : on débloque et on va au profil (comme le PHP). */
    public void renouvellementTermine() {
        bloquerNavigation(false);
        afficherProfil();
    }

    App getApp() {
        return app;
    }
}
