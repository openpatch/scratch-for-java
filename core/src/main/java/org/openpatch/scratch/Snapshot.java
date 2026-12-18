package org.openpatch.scratch;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * A picture of part of the world, taken without the camera: to save a drawing the player made,
 * the whole level at once, or one pen's canvas alone. Unlike {@link Pixels#of(Stage)}, which
 * shows what the camera shows, a snapshot shows an area of the world at the size you choose, and
 * leaves out what you ask it to: the sprites, the backdrop, layers or canvases. Nothing on the
 * stage changes for it.
 *
 * <pre>{@code
 * Pixels floor = Snapshot.of(this)
 *     .area(-576, -324, 1152, 648)   // the whole floor
 *     .size(2304, 1296)              // at two pixels per world pixel
 *     .layers(Layer.MAIN)            // the paint, not the hints on the background layer
 *     .withoutSprites()
 *     .take();
 * floor.save("paintings/floor.png");
 * }</pre>
 *
 * <p>By default it takes the area the pens draw on ({@link Stage#usePensInWorld(int, int)}, or the
 * stage's size around (0, 0)) at one pixel per world pixel, with the stage colour, the backdrop,
 * every canvas and every sprite of the world layers, as colour sensing sees them. Texts, shaders
 * and the {@link Layer#UI} layer are not part of it. Canvases that are fixed on the screen
 * (without {@code usePensInWorld}) are placed as the screen shows them with the camera at its
 * start.
 */
public final class Snapshot {

  private final Stage stage;
  private double left, bottom, width, height;
  private int pixelWidth, pixelHeight;
  private final Set<Layer> layers = EnumSet.of(Layer.BACKGROUND, Layer.MAIN, Layer.FOREGROUND);
  private final Set<String> without = new HashSet<>();
  private boolean backdrop = true, sprites = true;
  private String only;

  private Snapshot(Stage stage) {
    this.stage = stage;
    double[] area = stage.penArea();
    this.area(-area[0] / 2, -area[1] / 2, area[0], area[1]);
  }

  /**
   * Starts a snapshot of a stage's world.
   *
   * @param stage the stage
   * @return the snapshot, to set up and {@link #take()}
   *
   * @example.files SnapshotOf.java
   */
  public static Snapshot of(Stage stage) {
    return new Snapshot(stage);
  }

  /**
   * The area of the world to take. The size of the picture follows it, one pixel per world pixel,
   * unless {@link #size(int, int)} is called after it.
   *
   * @param x the area's left edge
   * @param y the area's bottom edge
   * @param width its width in world pixels
   * @param height its height in world pixels
   * @return this snapshot
   *
   * @example.files SnapshotOf.java
   */
  public Snapshot area(double x, double y, double width, double height) {
    this.left = x;
    this.bottom = y;
    this.width = Math.max(1e-9, width);
    this.height = Math.max(1e-9, height);
    this.pixelWidth = Math.max(1, (int) Math.round(width));
    this.pixelHeight = Math.max(1, (int) Math.round(height));
    return this;
  }

  /**
   * The size of the picture in pixels; the area is stretched to it.
   *
   * @param width the picture's width
   * @param height the picture's height
   * @return this snapshot
   *
   * @example.files SnapshotOf.java
   */
  public Snapshot size(int width, int height) {
    this.pixelWidth = Math.max(1, width);
    this.pixelHeight = Math.max(1, height);
    return this;
  }

  /**
   * Only these world layers take part, with their canvases and sprites.
   *
   * @param layers the layers; {@link Layer#UI} is never part of a snapshot
   * @return this snapshot
   *
   * @example.files SnapshotOf.java
   */
  public Snapshot layers(Layer... layers) {
    this.layers.clear();
    for (Layer layer : layers) {
      if (layer != Layer.UI) {
        this.layers.add(layer);
      }
    }
    return this;
  }

  /**
   * Leaves out the sprites: only the backdrop and what the pens drew.
   *
   * @return this snapshot
   *
   * @example.files SnapshotOf.java
   */
  public Snapshot withoutSprites() {
    this.sprites = false;
    return this;
  }

  /**
   * Leaves out the backdrop and the stage colour: where nothing is drawn, the picture is
   * transparent.
   *
   * @return this snapshot
   *
   * @example.files SnapshotOnlyCanvas.java
   */
  public Snapshot withoutBackdrop() {
    this.backdrop = false;
    return this;
  }

  /**
   * Leaves out a named canvas (see {@link Pen#setCanvas(String)}), such as hints drawn for the
   * player.
   *
   * @param name the canvas's name
   * @return this snapshot
   *
   * @example.files SnapshotOnlyCanvas.java
   */
  public Snapshot withoutCanvas(String name) {
    this.without.add(name);
    return this;
  }

  /**
   * Takes one named canvas alone, transparent where nothing is drawn on it: no backdrop, no
   * sprites, no other canvas.
   *
   * @param name the canvas's name
   * @return this snapshot
   *
   * @example.files SnapshotOnlyCanvas.java
   */
  public Snapshot onlyCanvas(String name) {
    this.only = name;
    return this;
  }

  /**
   * Takes the picture, as the world is at this moment.
   *
   * @return its pixels, to read colours from or to {@link Pixels#save(String) save}
   *
   * @example.files SnapshotOf.java
   */
  public Pixels take() {
    int[] argb = this.stage.snapshot(this.left, this.bottom, this.width, this.height, this.pixelWidth,
        this.pixelHeight, this.layers, this.backdrop, this.sprites, this.without, this.only);
    return new Pixels(this.pixelWidth, this.pixelHeight, argb);
  }
}
