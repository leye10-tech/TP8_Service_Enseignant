package champollion;

/**
 * Une salle dans laquelle ont lieu des interventions.
 */
public class Salle {
    private final String intitule;
    private final int capacite;

    public Salle(String intitule, int capacite) {
        this.intitule = intitule;
        this.capacite = capacite;
    }

    public String getIntitule() {
        return intitule;
    }

    public int getCapacite() {
        return capacite;
    }
}
