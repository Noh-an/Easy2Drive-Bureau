package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * Gestion des leçons (Directeur) : liste de l'auto-école, formulaire d'ajout et de modification, suppression.
 * Sélectionner une ligne remplit le formulaire pour la modifier.
 */
public class LeconView extends VBox {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final LeconService service = new LeconService();
    private final GestionService gestionService = new GestionService();

    private final TableView<Lecon> table = new TableView<>();
    private final ComboBox<Utilisateur> eleve = new ComboBox<>();
    private final ComboBox<Utilisateur> formateur = new ComboBox<>();
    private final DatePicker date = new DatePicker();
    private final TextField heure = new TextField();
    private final TextField duree = new TextField();

    public LeconView() {
        setSpacing(10);

        // --- Liste ---
        table.getColumns().add(colonne("Date", l -> l.getDate().format(FORMAT_DATE)));
        table.getColumns().add(colonne("Début", l -> l.getHeureDebut().toString()));
        table.getColumns().add(colonne("Fin", l -> l.getHeureFin().toString()));
        table.getColumns().add(colonne("Durée (min)", l -> String.valueOf(l.getDuree())));
        table.getColumns().add(colonne("Élève", Lecon::getIdentiteEleve));
        table.getColumns().add(colonne("Formateur", Lecon::getIdentiteFormateur));
        table.setPlaceholder(new Label("Aucune leçon."));
        table.setPrefHeight(250);
        table.getSelectionModel().selectedItemProperty().addListener((obs, avant, l) -> remplir(l));

        Button supprimer = new Button("Supprimer");
        supprimer.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        supprimer.setOnAction(e -> supprimer(table.getSelectionModel().getSelectedItem()));

        // --- Formulaire ---
        StringConverter<Utilisateur> identite = new StringConverter<>() {
            @Override
            public String toString(Utilisateur u) {
                return u == null ? "" : u.getIdentite();
            }

            @Override
            public Utilisateur fromString(String s) {
                return null;
            }
        };
        eleve.setConverter(identite);
        eleve.setPromptText("-- Choisir --");
        formateur.setConverter(identite);
        formateur.setPromptText("-- Choisir --");
        heure.setPromptText("14:30");
        duree.setPromptText("60");

        GridPane formulaire = new GridPane();
        formulaire.setHgap(10);
        formulaire.setVgap(8);
        formulaire.addRow(0, new Label("Élève"), eleve, new Label("Formateur"), formateur);
        formulaire.addRow(1, new Label("Date"), date, new Label("Heure de début (HH:MM)"), heure);
        formulaire.addRow(2, new Label("Durée (minutes)"), duree);

        // RG-03 : ne proposer que les formateurs libres sur le créneau saisi
        Button disponibles = new Button("Formateurs disponibles sur ce créneau");
        disponibles.setOnAction(e -> filtrerDisponibles());
        Button tous = new Button("Tous les formateurs");
        tous.setOnAction(e -> chargerPersonnes());
        formulaire.addRow(3, new Label(""), new HBox(10, disponibles, tous));

        Button ajouter = new Button("Ajouter la leçon");
        ajouter.setOnAction(e -> enregistrer(false));
        Button modifier = new Button("Enregistrer la modification");
        modifier.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        modifier.setOnAction(e -> enregistrer(true));
        Button vider = new Button("Vider le formulaire");
        vider.setOnAction(e -> table.getSelectionModel().clearSelection());

        getChildren().addAll(new Label("Leçons de l'auto-école"), table, new HBox(10, supprimer),
                new Separator(), new Label("Ajouter ou modifier une leçon"), formulaire,
                new HBox(10, ajouter, modifier, vider));

        chargerPersonnes();
        charger();
    }

    private static TableColumn<Lecon, String> colonne(String titre, Function<Lecon, String> valeur) {
        TableColumn<Lecon, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        c.setPrefWidth(130);
        return c;
    }

    private void chargerPersonnes() {
        try {
            eleve.setItems(FXCollections.<Utilisateur>observableArrayList(gestionService.listerEleves()));
            formateur.setItems(FXCollections.<Utilisateur>observableArrayList(gestionService.listerFormateurs()));
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    /** Remplace la liste des formateurs par ceux qui sont libres sur le créneau saisi. */
    private void filtrerDisponibles() {
        try {
            Lecon selection = table.getSelectionModel().getSelectedItem();
            var libres = service.formateursDisponibles(date.getValue(), LeconService.lireHeure(heure.getText()),
                    LeconService.lireDuree(duree.getText()), selection == null ? 0 : selection.getId());
            Utilisateur avant = formateur.getValue();
            formateur.setItems(FXCollections.<Utilisateur>observableArrayList(libres));
            formateur.setValue(avant == null ? null : parId(formateur.getItems(), avant.getId()));
            if (libres.isEmpty()) {
                Alertes.info("Aucun formateur n'est disponible sur ce créneau.");
            }
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void charger() {
        try {
            table.setItems(FXCollections.observableArrayList(service.lister()));
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    /** Remplit le formulaire avec la leçon sélectionnée, ou le vide si aucune. */
    private void remplir(Lecon l) {
        if (l == null) {
            eleve.setValue(null);
            formateur.setValue(null);
            date.setValue(null);
            heure.clear();
            duree.clear();
            return;
        }
        eleve.setValue(parId(eleve.getItems(), l.getIdEleve()));
        formateur.setValue(parId(formateur.getItems(), l.getIdFormateur()));
        date.setValue(l.getDate());
        heure.setText(l.getHeureDebut().toString());
        duree.setText(String.valueOf(l.getDuree()));
    }

    private static Utilisateur parId(List<Utilisateur> liste, int id) {
        return liste.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }

    private void enregistrer(boolean modification) {
        try {
            Lecon l = new Lecon();
            if (modification) {
                l.setId(table.getSelectionModel().getSelectedItem().getId());
            }
            l.setIdEleve(eleve.getValue() == null ? 0 : eleve.getValue().getId());
            l.setIdFormateur(formateur.getValue() == null ? 0 : formateur.getValue().getId());
            l.setDate(date.getValue());
            l.setHeureDebut(LeconService.lireHeure(heure.getText()));
            l.setDuree(LeconService.lireDuree(duree.getText()));
            if (modification) {
                service.modifier(l);
                Alertes.info("Leçon modifiée.");
            } else {
                service.ajouter(l);
                Alertes.info("Leçon ajoutée.");
            }
            table.getSelectionModel().clearSelection();
            charger();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void supprimer(Lecon l) {
        if (l == null || !Alertes.confirmer("Supprimer la leçon du " + l.getDate().format(FORMAT_DATE)
                + " à " + l.getHeureDebut() + " (" + l.getIdentiteEleve() + ") ?")) {
            return;
        }
        try {
            service.supprimer(l.getId());
            table.getSelectionModel().clearSelection();
            charger();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }
}
