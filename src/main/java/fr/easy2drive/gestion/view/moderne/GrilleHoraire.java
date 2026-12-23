package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.view.Formats;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Grille horaire du planning (vues Semaine et Jour), de 07:00 à 20:00.
 * Une colonne par jour ; les leçons simultanées d'un même jour sont placées côte à côte.
 * Le jour actuel est mis en évidence et une ligne indique l'heure actuelle.
 */
class GrilleHoraire extends VBox {

    static final int HEURE_DEBUT = 7;
    static final int HEURE_FIN = 20;
    /** Hauteur d'une minute, en pixels. */
    static final double PX_MINUTE = 1.2;
    /** Pas de sélection d'un créneau vide, en minutes. */
    static final int PAS_CRENEAU = 30;
    private static final double LARGEUR_HEURES = 64;
    private static final double HAUTEUR = (HEURE_FIN - HEURE_DEBUT) * 60 * PX_MINUTE;

    /** Réactions aux clics. */
    interface Actions {
        void surLecon(Lecon lecon);

        void surCreneau(LocalDate date, LocalTime heure);
    }

    private final List<ColonneJour> colonnes = new ArrayList<>();
    private final Timeline horloge;

    GrilleHoraire(List<LocalDate> jours, List<Lecon> lecons, Lecon selection, boolean entetes, Actions actions) {
        getStyleClass().add("grille");
        setSpacing(8);
        LocalDate aujourdhui = LocalDate.now();

        // En-têtes des jours
        if (entetes) {
            HBox ligneEntetes = new HBox();
            Region decalage = new Region();
            decalage.setMinWidth(LARGEUR_HEURES);
            ligneEntetes.getChildren().add(decalage);
            for (LocalDate jour : jours) {
                Label nom = Ui.label(Formats.jourCourt(jour), "jour-nom");
                Label numero = Ui.label(String.valueOf(jour.getDayOfMonth()), "jour-numero");
                VBox entete = new VBox(2, nom, numero);
                entete.setAlignment(Pos.CENTER);
                entete.getStyleClass().add("entete-jour");
                if (jour.equals(aujourdhui)) {
                    entete.getStyleClass().add("aujourdhui");
                }
                HBox.setHgrow(entete, Priority.ALWAYS);
                entete.setMinWidth(0);
                entete.setPrefWidth(0);
                ligneEntetes.getChildren().add(entete);
            }
            ligneEntetes.setPadding(new Insets(0, 14, 0, 0)); // largeur de la barre de défilement
            getChildren().add(ligneEntetes);
        }

        // Colonne des heures
        Pane heures = new Pane();
        heures.setMinWidth(LARGEUR_HEURES);
        heures.setPrefHeight(HAUTEUR + 10);
        for (int h = HEURE_DEBUT; h <= HEURE_FIN; h++) {
            Label l = Ui.label(String.format("%02d:00", h), "libelle-heure");
            l.setLayoutX(8);
            l.setLayoutY((h - HEURE_DEBUT) * 60 * PX_MINUTE - 8 + 6);
            heures.getChildren().add(l);
        }

        HBox corps = new HBox(heures);
        for (LocalDate jour : jours) {
            List<Lecon> duJour = lecons.stream().filter(l -> l.getDate().equals(jour)).toList();
            ColonneJour colonne = new ColonneJour(jour, duJour, selection, jour.equals(aujourdhui), actions);
            HBox.setHgrow(colonne, Priority.ALWAYS);
            colonnes.add(colonne);
            corps.getChildren().add(colonne);
        }
        corps.setPadding(new Insets(6, 0, 6, 0));

        ScrollPane defilement = new ScrollPane(corps);
        defilement.setFitToWidth(true);
        defilement.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(defilement, Priority.ALWAYS);
        // Ouvre la grille vers 8h, ou sur la leçon sélectionnée.
        int minuteVisee = selection != null ? minutes(selection.getHeureDebut()) - 30 : 60;
        defilement.setVvalue(Math.max(0, Math.min(1, minuteVisee * PX_MINUTE / (HAUTEUR - 400))));
        getChildren().add(defilement);

        // Ligne de l'heure actuelle mise à jour chaque minute, arrêtée quand la grille quitte l'écran.
        horloge = new Timeline(new KeyFrame(Duration.minutes(1), e -> colonnes.forEach(Pane::requestLayout)));
        horloge.setCycleCount(Timeline.INDEFINITE);
        horloge.play();
        sceneProperty().addListener((obs, avant, scene) -> {
            if (scene == null) {
                horloge.stop();
            }
        });
    }

    /** Minutes écoulées depuis le début de la grille (07:00). */
    static int minutes(LocalTime t) {
        return (t.getHour() - HEURE_DEBUT) * 60 + t.getMinute();
    }

    /**
     * Couloirs des leçons d'un jour : deux leçons qui se recouvrent (formateurs différents) sont placées
     * côte à côte. Retourne pour chaque leçon {couloir, nombre de couloirs de son groupe}.
     */
    static Map<Lecon, int[]> couloirs(List<Lecon> lecons) {
        List<Lecon> triees = new ArrayList<>(lecons);
        triees.sort(Comparator.comparing(Lecon::getHeureDebut));
        Map<Lecon, int[]> resultat = new HashMap<>();
        List<Lecon> groupe = new ArrayList<>();
        List<Integer> finsCouloirs = new ArrayList<>();
        int finGroupe = Integer.MIN_VALUE;
        for (Lecon l : triees) {
            int debut = minutes(l.getHeureDebut());
            int fin = debut + l.getDuree();
            if (debut >= finGroupe && !groupe.isEmpty()) {
                fermerGroupe(groupe, finsCouloirs.size(), resultat);
                groupe.clear();
                finsCouloirs.clear();
            }
            int couloir = 0;
            while (couloir < finsCouloirs.size() && finsCouloirs.get(couloir) > debut) {
                couloir++;
            }
            if (couloir == finsCouloirs.size()) {
                finsCouloirs.add(fin);
            } else {
                finsCouloirs.set(couloir, fin);
            }
            resultat.put(l, new int[]{couloir, 0});
            groupe.add(l);
            finGroupe = Math.max(finGroupe, fin);
        }
        fermerGroupe(groupe, finsCouloirs.size(), resultat);
        return resultat;
    }

    private static void fermerGroupe(List<Lecon> groupe, int nombre, Map<Lecon, int[]> resultat) {
        for (Lecon l : groupe) {
            resultat.get(l)[1] = nombre;
        }
    }

    /** Colonne d'un jour : lignes des heures, blocs des leçons, ligne de l'heure actuelle. */
    private static final class ColonneJour extends Pane {

        private final List<Line> lignes = new ArrayList<>();
        private final Map<VBox, Lecon> blocs = new HashMap<>();
        private final Map<Lecon, int[]> couloirs;
        private final Line maintenant = new Line();
        private final Circle point = new Circle(5);
        private final boolean aujourdhui;

        ColonneJour(LocalDate jour, List<Lecon> lecons, Lecon selection, boolean aujourdhui, Actions actions) {
            this.aujourdhui = aujourdhui;
            getStyleClass().add("colonne-jour");
            setMinWidth(0);
            setPrefWidth(0);
            setPrefHeight(HAUTEUR + 10);

            for (int h = HEURE_DEBUT; h <= HEURE_FIN; h++) {
                Line ligne = new Line();
                ligne.getStyleClass().add("ligne-heure");
                ligne.setMouseTransparent(true);
                lignes.add(ligne);
                getChildren().add(ligne);
            }

            couloirs = couloirs(lecons);
            for (Lecon l : lecons) {
                VBox bloc = bloc(l, selection != null && selection.getId() == l.getId());
                bloc.setOnMouseClicked(e -> {
                    actions.surLecon(l);
                    e.consume();
                });
                blocs.put(bloc, l);
                getChildren().add(bloc);
            }

            maintenant.getStyleClass().add("ligne-maintenant");
            point.getStyleClass().add("point-maintenant");
            maintenant.setMouseTransparent(true);
            point.setMouseTransparent(true);
            getChildren().addAll(maintenant, point);

            // Clic sur un créneau vide : proposer une leçon à cette heure (arrondie à la demi-heure).
            setOnMouseClicked(e -> {
                int minute = (int) (e.getY() / PX_MINUTE);
                minute = Math.max(0, Math.min(minute, (HEURE_FIN - HEURE_DEBUT) * 60 - PAS_CRENEAU));
                minute = minute / PAS_CRENEAU * PAS_CRENEAU;
                actions.surCreneau(jour, LocalTime.of(HEURE_DEBUT, 0).plusMinutes(minute));
            });
        }

        private static VBox bloc(Lecon l, boolean selectionnee) {
            Label titre = Ui.label(l.getIdentiteEleve(), "bloc-titre");
            Label detail = Ui.label(Formats.plage(l) + " · " + l.getIdentiteFormateur(), "bloc-detail");
            titre.setMinWidth(0);
            detail.setMinWidth(0);
            VBox bloc = new VBox(titre, detail);
            // Bloc étroit (leçons simultanées) : le détail complet reste lisible au survol.
            Tooltip.install(bloc, new Tooltip(l.getIdentiteEleve() + "\n" + Formats.plage(l) + " · "
                    + Formats.duree(l.getDuree()) + "\n" + l.getIdentiteFormateur()));
            bloc.getStyleClass().addAll("bloc-lecon", Ui.classeFormateur(l.getIdFormateur()));
            if (selectionnee) {
                bloc.getStyleClass().add("selectionnee");
            }
            bloc.setMinSize(0, 0);
            Rectangle masque = new Rectangle();
            masque.widthProperty().bind(bloc.widthProperty());
            masque.heightProperty().bind(bloc.heightProperty());
            masque.setArcWidth(20);
            masque.setArcHeight(20);
            bloc.setClip(masque);
            return bloc;
        }

        @Override
        protected void layoutChildren() {
            double w = getWidth();
            for (int i = 0; i < lignes.size(); i++) {
                double y = snapPositionY(i * 60 * PX_MINUTE) + 0.5;
                Line l = lignes.get(i);
                l.setStartX(0);
                l.setEndX(w);
                l.setStartY(y);
                l.setEndY(y);
            }
            for (Map.Entry<VBox, Lecon> e : blocs.entrySet()) {
                Lecon l = e.getValue();
                int[] c = couloirs.get(l);
                double largeurCouloir = w / Math.max(1, c[1]);
                int debut = Math.max(0, minutes(l.getHeureDebut()));
                double y = debut * PX_MINUTE + 1;
                double h = Math.max(l.getDuree() * PX_MINUTE - 2, 18);
                e.getKey().resizeRelocate(c[0] * largeurCouloir + 3, y, largeurCouloir - 6, h);
            }
            int maintenantMin = minutes(LocalTime.now());
            boolean visible = aujourdhui && maintenantMin >= 0 && maintenantMin <= (HEURE_FIN - HEURE_DEBUT) * 60;
            maintenant.setVisible(visible);
            point.setVisible(visible);
            if (visible) {
                double y = maintenantMin * PX_MINUTE;
                maintenant.setStartX(0);
                maintenant.setEndX(w);
                maintenant.setStartY(y);
                maintenant.setEndY(y);
                point.setCenterX(0);
                point.setCenterY(y);
                maintenant.toFront();
                point.toFront();
            }
        }
    }
}
