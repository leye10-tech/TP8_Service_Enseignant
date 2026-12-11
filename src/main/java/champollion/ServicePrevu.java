package champollion;

/**
 * Classe-association entre un {@link Enseignant} et une {@link UE} :
 * le volume horaire (CM, TD, TP) que l'enseignant doit effectuer dans cette UE.
 */
public class ServicePrevu {
    private final Enseignant enseignant;
    private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(Enseignant enseignant, UE ue, int volumeCM, int volumeTD, int volumeTP) {
        this.enseignant = enseignant;
        this.ue = ue;
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public UE getUe() {
        return ue;
    }

    public int getVolumeCM() {
        return volumeCM;
    }

    public int getVolumeTD() {
        return volumeTD;
    }

    public int getVolumeTP() {
        return volumeTP;
    }

    /**
     * Ajoute des heures à ce service prévu (cas où on ajoute plusieurs fois un enseignement dans la même UE).
     */
    public void ajouteVolumes(int cm, int td, int tp) {
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    /**
     * @param type un type d'intervention
     * @return le volume prévu (en heures réelles) pour ce type d'intervention
     */
    public int getVolume(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    /**
     * @return le volume total de ce service en "heures équivalent TD" (non arrondi)
     */
    public double equivalentTD() {
        return 1.5 * volumeCM + volumeTD + 0.75 * volumeTP;
    }
}
