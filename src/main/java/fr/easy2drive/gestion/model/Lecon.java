package fr.easy2drive.gestion.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Leçon (table Lecon, docs/DOC-SLAM/SQL/devdb/v2/tables_devdb_v2.sql).
 * La durée (lDuree) est en minutes. Les identités de l'élève et du formateur
 * ne sont pas des colonnes de Lecon : elles sont lues par jointure pour l'affichage.
 */
public class Lecon {

    private int id;
    private int idEleve;
    private int idFormateur;
    private LocalDate date;
    private LocalTime heureDebut;
    private int duree;
    private String identiteEleve;
    private String identiteFormateur;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdEleve() { return idEleve; }
    public void setIdEleve(int idEleve) { this.idEleve = idEleve; }
    public int getIdFormateur() { return idFormateur; }
    public void setIdFormateur(int idFormateur) { this.idFormateur = idFormateur; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public String getIdentiteEleve() { return identiteEleve; }
    public void setIdentiteEleve(String identiteEleve) { this.identiteEleve = identiteEleve; }
    public String getIdentiteFormateur() { return identiteFormateur; }
    public void setIdentiteFormateur(String identiteFormateur) { this.identiteFormateur = identiteFormateur; }

    /** Heure de fin (début + durée). */
    public LocalTime getHeureFin() {
        return heureDebut == null ? null : heureDebut.plusMinutes(duree);
    }
}
