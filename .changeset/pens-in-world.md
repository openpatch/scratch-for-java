---
type: minor
---

`Stage.usePensInWorld(width, height)` lets pens and stamps draw into the world instead of onto the
screen. What they draw stays in place when the camera moves or zooms, and the area can be bigger
than the stage. That makes a trail, a painted floor or a drawn map possible in a world the camera
travels through. Colour sensing and `Pixels` see the drawing where the camera shows it. By default
pens still draw on the screen, as in Scratch.
