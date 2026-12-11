package champollion;

import java.util.Date;

/**
 * Une intervention planifiée : un enseignant intervient dans une UE, dans une salle,
 * à une date donnée, pour un type d'intervention (CM, TD ou TP) et une durée donnée.
 */
public class Intervention {
    private final Salle lieu;
    private final UE matiere;
    private final Enseignant intervenant;
    private final TypeIntervention type;
    private final Date debut;
    private final int duree;
    private final int heureDebut;
    private boolean annulee = false;

    public Intervention(Salle lieu, UE matiere, Enseignant intervenant, TypeIntervention type,
                        Date debut, int duree, int heureDebut) {
        this.lieu = lieu;
        this.matiere = matiere;
        this.intervenant = intervenant;
        this.type = type;
        this.debut = debut;
        this.duree = duree;
        this.heureDebut = heureDebut;
    }

    public Salle getLieu() {
        return lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Date getDebut() {
        return debut;
    }

    public int getDuree() {
        return duree;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }
}
