package de.parksinformatik.hyphenation.platform;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Testfälle für Klasse {@link Platform}.
 * 
 * @author StefanKowski
 */
public class PlatformTest {

	@Test
	public void getHyphenationLocales() {

		List<Locale> supportedLocales = Platform.LibreOffice.getHyphenationLocales(Path.of("src/test/resources"));
		Assertions.assertEquals(3, supportedLocales.size());
		Assertions.assertTrue(supportedLocales.contains(Locale.FRANCE));
		Assertions.assertTrue(supportedLocales.contains(Locale.of("fr", "FR")));
		Assertions.assertTrue(supportedLocales.contains(Locale.of("en", "US")));
		Assertions.assertTrue(supportedLocales.contains(Locale.of("de", "DE")));
		Assertions.assertFalse(supportedLocales.contains(Locale.of("de", "CH")));
	}
}
