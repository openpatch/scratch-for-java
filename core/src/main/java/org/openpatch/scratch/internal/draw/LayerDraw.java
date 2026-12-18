package org.openpatch.scratch.internal.draw;

import java.util.List;

/**
 * One layer: its canvas (fixed on screen, unaffected by the camera, unless the stage's pens draw
 * in the world) and then its items, back to front.
 *
 * @param index {@code Layer.ordinal()}
 * @param canvas whether the layer has a canvas at all (created on first use of a pen or stamp)
 * @param canvasChanges the canvas regions changed since the previous draw list, oldest first; the
 *     renderer uploads them in this order
 * @param items sprites and shapes, back to front
 * @param world whether the camera applies (every layer but UI)
 * @param canvasWidth the canvas's width in its own pixels (the stage's, times the pen resolution)
 * @param canvasHeight its height
 * @param canvasInWorld whether the canvas lies in the world, seen through the camera
 * @param canvasAreaWidth the width the canvas covers, in stage pixels (on screen) or world pixels
 * @param canvasAreaHeight the height it covers
 * @param namedCanvases the layer's named canvases, drawn after its canvas, oldest first; they cover
 *     the same area
 */
public record LayerDraw(int index, boolean canvas, List<CanvasRegion> canvasChanges, List<Item> items,
    boolean world, int canvasWidth, int canvasHeight, boolean canvasInWorld, int canvasAreaWidth,
    int canvasAreaHeight, List<CanvasDraw> namedCanvases) {

  /** A layer without named canvases. */
  public LayerDraw(int index, boolean canvas, List<CanvasRegion> canvasChanges, List<Item> items, boolean world,
      int canvasWidth, int canvasHeight, boolean canvasInWorld, int canvasAreaWidth, int canvasAreaHeight) {
    this(index, canvas, canvasChanges, items, world, canvasWidth, canvasHeight, canvasInWorld, canvasAreaWidth,
        canvasAreaHeight, List.of());
  }

  /** A layer whose canvas, if any, covers the screen. */
  public LayerDraw(int index, boolean canvas, List<CanvasRegion> canvasChanges, List<Item> items, boolean world,
      int canvasWidth, int canvasHeight) {
    this(index, canvas, canvasChanges, items, world, canvasWidth, canvasHeight, false, 0, 0);
  }
}
