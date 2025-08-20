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

import java.io.IOException;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Plattform für Linux-abhängige Funktionen.
 * 
 * @author StefanKowski
 */
public class Linux extends Platform {

	/** Logger. */
	private static Logger logger = LoggerFactory.getLogger(Linux.class);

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
	public Linux() {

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

			supportedLocales = getHyphenationLocales(getHyphenationDictionaryBaseFolder());
		}

		@Override
		public Path getHyphenationDictionaryBaseFolder() throws IOException {

			Path[] paths = { Path.of("/usr/share/libreoffice/share/extensions"), Path.of("/usr/share/hyphen"),
					Path.of("/usr/share/hunspell"), Path.of("/usr/share/myspell") };

			for (Path baseFolder : paths) {

				if (baseFolder.toFile().exists()) {

					logger.info("Hyphenation base folder: {}", baseFolder.toString());

					return baseFolder;
				}
			}

			throw new IOException("No hyphenation base folder found");
		}
	}

	@Override
	public de.parksinformatik.hyphenation.platform.Platform.LibreOffice LibreOffice() {

		return libreOffice;
	}
}
