---
type: minor
---

Mouse releases come to the game, for drag and drop: `whenMouseReleased(MouseCode button)` on
stages and sprites is called for every release, with `getMouseX()` and `getMouseY()` where it
happened, and `whenReleased()` on the sprite that was clicked, even if the pointer has left it.
`setDraggable(true)` lets the player drag a sprite, as Scratch's "set drag mode", and
`whenDropped()` is called where it is let go. In the browser, a release now has its own position.
