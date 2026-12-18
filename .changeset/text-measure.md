---
type: minor
---

`Text.measure()` and `Text.measure(String)` return a `TextMetrics`: the lines as they wrap, the size of the words and of the box or bubble around them, the line height and the first baseline. It measures exactly what the stage draws (font, fallback glyphs, wrapping, padding), also for words not shown yet, so a game can pick a label that fits instead of guessing from the number of characters.
