package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    /** En dessous de ce nombre d'heures prévues, l'enseignant est en sous-service */
    public static final int SERVICE_MINIMUM = 192;

    /** Le service prévu : pour chaque UE, le volume d'heures CM / TD / TP */
    private final Map<UE, ServicePrevu> enseignements = new HashMap<>();

    /** Les interventions planifiées pour cet enseignant */
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total += s.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0;
        }
        return (int) Math.round(s.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     * @throws IllegalArgumentException si un des volumes est négatif
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires doivent être positifs");
        }
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            enseignements.put(ue, new ServicePrevu(this, ue, volumeCM, volumeTD, volumeTP));
        } else {
            s.ajouteVolumes(volumeCM, volumeTD, volumeTP);
        }
    }

    /**
     * Un enseignant est en sous-service si son nombre d'heures prévues est inférieur à 192
     *
     * @return true si l'enseignant est en sous-service
     */
    public boolean enSousService() {
        return heuresPrevues() < SERVICE_MINIMUM;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant.
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention ne concerne pas cet enseignant, ou si elle fait dépasser
     *                                  le service prévu pour cette UE et ce type d'intervention
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter.getIntervenant() != this) {
            throw new IllegalArgumentException("Cette intervention concerne un autre enseignant");
        }
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalArgumentException(
                "Cette intervention dépasse le service prévu pour l'UE " + inter.getMatiere().getIntitule()
                + " en " + inter.getType());
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Calcule le nombre d'heures restant à planifier pour cet enseignant, dans une UE et pour un type d'intervention
     * (en heures réelles, pas en "équivalent TD"). Les interventions annulées ne sont pas comptées.
     *
     * @param ue   l'UE concernée
     * @param type le type d'intervention
     * @return le service prévu moins les heures déjà planifiées
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        int prevu = (s == null) ? 0 : s.getVolume(type);
        int planifie = 0;
        for (Intervention i : interventionsPlanifiees) {
            if (i.getMatiere() == ue && i.getType() == type && !i.isAnnulee()) {
                planifie += i.getDuree();
            }
        }
        return prevu - planifie;
    }

    /**
     * @return la liste (non modifiable) des interventions planifiées pour cet enseignant
     */
    public List<Intervention> getInterventionsPlanifiees() {
        return List.copyOf(interventionsPlanifiees);
    }
}
