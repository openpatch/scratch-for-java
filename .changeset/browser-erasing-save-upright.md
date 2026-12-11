---
type: patch
---

The browser runs erasing pens (`Pen.setErasing`), `Pixels.save` and `RotationStyle.ALL_AROUND_UPRIGHT`
as the desktop does. In the browser, `Pixels.save` downloads the PNG, and the path reads back the
saved picture until the program ends.
