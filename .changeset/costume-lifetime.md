---
type: minor
---

`Sprite.addCostume(name, Pixels)` makes a costume from pixels, such as a `Snapshot` or a drawing, without writing a file. Loaded images are cached up to 24 million pixels and the least recently used go first, so a game that shows a new picture every round no longer keeps all of them; the GPU textures of images nothing uses any more are deleted. `Pixels.save` makes a later costume from the same path show the new picture.
