/*
 * Copyright 2025 Parks Informatik GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *	 http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.parksinformatik.hyphenation.platform;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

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

		} else if (SystemUtils.IS_OS_MAC) {

			thePlatform = new MacOS();

		} else if (SystemUtils.IS_OS_LINUX) {

			thePlatform = new Linux();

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
		protected List<Locale> supportedLocales = new LinkedList<>();

		/**
		 * Hole die unterstützten Gebietsschemata.
		 * 
		 * @return Gebietsschemata (Liste kann leer sein)
		 */
		public List<Locale> getSupportedLocales() {
			return supportedLocales;
		}

		/**
		 * Hole den Ordner mit Dateien für die Silbentrennung.
		 * 
		 * @return Ordner
		 * @throws IOException
		 *             Ordner nicht definiert oder nicht gefunden
		 */
		public abstract Path getHyphenationDictionaryBaseFolder() throws IOException;

		/**
		 * Ermittle Gebietsschemata, für die Silbentrennungsdaten zur Verfügung stehen.
		 * 
		 * @param baseFolder
		 *            Ordner mit Dateien für die Silbentrennung
		 * @return Gebietsschemata (Liste kann leer sein)
		 */
		public static List<Locale> getHyphenationLocales(Path baseFolder) {

			List<Locale> result = new LinkedList<>();

			String[] entries = baseFolder.toFile().list();
			for (String entry : entries) {

				if (entry.startsWith("dict-")) {

					// hyph-Dateien ermitteln
					String[] hyphFiles = Path.of(baseFolder.toString(), entry).toFile().list(new FilenameFilter() {

						@Override
						public boolean accept(File dir, String name) {

							return name.startsWith("hyph_");
						}
					});
					if (hyphFiles.length > 0) {

						for (String file : hyphFiles) {

							String localeStr = localeFromFilename(file);
							result.add(Locale.forLanguageTag(localeStr.replace('_', '-')));
						}
					}
				} else if (entry.startsWith("hyph_")) { // Linux: Dateien können direkt in /usr/share/hyphen liegen

					String localeStr = localeFromFilename(entry);
					result.add(Locale.forLanguageTag(localeStr.replace('_', '-')));
				}
			}

			return result;
		}

		/**
		 * Hole Gebietsschema aus Dateiname.
		 * 
		 * @param file
		 *            Dateiname
		 * @return Gebietsschema
		 */
		private static String localeFromFilename(String file) {
			String localeStr = file.substring(5).contains("_") ? file.substring(5, 10) : file.substring(5, 7);
			return localeStr;
		}

		/**
		 * Finde das am besten passende Gebietsschema.
		 * 
		 * @param localeStr
		 *            Gebietsschema (z.B. "de_DE" oder "de")
		 * @return Gebietsschema oder null, wenn kein Passendes gefunden
		 */
		public Locale findBestMatchingLocale(String localeStr) {

			Locale targetLocale = Locale.forLanguageTag(localeStr.replace('_', '-'));

			Locale bestMatch = null;
			for (Locale locale : supportedLocales) {

				if (locale.equals(targetLocale)) {

					return locale; // Perfekte Übereinstimmung
				}
			}

			// Versuche, nach Sprache zu matchen
			for (Locale locale : supportedLocales) {

				if (locale.getLanguage().equals(targetLocale.getLanguage())) {

					bestMatch = locale;
					break;
				}
			}

			return bestMatch;
		}

		/**
		 * Hole die Silbentrennungsdatei für das angegebene Gebietsschema.
		 * 
		 * @param baseFolder
		 *            Ordner mit Dateien für die Silbentrennung
		 * @param locale
		 *            Gebietsschema
		 * @return Pfad der Silbentrennungsdatei
		 * @throws FileNotFoundException
		 *             Keine Silbentrennungsdatei gefunden
		 */
		public Path getHyphenationDictionaryFile(Path baseFolder, Locale locale) throws FileNotFoundException {

			Path langBaseFolder = Path.of(baseFolder.toString(), "dict-" + locale.getLanguage());

			Path hyphenationDictionaryFile = Path.of(langBaseFolder.toString(),
					"hyph_" + locale.getLanguage() + "_" + locale.getCountry() + ".dic");
			if (!hyphenationDictionaryFile.toFile().exists()) {

				throw new FileNotFoundException(
						"Hyphenation file " + hyphenationDictionaryFile.toString() + " does not exist");
			}

			return hyphenationDictionaryFile;
		}
	}

	/**
	 * Hole die LibreOffice-Unterstützung.
	 * 
	 * @return LibreOffice-Unterstützung
	 */
	public abstract LibreOffice LibreOffice();
}
