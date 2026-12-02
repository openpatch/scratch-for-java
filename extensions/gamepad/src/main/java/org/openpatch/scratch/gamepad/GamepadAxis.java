package org.openpatch.scratch.gamepad;

/**
 * One direction of a stick, or a trigger: something on a controller that is pushed part of the
 * way, from 0 (at rest) to 1 (all the way). Lets a stick work like buttons, e.g. to bind
 * {@code LEFT_STICK_LEFT} to an action "left" next to the arrow key.
 *
 * @example.files ActionsExample.java
 */
public enum GamepadAxis {
  LEFT_STICK_UP,
  LEFT_STICK_DOWN,
  LEFT_STICK_LEFT,
  LEFT_STICK_RIGHT,
  RIGHT_STICK_UP,
  RIGHT_STICK_DOWN,
  RIGHT_STICK_LEFT,
  RIGHT_STICK_RIGHT,
  LEFT_TRIGGER,
  RIGHT_TRIGGER;

  /**
   * How far this axis is pushed in a controller state, 0 to 1. Not part of the learner API.
   *
   * @param state the controllers
   * @param player the player, 1 to 4
   * @return 0 (at rest) to 1 (all the way)
   * @ignore-in-docs
   */
  public double value(GamepadState state, int player) {
    return Math.max(0, switch (this) {
      case LEFT_STICK_UP -> state.stickY(player, GamepadStick.LEFT);
      case LEFT_STICK_DOWN -> -state.stickY(player, GamepadStick.LEFT);
      case LEFT_STICK_LEFT -> -state.stickX(player, GamepadStick.LEFT);
      case LEFT_STICK_RIGHT -> state.stickX(player, GamepadStick.LEFT);
      case RIGHT_STICK_UP -> state.stickY(player, GamepadStick.RIGHT);
      case RIGHT_STICK_DOWN -> -state.stickY(player, GamepadStick.RIGHT);
      case RIGHT_STICK_LEFT -> -state.stickX(player, GamepadStick.RIGHT);
      case RIGHT_STICK_RIGHT -> state.stickX(player, GamepadStick.RIGHT);
      case LEFT_TRIGGER -> state.trigger(player, GamepadTrigger.LEFT);
      case RIGHT_TRIGGER -> state.trigger(player, GamepadTrigger.RIGHT);
    });
  }
}
