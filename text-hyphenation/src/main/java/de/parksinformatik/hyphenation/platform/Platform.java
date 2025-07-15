package de.parksinformatik.hyphenation.platform;

import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.SystemUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Plattform: Kapselt betriebssystemabhängige Informationen in verschiedenen Kategorien.
 * 
 * @author StefanKowski
 */
public abstract class Platform {

	/** Logger. */
	private static Logger logger = LoggerFactory.getLogger(Platform.class);

	/** Aktive Plattform. */
	private static Platform thePlatform;

	static {

		if (SystemUtils.IS_OS_WINDOWS) {

			thePlatform = new Windows();

		} else {

			// Fehler: Plattform wird nicht unterstützt
			String msg = String.format("Platform is not supported: %s (%s)", SystemUtils.OS_NAME,
					SystemUtils.OS_VERSION);
			logger.error(msg);
			throw new ExceptionInInitializerError(msg);
		}
	}

	/**
	 * Hole die aktive Plattform.
	 * 
	 * @return Aktive Plattform
	 */
	public static Platform get() {

		return thePlatform;
	}

	/**
	 * Plattformbereich: LibreOffice.
	 */
	public static abstract class LibreOffice {

		/** Unterstützte Gebietsschemata für die Silbentrennung. */
		protected Set<String> supportedLocales = new TreeSet<>();

		/**
		 * Hole den Ordner mit Dateien für die Silbentrennung.
		 * 
		 * @return Ordner
		 * @throws IOException
		 *             Ordner nicht definiert oder nicht gefunden
		 */
		public abstract String getHyphDictionaryPath() throws IOException;
	}

	public abstract LibreOffice LibreOffice();
}
