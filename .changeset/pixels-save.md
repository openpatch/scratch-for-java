---
type: minor
---

`Pixels.save(path)` writes the pixels as a PNG file, creating missing folders: together with
`Pixels.of(stage)` a game can keep what the stage shows, such as a drawing the player made. Desktop
only; in a web page it throws an `IOException`.
