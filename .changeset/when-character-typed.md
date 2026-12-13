---
type: minor
---

`whenCharacterTyped(String character)` on stages and sprites is called for every character typed,
as the keyboard layout makes it ("a", "A", "ö", "€"). It makes a field to type a name into
possible, drawn in the game's own style; Backspace and Enter still come to `whenKeyPressed`. While
a question from `ask` is open, typing goes to its answer as before.
