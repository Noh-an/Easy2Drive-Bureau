package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.App;
import fr.easy2drive.gestion.service.AuthService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.util.List;

/**
 * Fenêtre principale de l'IHM moderne : menu latéral (Accueil, Gestion, Mon profil, bascule d'IHM,
 * Déconnexion) et zone de contenu. Tant que le mot de passe a expiré, seule sa modification est possible.
 */
class CadreModerne extends BorderPane {

    private final App app;
    private final AuthService authService = new AuthService();

    private final Button accueil = navigation("Accueil", Feather.HOME);
    private final Button gestion = navigation("Gestion", Feather.GRID);
    private final Button profil = navigation("Mon profil", Feather.USER);
    private final Label identite = Ui.label("", "texte-fort");

    CadreModerne(App app) {
        this.app = app;
        Session.exigerConnexion();

        accueil.setOnAction(e -> afficherAccueil());
        gestion.setOnAction(e -> afficherGestion(GestionModerne.Onglet.TABLEAU_DE_BORD));
        profil.setOnAction(e -> afficherProfil());

        Button bascule = navigation(app.libelleBascule(), Feather.REFRESH_CW);
        bascule.setOnAction(e -> app.basculerIhm());
        Button deconnexion = navigation("Déconnexion", Feather.LOG_OUT);
        deconnexion.setOnAction(e -> {
            authService.deconnecter();
            app.afficherConnexion();
        });

        VBox logo = new VBox(Logo.complet(34));
        logo.setPadding(new Insets(0, 8, 28, 8));

        identite.setWrapText(true);
        Label role = Ui.label(Session.getRole() + " · " + Session.getRaisonSociale(), "texte-secondaire");
        role.setWrapText(true);
        VBox utilisateur = new VBox(2, identite, role);
        utilisateur.getStyleClass().add("utilisateur-connecte");

        VBox menu = new VBox(logo, accueil);
        menu.getStyleClass().add("barre-laterale");
        if (Session.estDirecteur()) {
            menu.getChildren().add(gestion);
        }
        menu.getChildren().addAll(profil, Ui.espace(), bascule, deconnexion, utilisateur);
        menu.setPrefWidth(260);
        menu.setMinWidth(220);
        setLeft(menu);
        rafraichirIdentite();

        demarrer();
    }

    private static Button navigation(String texte, Feather icone) {
        Button b = Ui.bouton(texte, "nav-item", icone);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    /** Premier écran : renouvellement si le mot de passe a expiré, sinon tableau de bord (Directeur) ou accueil. */
    private void demarrer() {
        try {
            if (authService.motDePasseExpire()) {
                afficherRenouvellement();
                return;
            }
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
        if (Session.estDirecteur()) {
            afficherGestion(GestionModerne.Onglet.TABLEAU_DE_BORD);
        } else {
            afficherAccueil();
        }
    }

    void rafraichirIdentite() {
        identite.setText(Session.getIdentite());
    }

    private void afficher(Node contenu, Button actif) {
        for (Button b : List.of(accueil, gestion, profil)) {
            b.getStyleClass().remove("actif");
        }
        if (actif != null) {
            actif.getStyleClass().add("actif");
        }
        setCenter(contenu);
    }

    private void bloquerNavigation(boolean bloquer) {
        accueil.setDisable(bloquer);
        gestion.setDisable(bloquer);
        profil.setDisable(bloquer);
    }

    void afficherAccueil() {
        afficher(new AccueilModerne(this), accueil);
    }

    void afficherGestion(GestionModerne.Onglet onglet) {
        if (!Session.estDirecteur()) {
            Alertes.erreur("Accès réservé au directeur.");
            return;
        }
        afficher(new GestionModerne(onglet), gestion);
    }

    void afficherProfil() {
        afficher(new ProfilModerne(this, false), profil);
    }

    private void afficherRenouvellement() {
        bloquerNavigation(true);
        afficher(new ProfilModerne(this, true), profil);
    }

    /** Après un renouvellement forcé réussi : navigation débloquée, retour au premier écran. */
    void renouvellementTermine() {
        bloquerNavigation(false);
        demarrer();
    }

    App getApp() {
        return app;
    }
}
