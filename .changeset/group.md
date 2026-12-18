---
type: minor
---

`Group` keeps sprites, texts and smaller groups together: added with or without an offset from the group's position, they move (`setPosition`, `changePosition`), show, hide, change layer and leave the stage together (`stage.add(group)`, `group.remove()`). A member added to a group on a stage goes onto the stage too, and `contains(x, y)` tells whether a visible member is at a point.
