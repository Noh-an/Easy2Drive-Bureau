package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Anomalie;
import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.TableauDeBord;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.service.TableauDeBordService;
import fr.easy2drive.gestion.view.Formats;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.feather.Feather;

import java.util.List;

/**
 * Tableau de bord (exigence 4) : indicateurs, leçons du jour, prochaines leçons, élèves sans référent,
 * élèves sans leçon depuis 30 jours, anomalies. Recalculé à chaque ouverture et sur « Actualiser ».
 * Un double clic sur une leçon l'ouvre dans le planning.
 */
class TableauDeBordModerne extends ScrollPane {

    private final TableauDeBordService service = new TableauDeBordService();
    private final GestionModerne gestion;
    private final VBox page = new VBox(20);

    TableauDeBordModerne(GestionModerne gestion) {
        this.gestion = gestion;
        page.setPadding(new Insets(0, 4, 8, 0));
        setContent(page);
        setFitToWidth(true);
        charger();
    }

    private void charger() {
        TableauDeBord t;
        try {
            t = service.charger();
        } catch (ServiceException e) {
            page.getChildren().setAll(Ui.label(e.getMessage(), "message-erreur"));
            return;
        }

        Button actualiser = Ui.bouton("Actualiser", "bouton-secondaire", Feather.REFRESH_CW);
        actualiser.setOnAction(e -> charger());
        HBox titre = new HBox(16, Ui.label(Formats.jourLong(t.jour()), "titre-section"), Ui.espace(), actualiser);
        titre.setAlignment(Pos.CENTER_LEFT);

        HBox indicateurs = new HBox(16,
                indicateur(Feather.CALENDAR, t.leconsDuJour().size(), "leçon(s) aujourd'hui", false),
                indicateur(Feather.CLOCK, t.prochainesLecons().size(), "prochaine(s) leçon(s)", false),
                indicateur(Feather.USER_X, t.elevesSansReferent().size(), "élève(s) sans référent",
                        !t.elevesSansReferent().isEmpty()),
                indicateur(Feather.ALERT_TRIANGLE, t.anomalies().size(), "anomalie(s) à traiter",
                        !t.anomalies().isEmpty()));

        TableView<Lecon> duJour = tableLecons(t.leconsDuJour(), false, "Aucune leçon aujourd'hui.");
        TableView<Lecon> prochaines = tableLecons(t.prochainesLecons(), true, "Aucune leçon planifiée.");
        TableView<Anomalie> anomalies = tableAnomalies(t.anomalies());
        TableView<Eleve> sansReferent = tableEleves(t.elevesSansReferent(), false, "Tous les élèves ont un référent.");
        TableView<Eleve> sansLecon = tableEleves(t.elevesSansLeconRecente(), true,
                "Aucun élève sans leçon depuis 30 jours.");

        GridPane grille = new GridPane();
        grille.setHgap(20);
        grille.setVgap(20);
        grille.add(Ui.carte("Leçons du jour", duJour), 0, 0);
        grille.add(Ui.carte("Anomalies et dossiers à traiter", anomalies), 1, 0);
        grille.add(Ui.carte("Prochaines leçons", prochaines), 0, 1);
        grille.add(Ui.carte("Élèves sans formateur référent", sansReferent), 1, 1);
        grille.add(Ui.carte("Élèves sans leçon depuis au moins 30 jours", sansLecon), 0, 2, 2, 1);
        javafx.scene.layout.ColumnConstraints col = new javafx.scene.layout.ColumnConstraints();
        col.setPercentWidth(50);
        grille.getColumnConstraints().addAll(col, col);

        page.getChildren().setAll(titre, indicateurs, grille);
    }

    private static VBox indicateur(Ikon ikon, int valeur, String libelle, boolean alerte) {
        HBox haut = new HBox(10, Ui.icone(ikon), Ui.label(String.valueOf(valeur), "indicateur-valeur"));
        haut.setAlignment(Pos.CENTER_LEFT);
        VBox carte = Ui.carte(null, haut, Ui.label(libelle, "indicateur-libelle"));
        carte.setSpacing(4);
        carte.getStyleClass().add("indicateur");
        if (alerte) {
            carte.getStyleClass().add("alerte");
        }
        HBox.setHgrow(carte, Priority.ALWAYS);
        carte.setMaxWidth(Double.MAX_VALUE);
        return carte;
    }

    private TableView<Lecon> tableLecons(List<Lecon> lecons, boolean avecDate, String vide) {
        TableView<Lecon> table = new TableView<>(FXCollections.observableArrayList(lecons));
        if (avecDate) {
            table.getColumns().add(Ui.colonne("Date", l -> Formats.jourDateCourt(l.getDate()), 110));
        }
        table.getColumns().add(Ui.colonne("Horaire", Formats::plage, 120));
        table.getColumns().add(Ui.colonne("Élève", Lecon::getIdentiteEleve, 150));
        table.getColumns().add(Ui.colonne("Formateur", Lecon::getIdentiteFormateur, 150));
        table.setPlaceholder(new Label(vide));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(260);
        table.setRowFactory(tv -> {
            TableRow<Lecon> ligne = new TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    gestion.ouvrirLecon(ligne.getItem());
                }
            });
            return ligne;
        });
        return table;
    }

    private static TableView<Anomalie> tableAnomalies(List<Anomalie> anomalies) {
        TableView<Anomalie> table = new TableView<>(FXCollections.observableArrayList(anomalies));
        table.getColumns().add(Ui.colonne("Type", Anomalie::type, 150));
        table.getColumns().add(Ui.colonne("Détail", Anomalie::description, 420));
        table.setPlaceholder(new Label("Aucune anomalie."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(260);
        return table;
    }

    private static TableView<Eleve> tableEleves(List<Eleve> eleves, boolean avecDerniere, String vide) {
        TableView<Eleve> table = new TableView<>(FXCollections.observableArrayList(eleves));
        table.getColumns().add(Ui.colonne("Élève", Eleve::getIdentite, 180));
        table.getColumns().add(Ui.colonne("Email", Eleve::getEmail, 200));
        if (avecDerniere) {
            table.getColumns().add(Ui.colonne("Dernière leçon",
                    e -> e.getDerniereLecon() == null ? "Aucune" : Formats.date(e.getDerniereLecon()), 130));
            table.getColumns().add(Ui.colonne("Inscription", e -> Formats.date(e.getDateInscription()), 130));
        }
        table.setPlaceholder(new Label(vide));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(avecDerniere ? 220 : 260);
        return table;
    }
}
