package org.openpatch.scratch.internal.draw;

import java.util.List;

/**
 * A named canvas of a layer (a pen's canvas of its own), drawn after the layer's shared canvas, in
 * the order the canvases were made. It covers the same area as the layer's canvas would.
 *
 * @param id the canvas's number on its stage, the same in every draw list
 * @param changes the regions changed since the previous draw list, oldest first
 * @param width the canvas's width in its own pixels
 * @param height its height
 */
public record CanvasDraw(int id, List<CanvasRegion> changes, int width, int height) {}
