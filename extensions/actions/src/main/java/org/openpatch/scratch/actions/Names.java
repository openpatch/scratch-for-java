package org.openpatch.scratch.actions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;

/** What keys and buttons are called on screen: "Space", "Up arrow", "LB", "Left stick left". */
final class Names {

  private Names() {}

  static List<String> keyboard(Binding binding) {
    List<String> names = new ArrayList<>();
    binding.keys().forEach(k -> names.add(key(k)));
    binding.mouse().forEach(m -> names.add(words(m.name()) + " mouse button"));
    return names;
  }

  static List<String> gamepad(Binding binding) {
    List<String> names = new ArrayList<>();
    binding.buttons().forEach(b -> names.add(button(b)));
    binding.axes().forEach(a -> names.add(axis(a)));
    return names;
  }

  static String key(KeyCode key) {
    String name = key.name();
    if (name.startsWith("DIGIT_")) {
      return name.substring("DIGIT_".length());
    }
    if (name.length() == 1) {
      return name;
    }
    return switch (key) {
      case UP, DOWN, LEFT, RIGHT -> words(name) + " arrow";
      default -> words(name);
    };
  }

  static String button(GamepadButton button) {
    return switch (button) {
      case LEFT_BUMPER -> "LB";
      case RIGHT_BUMPER -> "RB";
      case LEFT_STICK -> "Left stick press";
      case RIGHT_STICK -> "Right stick press";
      case DPAD_UP -> "D-pad up";
      case DPAD_DOWN -> "D-pad down";
      case DPAD_LEFT -> "D-pad left";
      case DPAD_RIGHT -> "D-pad right";
      default -> button.name().length() == 1 ? button.name() : words(button.name());
    };
  }

  static String axis(GamepadAxis axis) {
    return switch (axis) {
      case LEFT_TRIGGER -> "LT";
      case RIGHT_TRIGGER -> "RT";
      default -> words(axis.name());
    };
  }

  /** {@code LEFT_STICK_LEFT} as "Left stick left". */
  private static String words(String constant) {
    String lower = constant.toLowerCase(Locale.ROOT).replace('_', ' ');
    return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
  }

  static String mouse(MouseCode button) {
    return words(button.name()) + " mouse button";
  }
}
