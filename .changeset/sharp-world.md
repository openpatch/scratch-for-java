---
type: minor
---

The world is now drawn at the screen's resolution. Sprites, shapes, the backdrop and pen drawings
used to be drawn at the stage's size and then stretched to the window, so on a big or high-density
screen they looked soft next to the sharp texts and UI. Now they are scaled once, from their own
pixels. Pixel art keeps its crisp stage pixels, and a stage with shaders keeps stage resolution,
because shaders are written for stage pixels. Captures (`Pixels.of`, previews, recordings) keep
the stage's size.
