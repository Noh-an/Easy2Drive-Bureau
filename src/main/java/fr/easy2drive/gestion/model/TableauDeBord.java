package fr.easy2drive.gestion.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Synthèse de l'activité de l'auto-école (exigence 4 du cahier des charges), calculée à l'ouverture.
 *
 * @param jour                 date de référence (aujourd'hui)
 * @param leconsDuJour         leçons du jour, par heure
 * @param prochainesLecons     prochaines leçons planifiées, à partir de demain
 * @param elevesSansReferent   élèves sans formateur référent
 * @param elevesSansLeconRecente élèves sans leçon suivie depuis au moins 30 jours
 * @param anomalies            anomalies de planning et dossiers à traiter
 */
public record TableauDeBord(LocalDate jour,
                            List<Lecon> leconsDuJour,
                            List<Lecon> prochainesLecons,
                            List<Eleve> elevesSansReferent,
                            List<Eleve> elevesSansLeconRecente,
                            List<Anomalie> anomalies) {
}
