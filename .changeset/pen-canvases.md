---
type: minor
---

`Pen.setCanvas(String)` gives a pen a canvas of its own in its layer, above the layer's shared canvas and the canvases named before it, below the layer's sprites. Erasing with that pen and its `eraseAll()` only touch that canvas, and `Stage.eraseCanvas(String)` erases one canvas: paint can be wiped without wiping the ink drawn above it. A sprite's stamp lands on its pen's canvas.
