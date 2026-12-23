package fr.easy2drive.gestion.view.classique;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Page Gestion de l'IHM classique : toutes les fonctions du Directeur en onglets, comme dans l'IHM
 * moderne mais sous forme de tableaux simples.
 */
public class GestionOngletsView extends TabPane {

    /** Onglet à afficher à l'ouverture. */
    public enum Onglet { TABLEAU_DE_BORD, PLANNING, RECHERCHE, LECONS, UTILISATEURS }

    /**
     * @param categorie catégorie d'utilisateurs à afficher (Élèves / Formateurs) quand on revient
     *                  sur l'onglet des utilisateurs après une modification ; null sinon
     */
    public GestionOngletsView(MainView main, Onglet initial, String categorie) {
        Tab tableau = new Tab("Tableau de bord", new TableauDeBordView());
        Tab planning = new Tab("Planning", new PlanningView());
        Tab recherche = new Tab("Recherche", new RechercheView());
        Tab lecons = new Tab("Leçons", new LeconView());
        Tab utilisateurs = new Tab("Élèves et formateurs", new GestionView(main, categorie));
        getTabs().addAll(tableau, planning, recherche, lecons, utilisateurs);
        getTabs().forEach(t -> t.setClosable(false));
        getSelectionModel().select(switch (initial) {
            case TABLEAU_DE_BORD -> tableau;
            case PLANNING -> planning;
            case RECHERCHE -> recherche;
            case LECONS -> lecons;
            case UTILISATEURS -> utilisateurs;
        });
    }
}
