package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Élèves ou formateurs de l'auto-école (gestion.php, updateUser.php, delete.php), version moderne :
 * recherche par nom, inscription, modification, suppression et accès au planning de la personne.
 */
class UtilisateursModerne extends VBox {

    private final GestionService service = new GestionService();
    private final boolean formateurs;

    private final TableView<Utilisateur> table = new TableView<>();
    private final TextField recherche = new TextField();
    private final List<TableColumn<Utilisateur, ?>> colonnesActives = new ArrayList<>();
    private final List<TableColumn<Utilisateur, ?>> colonnesArchives = new ArrayList<>();
    private final HBox actionsActives = new HBox(12);
    private final HBox actionsArchives = new HBox(12);
    private final Label titreCarte = Ui.label("", "carte-titre");
    /** Vue « Archivés » affichée (élèves seulement). */
    private boolean archives;
    private FilteredList<Utilisateur> lignes = new FilteredList<>(FXCollections.observableArrayList());

    UtilisateursModerne(GestionModerne gestion, boolean formateurs) {
        this.formateurs = formateurs;
        setSpacing(20);

        recherche.setPromptText(formateurs ? "Rechercher un formateur (nom, prénom, email)"
                : "Rechercher un élève (nom, prénom, email)");
        recherche.setPrefWidth(360);
        recherche.textProperty().addListener((o, a, n) -> filtrer());
        Button ajouter = Ui.bouton(formateurs ? "Ajouter un formateur" : "Inscrire un élève",
                "bouton-principal", Feather.USER_PLUS);
        ajouter.setOnAction(e -> ajouter());
        HBox barre = new HBox(12, recherche);
        if (!formateurs) {
            // Élèves actifs / archivés (RG-04)
            ToggleGroup groupe = new ToggleGroup();
            ToggleButton actifs = new ToggleButton("Actifs");
            ToggleButton archives = new ToggleButton("Archivés");
            HBox segments = new HBox(actifs, archives);
            segments.getStyleClass().add("segments");
            for (ToggleButton b : List.of(actifs, archives)) {
                b.getStyleClass().add("segment");
                b.setToggleGroup(groupe);
            }
            actifs.setSelected(true);
            actifs.setOnAction(e -> afficherArchives(false, actifs));
            archives.setOnAction(e -> afficherArchives(true, archives));
            barre.getChildren().add(segments);
        }
        barre.getChildren().addAll(Ui.espace(), ajouter);
        barre.setAlignment(Pos.CENTER_LEFT);

        colonnesActives.add(Ui.colonne("Nom", Utilisateur::getNom, 140));
        colonnesActives.add(Ui.colonne("Prénom", Utilisateur::getPrenom, 140));
        colonnesActives.add(Ui.colonne("Email", Utilisateur::getEmail, 220));
        if (formateurs) {
            // Élèves suivis par le formateur (hors archivés), lus par FormateurDao.listerParAutoEcole
            colonnesActives.add(Ui.colonne("N° d'autorisation",
                    u -> u instanceof Formateur f ? f.getNumeroAutorisation() : "", 140));
            colonnesActives.add(Ui.colonne("Élèves",
                    u -> u instanceof Formateur f ? String.valueOf(f.getNbEleves()) : "", 80));
            colonnesActives.add(Ui.colonne("Élèves assignés",
                    u -> u instanceof Formateur f ? f.getNomsEleves() : "", 260));
        } else {
            // Formateur référent de l'élève, lu par EleveDao.listerParAutoEcole
            colonnesActives.add(Ui.colonne("Formateur référent",
                    u -> u instanceof Eleve e ? e.getNomCompletFormateur() : "", 180));
            colonnesActives.add(Ui.colonne("Email du formateur",
                    u -> u instanceof Eleve e && e.getEmailFormateur() != null ? e.getEmailFormateur() : "", 200));
            // Vue « Archivés » : lus par EleveDao.listerArchives
            colonnesArchives.add(Ui.colonne("Nom", Utilisateur::getNom, 130));
            colonnesArchives.add(Ui.colonne("Prénom", Utilisateur::getPrenom, 130));
            colonnesArchives.add(Ui.colonne("Email", Utilisateur::getEmail, 200));
            colonnesArchives.add(Ui.colonne("Formateur référent",
                    u -> u instanceof Eleve e ? e.getNomCompletFormateur() : "", 170));
            colonnesArchives.add(Ui.colonne("Archivé le", u -> u instanceof Eleve e && e.getDateArchivage() != null
                    ? Formats.date(e.getDateArchivage().toLocalDate()) : "", 110));
            colonnesArchives.add(Ui.colonne("Leçons",
                    u -> u instanceof Eleve e ? String.valueOf(e.getNombreLecons()) : "", 80));
        }
        table.getColumns().setAll(colonnesActives);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label(formateurs ? "Aucun formateur." : "Aucun élève."));
        table.setRowFactory(tv -> {
            TableRow<Utilisateur> ligne = new TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    modifier(ligne.getItem());
                }
            });
            return ligne;
        });

        Button planning = Ui.bouton("Voir le planning", "bouton-secondaire", Feather.CALENDAR);
        Button modifier = Ui.bouton("Modifier", "bouton-secondaire", Feather.EDIT_2);
        Button archiver = Ui.bouton("Archiver", "bouton-secondaire", Feather.ARCHIVE);
        Button supprimer = Ui.bouton("Supprimer", "bouton-danger", Feather.TRASH_2);

        List<Button> boutons = new ArrayList<>(List.of(planning, modifier));
        if (!formateurs) {
            boutons.add(archiver);
            archiver.setOnAction(e -> archiver(table.getSelectionModel().getSelectedItem()));
        }
        boutons.add(supprimer);

        for (Button b : boutons) {
            b.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        }
        planning.setOnAction(e -> {
            int id = table.getSelectionModel().getSelectedItem().getId();
            if (formateurs) {
                gestion.planningFormateur(id);
            } else {
                gestion.planningEleve(id);
            }
        });
        modifier.setOnAction(e -> modifier(table.getSelectionModel().getSelectedItem()));
        supprimer.setOnAction(e -> supprimer(table.getSelectionModel().getSelectedItem()));
        actionsActives.getChildren().addAll(boutons);

        // Actions de la vue « Archivés »
        Button reactiver = Ui.bouton("Réactiver", "bouton-secondaire", Feather.ROTATE_CCW);
        Button supprimerArchive = Ui.bouton("Supprimer", "bouton-danger", Feather.TRASH_2);
        for (Button b : List.of(reactiver, supprimerArchive)) {
            b.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        }
        reactiver.setOnAction(e -> reactiver(table.getSelectionModel().getSelectedItem()));
        supprimerArchive.setOnAction(e -> supprimer(table.getSelectionModel().getSelectedItem()));
        actionsArchives.getChildren().addAll(reactiver, supprimerArchive);
        actionsArchives.setVisible(false);
        actionsArchives.setManaged(false);

        titreCarte.setText(formateurs ? "Formateurs de l'auto-école" : "Élèves de l'auto-école");
        VBox carte = Ui.carte(null, titreCarte, table, actionsActives, actionsArchives);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(carte, Priority.ALWAYS);
        getChildren().addAll(barre, carte);
        charger();
    }

    /** Passe de la liste des élèves actifs à celle des élèves archivés, et inversement. */
    private void afficherArchives(boolean archives, ToggleButton bouton) {
        bouton.setSelected(true); // un des deux reste toujours sélectionné
        this.archives = archives;
        table.getColumns().setAll(archives ? colonnesArchives : colonnesActives);
        actionsActives.setVisible(!archives);
        actionsActives.setManaged(!archives);
        actionsArchives.setVisible(archives);
        actionsArchives.setManaged(archives);
        titreCarte.setText(archives ? "Élèves archivés" : "Élèves de l'auto-école");
        table.setPlaceholder(new Label(archives ? "Aucun élève archivé." : "Aucun élève."));
        charger();
    }

    private void reactiver(Utilisateur u) {
        if (u == null || !Alertes.confirmer("Réactiver le dossier de " + u.getIdentite() + " ?\n"
                + "Il réapparaîtra dans la liste des élèves et pourra de nouveau avoir des leçons.")) {
            return;
        }
        try {
            service.desarchiverEleve(u.getId());
            Alertes.info("Dossier réactivé.");
            charger();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void charger() {
        try {
            List<Utilisateur> liste = new ArrayList<>(formateurs ? service.listerFormateurs()
                    : archives ? service.listerElevesArchives() : service.listerEleves());
            lignes = new FilteredList<>(FXCollections.observableArrayList(liste));
            table.setItems(lignes);
            filtrer();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void filtrer() {
        String texte = recherche.getText() == null ? "" : recherche.getText().trim().toLowerCase(Locale.ROOT);
        lignes.setPredicate(u -> texte.isEmpty()
                || (u.getNom() + " " + u.getPrenom() + " " + u.getEmail()).toLowerCase(Locale.ROOT).contains(texte));
    }

    private void supprimer(Utilisateur u) {
        String message = "Supprimer définitivement " + u.getIdentite() + " ?";
        if (formateurs) {
            message += "\nSes élèves n'auront plus de formateur référent.";
        }
        message += "\nSes leçons seront aussi supprimées.";
        if (!Alertes.confirmer(message)) {
            return;
        }
        try {
            service.supprimer(u.getId());
            charger();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void archiver(Utilisateur u) {
        if (u == null) {
            return;
        }
        if (!Alertes.confirmer("Archiver cet élève ?\n" + u.getIdentite()
                + "\nIl ne sera plus visible dans la liste active.")) {
            return;
        }
        try {
            service.archiverEleve(u.getId());
            Alertes.info("Élève archivé avec succès.");
            charger();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    // ------------------------------------------------------------ fenêtres de saisie

    private void modifier(Utilisateur u) {
        TextField nom = new TextField(u.getNom());
        TextField prenom = new TextField(u.getPrenom());
        TextField email = new TextField(u.getEmail());
        GridPane grille = grille();
        grille.add(Ui.champ("Prénom", prenom), 0, 0);
        grille.add(Ui.champ("Nom", nom), 1, 0);
        grille.add(Ui.champ("Email", email), 0, 1, 2, 1);

        boolean enregistre = dialogue("Modifier " + u.getIdentite(), grille, () -> {
            service.modifier(u.getId(), nom.getText(), prenom.getText(), email.getText());
        });
        if (enregistre) {
            charger();
        }
    }

    private void ajouter() {
        TextField nom = new TextField();
        TextField prenom = new TextField();
        TextField login = new TextField();
        PasswordField mdp = new PasswordField();
        TextField email = new TextField();
        GridPane grille = grille();
        grille.add(Ui.champ("Prénom", prenom), 0, 0);
        grille.add(Ui.champ("Nom", nom), 1, 0);
        grille.add(Ui.champ("Login", login), 0, 1);
        grille.add(Ui.champ("Mot de passe", mdp), 1, 1);
        grille.add(Ui.champ("Email", email), 0, 2, 2, 1);
        grille.add(Ui.champ("Auto-école", Ui.label(Session.getRaisonSociale(), "texte-fort")), 0, 3, 2, 1);

        Action enregistrement;
        if (formateurs) {
            TextField numero = new TextField();
            numero.setPromptText("123456 (préfixé AUTH-)");
            grille.add(Ui.champ("Numéro d'autorisation", numero), 0, 4, 2, 1);
            enregistrement = () -> service.ajouterFormateur(nom.getText(), prenom.getText(), login.getText(),
                    email.getText(), mdp.getText(), numero.getText());
        } else {
            DatePicker naissance = new DatePicker();
            TextField neph = new TextField();
            TextField rue = new TextField();
            TextField cp = new TextField();
            TextField ville = new TextField();
            grille.add(Ui.champ("Date de naissance", naissance), 0, 4);
            grille.add(Ui.champ("NEPH", neph), 1, 4);
            grille.add(Ui.champ("Rue", rue), 0, 5, 2, 1);
            grille.add(Ui.champ("Code postal", cp), 0, 6);
            grille.add(Ui.champ("Ville", ville), 1, 6);
            enregistrement = () -> {
                Eleve infos = new Eleve();
                infos.setDateNaissance(naissance.getValue());
                infos.setNeph(neph.getText());
                infos.setRue(rue.getText());
                infos.setCodePostal(cp.getText());
                infos.setVille(ville.getText());
                service.ajouterEleve(nom.getText(), prenom.getText(), login.getText(), email.getText(),
                        mdp.getText(), infos);
            };
        }
        if (dialogue(formateurs ? "Ajouter un formateur" : "Inscrire un élève", grille, enregistrement)) {
            Alertes.info("Inscription enregistrée.");
            charger();
        }
    }

    private static GridPane grille() {
        GridPane g = new GridPane();
        g.setHgap(16);
        g.setVgap(14);
        g.setPrefWidth(480);
        return g;
    }

    @FunctionalInterface
    private interface Action {
        void executer() throws ServiceException;
    }

    /** Fenêtre Annuler / Enregistrer ; reste ouverte avec le message tant que le service refuse. */
    private boolean dialogue(String titre, GridPane contenu, Action action) {
        Label erreur = Ui.label("", "message-erreur");
        erreur.setWrapText(true);
        Dialog<Boolean> d = new Dialog<>();
        d.initOwner(getScene().getWindow());
        d.setTitle(titre);
        d.setHeaderText(titre);
        d.getDialogPane().setContent(new VBox(12, contenu, erreur));
        Alertes.styler(d.getDialogPane());
        ButtonType enregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        d.getDialogPane().getButtonTypes().addAll(annuler, enregistrer);
        Button ok = (Button) d.getDialogPane().lookupButton(enregistrer);
        ok.getStyleClass().add("bouton-principal");
        ((Button) d.getDialogPane().lookupButton(annuler)).getStyleClass().add("bouton-secondaire");
        ok.addEventFilter(ActionEvent.ACTION, e -> {
            try {
                action.executer();
            } catch (ServiceException ex) {
                erreur.setText(ex.getMessage());
                e.consume();
            }
        });
        d.setResultConverter(b -> b == enregistrer);
        return d.showAndWait().orElse(false);
    }
}
