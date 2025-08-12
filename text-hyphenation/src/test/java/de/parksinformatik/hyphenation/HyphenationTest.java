package de.parksinformatik.hyphenation;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class HyphenationTest {

	@Test
	public void german() {

		try {

			LiangHyphenator hyphenator = new LiangHyphenator();
			hyphenator.loadDictionary(Path.of("src/test/resources/hyph_de_DE.dic"));

			// Check if the dictionary loaded correctly
			// hyphenator.getStatistics();

			// Analyze why "bratwurst" isn't hyphenating
			// hyphenator.analyzeWord("Sparpreisfinder");

			// Test the hyphenation
			// hyphenator.addException("br-atwu-rst");
			String result = hyphenator.hyphenate("Bratwurst", false); // true for debug output
			Assertions.assertEquals("Brat-wurst", result);

			result = hyphenator.hyphenate("Donnerwetter");
			Assertions.assertEquals("Don-ner-wet-ter", result);
			result = hyphenator.hyphenate("Rumpelwicht");
			Assertions.assertEquals("Rum-pel-wicht", result);
			hyphenator.addException("Spar-preis-fin-der");
			result = hyphenator.hyphenate("Sparpreisfinder");
			Assertions.assertEquals("Spar-preis-fin-der", result);
			result = hyphenator.hyphenate("Nabelschau");
			Assertions.assertEquals("Na-bel-schau", result);
			result = hyphenator.hyphenate("Spiegelfechter");
			Assertions.assertEquals("Spie-gel-fech-ter", result);
			result = hyphenator.hyphenate("Rumpelökonom");
			Assertions.assertEquals("Rum-pel-öko-nom", result);
			result = hyphenator.hyphenate("Leiche");
			Assertions.assertEquals("Lei-che", result);
			result = hyphenator.hyphenate("Stukkateur");
			Assertions.assertEquals("Stuk-ka-teur", result);
			result = hyphenator.hyphenate("Demohandbuch");
			Assertions.assertEquals("De-mo-hand-buch", result);
			result = hyphenator.hyphenate("Hauptsekretariat");
			Assertions.assertEquals("Haupt-se-kre-ta-ri-at", result);

		} catch (IOException e) {

			Assertions.fail(e.getMessage());
		}
	}

	@Test
	public void english() {

		try {

			LiangHyphenator hyphenator = new LiangHyphenator();
			hyphenator.loadDictionary(Path.of("src/test/resources/hyph_en_US.dic"));

			// Test the hyphenation
			String result = hyphenator.hyphenate("hyphenation", false); // true for debug output
			Assertions.assertEquals("hy-phen-ation", result);

			result = hyphenator.hyphenate("dictionary", false);
			Assertions.assertEquals("dic-tio-nary", result);

			result = hyphenator.hyphenate("LibreOffice", false);
			Assertions.assertEquals("Li-bre-Of-fice", result);

		} catch (IOException e) {

			Assertions.fail(e.getMessage());
		}
	}
}
