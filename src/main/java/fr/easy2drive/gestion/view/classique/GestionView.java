package fr.easy2drive.gestion.view.classique;

import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.session.Session;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Gestion des utilisateurs (vue/gestion.php + vue/delete.php). */
public class GestionView extends VBox {

    static final String ELEVES = "Élèves";
    static final String FORMATEURS = "Formateurs";
    static final String ARCHIVES = "Élèves archivés";

    private final GestionService service = new GestionService();

    private final ComboBox<String> categorie = new ComboBox<>(
            FXCollections.observableArrayList(ELEVES, FORMATEURS, ARCHIVES));
    private final Label titreListe = new Label();
    private final TableView<Utilisateur> table = new TableView<>();
    private final VBox blocListe = new VBox(10);
    /** Catégorie actuellement affichée (null = aucune liste, comme gestion.php sans CatUser). */
    private String categorieAffichee;

    // Colonnes communes
    private final TableColumn<Utilisateur, String> colNom = colonne("Nom", Utilisateur::getNom, 130);
    private final TableColumn<Utilisateur, String> colPrenom = colonne("Prénom", Utilisateur::getPrenom, 130);
    private final TableColumn<Utilisateur, String> colEmail = colonne("Email", Utilisateur::getEmail, 180);
    private final TableColumn<Utilisateur, String> colAutoEcole = colonne("Auto-école", Utilisateur::getRaisonSociale, 140);

    // Colonnes spécifiques Élèves : informations sur son formateur référent
    private final TableColumn<Utilisateur, String> colFormateurNom = colonne("Formateur",
            u -> u instanceof Eleve e ? e.getNomCompletFormateur() : "Non assigné", 160);
    private final TableColumn<Utilisateur, String> colFormateurEmail = colonne("Email Formateur",
            u -> u instanceof Eleve e && e.getEmailFormateur() != null && !e.getEmailFormateur().isBlank()
                    ? e.getEmailFormateur() : "Non assigné", 180);
    private final TableColumn<Utilisateur, String> colFormateurAutorisation = colonne("N° Autorisation Formateur",
            u -> u instanceof Eleve e && e.getNumeroAutorisationFormateur() != null && !e.getNumeroAutorisationFormateur().isBlank()
                    ? e.getNumeroAutorisationFormateur() : "Non assigné", 180);

    // Colonnes spécifiques Formateurs : informations sur ses élèves
    private final TableColumn<Utilisateur, String> colAutorisation = colonne("N° Autorisation",
            u -> u instanceof Formateur f && f.getNumeroAutorisation() != null ? f.getNumeroAutorisation() : "Aucun", 140);
    private final TableColumn<Utilisateur, String> colNbEleves = colonne("Nb Élèves",
            u -> u instanceof Formateur f ? String.valueOf(f.getNbEleves()) : "0", 90);
    private final TableColumn<Utilisateur, String> colElevesAssocies = colonne("Élèves assignés",
            u -> u instanceof Formateur f ? f.getNomsEleves() : "Aucun", 260);

    // Colonnes spécifiques Élèves archivés (EleveDao.listerArchives)
    private final TableColumn<Utilisateur, String> colDateArchivage = colonne("Archivé le",
            u -> u instanceof Eleve e && e.getDateArchivage() != null
                    ? Formats.date(e.getDateArchivage().toLocalDate()) : "", 110);
    private final TableColumn<Utilisateur, String> colNbLecons = colonne("Leçons",
            u -> u instanceof Eleve e ? String.valueOf(e.getNombreLecons()) : "", 80);

    private final Button archiver = new Button("Archiver");
    private final Button reactiver = new Button("Réactiver");

    public GestionView(MainView main, String categorieInitiale) {
        setSpacing(10);

        // --- Filtre ---
        categorie.setValue(categorieInitiale != null ? categorieInitiale : ELEVES);
        Button filtrer = new Button("Filtrer");
        filtrer.setOnAction(e -> charger(categorie.getValue()));
        HBox filtre = new HBox(10, new Label("Afficher les :"), categorie, filtrer);

        // --- Configuration du tableau ---
        table.setPlaceholder(new Label("Aucun utilisateur trouvé."));
        table.setPrefHeight(280);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        Button modifier = new Button("Modifier");
        Button supprimer = new Button("Supprimer");
        modifier.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        archiver.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        supprimer.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        modifier.setOnAction(e -> {
            Utilisateur u = table.getSelectionModel().getSelectedItem();
            main.afficherModification(u.getId(), FORMATEURS.equals(categorieAffichee));
        });
        archiver.setOnAction(e -> archiver(table.getSelectionModel().getSelectedItem()));
        reactiver.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        reactiver.setOnAction(e -> reactiver(table.getSelectionModel().getSelectedItem()));
        supprimer.setOnAction(e -> supprimer(table.getSelectionModel().getSelectedItem()));

        blocListe.getChildren().addAll(titreListe, table, new HBox(10, modifier, archiver, reactiver, supprimer));
        blocListe.setVisible(false);
        blocListe.setManaged(false);

        getChildren().addAll(filtre, blocListe, new Separator(), formulaireAjout());

        if (categorieInitiale != null) {
            charger(categorieInitiale);
        }
    }

    private static TableColumn<Utilisateur, String> colonne(String titre, Function<Utilisateur, String> valeur, double largeur) {
        TableColumn<Utilisateur, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        c.setPrefWidth(largeur);
        c.setResizable(true);
        return c;
    }

    private void configurerColonnes(String cat) {
        table.getColumns().clear();
        table.getColumns().addAll(List.of(colNom, colPrenom, colEmail, colAutoEcole));
        if (FORMATEURS.equals(cat)) {
            table.getColumns().addAll(List.of(colAutorisation, colNbEleves, colElevesAssocies));
        } else if (ARCHIVES.equals(cat)) {
            table.getColumns().addAll(List.of(colFormateurNom, colDateArchivage, colNbLecons));
        } else {
            table.getColumns().addAll(List.of(colFormateurNom, colFormateurEmail, colFormateurAutorisation));
        }
    }

    private void charger(String cat) {
        try {
            configurerColonnes(cat);
            List<Utilisateur> lignes = new ArrayList<>();
            if (FORMATEURS.equals(cat)) {
                lignes.addAll(service.listerFormateurs());
                titreListe.setText("Liste des Formateurs");
            } else if (ARCHIVES.equals(cat)) {
                lignes.addAll(service.listerElevesArchives());
                titreListe.setText("Élèves archivés");
            } else {
                lignes.addAll(service.listerEleves());
                titreListe.setText("Liste des Élèves");
            }
            archiver.setVisible(ELEVES.equals(cat));
            archiver.setManaged(ELEVES.equals(cat));
            reactiver.setVisible(ARCHIVES.equals(cat));
            reactiver.setManaged(ARCHIVES.equals(cat));
            table.setItems(FXCollections.observableArrayList(lignes));
            categorieAffichee = cat;
            blocListe.setVisible(true);
            blocListe.setManaged(true);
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
            charger(categorieAffichee);
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void reactiver(Utilisateur u) {
        if (u == null || !Alertes.confirmer("Réactiver le dossier de cet élève ?\n" + u.getIdentite()
                + "\nIl réapparaîtra dans la liste des élèves.")) {
            return;
        }
        try {
            service.desarchiverEleve(u.getId());
            Alertes.info("Dossier réactivé.");
            charger(categorieAffichee);
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    private void supprimer(Utilisateur u) {
        if (u == null) {
            return;
        }
        String message = "Supprimer cet utilisateur ?\n" + u.getIdentite();
        if (FORMATEURS.equals(categorieAffichee)) {
            message += "\nSes élèves n'auront plus de formateur référent.";
        }
        message += "\nSes leçons seront aussi supprimées.";
        if (!Alertes.confirmer(message)) {
            return;
        }
        try {
            service.supprimer(u.getId());
            charger(categorieAffichee);
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    // ------------------------------------------------------------ formulaire d'ajout

    private VBox formulaireAjout() {
        TextField nom = new TextField();
        nom.setPromptText("Dupont");
        TextField prenom = new TextField();
        prenom.setPromptText("Jean");
        TextField login = new TextField();
        login.setPromptText("jdupont");
        PasswordField mdp = new PasswordField();
        TextField email = new TextField();
        email.setPromptText("jean.dupont@example.com");

        GridPane commun = new GridPane();
        commun.setHgap(10);
        commun.setVgap(8);
        commun.addRow(0, new Label("Nom"), nom, new Label("Prénom"), prenom);
        commun.addRow(1, new Label("Login"), login, new Label("Mot de passe"), mdp);
        commun.addRow(2, new Label("Email"), email);
        commun.addRow(3, new Label("Auto-école"), new Label(Session.getRaisonSociale()));

        ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList("Élève", "Formateur"));
        role.setPromptText("-- Choisir --");
        commun.addRow(4, new Label("Rôle"), role);

        // Section formateur
        TextField numAutorisation = new TextField();
        numAutorisation.setPromptText("123456");
        GridPane sectionFormateur = new GridPane();
        sectionFormateur.setHgap(10);
        sectionFormateur.setVgap(8);
        sectionFormateur.addRow(0, new Label("Informations Formateur"));
        sectionFormateur.addRow(1, new Label("Numéro d'autorisation (AUTH-)"), numAutorisation);

        // Section élève
        DatePicker dateNaissance = new DatePicker();
        TextField neph = new TextField();
        neph.setPromptText("Numéro NEPH");
        TextField rue = new TextField();
        rue.setPromptText("8 rue de la Paix");
        TextField cp = new TextField();
        cp.setPromptText("21000");
        TextField ville = new TextField();
        ville.setPromptText("Dijon");
        GridPane sectionEleve = new GridPane();
        sectionEleve.setHgap(10);
        sectionEleve.setVgap(8);
        sectionEleve.addRow(0, new Label("Informations Élève"));
        sectionEleve.addRow(1, new Label("Date de naissance"), dateNaissance, new Label("NEPH"), neph);
        sectionEleve.addRow(2, new Label("Rue"), rue);
        sectionEleve.addRow(3, new Label("Code Postal"), cp, new Label("Ville"), ville);

        afficherSection(sectionFormateur, false);
        afficherSection(sectionEleve, false);
        role.setOnAction(e -> {
            afficherSection(sectionEleve, "Élève".equals(role.getValue()));
            afficherSection(sectionFormateur, "Formateur".equals(role.getValue()));
        });

        Button valider = new Button("Valider l'inscription");
        valider.setOnAction(e -> {
            try {
                if ("Formateur".equals(role.getValue())) {
                    service.ajouterFormateur(nom.getText(), prenom.getText(), login.getText(), email.getText(),
                            mdp.getText(), numAutorisation.getText());
                } else if ("Élève".equals(role.getValue())) {
                    Eleve infos = new Eleve();
                    infos.setDateNaissance(dateNaissance.getValue());
                    infos.setRue(rue.getText());
                    infos.setCodePostal(cp.getText());
                    infos.setVille(ville.getText());
                    infos.setNeph(neph.getText());
                    service.ajouterEleve(nom.getText(), prenom.getText(), login.getText(), email.getText(),
                            mdp.getText(), infos);
                } else {
                    Alertes.erreur("Veuillez choisir un rôle.");
                    return;
                }
                String inscrit = role.getValue();
                Alertes.info("Inscription enregistrée.");
                for (TextField t : List.of(nom, prenom, login, mdp, email, numAutorisation, neph, rue, cp, ville)) {
                    t.clear();
                }
                dateNaissance.setValue(null);
                charger("Formateur".equals(inscrit) ? FORMATEURS : ELEVES);
                categorie.setValue(categorieAffichee);
            } catch (ServiceException ex) {
                Alertes.erreur(ex.getMessage());
            }
        });

        return new VBox(10, new Label("Ajouter un utilisateur"), commun, sectionFormateur, sectionEleve, valider);
    }

    private static void afficherSection(GridPane section, boolean visible) {
        section.setVisible(visible);
        section.setManaged(visible);
    }
}
