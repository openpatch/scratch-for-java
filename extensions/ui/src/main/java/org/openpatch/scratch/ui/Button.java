package org.openpatch.scratch.ui;

/**
 * A button: pressed by a click, or with Enter, Space or A while it has the focus. Override
 * {@link #whenPressed()} with what it does.
 *
 * <pre>{@code
 * Button start = new Button("Start") {
 *   public void whenPressed() {
 *     Window.getInstance().setStage(new Level1());
 *   }
 * };
 * stage.add(start);
 * start.focus();
 * }</pre>
 *
 * @example.files UiExample.java
 */
public class Button extends Widget {

  /**
   * A button of 200 × 40 stage pixels.
   *
   * @param text the label
   */
  public Button(String text) {
    super(text, 200, 40);
  }

  /**
   * Called when the button is pressed. Override it with what the button does.
   *
   * @example.files UiExample.java
   */
  public void whenPressed() {}

  @Override
  void accept() {
    this.whenPressed();
  }
}
