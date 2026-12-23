package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.model.Eleve;
import fr.easy2drive.gestion.model.Formateur;
import fr.easy2drive.gestion.model.Lecon;
import fr.easy2drive.gestion.model.Utilisateur;
import fr.easy2drive.gestion.service.GestionService;
import fr.easy2drive.gestion.service.LeconService;
import fr.easy2drive.gestion.service.ServiceException;
import fr.easy2drive.gestion.util.Alertes;
import fr.easy2drive.gestion.view.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Planning des leçons (exigence 3), d'après les maquettes :
 * <ul>
 *   <li>vue Semaine (lundi à samedi) : clic sur une leçon = l'ouvrir dans la vue Jour ;</li>
 *   <li>vue Jour : grille de la journée, mini-calendrier du mois et fiche de la leçon sélectionnée ;</li>
 *   <li>filtres Élève / Formateur : planning d'un élève ou d'un formateur ;</li>
 *   <li>clic sur un créneau vide ou « Ajouter une leçon » : fenêtre de saisie (formateurs disponibles).</li>
 * </ul>
 */
class PlanningModerne extends VBox implements GrilleHoraire.Actions {

    private static final int JOURS_AFFICHES = 6; // lundi à samedi

    private enum Vue { JOUR, SEMAINE }

    private final LeconService leconService = new LeconService();
    private final GestionService gestionService = new GestionService();

    private final Label titre = Ui.label("", "titre-section");
    private final Label sousTitre = Ui.label("", "sous-titre");
    private final ToggleButton boutonJour = new ToggleButton("Jour");
    private final ToggleButton boutonSemaine = new ToggleButton("Semaine");
    private final ComboBox<Utilisateur> filtreEleve;
    private final ComboBox<Utilisateur> filtreFormateur;
    private final VBox zone = new VBox();
    private List<Eleve> eleves = List.of();

    private Vue vue = Vue.SEMAINE;
    private LocalDate date = LocalDate.now();
    private Lecon selection;
    /** Leçons de la période affichée (dernier chargement). */
    private List<Lecon> lecons = List.of();
    /** Vrai pendant que le code change les filtres : leur onAction ne recharge pas le planning. */
    private boolean filtresParLeCode;
    /** Jours avec leçon du mini-calendrier, par mois et filtres ; vidé par {@link #actualiser()}. */
    private final Map<String, Set<LocalDate>> joursParMois = new HashMap<>();

    PlanningModerne() {
        setSpacing(16);
        List<Formateur> formateurs = List.of();
        try {
            eleves = gestionService.listerEleves();
            formateurs = gestionService.listerFormateurs();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
        Ui.definirFormateurs(formateurs);

        // Navigation ‹ Aujourd'hui ›
        Button precedent = Ui.boutonIcone(Feather.CHEVRON_LEFT, "Période précédente");
        precedent.setOnAction(e -> deplacer(-1));
        Button suivant = Ui.boutonIcone(Feather.CHEVRON_RIGHT, "Période suivante");
        suivant.setOnAction(e -> deplacer(1));
        Button aujourdhui = new Button("Aujourd'hui");
        aujourdhui.getStyleClass().add("bouton-aujourdhui");
        aujourdhui.setOnAction(e -> {
            date = LocalDate.now();
            rafraichir();
        });
        HBox navigation = new HBox(precedent, aujourdhui, suivant);
        navigation.getStyleClass().add("navigation-periode");

        // Jour / Semaine
        ToggleGroup groupe = new ToggleGroup();
        HBox segments = new HBox(boutonJour, boutonSemaine);
        segments.getStyleClass().add("segments");
        for (ToggleButton b : List.of(boutonJour, boutonSemaine)) {
            b.getStyleClass().add("segment");
            b.setToggleGroup(groupe);
        }
        boutonJour.setOnAction(e -> changerVue(Vue.JOUR));
        boutonSemaine.setOnAction(e -> changerVue(Vue.SEMAINE));

        Button ajouter = Ui.bouton("Ajouter une leçon", "bouton-principal", Feather.PLUS);
        ajouter.setOnAction(e -> nouvelleLecon(date, LocalTime.of(9, 0)));

        // Les commandes gardent leur taille ; seul le titre peut se raccourcir si la fenêtre est étroite.
        for (Region r : List.of(navigation, segments, ajouter, aujourdhui, boutonJour, boutonSemaine)) {
            r.setMinWidth(Region.USE_PREF_SIZE);
        }
        VBox titres = new VBox(2, titre, sousTitre);
        titres.setMinWidth(0);
        HBox.setHgrow(titres, Priority.ALWAYS);
        HBox ligne1 = new HBox(14, titres, navigation, segments, ajouter);
        ligne1.setAlignment(Pos.CENTER_LEFT);

        // Filtres : planning d'un élève / d'un formateur
        filtreEleve = Ui.filtre("Tous les élèves", eleves);
        filtreFormateur = Ui.filtre("Tous les formateurs", formateurs);
        filtreEleve.setOnAction(e -> surFiltre());
        filtreFormateur.setOnAction(e -> surFiltre());
        filtreEleve.setPrefWidth(240);
        filtreFormateur.setPrefWidth(240);
        Button effacer = Ui.bouton("Effacer les filtres", "bouton-lien", null);
        effacer.setOnAction(e -> {
            filtrer(0, 0);
            rafraichir();
        });
        HBox ligne2 = new HBox(12, Ui.label("Planning de :", "texte-secondaire"), filtreEleve, filtreFormateur, effacer);
        ligne2.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(zone, Priority.ALWAYS);
        zone.setMinHeight(0);
        setMinHeight(0);
        getChildren().addAll(ligne1, ligne2, zone);
    }

    /**
     * Vide les données gardées en mémoire puis recharge : à l'ouverture de l'onglet
     * et après chaque modification des leçons.
     */
    void actualiser() {
        joursParMois.clear();
        rafraichir();
    }

    /** Recharge les leçons de la période affichée et reconstruit la vue. */
    void rafraichir() {
        LocalDate debut = debutPeriode();
        LocalDate fin = finPeriode(debut);
        try {
            lecons = leconService.rechercher(debut, fin, Ui.idFiltre(filtreEleve), Ui.idFiltre(filtreFormateur));
        } catch (ServiceException e) {
            lecons = List.of();
            zone.getChildren().setAll(Ui.label(e.getMessage(), "message-erreur"));
            return;
        }
        if (selection != null) {
            int id = selection.getId();
            selection = lecons.stream().filter(l -> l.getId() == id).findFirst().orElse(null);
        }
        construire();
    }

    private LocalDate debutPeriode() {
        return vue == Vue.JOUR ? date : date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private LocalDate finPeriode(LocalDate debut) {
        return vue == Vue.JOUR ? date : debut.plusDays(JOURS_AFFICHES - 1);
    }

    /** Changement d'un filtre par l'utilisateur (pas par le code). */
    private void surFiltre() {
        if (!filtresParLeCode) {
            rafraichir();
        }
    }

    /** Reconstruit la vue avec les leçons déjà chargées, sans interroger la base. */
    private void construire() {
        boutonJour.setSelected(vue == Vue.JOUR);
        boutonSemaine.setSelected(vue == Vue.SEMAINE);
        LocalDate debut = debutPeriode();
        LocalDate fin = finPeriode(debut);

        if (vue == Vue.SEMAINE) {
            titre.setText("Planning de la semaine");
            sousTitre.setText(Formats.semaine(debut, fin) + " · " + resume(lecons.size(), "").trim());
            List<LocalDate> jours = new ArrayList<>();
            for (int i = 0; i < JOURS_AFFICHES; i++) {
                jours.add(debut.plusDays(i));
            }
            GrilleHoraire grille = new GrilleHoraire(jours, lecons, selection, true, this);
            VBox.setVgrow(grille, Priority.ALWAYS);
            grille.setMinHeight(0);
            zone.getChildren().setAll(grille);
        } else {
            titre.setText(Formats.jourMois(date));
            sousTitre.setText(resume(lecons.size(), date.equals(LocalDate.now()) ? "aujourd'hui" : "ce jour"));
            GrilleHoraire grille = new GrilleHoraire(List.of(date), lecons, selection, false, this);
            HBox.setHgrow(grille, Priority.ALWAYS);
            VBox cote = new VBox(20,
                    new MiniCalendrier(date, this::joursAvecLecons, d -> {
                        date = d;
                        selection = null;
                        rafraichir();
                    }),
                    fiche());
            ScrollPane defilementCote = new ScrollPane(cote);
            defilementCote.setFitToWidth(true);
            defilementCote.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            defilementCote.getStyleClass().add("transparent");
            defilementCote.setMinWidth(360);
            defilementCote.setPrefWidth(380);
            HBox jour = new HBox(20, grille, defilementCote);
            VBox.setVgrow(jour, Priority.ALWAYS);
            // La page suit la hauteur de la fenêtre : grille et colonne de droite défilent.
            for (Region r : List.of(jour, grille, defilementCote)) {
                r.setMinHeight(0);
            }
            zone.getChildren().setAll(jour);
        }
    }

    private static String resume(int nombre, String quand) {
        return nombre == 0 ? "Aucune leçon " + quand : nombre + " leçon" + (nombre > 1 ? "s " : " ") + quand;
    }

    private void deplacer(int sens) {
        date = vue == Vue.JOUR ? date.plusDays(sens) : date.plusWeeks(sens);
        selection = null;
        rafraichir();
    }

    private void changerVue(Vue v) {
        vue = v;
        rafraichir();
    }

    /**
     * Ouvre une leçon dans la vue Jour (depuis le tableau de bord, la recherche ou la vue Semaine).
     * Ne recharge pas : l'appelant appelle ensuite {@link #rafraichir()} ou {@link #actualiser()}.
     */
    void ouvrirLecon(Lecon l) {
        vue = Vue.JOUR;
        date = l.getDate();
        selection = l;
        changerFiltres(0, 0);
    }

    /**
     * Planning de la semaine d'un élève et/ou d'un formateur (0 = pas de filtre).
     * Ne recharge pas : l'appelant appelle ensuite {@link #rafraichir()} ou {@link #actualiser()}.
     */
    void filtrer(int idEleve, int idFormateur) {
        vue = Vue.SEMAINE;
        changerFiltres(idEleve, idFormateur);
    }

    /** Positionne les filtres sans que chaque changement recharge le planning. */
    private void changerFiltres(int idEleve, int idFormateur) {
        filtresParLeCode = true;
        try {
            filtreEleve.getSelectionModel().selectFirst();
            filtreFormateur.getSelectionModel().selectFirst();
            if (idEleve > 0) {
                Ui.choisirParId(filtreEleve, idEleve);
            }
            if (idFormateur > 0) {
                Ui.choisirParId(filtreFormateur, idFormateur);
            }
        } finally {
            filtresParLeCode = false;
        }
    }

    // ------------------------------------------------------------ actions de la grille

    @Override
    public void surLecon(Lecon lecon) {
        if (vue == Vue.SEMAINE) {
            ouvrirLecon(lecon);
            rafraichir();
        } else {
            // Même journée : les leçons sont déjà chargées, seule la fiche change.
            selection = lecon;
            construire();
        }
    }

    @Override
    public void surCreneau(LocalDate jour, LocalTime heure) {
        nouvelleLecon(jour, heure);
    }

    private void nouvelleLecon(LocalDate jour, LocalTime heure) {
        Integer idEleve = Ui.idFiltre(filtreEleve);
        Optional<Lecon> creee = FormulaireLecon.ouvrir(getScene().getWindow(), null, eleves, jour, heure,
                idEleve == null ? 0 : idEleve);
        creee.ifPresent(l -> {
            ouvrirLecon(l);
            actualiser();
        });
    }

    // ------------------------------------------------------------ vue Jour : fiche et calendrier

    private VBox fiche() {
        if (selection == null) {
            Label aide = Ui.label("Cliquez sur une leçon pour afficher sa fiche, ou sur un créneau libre "
                    + "pour en ajouter une.", "texte-secondaire");
            aide.setWrapText(true);
            return Ui.carte("Leçon", aide);
        }
        Lecon l = selection;
        Region pastille = new Region();
        pastille.getStyleClass().addAll("pastille", Ui.classeFormateur(l.getIdFormateur()));
        VBox titres = new VBox(2, Ui.label(l.getIdentiteEleve(), "fiche-titre"),
                Ui.label("avec " + l.getIdentiteFormateur(), "texte-secondaire"));
        HBox entete = new HBox(14, pastille, titres);

        GridPane infos = new GridPane();
        infos.setHgap(24);
        infos.setVgap(10);
        String[][] lignes = {
                {"Date", Formats.jourLong(l.getDate())},
                {"Horaire", Formats.plage(l)},
                {"Durée", Formats.duree(l.getDuree())},
                {"Élève", l.getIdentiteEleve()},
                {"Formateur", l.getIdentiteFormateur()}};
        for (int i = 0; i < lignes.length; i++) {
            Label valeur = Ui.label(lignes[i][1], "fiche-valeur");
            valeur.setWrapText(true);
            infos.addRow(i, Ui.label(lignes[i][0], "fiche-libelle"), valeur);
        }

        Button modifier = Ui.bouton("Modifier", "bouton-principal", Feather.EDIT_2);
        modifier.setMaxWidth(Double.MAX_VALUE);
        modifier.setOnAction(e -> FormulaireLecon.ouvrir(getScene().getWindow(), l, eleves, null, null, 0)
                .ifPresent(maj -> {
                    ouvrirLecon(maj);
                    actualiser();
                }));
        Button supprimer = Ui.bouton("Supprimer", "bouton-danger", Feather.TRASH_2);
        supprimer.setMaxWidth(Double.MAX_VALUE);
        supprimer.setOnAction(e -> supprimer(l));
        HBox actions = new HBox(12, modifier, supprimer);
        HBox.setHgrow(modifier, Priority.ALWAYS);
        HBox.setHgrow(supprimer, Priority.ALWAYS);

        return Ui.carte(null, entete, infos, actions);
    }

    private void supprimer(Lecon l) {
        if (!Alertes.confirmer("Annuler la leçon de " + l.getIdentiteEleve() + " le " + Formats.date(l.getDate())
                + " (" + Formats.plage(l) + ") ?")) {
            return;
        }
        try {
            leconService.supprimer(l.getId());
            selection = null;
            actualiser();
        } catch (ServiceException e) {
            Alertes.erreur(e.getMessage());
        }
    }

    /**
     * Jours du mois qui ont au moins une leçon (avec les filtres en cours), pour le mini-calendrier.
     * Gardés en mémoire : changer de jour dans le même mois n'interroge pas la base.
     */
    private Set<LocalDate> joursAvecLecons(YearMonth mois) {
        Integer idEleve = Ui.idFiltre(filtreEleve);
        Integer idFormateur = Ui.idFiltre(filtreFormateur);
        String cle = mois + "/" + idEleve + "/" + idFormateur;
        Set<LocalDate> jours = joursParMois.get(cle);
        if (jours == null) {
            try {
                jours = leconService.rechercher(mois.atDay(1), mois.atEndOfMonth(), idEleve, idFormateur)
                        .stream().map(Lecon::getDate).collect(Collectors.toSet());
                joursParMois.put(cle, jours);
            } catch (ServiceException e) {
                return new HashSet<>();
            }
        }
        return jours;
    }
}
