# Java library for text hyphenation, using system dictionaries on Windows, Linux and MacOS

## Liang's Hyphenation Algorithm Explained

Liang's hyphenation algorithm is a classic method for determining where words can be broken at the end of lines. Developed by Franklin Mark Liang for his PhD thesis at Stanford University (1983), this algorithm is widely used in TeX, OpenOffice, LibreOffice, and other typesetting systems.

## How the Algorithm Works

The algorithm uses a dictionary of patterns to determine where hyphens can be inserted. These patterns contain:

1. **Letter sequences** that may appear in words
2. **Numeric values** indicating hyphenation priorities between letters
3. **Dots (.)** representing word boundaries

### Key Components:

1. **Patterns**: Strings like ".ach4", "ad4der", "a3b" that match parts of words
2. **Numbers**: Between letters indicate potential hyphenation points and their priorities
3. **Minimum lengths**: Left and right margins where hyphenation is never allowed (typically 2 letters each side)

## The Process

1. **Preprocessing**: Load patterns from dictionary file
2. **Matching**: For a given word, find all matching patterns at all possible positions
3. **Scoring**: Combine all matching patterns' numeric values (taking the maximum at each position)
4. **Decision**: Hyphenate at odd-numbered scores (1, 3, 5...) that aren't too close to word edges

## Example Patterns

Here are some simplified English patterns:
```
.anti1
.bad3
1ba
2bar
```

## Walkthrough Example

**Word to hyphenate**: "battle"

**Step 1**: Find all matching patterns at all positions

- Start of word (position 0):
  - ".ba" (from ".bad3" - the dot matches word start)
  - "ba" (from "1ba")
  
- Position 1:
  - "at" (no matches)
  
- Position 2:
  - "tt" (no matches)
  
- Position 3:
  - "tl" (no matches)
  
- Position 4:
  - "le" (no matches)

**Step 2**: Apply numbers from matching patterns

From ".bad3" (applied at start):
```
b a t t l e
 3
```

From "1ba" (applied at start):
```
b a t t l e
1
```

We take the maximum at each position:
```
b a t t l e
1 3
```

**Step 3**: Determine hyphenation points

Odd numbers indicate potential breaks. We have a '3' between 'b' and 'a', but:
- Left side would be just "b" (less than minimum left margin of 2)
- So we don't hyphenate here

Final result: "battle" (no hyphenation points)

## Another Example

**Word**: "antidote"

**Pattern matches**:
- ".anti1" at start
- "anti1" at position 1
- "ti1" at position 3
- "do3" at position 5

**Number application**:
```
a n t i d o t e
 1 1   1   3
```

**Hyphenation points**:
- Between 'n' and 't' (1 - but left part "an" is exactly minimum)
- Between 'i' and 'd' (1)
- Between 'o' and 't' (3)

After applying minimum margins (assuming leftMin=2, rightMin=2):
- "an-ti-dote"

## Pattern Format Details

1. **Letters**: Lowercase letters that must match exactly
2. **Numbers**: Between letters indicate hyphenation priorities
   - Even numbers: discourage hyphenation
   - Odd numbers: allow hyphenation
   - Higher numbers: stronger preference
3. **Dots (.)**: Represent word boundaries
   - Leading dot: pattern only matches at word start
   - Trailing dot: pattern only matches at word end

## Special Cases

1. **Multiple patterns matching same position**: Take the maximum number
2. **Conflicting patterns**: Higher numbers override lower ones
3. **Minimum margins**: Never hyphenate if the fragment would be too short

## Why This Algorithm Works Well

1. **Compact representation**: A few thousand patterns can cover most of a language
2. **Efficient matching**: Can be implemented with tries or hash tables
3. **Customizable**: Different languages can have their own pattern files
4. **Handles exceptions**: Special cases can be added as additional patterns

This algorithm provides good hyphenation for most words while being computationally efficient and relatively easy to implement - which explains its widespread adoption in typesetting systems.