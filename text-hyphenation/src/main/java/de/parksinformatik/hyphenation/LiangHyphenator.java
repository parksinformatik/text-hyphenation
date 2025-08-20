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

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementation of Liang's hyphenation algorithm for Java Compatible with TeX and LibreOffice .dic files.
 */
public class LiangHyphenator {

	/** Logger. */
	private static Logger logger = LoggerFactory.getLogger(LiangHyphenator.class);

	private Map<String, int[]> patterns;
	private Map<String, String> exceptions;
	private int leftHyphenMin = 2;
	private int rightHyphenMin = 2;

	public LiangHyphenator() {
		this.patterns = new HashMap<>();
		this.exceptions = new HashMap<>();
	}

	/**
	 * Load hyphenation patterns from a .dic file Supports both TeX format (with \patterns{} sections) and LibreOffice
	 * format (direct patterns).
	 * 
	 * @param dicFile
	 *            Path to the .dic file
	 * @throws IOException
	 *             if file cannot be read
	 */
	public void loadDictionary(Path dicFile) throws IOException {

		// First pass: determine format
		boolean isTexFormat = false;
		try (BufferedReader reader = new BufferedReader(new FileReader(dicFile.toFile()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.contains("\\patterns{") || line.contains("\\hyphenation{")) {
					isTexFormat = true;
					break;
				}
			}
		}

		logger.info("Detected format: {}", isTexFormat ? "TeX" : "LibreOffice");

		// Second pass: process the file
		try (BufferedReader reader = new BufferedReader(new FileReader(dicFile.toFile()))) {
			String line;
			boolean inPatterns = false;
			boolean inExceptions = false;

			while ((line = reader.readLine()) != null) {
				line = line.trim();

				// Skip empty lines and comments
				if (line.isEmpty() || line.startsWith("%") || line.startsWith("#")) {
					continue;
				}

				if (isTexFormat) {
					// Handle TeX format
					if (line.equals("\\patterns{")) {
						inPatterns = true;
						continue;
					} else if (line.equals("\\hyphenation{")) {
						inExceptions = true;
						continue;
					} else if (line.equals("}")) {
						inPatterns = false;
						inExceptions = false;
						continue;
					}

					if (inPatterns) {
						processPattern(line);
					} else if (inExceptions) {
						processException(line);
					}
				} else {
					// Handle LibreOffice format
					// LibreOffice format can have:
					// - Direct patterns (containing digits)
					// - Exception words (containing hyphens but no digits)
					// - Encoding declarations (UTF-8, ISO8859-1, etc.)

					// Skip encoding declarations and other metadata
					if (line.toUpperCase().contains("UTF-8") || line.toUpperCase().contains("ISO")
							|| line.toUpperCase().contains("LEFTHYPHENMIN")
							|| line.toUpperCase().contains("RIGHTHYPHENMIN")) {

						// Extract hyphen minimums if present
						if (line.toUpperCase().contains("LEFTHYPHENMIN")) {
							String separator = " ";
							if (line.contains("=")) {
								separator = "=";
							}
							try {
								String[] parts = line.split(separator);
								if (parts.length > 1) {
									leftHyphenMin = Integer.parseInt(parts[1].trim());
								}
							} catch (NumberFormatException e) {
								// Ignore parsing errors
							}
						}
						if (line.toUpperCase().contains("RIGHTHYPHENMIN")) {
							String separator = " ";
							if (line.contains("=")) {
								separator = "=";
							}
							try {
								String[] parts = line.split(separator);
								if (parts.length > 1) {
									rightHyphenMin = Integer.parseInt(parts[1].trim());
								}
							} catch (NumberFormatException e) {
								// Ignore parsing errors
							}
						}
						continue;
					}

					// Check if line contains patterns (has digits) or exceptions (has hyphens)
					if (line.matches(".*\\d.*")) {
						// Contains digits, treat as pattern
						processPattern(line);
					} else if (line.contains("-")) {
						// Contains hyphens, treat as exception
						processException(line);
					}
					// Skip other lines that don't match either pattern
				}
			}
		}
	}

	/**
	 * Process a single pattern line
	 */
	private void processPattern(String line) {
		// Remove trailing spaces and pattern terminators
		line = line.replaceAll("\\s+", " ").trim();

		// Split multiple patterns on the same line
		String[] patterns = line.split("\\s+");

		for (String pattern : patterns) {
			if (pattern.isEmpty()) {
				continue;
			}

			// Clean up the pattern
			pattern = pattern.replaceAll("[{}]", "");

			if (!pattern.isEmpty()) {
				addPattern(pattern);
			}
		}
	}

	/**
	 * Process a single exception line
	 */
	private void processException(String line) {
		// Remove trailing spaces and braces
		line = line.replaceAll("[{}]", "").trim();

		// Split multiple exceptions on the same line
		String[] exceptions = line.split("\\s+");

		for (String exception : exceptions) {
			if (!exception.isEmpty()) {
				addException(exception);
			}
		}
	}

	void addException(String exception) {
		String key = exception.replace("-", "").toLowerCase();
		String value = exception.toLowerCase();
		exceptions.put(key, value);
	}

	/**
	 * Add a pattern to the pattern map
	 */
	void addPattern(String pattern) {

		StringBuilder chars = new StringBuilder();
		List<Integer> nums = new ArrayList<>();

		if (pattern.matches("(^.?\\w[13579]|[13579]\\w\\.?$)")) { // ".*[13579][a-z][13579].*")) {
			logger.warn("Pattern {} may create single-letter fragments", pattern);
		}

		// Parse the pattern, extracting characters and numbers
		for (int i = 0; i < pattern.length(); i++) {
			char c = pattern.charAt(i);
			if (Character.isDigit(c)) {
				nums.add(Character.getNumericValue(c));
			} else {
				chars.append(c);
				if (i == 0 || !Character.isDigit(pattern.charAt(i - 1))) {
					nums.add(0);
				}
			}
		}

		// Ensure we have the right number of weights
		while (nums.size() < chars.length() + 1) {
			nums.add(0);
		}

		// Convert to array
		int[] weights = new int[nums.size()];
		for (int i = 0; i < nums.size(); i++) {
			weights[i] = nums.get(i);
		}

		String key = chars.toString().toLowerCase();

		// If pattern already exists, keep the maximum weights
		if (patterns.containsKey(key)) {
			int[] existing = patterns.get(key);
			for (int i = 0; i < Math.min(existing.length, weights.length); i++) {
				weights[i] = Math.max(existing[i], weights[i]);
			}
		}

		patterns.put(key, weights);
	}

	/**
	 * Hyphenate a word using Liang's algorithm
	 * 
	 * @param word
	 *            The word to hyphenate
	 * @return The word with hyphenation points marked with hyphens
	 */
	public String hyphenate(String word) {
		return hyphenate(word, false);
	}

	/**
	 * Hyphenate a word using Liang's algorithm with optional debugging
	 * 
	 * @param word
	 *            The word to hyphenate
	 * @param debug
	 *            If true, print debugging information
	 * @return The word with hyphenation points marked with hyphens
	 */
	public String hyphenate(String word, boolean debug) {

		if (word == null || word.length() < leftHyphenMin + rightHyphenMin) {
			return word;
		}

		String originalWord = word;
		word = word.toLowerCase();

		// Check exceptions first
		String exceptionKey = word.replace("-", "");
		if (exceptions.containsKey(exceptionKey)) {
			String matchingException = exceptions.get(exceptionKey);
			return applyCasing(matchingException, originalWord);
		}

		// Apply the algorithm
		String paddedWord = "." + word + ".";
		int[] weights = new int[paddedWord.length() + 1];

		if (debug) {
			System.out.println("Processing word: " + word);
			System.out.println("Padded word: " + paddedWord);
			System.out.println("Loaded patterns: " + patterns.size());
		}

		List<String> appliedPatterns = new ArrayList<>();

		// Apply all matching patterns
		for (Map.Entry<String, int[]> entry : patterns.entrySet()) {
			String pattern = entry.getKey();
			int[] patternWeights = entry.getValue();

			// Find all occurrences of this pattern
			int pos = 0;
			while ((pos = paddedWord.indexOf(pattern, pos)) != -1) {
				appliedPatterns.add(pattern + " at position " + pos);

				// Apply the pattern weights
				for (int i = 0; i < patternWeights.length && pos + i < weights.length; i++) {
					int oldWeight = weights[pos + i];
					weights[pos + i] = Math.max(weights[pos + i], patternWeights[i]);
					if (debug && patternWeights[i] > 0) {
						System.out.println("Pattern '" + pattern + "' at pos " + pos + " sets weight[" + (pos + i)
								+ "] from " + oldWeight + " to " + weights[pos + i]);
					}
				}
				pos++;
			}
		}

		if (debug) {
			System.out.println("Applied patterns: " + appliedPatterns.size());
			System.out.print("Final weights: ");
			for (int i = 0; i < weights.length; i++) {
				System.out.print(weights[i] + " ");
			}
			System.out.println();
			System.out.print("Positions:     ");
			for (int i = 0; i < paddedWord.length(); i++) {
				System.out.print(paddedWord.charAt(i) + " ");
			}
			System.out.println();
		}

		// Build the result
		StringBuilder result = new StringBuilder();
		int lastHyphenPos = -1;

		for (int i = 1; i < word.length(); i++) {
			result.append(originalWord.charAt(i - 1));

			int weightIndex = i + 1;
			if (weightIndex < weights.length && weights[weightIndex] % 2 == 1) {
				// Check both left and right margins
				boolean leftValid = (i - lastHyphenPos - 1) >= leftHyphenMin;
				boolean rightValid = (word.length() - i) >= rightHyphenMin;

				if (leftValid && rightValid) {
					result.append('-');
					lastHyphenPos = i - 1;
					if (debug) {
						System.out.println("Valid hyphen at position " + i + " (left=" + (i) + ", right="
								+ (word.length() - i) + ")");
					}
				} else if (debug) {
					System.out.println("Rejected hyphen at position " + i + " (left=" + (i) + ", right="
							+ (word.length() - i) + ")");
				}
			}
		}
		result.append(originalWord.charAt(word.length() - 1));

		return result.toString();
	}

	/**
	 * Apply the casing from the original word to the hyphenated result
	 */
	private String applyCasing(String hyphenated, String original) {
		StringBuilder result = new StringBuilder();
		int origIndex = 0;

		for (int i = 0; i < hyphenated.length(); i++) {
			char c = hyphenated.charAt(i);
			if (c == '-') {
				result.append('-');
			} else if (origIndex < original.length()) {
				char originalChar = original.charAt(origIndex);
				if (Character.isUpperCase(originalChar)) {
					result.append(Character.toUpperCase(c));
				} else {
					result.append(Character.toLowerCase(c));
				}
				origIndex++;
			} else {
				result.append(c);
			}
		}

		return result.toString();
	}

	/**
	 * Set the minimum number of characters before the first hyphen
	 */
	public void setLeftHyphenMin(int leftHyphenMin) {
		this.leftHyphenMin = leftHyphenMin;
	}

	/**
	 * Set the minimum number of characters after the last hyphen
	 */
	public void setRightHyphenMin(int rightHyphenMin) {
		this.rightHyphenMin = rightHyphenMin;
	}

	/**
	 * Get hyphenation points as an array of positions
	 * 
	 * @param word
	 *            The word to analyze
	 * @return Array of positions where hyphenation is allowed
	 */
	public int[] getHyphenationPoints(String word) {
		String hyphenated = hyphenate(word);
		List<Integer> points = new ArrayList<>();

		int originalPos = 0;
		for (int i = 0; i < hyphenated.length(); i++) {
			if (hyphenated.charAt(i) == '-') {
				points.add(originalPos);
			} else {
				originalPos++;
			}
		}

		return points.stream().mapToInt(i -> i).toArray();
	}

	/**
	 * Analyze why a word is not being hyphenated (for debugging)
	 * 
	 * @param word
	 *            The word to analyze
	 */
	public void analyzeWord(String word) {
		System.out.println("\n=== ANALYZING WORD: " + word + " ===");

		if (word == null || word.length() < 4) {
			System.out.println("Word is too short for hyphenation (minimum 4 characters)");
			return;
		}

		String lowerWord = word.toLowerCase();
		String paddedWord = "." + lowerWord + ".";

		System.out.println("Padded word: " + paddedWord);
		System.out.println("Total loaded patterns: " + patterns.size());
		System.out.println("Total loaded exceptions: " + exceptions.size());
		System.out.println("Left hyphen min: " + leftHyphenMin + ", Right hyphen min: " + rightHyphenMin);

		// Check exceptions first
		if (exceptions.get(lowerWord.replace("-", "")) != null) {
			System.out.println("FOUND IN EXCEPTIONS!");
			return;
		}

		// Check which patterns match
		List<String> matchingPatterns = new ArrayList<>();
		for (String pattern : patterns.keySet()) {
			if (paddedWord.contains(pattern)) {
				matchingPatterns.add(pattern);
				System.out.println("MATCH: Pattern '" + pattern + "' found in word at position "
						+ paddedWord.indexOf(pattern) + " -> " + Arrays.toString(patterns.get(pattern)));
			}
		}

		if (matchingPatterns.isEmpty()) {
			System.out.println("NO MATCHING PATTERNS FOUND!");
			System.out.println("The word cannot be hyphenated because no loaded patterns match any part of it.");
			System.out.println("You may need to:");
			System.out.println("1. Verify the .dic file loaded correctly (check getStatistics())");
			System.out.println("2. Add specific patterns for compound words like 'bratwurst'");
			System.out.println("3. Check if the word should be in the exceptions list");

			// Show some example patterns that might be needed
			System.out.println("\nSuggested patterns for '" + word + "':");
			if (word.toLowerCase().equals("bratwurst")) {
				System.out.println("- 'brat3w' (to hyphenate between 'brat' and 'wurst')");
				System.out.println("- 'at3wu' (alternative hyphenation point)");
				System.out.println("- '3tw' (to allow hyphenation before 'tw')");
			}

			// Show what substrings exist in the word
			System.out.println("\nSubstrings in padded word '" + paddedWord + "':");
			for (int i = 0; i < paddedWord.length(); i++) {
				for (int j = i + 1; j <= paddedWord.length() && j <= i + 6; j++) {
					String substr = paddedWord.substring(i, j);
					if (substr.length() >= 2) {
						System.out.print("'" + substr + "' ");
					}
				}
			}
			System.out.println();
		} else {
			System.out.println("Found " + matchingPatterns.size() + " matching patterns");
			System.out.println("Now running full hyphenation algorithm...");
			hyphenate(word, true);
		}
	}

	/**
	 * Get statistics about loaded patterns
	 */
	public void getStatistics() {
		System.out.println("\n=== HYPHENATION STATISTICS ===");
		System.out.println("Total patterns loaded: " + patterns.size());
		System.out.println("Total exceptions loaded: " + exceptions.size());
		System.out.println("Left hyphen minimum: " + leftHyphenMin);
		System.out.println("Right hyphen minimum: " + rightHyphenMin);

		if (patterns.size() > 0) {
			System.out.println("\nSample patterns:");
			int count = 0;
			for (Map.Entry<String, int[]> entry : patterns.entrySet()) {
				if (count < 10) {
					System.out.println("- " + entry.getKey() + " -> " + Arrays.toString(entry.getValue()));
					count++;
				}
			}
			if (patterns.size() > 10) {
				System.out.println("... and " + (patterns.size() - 10) + " more patterns");
			}
		}
	}
}