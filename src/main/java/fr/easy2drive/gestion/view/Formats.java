package fr.easy2drive.gestion.view;

import fr.easy2drive.gestion.model.Lecon;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Mise en forme des dates, heures et durées, commune aux deux IHM. */
public final class Formats {

    public static final Locale FR = Locale.FRENCH;
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter JOUR_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", FR);
    private static final DateTimeFormatter JOUR_MOIS = DateTimeFormatter.ofPattern("EEEE d MMMM", FR);
    private static final DateTimeFormatter MOIS_ANNEE = DateTimeFormatter.ofPattern("MMMM yyyy", FR);
    private static final DateTimeFormatter JOUR_COURT = DateTimeFormatter.ofPattern("EEE", FR);

    private Formats() {
    }

    public static String date(LocalDate d) {
        return d == null ? "" : d.format(DATE);
    }

    public static String heure(LocalTime t) {
        return t == null ? "" : t.format(HEURE);
    }

    /** « 09:00 – 10:30 ». */
    public static String plage(Lecon l) {
        return heure(l.getHeureDebut()) + " – " + heure(l.getHeureFin());
    }

    /** « 45 min », « 1 h », « 1 h 30 ». */
    public static String duree(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int h = minutes / 60;
        int m = minutes % 60;
        return m == 0 ? h + " h" : h + " h " + String.format("%02d", m);
    }

    /** « mer. 18/11 ». */
    public static String jourDateCourt(LocalDate d) {
        return d == null ? "" : d.format(DateTimeFormatter.ofPattern("EEE dd/MM", FR));
    }

    /** « Mardi 17 novembre 2026 ». */
    public static String jourLong(LocalDate d) {
        return majuscule(d.format(JOUR_LONG));
    }

    /** « Mardi 17 novembre ». */
    public static String jourMois(LocalDate d) {
        return majuscule(d.format(JOUR_MOIS));
    }

    /** « Novembre 2026 ». */
    public static String moisAnnee(LocalDate d) {
        return majuscule(d.format(MOIS_ANNEE));
    }

    /** « LUN », « MAR »… */
    public static String jourCourt(LocalDate d) {
        return d.format(JOUR_COURT).replace(".", "").toUpperCase(FR);
    }

    /** « Semaine du 16 au 21 novembre 2026 » (ou « du 30 novembre au 5 décembre 2026 »). */
    public static String semaine(LocalDate debut, LocalDate fin) {
        String finTexte = fin.getDayOfMonth() + " " + fin.format(DateTimeFormatter.ofPattern("MMMM yyyy", FR));
        String debutTexte = debut.getMonth() == fin.getMonth()
                ? String.valueOf(debut.getDayOfMonth())
                : debut.getDayOfMonth() + " " + debut.format(DateTimeFormatter.ofPattern("MMMM", FR));
        return "Semaine du " + debutTexte + " au " + finTexte;
    }

    public static String majuscule(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(FR) + s.substring(1);
    }
}
