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
package de.parksinformatik.hyphenation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Basic tests for hyphenation.
 * 
 * @author StefanKowski
 */
public class BasicTests {

	@Test
	public void sparpreisfinder() {

		LiangHyphenator hyphenator = new LiangHyphenator();

		hyphenator.addPattern("spar3p"); // Allows hyphenation after "spar"
		hyphenator.addPattern("3preis"); // Allows hyphenation before "preis"
		hyphenator.addPattern("eis3f"); // Allows hyphenation after "preis"
		hyphenator.addPattern("3find"); // Allows hyphenation before "find"
		hyphenator.addPattern("in3d"); // Allows hyphenation after "fin"

		Assertions.assertEquals("Spar-preis-fin-der", hyphenator.hyphenate("Sparpreisfinder", false));
	}

	@Test
	public void basicPatterns() {

		String[] patterns = { ".ach4", ".ad4der", ".al3t", ".am5at", ".an5c", ".ang4", ".ani5m", ".ant4", ".an3te",
				".an3ti", ".ar5s", ".ar4tie", ".ar4ty", ".as3c", ".as1p", ".as1s", ".aw4", "1ba", "1be", "1bi", "1bo",
				"1bu", "1by", "2b1d", "b2l", "b2r", "2b1s", "2b1t", "2b1v", "1ca", "1ce", "1ch", "1ci", "1cl", "1co",
				"1cr", "1cu", "1cy", "2c1d", "2c1f", "2c1g", "2c1h", "2c1k", "2c1l", "2c1m", "2c1n", "2c1p", "2c1q",
				"2c1r", "2c1s", "2c1t", "2c1v", "2c1w", "2c1x", "2c1z", "1da", "1de", "1di", "1do", "1dr", "1du", "1dy",
				"2d1d", "2d1f", "2d1g", "2d1k", "2d1l", "2d1m", "2d1n", "2d1p", "2d1r", "2d1s", "2d1t", "2d1v", "2d1w",
				"2d1z", "1fa", "1fe", "1fi", "1fl", "1fo", "1fr", "1fu", "1fy", "2f1b", "2f1c", "2f1d", "2f1f", "2f1g",
				"2f1h", "2f1j", "2f1k", "2f1l", "2f1m", "2f1n", "2f1p", "2f1q", "2f1r", "2f1s", "2f1t", "2f1v", "2f1w",
				"2f1x", "2f1z", "1ga", "1ge", "1gh", "1gi", "1gl", "1go", "1gr", "1gu", "1gy", "2g1b", "2g1c", "2g1d",
				"2g1f", "2g1g", "2g1h", "2g1k", "2g1l", "2g1m", "2g1n", "2g1p", "2g1q", "2g1r", "2g1s", "2g1t", "2g1v",
				"2g1w", "2g1x", "2g1z", "1ha", "1he", "1hi", "1ho", "1hu", "1hy", "2h1b", "2h1c", "2h1d", "2h1f",
				"2h1g", "2h1h", "2h1j", "2h1k", "2h1l", "2h1m", "2h1n", "2h1p", "2h1q", "2h1r", "2h1s", "2h1t", "2h1v",
				"2h1w", "2h1x", "2h1z", "hy3p", "3phen", "a3tion", "2tion", "com3p", "3put", "put3er", "al3go",
				"go3rithm", "im3ple", "ple3men", "men3ta", "ta3tion", "li3bre", "bre2of", "of3fice", "libre3of",
				"of1fice", "dic3tio", "tio4n", "pat3tern", "ter4n", "3li", "li3b", "b3r", "re3o", "of3f", "f3fice" };

		LiangHyphenator hyphenator = new LiangHyphenator();

		for (String pattern : patterns) {
			hyphenator.addPattern(pattern);
		}

		Assertions.assertEquals("al-go-rithm", hyphenator.hyphenate("algorithm", false));
		Assertions.assertEquals("com-put-er", hyphenator.hyphenate("computer", true));
		Assertions.assertEquals("im-ple-men-ta-tion", hyphenator.hyphenate("implementation", false));
	}
}
