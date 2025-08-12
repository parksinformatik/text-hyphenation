package de.parksinformatik.hyphenation.platform;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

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

	private static final LibreOffice libreOffice;

	static {

		libreOffice = new LibreOffice();
		try {

			// LibreOffice-Support initialisieren
			libreOffice.init();

		} catch (IOException e) {

			String msg = String.format("Cannot initialize LibreOffice support: %s", e.getMessage());
			logger.error(msg);
		}
	}

	/**
	 * Standardkonstruktor.
	 */
	public Windows() {

		// nichts zu tun
	}

	/**
	 * Plattformbereich: LibreOffice.
	 */
	public static class LibreOffice extends Platform.LibreOffice {

		/**
		 * Initialisiere die LibreOffice-Unterstützung.
		 * 
		 * @throws IOException
		 *             Fehler bei der Initialisierung
		 */
		public void init() throws IOException {

			getHyphenationLocales(getHyphenationDictionaryBaseFolder());
		}

		@Override
		public Path getHyphenationDictionaryBaseFolder() throws IOException {

			Path baseFolder = Paths.get(System.getenv("ProgramFiles"), "LibreOffice", "share", "extensions");
			if (!baseFolder.toFile().exists()) {

				throw new IOException("Base folder " + baseFolder.toString() + " does not exist");
			}

			logger.info("Hyphenation base folder: {}", baseFolder.toString());

			return baseFolder;
		}
	}

	@Override
	public de.parksinformatik.hyphenation.platform.Platform.LibreOffice LibreOffice() {

		return libreOffice;
	}
}
