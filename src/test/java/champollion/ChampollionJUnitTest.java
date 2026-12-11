package champollion;

import java.util.Date;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B201", 30);
	}

	/** Petite méthode utilitaire pour créer une intervention de untel */
	private Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(salle, ue, untel, type, new Date(), duree, 8);
	}

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
                        "Un nouvel enseignant doit avoir 0 heures prévues");
	}

	@Test
	public void testAjouteHeures() {
                // 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
                        "L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);

		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
                         "L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	@Test
	public void testCalculEquivalentTD() {
		// 10h CM = 15h eqTD, 10h TD = 10h eqTD, 10h TP = 7,5h eqTD -> 32,5 arrondi à 33
		untel.ajouteEnseignement(uml, 10, 10, 10);
		assertEquals(33, untel.heuresPrevuesPourUE(uml));
		assertEquals(33, untel.heuresPrevues());
	}

	@Test
	public void testArrondiInferieur() {
		// 1h TP = 0,75h eqTD -> arrondi à 1 ; 1h CM = 1,5 -> arrondi à 2
		untel.ajouteEnseignement(uml, 0, 0, 1);
		assertEquals(1, untel.heuresPrevues());
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		autre.ajouteEnseignement(java, 0, 0, 5); // 3,75 -> 4
		assertEquals(4, autre.heuresPrevues());
		Enseignant troisieme = new Enseignant("t", "t@gmail.com");
		troisieme.ajouteEnseignement(java, 0, 0, 3); // 2,25 -> 2
		assertEquals(2, troisieme.heuresPrevues());
	}

	@Test
	public void testHeuresPrevuesPlusieursUE() {
		untel.ajouteEnseignement(uml, 10, 0, 0);   // 15
		untel.ajouteEnseignement(java, 0, 20, 20); // 35
		assertEquals(50, untel.heuresPrevues());
		assertEquals(15, untel.heuresPrevuesPourUE(uml));
		assertEquals(35, untel.heuresPrevuesPourUE(java));
	}

	@Test
	public void testHeuresPrevuesUEInconnue() {
		untel.ajouteEnseignement(uml, 10, 0, 0);
		assertEquals(0, untel.heuresPrevuesPourUE(java),
			"Aucune heure prévue dans une UE où l'enseignant n'intervient pas");
	}

	@Test
	public void testVolumeNegatifInterdit() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, 0, -1));
		assertEquals(0, untel.heuresPrevues());
	}

	@Test
	public void testSousService() {
		assertTrue(untel.enSousService(), "Un nouvel enseignant est en sous-service");
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService(), "191h < 192h : sous-service");
		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService(), "192h : plus en sous-service");
	}

	@Test
	public void testResteAPlanifierSansIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TD),
			"Rien à planifier dans une UE non prévue");
	}

	@Test
	public void testAjouteIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		assertEquals(15, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM),
			"Les TD ne doivent pas être décomptés des CM");
		assertEquals(2, untel.getInterventionsPlanifiees().size());
	}

	@Test
	public void testInterventionsAutresUENonComptees() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		untel.ajouteEnseignement(java, 0, 10, 0);
		untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 4));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(6, untel.resteAPlanifier(java, TypeIntervention.TD));
	}

	@Test
	public void testPlanifierToutLeServiceEstPermis() {
		untel.ajouteEnseignement(uml, 0, 0, 4);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TP, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TP));
	}

	@Test
	public void testDepassementServicePrevu() {
		untel.ajouteEnseignement(uml, 2, 0, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2));
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 1)),
			"On ne peut pas dépasser le service prévu");
		assertEquals(1, untel.getInterventionsPlanifiees().size(),
			"L'intervention refusée ne doit pas être ajoutée");
	}

	@Test
	public void testInterventionDansUENonPrevue() {
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 1)));
	}

	@Test
	public void testInterventionTypeNonPrevu() {
		untel.ajouteEnseignement(uml, 0, 10, 0); // pas de TP prévu
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TP, 1)));
	}

	@Test
	public void testInterventionAutreEnseignant() {
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = new Intervention(salle, uml, autre, TypeIntervention.TD, new Date(), 2, 10);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(i));
	}

	@Test
	public void testInterventionAnnuleeNonComptee() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		Intervention i = intervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(i);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
		i.setAnnulee(true);
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD),
			"Une intervention annulée libère les heures");
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4));
	}

	@Test
	public void testListeInterventionsNonModifiable() {
		assertThrows(UnsupportedOperationException.class,
			() -> untel.getInterventionsPlanifiees().add(intervention(uml, TypeIntervention.TD, 1)));
	}

	@Test
	public void testAccesseurs() {
		Date d = new Date();
		Intervention i = new Intervention(salle, uml, untel, TypeIntervention.CM, d, 2, 14);
		assertSame(salle, i.getLieu());
		assertSame(uml, i.getMatiere());
		assertSame(untel, i.getIntervenant());
		assertEquals(TypeIntervention.CM, i.getType());
		assertSame(d, i.getDebut());
		assertEquals(2, i.getDuree());
		assertEquals(14, i.getHeureDebut());
		assertFalse(i.isAnnulee(), "Une intervention n'est pas annulée par défaut");
		assertEquals("B201", salle.getIntitule());
		assertEquals(30, salle.getCapacite());
		assertEquals("untel", untel.getNom());
		assertEquals("untel@gmail.com", untel.getEmail());

		ServicePrevu s = new ServicePrevu(untel, uml, 1, 2, 3);
		assertSame(untel, s.getEnseignant());
		assertSame(uml, s.getUe());
		assertEquals(1, s.getVolumeCM());
		assertEquals(2, s.getVolumeTD());
		assertEquals(3, s.getVolumeTP());
	}
}
