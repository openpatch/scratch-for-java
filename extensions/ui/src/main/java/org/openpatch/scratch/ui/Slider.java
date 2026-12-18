package org.openpatch.scratch.ui;

import org.openpatch.scratch.Color;
import org.openpatch.scratch.TextAlign;
import org.openpatch.scratch.drawing.Drawing;

/**
 * A value between a smallest and a largest one, e.g. a volume: left and right change it in steps
 * while it has the focus, the mouse sets it by clicking or dragging along the bar. Override
 * {@link #whenChanged(double)} with what it sets.
 *
 * <pre>{@code
 * Slider music = new Slider("Music", 0, 100, window.getMusicVolume()) {
 *   public void whenChanged(double value) {
 *     Window.getInstance().setMusicVolume(value);
 *   }
 * };
 * }</pre>
 *
 * @example.files UiExample.java
 */
public class Slider extends Widget {

  private final double min;
  private final double max;
  private double value;
  private double step;

  /**
   * A slider of 300 × 40 stage pixels, in 20 steps.
   *
   * @param text the label
   * @param min the smallest value
   * @param max the largest value
   * @param value the value it starts at
   */
  public Slider(String text, double min, double max, double value) {
    super(text, 300, 40);
    this.min = Math.min(min, max);
    this.max = Math.max(min, max);
    this.step = (this.max - this.min) / 20;
    this.value = this.clamp(value);
  }

  /**
   * Called when the player changes the value (not by {@link #setValue(double)}).
   *
   * @param value the new value
   *
   * @example.files UiExample.java
   */
  public void whenChanged(double value) {}

  /**
   * Called when the player is done changing the value: the mouse button is let go of after
   * clicking or dragging, or a step was made with the keyboard. For what should not happen at
   * every small change, such as saving the settings or playing a sound.
   *
   * @param value the value the player chose
   *
   * @example.files UiExample.java
   */
  public void whenChangeFinished(double value) {}

  /** @return the value */
  public double getValue() {
    return this.value;
  }

  /** @param value the new value, kept between the smallest and the largest; {@link #whenChanged(double)} is not called */
  public void setValue(double value) {
    this.value = this.clamp(value);
  }

  /** @param step how much left and right change the value; the mouse snaps to it too */
  public void setStep(double step) {
    this.step = Math.max(0, step);
  }

  /** @return how much left and right change the value */
  public double getStep() {
    return this.step;
  }

  private double clamp(double value) {
    return Math.max(this.min, Math.min(this.max, value));
  }

  private void change(double to) {
    double snapped = this.step > 0 ? this.min + Math.round((to - this.min) / this.step) * this.step : to;
    snapped = this.clamp(snapped);
    if (snapped != this.value) {
      this.value = snapped;
      this.whenChanged(snapped);
    }
  }

  @Override
  void accept() {}

  @Override
  boolean step(int direction) {
    this.change(this.value + direction * (this.step > 0 ? this.step : (this.max - this.min) / 20));
    this.whenChangeFinished(this.value);
    return true;
  }

  @Override
  void released() {
    this.whenChangeFinished(this.value);
  }

  // the bar takes the right half
  private double barLeft() {
    return this.getX() + 4;
  }

  private double barRight() {
    return this.getX() + this.getWidth() / 2 - 16;
  }

  @Override
  void pressAt(double x) {
    if (x >= this.barLeft() - 8) {
      this.dragTo(x);
    }
  }

  @Override
  void dragTo(double x) {
    double t = (x - this.barLeft()) / (this.barRight() - this.barLeft());
    this.change(this.min + Math.max(0, Math.min(1, t)) * (this.max - this.min));
  }

  @Override
  String labelText() {
    double shown = Math.round(this.value * 100) / 100.0;
    return super.labelText() + ": " + (shown == Math.rint(shown) ? String.valueOf((long) shown) : String.valueOf(shown));
  }

  @Override
  double labelOffset() {
    return -this.getWidth() / 2 + 14;
  }

  @Override
  TextAlign labelAlign() {
    return TextAlign.LEFT;
  }

  @Override
  void drawContent(Drawing drawing, double width, double height, Color accent) {
    double left = 4, right = width / 2 - 16, track = 6;
    double t = this.max > this.min ? (this.value - this.min) / (this.max - this.min) : 0;
    double knob = left + t * (right - left);
    rounded(drawing, (left + right) / 2, 0, right - left, track, track / 2, new Color(255, 255, 255, 90));
    if (knob > left) {
      rounded(drawing, (left + knob) / 2, 0, knob - left, track, track / 2, accent);
    }
    rounded(drawing, knob, 0, 16, 16, 8, new Color(255, 255, 255));
  }
}
