---
type: minor
---

`Snapshot.of(stage)` takes a picture of an area of the world without the camera, at a size of your choice: `.area(x, y, width, height)`, `.size(w, h)`, `.layers(...)`, `.withoutSprites()`, `.withoutBackdrop()`, `.withoutCanvas(name)`, `.onlyCanvas(name)`, then `.take()` for its `Pixels`. Nothing on the stage changes for it, so a game can save the whole level or one canvas while the camera follows the player.
