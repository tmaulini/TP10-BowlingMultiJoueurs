package bowling;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PartieMultiJoueurs implements IPartieMultiJoueurs {
	
	private final Map<String, PartieMonoJoueur> parties = new LinkedHashMap<>();

	private List<String> noms = new ArrayList<>();
	private int joueurCourant;
	private boolean partieFinie = true;

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur");
		}

		parties.clear();
		for (String nom : nomsDesJoueurs) {
			parties.put(nom, new PartieMonoJoueur());
		}

		noms = new ArrayList<>(parties.keySet());
		joueurCourant = 0;
		partieFinie = false;
		return message();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (partieFinie) {
			throw new IllegalStateException("Partie terminée");
		}

		PartieMonoJoueur partie = partieDuJoueurCourant();
		boolean encoreUneBoule = partie.enregistreLancer(nombreDeQuillesAbattues);

		if (!encoreUneBoule) {
			joueurCourant++;
			if (joueurCourant == noms.size()) {
				joueurCourant = 0;
			}
			if (partieDuJoueurCourant().estTerminee()) {
				partieFinie = true;
			}
		}

		return message();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		PartieMonoJoueur partie = parties.get(nomDuJoueur);
		if (partie == null) {
			throw new IllegalArgumentException("Joueur inconnu");
		}
		return partie.score();
	}

	private PartieMonoJoueur partieDuJoueurCourant() {
		return parties.get(noms.get(joueurCourant));
	}

	private String message() {
		if (partieFinie) {
			return "Partie terminée";
		}
		PartieMonoJoueur partie = partieDuJoueurCourant();
		return "Prochain tir : joueur " + noms.get(joueurCourant)
			+ ", tour n° " + partie.numeroTourCourant()
			+ ", boule n° " + partie.numeroProchainLancer();
	}
}
