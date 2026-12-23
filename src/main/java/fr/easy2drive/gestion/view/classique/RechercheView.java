package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Recherche d'une leçon par critères (exigence 3), version classique. */
public class RechercheView extends VBox {

    private final LeconService leconService = new LeconService();

    private final ComboBox<Utilisateur> eleve = new ComboBox<>();
    private final ComboBox<Utilisateur> formateur = new ComboBox<>();
    private final DatePicker du = new DatePicker(LocalDate.now());
    private final DatePicker au = new DatePicker();
    private final TableView<Lecon> table = new TableView<>();
    private final Label resultat = new Label();

    public RechercheView() {
        setSpacing(10);
        setPadding(new Insets(10));
        GestionService gestion = new GestionService();
        try {
            eleve.setItems(FXCollections.observableArrayList(avecTous(gestion.listerEleves())));
            formateur.setItems(FXCollections.observableArrayList(avecTous(gestion.listerFormateurs())));
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
        eleve.setConverter(PlanningView.identite());
        formateur.setConverter(PlanningView.identite());
        eleve.getSelectionModel().selectFirst();
        formateur.getSelectionModel().selectFirst();

        GridPane criteres = new GridPane();
        criteres.setHgap(10);
        criteres.setVgap(8);
        criteres.addRow(0, new Label("Élève"), eleve, new Label("Formateur"), formateur);
        criteres.addRow(1, new Label("Du"), du, new Label("Au (facultatif)"), au);

        Button rechercher = new Button("Rechercher");
        rechercher.setDefaultButton(true);
        rechercher.setOnAction(e -> rechercher());

        table.getColumns().add(PlanningView.colonne("Date", l -> Formats.date(l.getDate()), 100));
        table.getColumns().add(PlanningView.colonne("Horaire", Formats::plage, 120));
        table.getColumns().add(PlanningView.colonne("Durée", l -> Formats.duree(l.getDuree()), 80));
        table.getColumns().add(PlanningView.colonne("Élève", Lecon::getIdentiteEleve, 180));
        table.getColumns().add(PlanningView.colonne("Formateur", Lecon::getIdentiteFormateur, 180));
        table.setPlaceholder(new Label("Aucune leçon ne correspond à ces critères."));
        table.setPrefHeight(400);

        getChildren().addAll(new Label("Retrouver une leçon"), criteres, rechercher, resultat, table);
        rechercher();
    }

    private static List<Utilisateur> avecTous(List<? extends Utilisateur> personnes) {
        List<Utilisateur> liste = new ArrayList<>();
        liste.add(new Utilisateur(0, "", "", "", ""));
        liste.addAll(personnes);
        return liste;
    }

    private static Integer id(ComboBox<Utilisateur> combo) {
        return combo.getValue() == null || combo.getValue().getId() == 0 ? null : combo.getValue().getId();
    }

    private void rechercher() {
        try {
            List<Lecon> lecons = leconService.rechercher(du.getValue(), au.getValue(), id(eleve), id(formateur));
            table.setItems(FXCollections.observableArrayList(lecons));
            resultat.setText(lecons.size() + " leçon(s) trouvée(s)");
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }
}
