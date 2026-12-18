package org.openpatch.scratch.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import org.openpatch.scratch.Color;
import org.openpatch.scratch.Layer;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Text;
import org.openpatch.scratch.TextAlign;
import org.openpatch.scratch.drawing.Drawing;
import org.openpatch.scratch.drawing.DrawingSprite;

/**
 * What every widget ({@link Button}, {@link Slider}, {@link Toggle}, {@link Choice}) has: a
 * rounded panel with a label on the UI layer, centred on the sprite's position, and the focus.
 * Players move the focus with the arrow keys, WASD, the D-pad or the left stick, or by pointing
 * with the mouse; the focused widget is drawn lighter, with a ring while the keyboard or a
 * controller is used.
 *
 * @example.files UiExample.java
 */
public abstract class Widget extends DrawingSprite {

  /** Every widget made, for the focus: a stage's widgets are the ones on it. */
  private static final Set<Widget> ALL = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

  private final Text label;
  private String text;
  private Stage labelStage;
  private boolean enabled = true;
  private Color background = new Color(32, 36, 52, 230);
  private Color focusColor = new Color(255, 196, 64);
  private Color textColor = new Color(255, 255, 255);
  private String panel, focusedPanel;
  private double panelInset;

  /**
   * @param text the label
   * @param width the width in stage pixels
   * @param height the height in stage pixels
   */
  protected Widget(String text, double width, double height) {
    this.setLayer(Layer.UI);
    this.setWidth(width);
    this.setHeight(height);
    this.text = text == null ? "" : text;
    this.label = new Text(this.text, 0, 0, 0);
    this.label.setLayer(Layer.UI);
    this.label.setTextColor(this.textColor);
    ALL.add(this);
  }

  // ---- label and look --------------------------------------------------------------------

  /**
   * @param text the new label
   *
   * @example.files UiExample.java
   */
  public void setLabel(String text) {
    this.text = text == null ? "" : text;
  }

  /** @return the label */
  public String getLabel() {
    return this.text;
  }

  /** @param color the panel's colour; with an alpha below 255 the stage shows through */
  public void setBackgroundColor(Color color) {
    this.background = color;
  }

  /** @param color the ring and highlight of the focused widget */
  public void setFocusColor(Color color) {
    this.focusColor = color;
  }

  /** @param color the label's colour */
  public void setTextColor(Color color) {
    this.textColor = color;
    this.label.setTextColor(color);
  }

  /**
   * Draws the widget's panel from an image instead of the rounded rectangle: nine-sliced, so the
   * corners keep their size whatever the widget's size. Focused, it is drawn a little lighter.
   *
   * @param image an image file or a built-in sprite name; null for the rounded rectangle
   * @param inset how far its corners reach in from every edge, in the image's logical pixels
   *
   * @example.files UiCustomWidget.java
   */
  public void setPanel(String image, double inset) {
    this.setPanel(image, image, inset);
  }

  /**
   * Draws the widget's panel from images: one as it is, one while it has the focus (the mouse
   * over it, or chosen with the keyboard), both nine-sliced.
   *
   * @param image the panel; null for the rounded rectangle
   * @param focusedImage the panel while focused
   * @param inset how far the corners reach in from every edge, in the images' logical pixels
   *
   * @example.files UiCustomWidget.java
   */
  public void setPanel(String image, String focusedImage, double inset) {
    this.panel = image;
    this.focusedPanel = focusedImage == null ? image : focusedImage;
    this.panelInset = Math.max(0, inset);
  }

  /**
   * @param path the label's font file (TrueType), or null for the default font
   *
   * @example.files UiCustomWidget.java
   */
  public void setFont(String path) {
    this.label.setFont(path);
  }

  /**
   * @param size the label's text size
   *
   * @example.files UiCustomWidget.java
   */
  public void setTextSize(double size) {
    this.label.setTextSize(size);
  }

  /** The label, for measuring what fits. */
  Text label() {
    return this.label;
  }

  // ---- focus and state -------------------------------------------------------------------

  /**
   * Gives this widget the focus, e.g. the first button of a menu when it opens.
   *
   * @example.files UiExample.java
   */
  public void focus() {
    Stage stage = this.getStage();
    if (stage != null) {
      Focus.of(stage).focus(this);
    } else {
      this.focusWhenAdded = true;
    }
  }

  boolean focusWhenAdded;

  /** @return whether this widget has the focus */
  public boolean isFocused() {
    Stage stage = this.getStage();
    return stage != null && Focus.of(stage).focused() == this;
  }

  /**
   * A disabled widget is drawn faded and cannot get the focus or be pressed.
   *
   * @param enabled whether players can use it
   */
  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  /** @return whether players can use this widget */
  public boolean isEnabled() {
    return this.enabled;
  }

  @Override
  public void show() {
    super.show();
    this.label.show();
  }

  @Override
  public void hide() {
    super.hide();
    this.label.hide();
  }

  // ---- what subclasses do ----------------------------------------------------------------

  /** Enter, Space or A on the focused widget. */
  abstract void accept();

  /**
   * Left (-1) or right (1) on the focused widget.
   *
   * @return whether it used it; if not, the focus moves sideways
   */
  boolean step(int direction) {
    return false;
  }

  /** The mouse pressed at {@code x} (stage coordinates) on this widget. */
  void pressAt(double x) {
    this.accept();
  }

  /** The mouse moved to {@code x} while pressed on this widget. */
  void dragTo(double x) {}

  /** The mouse button that pressed this widget was let go of. */
  void released() {}

  /** Whether the widget takes the keyboard for itself now: the focus does not move. */
  boolean holdsKeyboard() {
    return false;
  }

  /** The mouse pressed somewhere else while this widget had the focus. */
  void pressedElsewhere() {}

  /** What the label shows. */
  String labelText() {
    return this.text;
  }

  /** Where the label sits: its x relative to the widget's centre, and how it is aligned. */
  double labelOffset() {
    return 0;
  }

  TextAlign labelAlign() {
    return TextAlign.CENTER;
  }

  /** Draws what is on the panel besides the label, in the widget's own coordinates. */
  void drawContent(Drawing drawing, double width, double height, Color accent) {}

  // ---- drawing and the label ---------------------------------------------------------------

  @Override
  public void draw(Drawing drawing) {
    double w = this.getWidth(), h = this.getHeight();
    Stage stage = this.getStage();
    boolean focused = stage != null && Focus.of(stage).focused() == this;
    boolean ring = focused && Focus.of(stage).isVisible();
    if (ring) {
      rounded(drawing, 0, 0, w + 8, h + 8, Math.min(12, (h + 8) / 2), this.focusColor);
    }
    if (this.panel != null) {
      drawing.imageNineSlice(focused ? this.focusedPanel : this.panel, 0, 0, w, h, this.panelInset);
      if (!this.enabled) {
        rounded(drawing, 0, 0, w, h, Math.min(8, h / 2), new Color(255, 255, 255, 110));
      } else if (focused && this.focusedPanel.equals(this.panel)) {
        rounded(drawing, 0, 0, w, h, Math.min(8, h / 2), new Color(255, 255, 255, 50));
      }
      this.drawContent(drawing, w, h, this.focusColor);
      return;
    }
    Color panel = focused ? mix(this.background, this.focusColor, 0.3) : this.background;
    if (!this.enabled) {
      panel = new Color(panel.getRed(), panel.getGreen(), panel.getBlue(), panel.getAlpha() * 0.5);
    }
    rounded(drawing, 0, 0, w, h, Math.min(8, h / 2), panel);
    this.drawContent(drawing, w, h, this.focusColor);
  }

  /** Puts the label on the widget's stage, where the widget is, as it should read. */
  void syncLabel(Stage stage) {
    if (this.labelStage != stage) {
      if (this.labelStage != null) {
        this.label.remove();
      }
      stage.add(this.label);
      this.labelStage = stage;
    }
    this.label.setAlign(this.labelAlign());
    // a plain text's first line is centred on its position: on the panel's middle
    this.label.setPosition(this.getX() + this.labelOffset(), this.getY());
    String shown = this.labelText();
    if (!shown.equals(this.label.getText())) {
      this.label.showText(shown); // shows it: the visibility is set right below
    }
    this.label.setTextColor(this.enabled ? this.textColor
        : new Color(this.textColor.getRed(), this.textColor.getGreen(), this.textColor.getBlue(), 128));
    if (this.isVisible()) {
      this.label.show();
    } else {
      this.label.hide();
    }
  }

  /** Takes the label off a stage the widget has left. */
  void dropLabel(Stage stage) {
    if (this.labelStage == stage) {
      this.label.remove();
      this.labelStage = null;
    }
  }

  Stage labelStage() {
    return this.labelStage;
  }

  /** Whether the point (stage coordinates) is on the panel. */
  boolean contains(double x, double y) {
    return Math.abs(x - this.getX()) <= this.getWidth() / 2 && Math.abs(y - this.getY()) <= this.getHeight() / 2;
  }

  /** Every widget that still exists. */
  static List<Widget> all() {
    synchronized (ALL) {
      return new ArrayList<>(ALL);
    }
  }

  // ---- shapes ----------------------------------------------------------------------------

  /** A filled rectangle with rounded corners, centred on (x, y). */
  static void rounded(Drawing drawing, double x, double y, double width, double height, double radius,
      Color color) {
    int steps = 4;
    double r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
    double[] px = new double[4 * (steps + 1)];
    double[] py = new double[px.length];
    double[][] corners = {
      {x + width / 2 - r, y + height / 2 - r, 0}, // top right, from 0°
      {x - width / 2 + r, y + height / 2 - r, 90},
      {x - width / 2 + r, y - height / 2 + r, 180},
      {x + width / 2 - r, y - height / 2 + r, 270},
    };
    int i = 0;
    for (double[] c : corners) {
      for (int s = 0; s <= steps; s++) {
        double a = Math.toRadians(c[2] + 90.0 * s / steps);
        px[i] = c[0] + r * Math.cos(a);
        py[i] = c[1] + r * Math.sin(a);
        i++;
      }
    }
    drawing.polygon(px, py, color);
  }

  /** {@code a} moved {@code t} of the way to {@code b}, keeping {@code a}'s alpha. */
  static Color mix(Color a, Color b, double t) {
    return new Color(a.getRed() + (b.getRed() - a.getRed()) * t, a.getGreen() + (b.getGreen() - a.getGreen()) * t,
        a.getBlue() + (b.getBlue() - a.getBlue()) * t, a.getAlpha());
  }
}
