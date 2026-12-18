---
type: minor
---

`Sprite.whenClicked(MouseCode)` and `Sprite.whenReleased(MouseCode)` tell the clicked sprite which button clicked it and which one was let go, so a sprite can react to the left button only or open a menu with the right one. When two buttons are held, each is released on its own. By default they call `whenClicked()` and `whenReleased()`, so existing programs behave as before.
