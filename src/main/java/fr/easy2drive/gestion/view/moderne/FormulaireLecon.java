package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fenêtre « Ajouter / modifier une leçon ». La liste des formateurs ne propose que ceux qui sont
 * disponibles sur le créneau choisi (RG-03) ; elle se met à jour quand la date, l'heure ou la durée change.
 * L'enregistrement repasse par le contrôle des chevauchements du service (RG-01, RG-02) : en cas de refus,
 * le motif s'affiche et la fenêtre reste ouverte.
 */
final class FormulaireLecon {

    private static final int[] DUREES = {30, 45, 60, 90, 120, 180};
    private static final int PAS_HEURE = 15;

    private final LeconService service = new LeconService();
    private final Lecon existante;

    private final ComboBox<Utilisateur> eleve = new ComboBox<>();
    private final DatePicker date = new DatePicker();
    private final ComboBox<LocalTime> heure = new ComboBox<>();
    private final ComboBox<Integer> duree = new ComboBox<>();
    private final ComboBox<Formateur> formateur = new ComboBox<>();
    private final Label disponibilite = Ui.label("", "texte-secondaire");
    private final Label erreur = Ui.label("", "message-erreur");

    private FormulaireLecon(Lecon existante) {
        this.existante = existante;
    }

    /**
     * Ouvre la fenêtre. Pour une création, {@code existante} est null et {@code jour}/{@code debut}/{@code idEleve}
     * pré-remplissent le formulaire (0 = pas d'élève choisi). Retourne la leçon enregistrée, ou vide si annulé.
     */
    static Optional<Lecon> ouvrir(Window parent, Lecon existante, List<? extends Utilisateur> eleves,
                                  LocalDate jour, LocalTime debut, int idEleve) {
        return new FormulaireLecon(existante).afficher(parent, eleves, jour, debut, idEleve);
    }

    private Optional<Lecon> afficher(Window parent, List<? extends Utilisateur> eleves,
                                     LocalDate jour, LocalTime debut, int idEleve) {
        boolean modification = existante != null;

        eleve.setItems(FXCollections.observableArrayList(eleves));
        eleve.setConverter(Ui.convertisseur(""));
        eleve.setPromptText("Choisir un élève");
        heure.setItems(FXCollections.observableArrayList(heures()));
        heure.setConverter(convertisseur(Formats::heure));
        duree.setItems(FXCollections.observableArrayList(durees()));
        duree.setConverter(convertisseur(Formats::duree));
        formateur.setConverter(new StringConverter<>() {
            @Override
            public String toString(Formateur f) {
                return f == null ? "" : f.getIdentite();
            }

            @Override
            public Formateur fromString(String s) {
                return null;
            }
        });
        formateur.setPromptText("Choisir un formateur disponible");
        erreur.setWrapText(true);
        disponibilite.setWrapText(true);

        if (modification) {
            Ui.choisirParId(eleve, existante.getIdEleve());
            date.setValue(existante.getDate());
            ajouterSiAbsent(heure, existante.getHeureDebut());
            heure.setValue(existante.getHeureDebut());
            ajouterSiAbsent(duree, existante.getDuree());
            duree.setValue(existante.getDuree());
        } else {
            if (idEleve > 0) {
                Ui.choisirParId(eleve, idEleve);
            }
            date.setValue(jour);
            ajouterSiAbsent(heure, debut);
            heure.setValue(debut);
            duree.setValue(60);
        }
        date.valueProperty().addListener((o, a, n) -> rafraichirFormateurs());
        heure.valueProperty().addListener((o, a, n) -> rafraichirFormateurs());
        duree.valueProperty().addListener((o, a, n) -> rafraichirFormateurs());
        rafraichirFormateurs();
        if (modification) {
            formateur.getItems().stream().filter(f -> f.getId() == existante.getIdFormateur())
                    .findFirst().ifPresent(formateur::setValue);
        }

        GridPane grille = new GridPane();
        grille.setHgap(16);
        grille.setVgap(14);
        grille.add(Ui.champ("Élève", eleve), 0, 0, 2, 1);
        grille.add(Ui.champ("Jour", date), 0, 1);
        grille.add(Ui.champ("Début", heure), 1, 1);
        grille.add(Ui.champ("Durée", duree), 0, 2);
        grille.add(Ui.champ("Formateur", formateur), 0, 3, 2, 1);
        for (var n : grille.getChildren()) {
            GridPane.setFillWidth(n, true);
        }
        grille.setPrefWidth(460);
        VBox contenu = new VBox(12, grille, disponibilite, erreur);

        Dialog<Lecon> dialogue = new Dialog<>();
        dialogue.initOwner(parent);
        dialogue.setTitle(modification ? "Modifier la leçon" : "Ajouter une leçon");
        dialogue.setHeaderText(modification ? "Modifier la leçon" : "Ajouter une leçon");
        dialogue.getDialogPane().setContent(contenu);
        Alertes.styler(dialogue.getDialogPane());

        ButtonType enregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogue.getDialogPane().getButtonTypes().addAll(annuler, enregistrer);
        Button boutonEnregistrer = (Button) dialogue.getDialogPane().lookupButton(enregistrer);
        boutonEnregistrer.getStyleClass().add("bouton-principal");
        ((Button) dialogue.getDialogPane().lookupButton(annuler)).getStyleClass().add("bouton-secondaire");

        Lecon[] resultat = new Lecon[1];
        boutonEnregistrer.addEventFilter(ActionEvent.ACTION, e -> {
            resultat[0] = enregistrer();
            if (resultat[0] == null) {
                e.consume(); // refus : la fenêtre reste ouverte avec le motif
            }
        });
        dialogue.setResultConverter(b -> b == enregistrer ? resultat[0] : null);
        return dialogue.showAndWait();
    }

    /** Met à jour la liste des formateurs disponibles pour le créneau saisi (RG-03). */
    private void rafraichirFormateurs() {
        Formateur avant = formateur.getValue();
        if (date.getValue() == null || heure.getValue() == null || duree.getValue() == null) {
            formateur.getItems().clear();
            disponibilite.setText("Choisissez le jour, l'heure et la durée pour voir les formateurs disponibles.");
            return;
        }
        try {
            List<Formateur> libres = service.formateursDisponibles(date.getValue(), heure.getValue(),
                    duree.getValue(), existante == null ? 0 : existante.getId());
            formateur.setItems(FXCollections.observableArrayList(libres));
            if (avant != null) {
                libres.stream().filter(f -> f.getId() == avant.getId()).findFirst().ifPresent(formateur::setValue);
            }
            disponibilite.setText(libres.isEmpty()
                    ? "Aucun formateur n'est disponible sur ce créneau."
                    : libres.size() + " formateur(s) disponible(s) sur ce créneau.");
        } catch (ServiceException e) {
            disponibilite.setText(e.getMessage());
        }
    }

    /** Enregistre la leçon ; retourne null (et affiche le motif) si le service la refuse. */
    private Lecon enregistrer() {
        erreur.setText("");
        Lecon l = new Lecon();
        if (existante != null) {
            l.setId(existante.getId());
        }
        l.setIdEleve(eleve.getValue() == null ? 0 : eleve.getValue().getId());
        l.setIdFormateur(formateur.getValue() == null ? 0 : formateur.getValue().getId());
        l.setDate(date.getValue());
        l.setHeureDebut(heure.getValue());
        l.setDuree(duree.getValue() == null ? 0 : duree.getValue());
        try {
            if (existante == null) {
                service.ajouter(l);
            } else {
                service.modifier(l);
            }
            return l;
        } catch (ServiceException e) {
            erreur.setText(e.getMessage());
            return null;
        }
    }

    private static List<LocalTime> heures() {
        List<LocalTime> liste = new ArrayList<>();
        for (LocalTime t = LocalTime.of(GrilleHoraire.HEURE_DEBUT, 0);
             t.isBefore(LocalTime.of(GrilleHoraire.HEURE_FIN, 0)); t = t.plusMinutes(PAS_HEURE)) {
            liste.add(t);
        }
        return liste;
    }

    private static List<Integer> durees() {
        List<Integer> liste = new ArrayList<>();
        for (int d : DUREES) {
            liste.add(d);
        }
        return liste;
    }

    /** Ajoute une valeur hors liste (leçon saisie ailleurs, à 9h10 par exemple) en gardant l'ordre. */
    private static <T extends Comparable<T>> void ajouterSiAbsent(ComboBox<T> combo, T valeur) {
        if (valeur != null && !combo.getItems().contains(valeur)) {
            combo.getItems().add(valeur);
            FXCollections.sort(combo.getItems());
        }
    }

    private static <T> StringConverter<T> convertisseur(java.util.function.Function<T, String> texte) {
        return new StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : texte.apply(t);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        };
    }
}
