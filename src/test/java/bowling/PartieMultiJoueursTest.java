package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartieMultiJoueursTest {
	private PartieMultiJoueurs partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	void scoresMinimalEtMaximalApresUnePartieComplete() {
		partie.demarreNouvellePartie(new String[]{"Novice", "Expert"});
		for (int tour = 0; tour < 10; tour++) {
			//novice: 2 rigoles
			partie.enregistreLancer(0);
			partie.enregistreLancer(0);
			//expert: strike
			partie.enregistreLancer(10);
		}
		//expert : 2 boules bonus
		partie.enregistreLancer(10);
		partie.enregistreLancer(10);

		assertEquals(0, partie.scorePour("Novice"), "Le novice n'a fait que des rigoles, score 0");
		assertEquals(300, partie.scorePour("Expert"), "L'expert n'a fait que des strikes, score 300");
	}

	@Test
	void refuseUnePartieSansParticipant() {
		String[] noms = {};
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(noms), "Une partie doit avoir au moins un joueur");
	}

	@Test
	void annonceLeTirInitialAuPremierInscrit() {
		String message = partie.demarreNouvellePartie(new String[]{"Camille", "Hugo"});
		assertEquals("Prochain tir : joueur Camille, tour n° 1, boule n° 1", message);
	}

	@Test
	void unStrikeTermineLeTourDuJoueurCourant() {
		partie.demarreNouvellePartie(new String[]{"Camille", "Hugo"});
		String message = lancerStrike();
		assertEquals("Prochain tir : joueur Hugo, tour n° 1, boule n° 1", message);
	}

	@Test
	void refuseToutLancerUneFoisLaPartieAchevee() {
		String[] noms = {"Camille", "Hugo"};
		partie.demarreNouvellePartie(noms);
		// Tout dans la rigole : joueurs * 10 tours * 2 boules par tour
		lancerPlusieurs(noms.length * 10 * 2, 0);

		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(0), "La partie est terminée, on ne peut plus lancer de boule");
	}

	@Test
	void signaleLaFinAuDernierLancerPossible() {
		String[] noms = {"Camille", "Hugo"};
		partie.demarreNouvellePartie(noms);
		// Tout dans la rigole : joueurs * 10 tours * 2 boules par tour
		String message = lancerPlusieurs(noms.length * 10 * 2, 0);
		assertEquals("Partie terminée", message);
	}

	@Test
	void refuseLeScoreDUnNomNonInscrit() {
		partie.demarreNouvellePartie(new String[]{"Camille", "Hugo"});
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Fantome"), "Le joueur Fantome n'existe pas");
	}

	// Méthodes utilitaires pour alléger l'écriture des tests
	private String lancerPlusieurs(int nombreDeLancers, int quilles) {
		String message = "";
		for (int i = 0; i < nombreDeLancers; i++) {
			message = partie.enregistreLancer(quilles);
		}
		return message;
	}

	private String lancerStrike() {
		return partie.enregistreLancer(10);
	}
}
