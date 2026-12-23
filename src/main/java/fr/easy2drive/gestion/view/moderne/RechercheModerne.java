package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.view.Formats;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.time.LocalDate;
import java.util.List;

/**
 * Recherche d'une leçon par critères (exigence 3) : élève, formateur, période.
 * Un double clic (ou « Ouvrir dans le planning ») ouvre la leçon dans la vue Jour.
 */
class RechercheModerne extends VBox {

    private final LeconService leconService = new LeconService();

    private final ComboBox<Utilisateur> eleve;
    private final ComboBox<Utilisateur> formateur;
    private final DatePicker du = new DatePicker(LocalDate.now());
    private final DatePicker au = new DatePicker();
    private final TableView<Lecon> resultats = new TableView<>();
    private final Label nombre = Ui.label("", "texte-secondaire");
    private final Label erreur = Ui.label("", "message-erreur");

    RechercheModerne(GestionModerne gestion) {
        setSpacing(20);
        GestionService gestionService = new GestionService();
        List<? extends Utilisateur> eleves = List.of();
        List<? extends Utilisateur> formateurs = List.of();
        try {
            eleves = gestionService.listerEleves();
            formateurs = gestionService.listerFormateurs();
        } catch (ServiceException e) {
            erreur.setText(e.getMessage());
        }
        eleve = Ui.filtre("Tous les élèves", eleves);
        formateur = Ui.filtre("Tous les formateurs", formateurs);
        du.setPromptText("Sans limite");
        au.setPromptText("Sans limite");

        Button rechercher = Ui.bouton("Rechercher", "bouton-principal", Feather.SEARCH);
        rechercher.setDefaultButton(true);
        rechercher.setOnAction(e -> rechercher());
        Button reinitialiser = Ui.bouton("Réinitialiser", "bouton-secondaire", Feather.ROTATE_CCW);
        reinitialiser.setOnAction(e -> {
            eleve.getSelectionModel().selectFirst();
            formateur.getSelectionModel().selectFirst();
            du.setValue(LocalDate.now());
            au.setValue(null);
            rechercher();
        });

        GridPane criteres = new GridPane();
        criteres.setHgap(16);
        criteres.setVgap(14);
        criteres.addRow(0, Ui.champ("Élève", eleve), Ui.champ("Formateur", formateur),
                Ui.champ("Du", du), Ui.champ("Au", au));
        javafx.scene.layout.ColumnConstraints col = new javafx.scene.layout.ColumnConstraints();
        col.setPercentWidth(25);
        criteres.getColumnConstraints().addAll(col, col, col, col);
        HBox boutons = new HBox(12, rechercher, reinitialiser, erreur);
        boutons.setAlignment(Pos.CENTER_LEFT);

        resultats.getColumns().add(Ui.colonne("Date", l -> Formats.jourLong(l.getDate()), 220));
        resultats.getColumns().add(Ui.colonne("Horaire", Formats::plage, 130));
        resultats.getColumns().add(Ui.colonne("Durée", l -> Formats.duree(l.getDuree()), 90));
        resultats.getColumns().add(Ui.colonne("Élève", Lecon::getIdentiteEleve, 200));
        resultats.getColumns().add(Ui.colonne("Formateur", Lecon::getIdentiteFormateur, 200));
        resultats.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        resultats.setPlaceholder(new Label("Aucune leçon ne correspond à ces critères."));
        resultats.setRowFactory(tv -> {
            TableRow<Lecon> ligne = new TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    gestion.ouvrirLecon(ligne.getItem());
                }
            });
            return ligne;
        });
        Button ouvrir = Ui.bouton("Ouvrir dans le planning", "bouton-secondaire", Feather.CALENDAR);
        ouvrir.disableProperty().bind(resultats.getSelectionModel().selectedItemProperty().isNull());
        ouvrir.setOnAction(e -> gestion.ouvrirLecon(resultats.getSelectionModel().getSelectedItem()));
        HBox piedResultats = new HBox(12, nombre, Ui.espace(), ouvrir);
        piedResultats.setAlignment(Pos.CENTER_LEFT);

        VBox carteResultats = Ui.carte("Résultats", resultats, piedResultats);
        VBox.setVgrow(resultats, Priority.ALWAYS);
        VBox.setVgrow(carteResultats, Priority.ALWAYS);

        getChildren().addAll(Ui.carte("Retrouver une leçon", criteres, boutons), carteResultats);
        rechercher();
    }

    private void rechercher() {
        erreur.setText("");
        try {
            List<Lecon> lecons = leconService.rechercher(du.getValue(), au.getValue(),
                    Ui.idFiltre(eleve), Ui.idFiltre(formateur));
            resultats.setItems(FXCollections.observableArrayList(lecons));
            nombre.setText(lecons.size() + " leçon(s) trouvée(s)");
        } catch (ServiceException e) {
            erreur.setText(e.getMessage());
        }
    }
}
