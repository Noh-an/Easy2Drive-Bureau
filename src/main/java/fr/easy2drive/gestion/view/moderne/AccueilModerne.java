package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.view.Formats;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.time.LocalDate;

/** Accueil selon le rôle (accueil.php), version moderne. */
class AccueilModerne extends VBox {

    AccueilModerne(CadreModerne cadre) {
        setSpacing(24);
        setPadding(new Insets(36, 44, 36, 44));

        getChildren().add(Ui.entete(Ui.label("Bonjour, " + Session.getPrenom(), "titre-page"),
                Ui.label(Formats.jourLong(LocalDate.now()), "sous-titre")));

        String role = Session.getRole();
        if (Session.ROLE_DIRECTEUR.equals(role)) {
            Button ouvrir = Ui.bouton("Ouvrir la gestion", "bouton-principal", Feather.GRID);
            ouvrir.setOnAction(e -> cadre.afficherGestion(GestionModerne.Onglet.TABLEAU_DE_BORD));
            getChildren().add(Ui.carte("Espace Directeur",
                    texte("Tableau de bord, planning des leçons, recherche, élèves et formateurs de votre auto-école."),
                    ouvrir));
        } else if (Session.ROLE_FORMATEUR.equals(role)) {
            getChildren().add(Ui.carte("Espace Formateur", texte("Bienvenue dans votre espace formateur.")));
        } else {
            getChildren().add(Ui.carte("Espace Élève", texte("Bienvenue dans votre espace élève.")));
        }
    }

    private static Label texte(String s) {
        Label l = Ui.label(s, "texte-secondaire");
        l.setWrapText(true);
        return l;
    }
}
