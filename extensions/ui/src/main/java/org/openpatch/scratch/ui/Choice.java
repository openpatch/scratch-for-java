package org.openpatch.scratch.ui;

import java.util.List;

/**
 * One of a few options, e.g. a difficulty: left and right go through them while it has the
 * focus, a click, Enter, Space or A takes the next one. Override {@link #whenChanged(String)} with
 * what it chooses.
 *
 * <pre>{@code
 * Choice level = new Choice("Difficulty", "Easy", "Normal", "Hard") {
 *   public void whenChanged(String option) {
 *     difficulty = option;
 *   }
 * };
 * }</pre>
 *
 * @example.files UiExample.java
 */
public class Choice extends Widget {

  private final List<String> options;
  private int index;

  /**
   * A choice of 300 × 40 stage pixels that starts at the first option.
   *
   * @param text the label
   * @param options the options, at least one
   */
  public Choice(String text, String... options) {
    super(text, 300, 40);
    if (options == null || options.length == 0) {
      throw new IllegalArgumentException("A Choice needs at least one option, e.g. new Choice(\"Level\", \"Easy\", \"Hard\").");
    }
    this.options = List.of(options);
  }

  /**
   * Called when the player chooses another option (not by {@link #setSelected(String)}).
   *
   * @param option the option chosen now
   *
   * @example.files UiExample.java
   */
  public void whenChanged(String option) {}

  /** @return the option chosen */
  public String getSelected() {
    return this.options.get(this.index);
  }

  /** @return the position of the option chosen, from 0 */
  public int getIndex() {
    return this.index;
  }

  /** @param option the option to choose; one it does not have is ignored. {@link #whenChanged(String)} is not called */
  public void setSelected(String option) {
    int i = this.options.indexOf(option);
    if (i >= 0) {
      this.index = i;
    }
  }

  @Override
  void accept() {
    this.step(1);
  }

  @Override
  boolean step(int direction) {
    if (this.options.size() > 1) {
      this.index = Math.floorMod(this.index + direction, this.options.size());
      this.whenChanged(this.getSelected());
    }
    return true;
  }

  @Override
  String labelText() {
    return super.labelText() + ":  < " + this.getSelected() + " >";
  }
}
