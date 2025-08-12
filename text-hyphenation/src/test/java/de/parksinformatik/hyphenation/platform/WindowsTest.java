package de.parksinformatik.hyphenation.platform;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import de.parksinformatik.hyphenation.LiangHyphenator;

/**
 * Testfälle für Klasse Windows.
 * 
 * @author StefanKowski
 */
@EnabledOnOs({ OS.WINDOWS })
public class WindowsTest {

	@Test
	public void baseFolder() {

		Platform platform = Platform.get();

		try {

			Path baseFolder = platform.LibreOffice().getHyphenationDictionaryBaseFolder();
			System.out.println(baseFolder);
			Assertions.assertTrue(baseFolder.toFile().exists());

			Locale result = platform.LibreOffice().findBestMatchingLocale("de");
			Assertions.assertNotNull(result);
			result = platform.LibreOffice().findBestMatchingLocale("de_CH");
			Assertions.assertNotNull(result);

			Path hyphenationFile = platform.LibreOffice().getHyphenationDictionaryFile(baseFolder, result);
			System.out.println(hyphenationFile.toString());

			LiangHyphenator hyphenator = new LiangHyphenator();
			hyphenator.loadDictionary(hyphenationFile);

		} catch (IOException e) {

			Assertions.fail(e.getMessage());
		}
	}
}
