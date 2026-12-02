---
type: minor
---

Menus and pause menus.

`Stage.pauseWith(menu)` pauses the stage on screen under a menu stage: only the menu runs and
hears input, drawn over the paused stage, which stands still and shows through darkened (a
backdrop of the menu's covers it). `menu.close()` lets the paused stage run on where it stopped,
`menu.getPausedStage()` names it, and switching to another stage ends both.

The new extension `scratch-ui` (in the `-all` jar and the online IDE) has widgets for menus:
`Button` (`whenPressed()`), `Toggle` (`whenChanged(boolean)`), `Slider` (`whenChanged(double)`,
in steps) and `Choice` (`whenChanged(String)`). They are sprites on the UI layer that players use
with the mouse, the keyboard or a controller: the arrow keys, WASD, the D-pad or the left stick
move the focus to the nearest widget in that direction (wrapping around, repeating while held),
Enter, Space or A press, and left and right change a slider or choice. Navigation uses the menu
actions `ui_*` of `scratch-actions`, so players can rebind it. `focus()` chooses where the focus
starts; `setLabel`, `setEnabled` and the colour setters change a widget.

In the online IDE, `Drawing.polygon` now draws a colour's alpha, as on the desktop.
