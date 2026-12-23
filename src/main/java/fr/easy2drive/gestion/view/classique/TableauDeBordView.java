package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Anomalie;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.TableauDeBord;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.service.TableauDeBordService;
import fr.easy2drive.gestion.view.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Function;

/** Tableau de bord (exigence 4), version classique : une liste par indicateur. */
public class TableauDeBordView extends VBox {

    private final TableauDeBordService service = new TableauDeBordService();

    public TableauDeBordView() {
        setSpacing(8);
        setPadding(new Insets(10));
        charger();
    }

    private void charger() {
        getChildren().clear();
        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        TableauDeBord t;
        try {
            t = service.charger();
        } catch (ServiceException e) {
            getChildren().addAll(new Label(e.getMessage()), actualiser);
            return;
        }
        getChildren().addAll(
                new Label("Tableau de bord du " + Formats.jourLong(t.jour())), actualiser,
                new Label("Leçons du jour (" + t.leconsDuJour().size() + ")"),
                tableLecons(t.leconsDuJour(), false),
                new Label("Prochaines leçons (" + t.prochainesLecons().size() + ")"),
                tableLecons(t.prochainesLecons(), true),
                new Label("Élèves sans formateur référent (" + t.elevesSansReferent().size() + ")"),
                tableEleves(t.elevesSansReferent(), false),
                new Label("Élèves sans leçon depuis au moins 30 jours (" + t.elevesSansLeconRecente().size() + ")"),
                tableEleves(t.elevesSansLeconRecente(), true),
                new Label("Anomalies et dossiers à traiter (" + t.anomalies().size() + ")"),
                tableAnomalies(t.anomalies()));
    }

    private static <T> TableColumn<T, String> colonne(String titre, Function<T, String> valeur, double largeur) {
        TableColumn<T, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        c.setPrefWidth(largeur);
        return c;
    }

    private static TableView<Lecon> tableLecons(List<Lecon> lecons, boolean avecDate) {
        TableView<Lecon> t = new TableView<>(FXCollections.observableArrayList(lecons));
        if (avecDate) {
            t.getColumns().add(colonne("Date", l -> Formats.date(l.getDate()), 100));
        }
        t.getColumns().add(colonne("Horaire", Formats::plage, 120));
        t.getColumns().add(colonne("Élève", Lecon::getIdentiteEleve, 180));
        t.getColumns().add(colonne("Formateur", Lecon::getIdentiteFormateur, 180));
        t.setPlaceholder(new Label("Aucune leçon."));
        t.setPrefHeight(150);
        return t;
    }

    private static TableView<Eleve> tableEleves(List<Eleve> eleves, boolean avecDerniere) {
        TableView<Eleve> t = new TableView<>(FXCollections.observableArrayList(eleves));
        t.getColumns().add(colonne("Élève", Eleve::getIdentite, 180));
        t.getColumns().add(colonne("Email", Eleve::getEmail, 220));
        if (avecDerniere) {
            t.getColumns().add(colonne("Dernière leçon",
                    e -> e.getDerniereLecon() == null ? "Aucune" : Formats.date(e.getDerniereLecon()), 120));
        }
        t.setPlaceholder(new Label("Aucun élève."));
        t.setPrefHeight(130);
        return t;
    }

    private static TableView<Anomalie> tableAnomalies(List<Anomalie> anomalies) {
        TableView<Anomalie> t = new TableView<>(FXCollections.observableArrayList(anomalies));
        t.getColumns().add(colonne("Type", Anomalie::type, 130));
        t.getColumns().add(colonne("Détail", Anomalie::description, 520));
        t.setPlaceholder(new Label("Aucune anomalie."));
        t.setPrefHeight(130);
        return t;
    }
}
