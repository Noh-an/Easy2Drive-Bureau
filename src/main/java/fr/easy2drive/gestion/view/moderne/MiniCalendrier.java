package fr.easy2drive.gestion.view.moderne;

import fr.easy2drive.gestion.view.Formats;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Mini-calendrier du mois (vue Jour) : les jours qui ont des leçons sont teintés, le jour choisi est
 * mis en évidence ; un clic sur un jour l'ouvre dans le planning.
 */
class MiniCalendrier extends VBox {

    private static final String[] JOURS = {"L", "M", "M", "J", "V", "S", "D"};

    private final Label titre = Ui.label("", "carte-titre");
    private final GridPane grille = new GridPane();
    private final Function<YearMonth, Set<LocalDate>> joursAvecLecons;
    private final Consumer<LocalDate> surChoix;
    private final LocalDate selection;
    private YearMonth mois;

    MiniCalendrier(LocalDate selection, Function<YearMonth, Set<LocalDate>> joursAvecLecons,
                   Consumer<LocalDate> surChoix) {
        this.selection = selection;
        this.joursAvecLecons = joursAvecLecons;
        this.surChoix = surChoix;
        this.mois = YearMonth.from(selection);
        getStyleClass().addAll("carte", "mini-calendrier");
        setSpacing(12);

        Button precedent = Ui.boutonIcone(Feather.CHEVRON_LEFT, "Mois précédent");
        precedent.setOnAction(e -> changerMois(mois.minusMonths(1)));
        Button suivant = Ui.boutonIcone(Feather.CHEVRON_RIGHT, "Mois suivant");
        suivant.setOnAction(e -> changerMois(mois.plusMonths(1)));
        HBox entete = new HBox(6, titre, Ui.espace(), precedent, suivant);
        entete.setAlignment(Pos.CENTER_LEFT);

        grille.setHgap(4);
        grille.setVgap(4);
        getChildren().addAll(entete, grille);
        changerMois(mois);
    }

    private void changerMois(YearMonth m) {
        mois = m;
        titre.setText(Formats.moisAnnee(m.atDay(1)));
        grille.getChildren().clear();
        for (int i = 0; i < 7; i++) {
            Label l = Ui.label(JOURS[i], "entete-semaine");
            l.setMinWidth(40);
            l.setAlignment(Pos.CENTER);
            grille.add(l, i, 0);
        }
        Set<LocalDate> avecLecons = joursAvecLecons.apply(m);
        LocalDate aujourdhui = LocalDate.now();
        int decalage = m.atDay(1).getDayOfWeek().getValue() - 1; // lundi = 0
        for (int jour = 1; jour <= m.lengthOfMonth(); jour++) {
            LocalDate date = m.atDay(jour);
            Button b = new Button(String.valueOf(jour));
            b.getStyleClass().add("jour");
            if (avecLecons.contains(date)) {
                b.getStyleClass().add("avec-lecon");
            }
            if (date.equals(aujourdhui)) {
                b.getStyleClass().add("aujourdhui");
            }
            if (date.equals(selection)) {
                b.getStyleClass().add("selectionne");
            }
            b.setOnAction(e -> surChoix.accept(date));
            int position = decalage + jour - 1;
            grille.add(b, position % 7, 1 + position / 7);
        }
    }
}
