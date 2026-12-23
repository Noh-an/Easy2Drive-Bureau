package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.session.Session;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/**
 * Page Gestion (Directeur) : regroupe toutes les fonctions en onglets (tableau de bord, planning,
 * recherche, élèves, formateurs). Permet aussi de passer d'un onglet à l'autre (ouvrir une leçon
 * dans le planning, voir le planning d'un élève…).
 */
class GestionModerne extends VBox {

    enum Onglet {
        TABLEAU_DE_BORD("Tableau de bord"),
        PLANNING("Planning"),
        RECHERCHE("Recherche"),
        ELEVES("Élèves"),
        FORMATEURS("Formateurs");

        final String libelle;

        Onglet(String libelle) {
            this.libelle = libelle;
        }
    }

    private final Map<Onglet, ToggleButton> boutons = new EnumMap<>(Onglet.class);
    private final StackPane contenu = new StackPane();
    private PlanningModerne planning;

    GestionModerne(Onglet initial) {
        setSpacing(20);
        setPadding(new Insets(32, 40, 28, 40));

        ToggleGroup groupe = new ToggleGroup();
        HBox segments = new HBox();
        segments.getStyleClass().add("segments");
        for (Onglet o : Onglet.values()) {
            ToggleButton b = new ToggleButton(o.libelle);
            b.getStyleClass().add("segment");
            b.setToggleGroup(groupe);
            b.setOnAction(e -> {
                b.setSelected(true); // un onglet reste toujours sélectionné
                afficher(o);
            });
            boutons.put(o, b);
            segments.getChildren().add(b);
        }

        getChildren().addAll(
                Ui.entete(Ui.label("Gestion", "titre-page"), Ui.label(Session.getRaisonSociale(), "sous-titre"),
                        segments),
                contenu);
        VBox.setVgrow(contenu, Priority.ALWAYS);
        contenu.setMinHeight(0);
        setMinHeight(0);
        afficher(initial);
    }

    void afficher(Onglet o) {
        boutons.get(o).setSelected(true);
        Node page = switch (o) {
            case TABLEAU_DE_BORD -> new TableauDeBordModerne(this);
            case PLANNING -> planning();
            case RECHERCHE -> new RechercheModerne(this);
            case ELEVES -> new UtilisateursModerne(this, false);
            case FORMATEURS -> new UtilisateursModerne(this, true);
        };
        if (o == Onglet.PLANNING) {
            planning.actualiser(); // un seul chargement, après d'éventuels ouvrirLecon / filtrer
        }
        contenu.getChildren().setAll(page);
    }

    /** Le planning garde sa date, sa vue et ses filtres quand on change d'onglet. */
    private PlanningModerne planning() {
        if (planning == null) {
            planning = new PlanningModerne();
        }
        return planning;
    }

    /** Ouvre une leçon dans la vue Jour du planning. */
    void ouvrirLecon(Lecon l) {
        planning().ouvrirLecon(l);
        afficher(Onglet.PLANNING);
    }

    /** Planning de la semaine d'un élève. */
    void planningEleve(int idEleve) {
        planning().filtrer(idEleve, 0);
        afficher(Onglet.PLANNING);
    }

    /** Planning de la semaine d'un formateur. */
    void planningFormateur(int idFormateur) {
        planning().filtrer(0, idFormateur);
        afficher(Onglet.PLANNING);
    }
}
