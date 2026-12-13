package org.openpatch.scratch.actions;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;
import org.openpatch.scratch.save.SaveData;

/**
 * Named actions instead of single keys: bind keys, mouse buttons and controller buttons or sticks
 * to an action like "jump", then ask for the action. The game works the same with keyboard and
 * controller, and players can choose their own keys and buttons in an options menu.
 *
 * <pre>{@code
 * Actions.bind("jump", KeyCode.SPACE, KeyCode.W);
 * Actions.bind("jump", GamepadButton.A);
 * Actions.bind("left", KeyCode.LEFT, KeyCode.A);
 * Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT);
 * Actions.bind("right", KeyCode.RIGHT, KeyCode.D);
 * Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT);
 *
 * // in run(): a stick gives everything between -1 and 1, keys -1, 0 or 1
 * this.changeX(5 * Actions.getAxis("left", "right"));
 * if (Actions.isPressed("jump")) { ... }
 * }</pre>
 *
 * <p>Each {@code bind} adds to what the action is bound to. An action is pressed while any of its
 * keys or buttons is down, or a stick or trigger bound to it is pushed more than half-way. To be
 * told when an action starts or ends, implement {@link ActionListener} on the stage or a sprite.
 *
 * <p>Every game also has six menu actions, which menus use and players can rebind too:
 * {@code ui_up}, {@code ui_down}, {@code ui_left}, {@code ui_right} (arrow keys, WASD, D-pad and
 * left stick), {@code ui_accept} (Enter, Space, A) and {@code ui_back} (Escape, Backspace, B).
 *
 * @example.files ActionsExample.java
 */
public final class Actions {

  private Actions() {}

  // ---- binding ---------------------------------------------------------------------------

  /**
   * Binds keys to an action, in addition to what it is bound to already.
   *
   * @param action the action's name, e.g. "jump"
   * @param keys the keys
   */
  public static void bind(String action, KeyCode... keys) {
    ActionState.get().bindKeys(action, Arrays.asList(keys));
  }

  /**
   * Binds mouse buttons to an action, in addition to what it is bound to already.
   *
   * @param action the action's name, e.g. "shoot"
   * @param buttons the mouse buttons
   */
  public static void bind(String action, MouseCode... buttons) {
    ActionState.get().bindMouse(action, Arrays.asList(buttons));
  }

  /**
   * Binds controller buttons to an action, in addition to what it is bound to already.
   *
   * @param action the action's name, e.g. "jump"
   * @param buttons the buttons, on any player's controller
   */
  public static void bind(String action, GamepadButton... buttons) {
    ActionState.get().bindButtons(action, Arrays.asList(buttons));
  }

  /**
   * Binds stick directions or triggers to an action, in addition to what it is bound to already.
   *
   * @param action the action's name, e.g. "left"
   * @param axes the stick directions or triggers, on any player's controller
   */
  public static void bind(String action, GamepadAxis... axes) {
    ActionState.get().bindAxes(action, Arrays.asList(axes));
  }

  /**
   * Removes an action and everything bound to it.
   *
   * @param action the action's name
   */
  public static void unbind(String action) {
    ActionState.get().unbind(action);
  }

  // ---- asking ----------------------------------------------------------------------------

  /**
   * @param action the action's name
   * @return whether the action is pressed: one of its keys or buttons is down, or a stick bound
   *     to it is pushed more than half-way
   */
  public static boolean isPressed(String action) {
    return ActionState.get().isPressed(action);
  }

  /**
   * @param action the action's name
   * @return how far the action is pressed: 0 or 1 for keys and buttons, anything between for
   *     sticks and triggers
   */
  public static double getValue(String action) {
    return ActionState.get().value(action);
  }

  /**
   * One direction from two opposite actions, e.g. {@code getAxis("left", "right")} for walking.
   *
   * @param negative the action that counts down to -1, e.g. "left"
   * @param positive the action that counts up to 1, e.g. "right"
   * @return from -1 to 1; 0 when neither or both are pressed
   */
  public static double getAxis(String negative, String positive) {
    return getValue(positive) - getValue(negative);
  }

  /**
   * @return whether the player last used a controller (else keyboard or mouse): menus can show
   *     "Press A" instead of "Press Space"
   */
  public static boolean isUsingGamepad() {
    return ActionState.get().isUsingGamepad();
  }

  /**
   * What to tell the player to press for an action, for the device they use now (see
   * {@link #isUsingGamepad()}): "Space", "A", "Left stick left", … The first one bound counts.
   *
   * @param action the action's name
   * @return the name of a key or button; empty when nothing is bound
   */
  public static String getBindingName(String action) {
    Binding binding = ActionState.get().binding(action);
    if (binding == null) {
      return "";
    }
    List<String> keyboard = Names.keyboard(binding);
    List<String> gamepad = Names.gamepad(binding);
    List<String> first = isUsingGamepad() ? gamepad : keyboard;
    List<String> other = isUsingGamepad() ? keyboard : gamepad;
    return !first.isEmpty() ? first.get(0) : other.isEmpty() ? "" : other.get(0);
  }

  // ---- rebinding -------------------------------------------------------------------------

  /**
   * Lets the player choose a new key or button for an action, e.g. from an options menu: the
   * next key, mouse button, controller button or stick direction pressed replaces what the action
   * was bound to on that device (a key replaces the keys and mouse buttons, a controller button the
   * controller's). Escape cancels. While it waits, no action is pressed, so menus do not react to
   * the new key.
   *
   * @param action the action's name
   */
  public static void rebind(String action) {
    ActionState.get().rebind(action);
  }

  /** @return whether {@link #rebind(String)} is waiting for a key or button */
  public static boolean isRebinding() {
    return ActionState.get().isRebinding();
  }

  /** Stops waiting for a key or button; the action keeps what it was bound to. */
  public static void cancelRebind() {
    ActionState.get().cancelRebind();
  }

  /** Forgets the player's choices: every action is bound as the game's code says again. */
  public static void resetBindings() {
    ActionState.get().resetBindings();
  }

  /**
   * Saves the player's choices of keys and buttons, in the same place as {@link org.openpatch.scratch.save.SaveData} saves.
   *
   * @param gameId the game's ID, as for {@link org.openpatch.scratch.save.SaveData}, e.g. "org.example.mygame"
   * @return whether it was saved; if not, the reason is printed
   */
  public static boolean saveBindings(String gameId) {
    try {
      SavedBindings saved = new SavedBindings();
      saved.bindings = ActionState.get().chosenLines().toArray(new String[0]);
      store(gameId).save(saved);
      return true;
    } catch (IOException | RuntimeException e) {
      System.err.println("Scratch for Java: could not save the key bindings: " + e.getMessage());
      return false;
    }
  }

  /**
   * Loads the player's choices of keys and buttons saved with {@link #saveBindings(String)}. Call
   * it once when the game starts, before or after binding the actions.
   *
   * @param gameId the game's ID, as for {@link org.openpatch.scratch.save.SaveData}
   * @return whether choices were there to load; if they could not be read, the reason is printed
   */
  public static boolean loadBindings(String gameId) {
    try {
      SavedBindings saved = store(gameId).loadOrDefault(SavedBindings::new);
      if (saved.bindings == null || saved.bindings.length == 0) {
        return false;
      }
      ActionState.get().useChosenLines(Arrays.asList(saved.bindings));
      return true;
    } catch (IOException | RuntimeException e) {
      System.err.println("Scratch for Java: could not load the key bindings: " + e.getMessage());
      return false;
    }
  }

  private static SaveData<SavedBindings> store(String gameId) {
    return new SaveData<>(gameId, "controls", SavedBindings.class);
  }
}
