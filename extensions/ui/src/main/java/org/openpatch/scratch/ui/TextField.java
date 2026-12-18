package org.openpatch.scratch.ui;

import org.openpatch.scratch.Color;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.TextAlign;
import org.openpatch.scratch.drawing.Drawing;

/**
 * A field to type a line of text into, such as a name or a seed. A click on it, or Enter, Space
 * or A while it has the focus, starts typing: every character typed goes into it, Backspace
 * deletes the last one, Ctrl+V pastes. Enter or a click somewhere else ends typing, Escape gives
 * up and puts back what it said before. While it is typed into, the keys do not move the focus.
 * Override {@link #whenSubmitted(String)} with what it sets.
 *
 * <pre>{@code
 * TextField name = new TextField("Your name") {
 *   public void whenSubmitted(String text) {
 *     player.setName(text);
 *   }
 * };
 * stage.add(name);
 * }</pre>
 *
 * @example.files UiTextField.java
 */
public class TextField extends Widget {

  private static final double PADDING = 14;

  private String value = "";
  private String before = "";
  private int maxLength = 100;
  private boolean editing;
  private int blink;

  /**
   * A text field of 300 × 40 stage pixels.
   *
   * @param placeholder shown faded while the field is empty
   */
  public TextField(String placeholder) {
    super(placeholder, 300, 40);
  }

  /**
   * Called for every change the player types, with what the field says now.
   *
   * @param text the text
   *
   * @example.files UiTextField.java
   */
  public void whenChanged(String text) {}

  /**
   * Called when the player ends typing with Enter or by clicking somewhere else.
   *
   * @param text what the field says
   *
   * @example.files UiTextField.java
   */
  public void whenSubmitted(String text) {}

  /** @return what the field says */
  public String getValue() {
    return this.value;
  }

  /**
   * @param text what the field says, cut to the longest text allowed; {@link #whenChanged(String)}
   *     is not called
   */
  public void setValue(String text) {
    this.value = this.cut(text == null ? "" : text);
  }

  /** @param maxLength the most characters the player can type */
  public void setMaxLength(int maxLength) {
    this.maxLength = Math.max(0, maxLength);
    this.value = this.cut(this.value);
  }

  /** @return the most characters the player can type */
  public int getMaxLength() {
    return this.maxLength;
  }

  /** @return whether the player is typing into the field now */
  public boolean isEditing() {
    return this.editing;
  }

  /**
   * Starts typing into the field, as a click on it does: it gets the focus too.
   *
   * @example.files UiTextField.java
   */
  public void startEditing() {
    if (!this.editing && this.isEnabled()) {
      this.editing = true;
      this.before = this.value;
      this.blink = 0;
      this.focus();
    }
  }

  /**
   * Ends typing, as Enter does: {@link #whenSubmitted(String)} is called.
   *
   * @example.files UiTextField.java
   */
  public void stopEditing() {
    if (this.editing) {
      this.editing = false;
      this.whenSubmitted(this.value);
    }
  }

  private String cut(String text) {
    String line = text.replace("\r", "").replace("\n", " ");
    return line.codePointCount(0, line.length()) <= this.maxLength ? line
        : line.substring(0, line.offsetByCodePoints(0, this.maxLength));
  }

  private void type(String text) {
    String next = this.cut(this.value + text);
    if (!next.equals(this.value)) {
      this.value = next;
      this.blink = 0;
      this.whenChanged(this.value);
    }
  }

  @Override
  public void whenCharacterTyped(String character) {
    if (this.editing && this.isVisible() && this.isEnabled()) {
      this.type(character);
    }
  }

  @Override
  public void whenKeyPressed(KeyCode key) {
    if (!this.editing) {
      return;
    }
    switch (key) {
      case ENTER -> this.stopEditing();
      case ESCAPE -> {
        this.editing = false;
        if (!this.value.equals(this.before)) {
          this.value = this.before;
          this.whenChanged(this.value);
        }
      }
      case BACKSPACE -> {
        if (!this.value.isEmpty()) {
          this.value = this.value.substring(0, this.value.offsetByCodePoints(this.value.length(), -1));
          this.blink = 0;
          this.whenChanged(this.value);
        }
      }
      case V -> {
        Stage stage = this.getStage();
        if (stage != null && this.isKeyPressed(KeyCode.CTRL)) {
          String pasted = stage.getClipboard();
          if (pasted != null && !pasted.isEmpty()) {
            this.type(pasted.lines().findFirst().orElse(""));
          }
        }
      }
      default -> { }
    }
  }

  @Override
  void accept() {
    this.startEditing();
  }

  @Override
  boolean holdsKeyboard() {
    return this.editing;
  }

  @Override
  void pressedElsewhere() {
    this.stopEditing();
  }

  @Override
  String labelText() {
    this.blink++;
    if (!this.editing && this.value.isEmpty()) {
      return super.labelText();
    }
    String caret = this.editing && this.blink % 60 < 30 ? "|" : "";
    // the end of the text, as much as fits: what is typed stays in view
    double room = this.getWidth() - 2 * PADDING;
    String shown = this.value;
    while (!shown.isEmpty() && this.label().measure(shown + "|").width() > room) {
      shown = shown.substring(shown.offsetByCodePoints(0, 1));
    }
    return shown + caret;
  }

  @Override
  double labelOffset() {
    return -this.getWidth() / 2 + PADDING;
  }

  @Override
  TextAlign labelAlign() {
    return TextAlign.LEFT;
  }

  @Override
  void syncLabel(Stage stage) {
    super.syncLabel(stage);
    if (!this.editing && this.value.isEmpty()) {
      this.label().setTextColor(new Color(255, 255, 255, 120)); // the placeholder, faded
    }
  }

  @Override
  void drawContent(Drawing drawing, double width, double height, Color accent) {
    if (this.editing) {
      // a line under the text while it is typed into
      drawing.rectangle(0, -height / 2 + 6, width - 2 * PADDING, 2, accent);
    }
  }
}
