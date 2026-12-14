package com.sportpulse.service;

import java.util.List;
import java.util.Locale;

/** Maps API-Football positions ("Goalkeeper", "Defender", ... or lineup codes G/D/M/F) to Romanian groups. */
public final class FootballPositions {

	public record Group(String key, String label, String singular) {
	}

	public static final Group GOALKEEPERS = new Group("goalkeepers", "Portari", "Portar");
	public static final Group DEFENDERS = new Group("defenders", "Fundași", "Fundaș");
	public static final Group MIDFIELDERS = new Group("midfielders", "Mijlocași", "Mijlocaș");
	public static final Group ATTACKERS = new Group("attackers", "Atacanți", "Atacant");
	public static final Group OTHERS = new Group("others", "Alții", null);
	public static final List<Group> ORDER = List.of(GOALKEEPERS, DEFENDERS, MIDFIELDERS, ATTACKERS, OTHERS);

	private FootballPositions() {
	}

	public static Group classify(String position) {
		if (position == null) return OTHERS;
		return switch (position.trim().toLowerCase(Locale.ROOT)) {
			case "goalkeeper", "g", "gk" -> GOALKEEPERS;
			case "defender", "d" -> DEFENDERS;
			case "midfielder", "m" -> MIDFIELDERS;
			case "attacker", "forward", "f" -> ATTACKERS;
			default -> OTHERS;
		};
	}

	/** A singular Romanian label, or null when the position is unknown. */
	public static String label(String position) {
		return classify(position).singular();
	}
}
