---
type: minor
---

`Window.usePenResolution(2)` keeps pen drawings and stamps at two pixels per stage pixel (up to 4),
so games that paint much of their picture with pens stay sharp on big screens. Colour sensing still
looks at one point per stage pixel. `Window.getPenResolution()` tells the setting; pixel art keeps 1.
