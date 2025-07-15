package de.parksinformatik.hyphenation.platform;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Plattform für Windows-abhängige Funktionen.
 * 
 * @author StefanKowski
 */
public class Windows extends Platform {

	/** Logger. */
	private static Logger logger = LoggerFactory.getLogger(Windows.class);

	/**
	 * Standardkonstruktor.
	 */
	Windows() {

		// nichts zu tun
	}

	/**
	 * Plattformbereich: LibreOffice.
	 */
	public class LibreOffice extends Platform.LibreOffice {

		@Override
		public String getHyphDictionaryPath() throws IOException {

			Path baseFolder = Paths.get(System.getenv("ProgramFiles"), "LibreOffice", "share", "extensions");
			if (!baseFolder.toFile().exists()) {

				throw new IOException("Base folder " + baseFolder.toString() + " does not exist");
			}

			logger.info("Hyphenation base folder: {}", baseFolder.toString());

			String[] entries = baseFolder.toFile().list();
			for (String entry : entries) {

				if (entry.startsWith("dict-")) {

					// TODO ggf. in Basisklasse
					// hyph-Dateien ermitteln
					String[] hyphFiles = Paths.get(baseFolder.toString(), entry).toFile().list(new FilenameFilter() {
						@Override
						public boolean accept(File dir, String name) {
							return name.startsWith("hyph_");
						}
					});
					if (hyphFiles.length > 0) {
						System.out.println("  " + Arrays.toString(hyphFiles));

						supportedLocales.add(Locale.of(entry.substring(5)).toString());
					}
				}
			}

			return baseFolder.toString();
		}
	}

	@Override
	public de.parksinformatik.hyphenation.platform.Platform.LibreOffice LibreOffice() {

		return new LibreOffice();
	}
}
