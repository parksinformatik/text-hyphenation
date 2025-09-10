package de.parksinformatik.hyphenation.minimal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Minimal {
	private final Map<String, int[]> patterns = new HashMap<>();
	private final int leftMin;
	private final int rightMin;

	public Minimal() {
		this(2, 2); // Mindestlänge links/rechts
	}

	public Minimal(int leftMin, int rightMin) {
		this.leftMin = leftMin;
		this.rightMin = rightMin;

		// Mini-Pattern-Set für das Demo-Wort "constitution":
		// - con1sti -> erlaubt Trennung zwischen n|s (Position 3)
		// - sti1t -> erlaubt Trennung zwischen i|t (Position 6)
		// - tu1t -> erlaubt Trennung zwischen u|t (Position 8)

		// addPattern("con1sti");
		// addPattern("sti1t");
		// addPattern("tu1t");

		// addPattern("con3s2ti1tu1t"); // kann "constituent" nicht trennen

		addPattern("n3s2ti1tu1t"); // kann "nonstitution" trennen

		// addPattern("c4on");
		// addPattern("1co");
		// addPattern("n1s");
		// addPattern("2s1t");
		// addPattern("s1ti");
		// addPattern("t1u");
		// addPattern("u1t");
		// addPattern("1tu");
		// addPattern("t2i4o");
		// addPattern("i1o");
		// addPattern("3on");
	}

	/** Fügt ein TeX-ähnliches Pattern wie "con1sti" hinzu. */
	public final void addPattern(String pattern) {
		String letters = pattern.replaceAll("[0-9]", "");
		int[] values = new int[letters.length() + 1];

		int idxBetween = 0; // Position zwischen Buchstaben (0..letters.length)
		for (int i = 0; i < pattern.length(); i++) {
			char c = pattern.charAt(i);
			if (Character.isDigit(c)) {
				values[idxBetween] = Math.max(values[idxBetween], Character.getNumericValue(c));
			} else {
				idxBetween++;
			}
		}
		patterns.put(letters.toLowerCase(Locale.ROOT), values);
	}

	/** Liefert eine per Pattern errechnete Werte-Tabelle (zwischen den Buchstaben) */
	private int[] scoreWord(String wordLower) {
		int[] scores = new int[wordLower.length() + 1];

		for (Map.Entry<String, int[]> e : patterns.entrySet()) {
			String pat = e.getKey();
			int[] vals = e.getValue();

			int start = wordLower.indexOf(pat, 0);
			while (start != -1) {
				// mappe alle positionsrelevanten Werte
				for (int i = 0; i < vals.length; i++) {
					int pos = start + i; // zwischen-Buchstaben-Index
					if (pos >= 0 && pos < scores.length) {
						scores[pos] = Math.max(scores[pos], vals[i]);
					}
				}
				start = wordLower.indexOf(pat, start + 1);
			}
		}
		return scores;
	}

	/** Gibt die Break-Positionen (zwischen den Buchstaben, 1..len-1) zurück. */
	public List<Integer> hyphenPositions(String word) {
		String wLower = word.toLowerCase(Locale.ROOT);
		int[] scores = scoreWord(wLower);
		List<Integer> breaks = new ArrayList<>();

		for (int i = 0; i < word.length() - 1; i++) {
			int between = i + 1; // Trennung zwischen i und i+1
			if (between >= leftMin && (word.length() - between) >= rightMin && (scores[between] % 2 == 1)) {
				breaks.add(between);
			}
		}
		return breaks;
	}

	/** Fügt Trennstriche an den berechneten Positionen ein. */
	public String hyphenate(String word, String hyphenSymbol) {
		List<Integer> br = hyphenPositions(word);
		StringBuilder out = new StringBuilder(word.length() + br.size());
		int prev = 0;
		for (int b : br) {
			out.append(word, prev, b).append(hyphenSymbol);
			prev = b;
		}
		out.append(word.substring(prev));
		return out.toString();
	}

	// Demo
	public static void main(String[] args) {
		Minimal h = new Minimal();
		String w = "constitution";
		System.out.println("Word:        " + w);
		System.out.println("Hyphenation: " + h.hyphenate(w, "-"));

		w = "nonstitution";
		System.out.println("Word:        " + w);
		System.out.println("Hyphenation: " + h.hyphenate(w, "-"));

		w = "constituent";
		System.out.println("Word:        " + w);
		System.out.println("Hyphenation: " + h.hyphenate(w, "-"));
	}
}
