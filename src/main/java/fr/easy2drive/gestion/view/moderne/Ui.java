package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Utilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Petites fabriques de composants de l'IHM moderne. Le style vient uniquement de easy2drive.css. */
final class Ui {

    /** Nombre de styles de formateur définis dans la feuille CSS (.formateur-0 à .formateur-5). */
    private static final int NOMBRE_STYLES_FORMATEUR = 6;

    private Ui() {
    }

    static Label label(String texte, String... classes) {
        Label l = new Label(texte);
        l.getStyleClass().addAll(classes);
        return l;
    }

    static FontIcon icone(Ikon ikon) {
        return new FontIcon(ikon);
    }

    static Button bouton(String texte, String classe, Ikon ikon) {
        Button b = new Button(texte);
        b.getStyleClass().add(classe);
        if (ikon != null) {
            b.setGraphic(icone(ikon));
        }
        return b;
    }

    static Button boutonIcone(Ikon ikon, String infobulle) {
        Button b = new Button();
        b.setGraphic(icone(ikon));
        b.getStyleClass().add("bouton-icone");
        b.setAccessibleText(infobulle);
        b.setTooltip(new javafx.scene.control.Tooltip(infobulle));
        return b;
    }

    static Region espace() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    /** Carte blanche arrondie avec un titre facultatif. */
    static VBox carte(String titre, Node... contenu) {
        VBox carte = new VBox(14);
        carte.getStyleClass().add("carte");
        if (titre != null) {
            carte.getChildren().add(label(titre, "carte-titre"));
        }
        carte.getChildren().addAll(contenu);
        return carte;
    }

    /** Champ avec son libellé au-dessus. */
    static VBox champ(String libelle, Node controle) {
        if (controle instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
        return new VBox(6, label(libelle, "libelle-champ"), controle);
    }

    /** En-tête de page : titre et sous-titre à gauche, actions à droite. */
    static HBox entete(Label titre, Label sousTitre, Node... actions) {
        VBox textes = new VBox(4, titre, sousTitre);
        HBox entete = new HBox(16, textes, espace());
        entete.getChildren().addAll(actions);
        entete.setAlignment(Pos.CENTER_LEFT);
        return entete;
    }

    /** Rang de chaque formateur de l'auto-école (par id croissant), pour leur donner des couleurs distinctes. */
    private static final java.util.Map<Integer, Integer> RANG_FORMATEURS = new java.util.HashMap<>();

    /** Mémorise l'ordre des formateurs de l'auto-école ; appelé au chargement du planning. */
    static void definirFormateurs(List<? extends Utilisateur> formateurs) {
        RANG_FORMATEURS.clear();
        formateurs.stream().map(Utilisateur::getId).sorted()
                .forEach(id -> RANG_FORMATEURS.put(id, RANG_FORMATEURS.size()));
    }

    /**
     * Classe CSS de couleur d'un formateur (.formateur-0 à .formateur-5). Les formateurs reçoivent les styles
     * dans l'ordre : deux formateurs ont la même couleur seulement au-delà de six.
     */
    static String classeFormateur(int idFormateur) {
        int rang = RANG_FORMATEURS.getOrDefault(idFormateur, idFormateur);
        return "formateur-" + Math.floorMod(rang, NOMBRE_STYLES_FORMATEUR);
    }

    static <T> TableColumn<T, String> colonne(String titre, Function<T, String> valeur, double largeur) {
        TableColumn<T, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(d -> new SimpleStringProperty(valeur.apply(d.getValue())));
        c.setPrefWidth(largeur);
        return c;
    }

    /**
     * Liste déroulante d'utilisateurs avec une première entrée « tous » (id 0) qui signifie « pas de filtre ».
     */
    static ComboBox<Utilisateur> filtre(String libelleTous, List<? extends Utilisateur> personnes) {
        Utilisateur tous = new Utilisateur(0, "", "", "", "");
        List<Utilisateur> items = new ArrayList<>();
        items.add(tous);
        items.addAll(personnes);
        ComboBox<Utilisateur> combo = new ComboBox<>(FXCollections.observableArrayList(items));
        combo.setConverter(convertisseur(libelleTous));
        combo.setValue(tous);
        return combo;
    }

    /** Id choisi dans un filtre, ou null pour « tous ». */
    static Integer idFiltre(ComboBox<Utilisateur> combo) {
        Utilisateur u = combo.getValue();
        return u == null || u.getId() == 0 ? null : u.getId();
    }

    static void choisirParId(ComboBox<Utilisateur> combo, int id) {
        combo.getItems().stream().filter(u -> u.getId() == id).findFirst().ifPresent(combo::setValue);
    }

    static StringConverter<Utilisateur> convertisseur(String libelleZero) {
        return new StringConverter<>() {
            @Override
            public String toString(Utilisateur u) {
                if (u == null) {
                    return "";
                }
                return u.getId() == 0 ? libelleZero : u.getIdentite();
            }

            @Override
            public Utilisateur fromString(String s) {
                return null;
            }
        };
    }
}
