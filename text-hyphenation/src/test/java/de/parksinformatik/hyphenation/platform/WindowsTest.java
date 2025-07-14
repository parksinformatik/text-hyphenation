package de.parksinformatik.hyphenation.platform;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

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

			String baseFolder = platform.LibreOffice().getHyphDictionaryPath();
			System.out.println(baseFolder);
			Assertions.assertTrue(new File(baseFolder).exists());

		} catch (IOException e) {

			Assertions.fail(e.getMessage());
		}
	}
}
