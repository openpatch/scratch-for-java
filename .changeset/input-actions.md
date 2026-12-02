---
type: minor
---

Input actions: the new extension `scratch-actions` (in the `-all` jar and the online IDE) gives
what players do a name and binds keys, mouse buttons and controller buttons or sticks to it.
`Actions.bind("jump", KeyCode.SPACE)` and `Actions.bind("jump", GamepadButton.A)` add to an
action; `Actions.isPressed("jump")`, `Actions.getValue(...)` and `Actions.getAxis("left", "right")`
ask for it, the latter two analog on a stick. Stages and sprites that implement `ActionListener`
are told when an action starts and ends. A stick counts as pressed from half-way and lets go
below 40 %, so it does not flicker; a key tapped faster than a tick still presses its action.

Players can choose their own keys: `Actions.rebind("jump")` takes the next key or button for that
device (Escape cancels; no action reacts while it waits), `Actions.getBindingName("jump")` says
what to press for the device in use ("Space" or "A", see `Actions.isUsingGamepad()`), and
`Actions.saveBindings(gameId)` / `Actions.loadBindings(gameId)` keep the choices next to the
game's `SaveData`. Every game has the menu actions `ui_up`, `ui_down`, `ui_left`, `ui_right`,
`ui_accept` and `ui_back` with keyboard and controller defaults.

`GamepadAxis` (in `scratch-gamepad`) names one direction of a stick or a trigger, for binding.
