package org.openpatch.scratch.actions;

/**
 * What a stage or sprite is told about actions, at the same point of the tick as key events
 * (before {@code run()}): an action starting (one of its keys or buttons went down, or a stick was
 * pushed more than halfway) and ending. Like keys, the stage and every sprite on it that
 * implements this are told.
 *
 * <pre>{@code
 * public class Player extends Sprite implements ActionListener {
 *   public void whenActionPressed(String action) {
 *     if (action.equals("jump")) {
 *       this.jump();
 *     }
 *   }
 * }
 * }</pre>
 *
 * @example.files ActionsExample.java
 */
public interface ActionListener {

  /**
   * An action started.
   *
   * @param action the action's name, as bound with {@link Actions#bind(String, org.openpatch.scratch.KeyCode...)}
   */
  default void whenActionPressed(String action) {}

  /**
   * An action ended.
   *
   * @param action the action's name
   */
  default void whenActionReleased(String action) {}
}
