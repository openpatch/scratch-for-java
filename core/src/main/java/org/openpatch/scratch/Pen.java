package org.openpatch.scratch;

/**
 * A pen draws lines onto the canvas of its layer, like Scratch's pen. Every sprite has one
 * ({@code getPen()}) that follows it; a pen of your own can be added to a stage and moved with
 * {@link #setPosition(double, double)}.
 *
 * <p>What a pen draws stays where it was drawn on the screen: a camera moving later does not move
 * it. A sprite's pen draws onto {@link Layer#BACKGROUND}, behind the sprites, unless it is moved
 * with {@link #setLayer(Layer)}.
 *
 * <pre>{@code
 * this.getPen().setColor(new Color(255, 0, 0));
 * this.getPen().setSize(4);
 * this.getPen().down();
 * this.move(50);
 * }</pre>
 * @level beginner
 */
public class Pen {

  private Stage stage;
  private Sprite sprite;
  private Layer layer = Layer.BACKGROUND;
  private String canvas;
  private Color color = new Color(0, 0, 255);
  private double size = 1;
  private double transparency;
  private boolean down;
  private boolean erasing;
  private double x, y;

  /** A pen of your own, at (0, 0); add it to a stage with {@code stage.add(pen)}. */
  public Pen() {}

  /** The pen of a sprite: it follows the sprite. */
  Pen(Sprite sprite) {
    this.sprite = sprite;
  }

  /** A copy of {@code pen} for a clone: settings and up/down, as Scratch copies the pen state. */
  Pen(Pen pen, Sprite sprite) {
    this.sprite = sprite;
    this.layer = pen.layer;
    this.canvas = pen.canvas;
    this.color = pen.color;
    this.size = pen.size;
    this.transparency = pen.transparency;
    this.down = pen.down;
    this.erasing = pen.erasing;
    this.x = pen.x;
    this.y = pen.y;
  }

  private Stage stage() {
    return this.sprite != null ? this.sprite.getStage() : this.stage;
  }

  void setStage(Stage stage) {
    this.stage = stage;
  }

  /**
   * @return the colour lines are drawn in
   *
   * @example.files PenGetColor.java
   */
  public Color getColor() {
    return this.color;
  }

  /**
   * @param color the colour to draw lines in
   *
   * @example.files PenSetColor.java
   * @level beginner Drawing
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * Sets the colour by Scratch's colour number (hue) from 0 to 100, at full saturation and
   * brightness, like Scratch's "set pen color to".
   *
   * @param hue the colour from 0 to 100
   *
   * @example.files PenSetColor.java
   */
  public void setColor(double hue) {
    this.color = Color.fromHSB(hue, 100, 100).withAlpha(this.color.getAlpha());
  }

  /**
   * @param red red from 0 to 255
   * @param green green from 0 to 255
   * @param blue blue from 0 to 255
   *
   * @example.files PenSetColor.java
   */
  public void setColor(double red, double green, double blue) {
    this.color = new Color(red, green, blue);
  }

  /**
   * @param by how much to change the colour (hue, 0 to 100, going around)
   *
   * @example.files PenChangeColor.java
   * @scratchblock change pen [color v] by (c)
   */
  public void changeColor(double by) {
    this.color = this.color.withHue(this.color.getHue() + by);
  }

  /**
   * @return the line width in stage pixels
   *
   * @example.files PenGetSize.java
   */
  public double getSize() {
    return this.size;
  }

  /**
   * @param size the line width in stage pixels (at least 1)
   *
   * @example.files PenSetSize.java
   * @scratchblock set pen size to (size)
   * @level beginner Drawing
   */
  public void setSize(double size) {
    this.size = Math.max(1, size);
  }

  /**
   * @param by how much to change the line width
   *
   * @example.files PenChangeSize.java
   * @scratchblock change pen size by (size)
   */
  public void changeSize(double by) {
    this.setSize(this.size + by);
  }

  /** @return the transparency in percent (0 opaque, 100 invisible) */
  public double getTransparency() {
    return this.transparency;
  }

  /**
   * @param transparency in percent (0 opaque, 100 invisible)
   *
   * @example.files PenSetTransparency.java
   */
  public void setTransparency(double transparency) {
    this.transparency = Math.max(0, Math.min(100, transparency));
  }

  /**
   * @param by how much to change the transparency
   *
   * @example.files PenChangeTransparency.java
   */
  public void changeTransparency(double by) {
    this.setTransparency(this.transparency + by);
  }

  /**
   * Enables or disables eraser mode. The eraser removes pen marks and stamps from the pen's
   * layer, revealing the backdrop and anything drawn on lower layers. Putting the pen down
   * erases a dot, and moving it while down erases a line. The pen's size sets the width, and
   * its transparency sets how much opacity remains per pass. At 0 it clears the stroke's
   * interior, at 50 it leaves about half of the original opacity, and at 100 the eraser has no effect.
   *
   * <pre>{@code
   * this.getPen().setErasing(true);
   * this.getPen().setSize(20);
   * this.getPen().down();
   * this.move(100); // wipes a 20 pixel wide path
   * }</pre>
   *
   * @param erasing true to erase, false to draw in the pen's colour
   *
   * @example.files PenSetErasing.java
   */
  public void setErasing(boolean erasing) {
    this.erasing = erasing;
  }

  /**
   * @return whether the pen erases instead of drawing
   *
   * @example.files PenSetErasing.java
   */
  public boolean isErasing() {
    return this.erasing;
  }

  /** @return the layer whose canvas the pen draws on */
  public Layer getLayer() {
    return this.layer;
  }

  /** @param layer the layer whose canvas the pen draws on */
  public void setLayer(Layer layer) {
    this.layer = layer;
  }

  /**
   * Lets the pen draw on a canvas of its own instead of its layer's shared canvas. The canvas
   * belongs to the pen's layer at the moment the name is first used on a stage (the pen is added
   * with the name set, or gets the name while on the stage). It lies above the layer's shared
   * canvas and the canvases named before it, below the layer's sprites; set the layer first. Pens with the same canvas
   * name share it. Erasing with this pen, and {@link #eraseAll()}, only touch this canvas, so
   * paint can be wiped without wiping the ink drawn above it.
   *
   * <pre>{@code
   * Pen paint = new Pen();
   * paint.setLayer(Layer.MAIN);
   * paint.setCanvas("paint");
   * Pen ink = new Pen();
   * ink.setLayer(Layer.MAIN);
   * ink.setCanvas("ink"); // made after "paint": always drawn on top of it
   * }</pre>
   *
   * @param name the canvas's name, or null for the layer's shared canvas
   *
   * @example.files PenSetCanvas.java
   * @level expert
   */
  public void setCanvas(String name) {
    this.canvas = name;
    Stage stage = this.stage();
    if (stage != null) {
      stage.claimCanvas(name, this.layer);
    }
  }

  /**
   * @return the name of the pen's own canvas, or null when it draws on its layer's shared canvas
   *
   * @example.files PenSetCanvas.java
   * @level expert
   */
  public String getCanvas() {
    return this.canvas;
  }

  /** @return whether the pen is down and draws when it moves */
  public boolean isDown() {
    return this.down;
  }

  /**
   * Puts the pen down: it leaves a dot, and a line wherever it moves.
   *
   * @example.files PenDown.java
   * @scratchblock pen down
   * @level beginner Drawing
   */
  public void down() {
    this.down = true;
    this.draw(this.x, this.y, this.x, this.y);
  }

  /**
   * Lifts the pen: it no longer draws.
   *
   * @example.files PenUp.java
   * @scratchblock pen up
   * @level beginner Drawing
   */
  public void up() {
    this.down = false;
  }

  /**
   * Moves the pen, drawing a line from where it was if it is down.
   *
   * @param x world x
   * @param y world y
   *
   * @example.files PenSetPosition.java
   * @level beginner Drawing
   */
  public void setPosition(double x, double y) {
    double fromX = this.x, fromY = this.y;
    this.x = x;
    this.y = y;
    if (this.down) {
      this.draw(fromX, fromY, x, y);
    }
  }

  /**
   * @param position world position
   *
   * @example.files PenSetPosition.java
   */
  public void setPosition(Vector2 position) {
    this.setPosition(position.getX(), position.getY());
  }

  /**
   * Moves the pen to a random position on the stage, drawing if it is down.
   *
   * @example.files PenGoToRandomPosition.java
   */
  public void goToRandomPosition() {
    Stage stage = this.stage();
    double halfW = stage == null ? 240 : stage.getWidth() / 2.0, halfH = stage == null ? 180 : stage.getHeight() / 2.0;
    this.setPosition(Random.random(-halfW, halfW), Random.random(-halfH, halfH));
  }

  /**
   * Moves the pen to the mouse pointer, drawing if it is down.
   *
   * @example.files PenGoToMousePointer.java
   */
  public void goToMousePointer() {
    Stage stage = this.stage();
    if (stage != null) {
      this.setPosition(stage.getMouse());
    }
  }

  /** @return the pen's world position */
  public Vector2 getPosition() {
    return new Vector2(this.x, this.y);
  }

  /**
   * Stamps the pen's sprite onto the pen's layer, like Scratch's "stamp" block.
   *
   * @scratchblock stamp
   * @example.files PenStamp.java
   */
  public void stamp() {
    if (this.sprite != null) {
      this.sprite.stamp(this.layer, this.canvas);
    }
  }

  /**
   * Erases everything drawn on the pen's layer, by any pen or stamp. A pen with a canvas of its
   * own (see {@link #setCanvas(String)}) erases only that canvas.
   *
   * @example.files PenEraseAll.java
   * @scratchblock erase all
   * @level beginner Drawing
   */
  public void eraseAll() {
    Stage stage = this.stage();
    if (stage != null) {
      if (this.canvas != null) {
        stage.eraseCanvas(this.canvas);
      } else {
        stage.eraseLayer(this.layer);
      }
    }
  }

  /** Where a sprite's pen is when the sprite moves without drawing (going to a new stage, say). */
  void jumpTo(double x, double y) {
    this.x = x;
    this.y = y;
  }

  private void draw(double fromX, double fromY, double toX, double toY) {
    Stage stage = this.stage();
    if (stage == null) {
      return;
    }
    double opacity = 1 - this.transparency / 100;
    int argb = this.erasing
        ? (int) Math.round(255 * opacity) << 24
        : this.color.withAlpha(this.color.getAlpha() * opacity).toARGB();
    stage.penLine(this.layer, this.canvas, fromX, fromY, toX, toY, this.size, argb, this.erasing);
  }
}
