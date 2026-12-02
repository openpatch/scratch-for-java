package org.openpatch.scratch.ui;

import org.openpatch.scratch.Color;
import org.openpatch.scratch.drawing.Drawing;

/**
 * A switch that is on or off, e.g. for full screen: a click, Enter, Space or A flips it. Override
 * {@link #whenChanged(boolean)} with what it switches.
 *
 * <pre>{@code
 * Toggle full = new Toggle("Fullscreen", window.isFullScreen()) {
 *   public void whenChanged(boolean on) {
 *     Window.getInstance().setFullScreen(on);
 *   }
 * };
 * }</pre>
 *
 * @example.files UiExample.java
 */
public class Toggle extends Widget {

  private boolean on;

  /**
   * A toggle of 300 × 40 stage pixels.
   *
   * @param text the label
   * @param on whether it starts on
   */
  public Toggle(String text, boolean on) {
    super(text, 300, 40);
    this.on = on;
  }

  /**
   * Called when the player flips the toggle (not by {@link #setOn(boolean)}).
   *
   * @param on whether it is on now
   *
   * @example.files UiExample.java
   */
  public void whenChanged(boolean on) {}

  /** @return whether it is on */
  public boolean isOn() {
    return this.on;
  }

  /** @param on whether it is on; {@link #whenChanged(boolean)} is not called */
  public void setOn(boolean on) {
    this.on = on;
  }

  @Override
  void accept() {
    this.on = !this.on;
    this.whenChanged(this.on);
  }

  @Override
  void drawContent(Drawing drawing, double width, double height, Color accent) {
    double box = height * 0.55, x = width / 2 - box / 2 - 12;
    rounded(drawing, x, 0, box, box, 4, new Color(255, 255, 255, 220));
    if (this.on) {
      rounded(drawing, x, 0, box * 0.6, box * 0.6, 3, accent);
    }
  }
}
