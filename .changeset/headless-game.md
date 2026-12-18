---
type: minor
---

`HeadlessGame` runs a game without a window, for tests and bots: `runTicks`, `runSeconds`, `runUntil`, keys (`pressKey`, `releaseKey`, `typeText`), the mouse (`moveMouse`, `pressMouse`, `releaseMouse`, `click`, `turnMouseWheel`) in stage coordinates (centre, y up), and `getPixels()`. `Window.getInstance()` returns its window, so stage switches and `exit()` work, and an exception in the game is thrown by the tick that ran it.
