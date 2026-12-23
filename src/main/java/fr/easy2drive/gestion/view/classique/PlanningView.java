package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Planning, version classique (exigence 3) : leçons d'une journée, ou prochaines leçons d'un élève
 * ou d'un formateur, dans un tableau. La saisie se fait dans l'onglet « Leçons ».
 */
public class PlanningView extends VBox {

    static final String JOURNEE = "Leçons d'une journée";
    static final String ELEVE = "Planning d'un élève";
    static final String FORMATEUR = "Planning d'un formateur";

    private final LeconService leconService = new LeconService();

    private final ComboBox<String> mode = new ComboBox<>(FXCollections.observableArrayList(JOURNEE, ELEVE, FORMATEUR));
    private final DatePicker jour = new DatePicker(LocalDate.now());
    private final ComboBox<Utilisateur> eleve = new ComboBox<>();
    private final ComboBox<Utilisateur> formateur = new ComboBox<>();
    private final Button precedent = new Button("< Jour précédent");
    private final Button suivant = new Button("Jour suivant >");
    private final TableView<Lecon> table = new TableView<>();
    private final Label titre = new Label();

    public PlanningView() {
        setSpacing(10);
        setPadding(new Insets(10));
        GestionService gestion = new GestionService();
        try {
            eleve.setItems(FXCollections.observableArrayList(gestion.listerEleves()));
            formateur.setItems(FXCollections.observableArrayList(gestion.listerFormateurs()));
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
        eleve.setConverter(identite());
        formateur.setConverter(identite());
        eleve.setPromptText("Choisir un élève");
        formateur.setPromptText("Choisir un formateur");

        mode.setValue(JOURNEE);
        mode.setOnAction(e -> afficherCriteres());
        Button afficher = new Button("Afficher");
        afficher.setOnAction(e -> charger());
        precedent.setOnAction(e -> {
            jour.setValue(jour.getValue().minusDays(1));
            charger();
        });
        suivant.setOnAction(e -> {
            jour.setValue(jour.getValue().plusDays(1));
            charger();
        });

        HBox criteres = new HBox(10, mode, jour, precedent, suivant, eleve, formateur, afficher);

        table.getColumns().add(colonne("Date", l -> Formats.date(l.getDate()), 100));
        table.getColumns().add(colonne("Horaire", Formats::plage, 120));
        table.getColumns().add(colonne("Durée", l -> Formats.duree(l.getDuree()), 80));
        table.getColumns().add(colonne("Élève", Lecon::getIdentiteEleve, 180));
        table.getColumns().add(colonne("Formateur", Lecon::getIdentiteFormateur, 180));
        table.setPlaceholder(new Label("Aucune leçon."));
        table.setPrefHeight(400);

        getChildren().addAll(new Label("Planning des leçons"), criteres, titre, table);
        afficherCriteres();
    }

    private void afficherCriteres() {
        String m = mode.getValue();
        for (var n : List.of(jour, precedent, suivant)) {
            n.setVisible(JOURNEE.equals(m));
            n.setManaged(JOURNEE.equals(m));
        }
        eleve.setVisible(ELEVE.equals(m));
        eleve.setManaged(ELEVE.equals(m));
        formateur.setVisible(FORMATEUR.equals(m));
        formateur.setManaged(FORMATEUR.equals(m));
        charger();
    }

    private void charger() {
        try {
            String m = mode.getValue();
            List<Lecon> lecons;
            if (JOURNEE.equals(m)) {
                lecons = leconService.rechercher(jour.getValue(), jour.getValue(), null, null);
                titre.setText(Formats.jourLong(jour.getValue()) + " : " + lecons.size() + " leçon(s)");
            } else if (ELEVE.equals(m)) {
                if (eleve.getValue() == null) {
                    table.getItems().clear();
                    titre.setText("Choisissez un élève.");
                    return;
                }
                lecons = leconService.rechercher(LocalDate.now(), null, eleve.getValue().getId(), null);
                titre.setText("Prochaines leçons de " + eleve.getValue().getIdentite() + " : " + lecons.size());
            } else {
                if (formateur.getValue() == null) {
                    table.getItems().clear();
                    titre.setText("Choisissez un formateur.");
                    return;
                }
                lecons = leconService.rechercher(LocalDate.now(), null, null, formateur.getValue().getId());
                titre.setText("Prochaines leçons de " + formateur.getValue().getIdentite() + " : " + lecons.size());
            }
            table.setItems(FXCollections.observableArrayList(lecons));
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    static <T> TableColumn<T, String> colonne(String titre, Function<T, String> valeur, double largeur) {
        TableColumn<T, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        c.setPrefWidth(largeur);
        return c;
    }

    /** Affiche un utilisateur par son identité ; l'id 0 représente « tous ». */
    static StringConverter<Utilisateur> identite() {
        return new StringConverter<>() {
            @Override
            public String toString(Utilisateur u) {
                if (u == null) {
                    return "";
                }
                return u.getId() == 0 ? "(tous)" : u.getIdentite();
            }

            @Override
            public Utilisateur fromString(String s) {
                return null;
            }
        };
    }
}
