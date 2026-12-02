package org.openpatch.scratch.actions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;

/**
 * What one action is bound to: keys and mouse buttons (the keyboard side) and controller buttons
 * and axes (the controller side). Immutable; the {@code with…} methods make a changed copy.
 */
record Binding(Set<KeyCode> keys, Set<MouseCode> mouse, Set<GamepadButton> buttons, Set<GamepadAxis> axes) {

  static final Binding NONE = new Binding(Set.of(), Set.of(), Set.of(), Set.of());

  Binding {
    // in the order bound: the first is the one menus show
    keys = Collections.unmodifiableSet(new LinkedHashSet<>(keys));
    mouse = Collections.unmodifiableSet(new LinkedHashSet<>(mouse));
    buttons = Collections.unmodifiableSet(new LinkedHashSet<>(buttons));
    axes = Collections.unmodifiableSet(new LinkedHashSet<>(axes));
  }

  Binding plusKeys(List<KeyCode> more) {
    return new Binding(union(this.keys, more), this.mouse, this.buttons, this.axes);
  }

  Binding plusMouse(List<MouseCode> more) {
    return new Binding(this.keys, union(this.mouse, more), this.buttons, this.axes);
  }

  Binding plusButtons(List<GamepadButton> more) {
    return new Binding(this.keys, this.mouse, union(this.buttons, more), this.axes);
  }

  Binding plusAxes(List<GamepadAxis> more) {
    return new Binding(this.keys, this.mouse, this.buttons, union(this.axes, more));
  }

  /** The keyboard side replaced by one input (a key or a mouse button). */
  Binding withKeyboard(KeyCode key, MouseCode button) {
    return new Binding(key == null ? Set.of() : Set.of(key), button == null ? Set.of() : Set.of(button),
        this.buttons, this.axes);
  }

  /** The controller side replaced by one input (a button or an axis). */
  Binding withGamepad(GamepadButton button, GamepadAxis axis) {
    return new Binding(this.keys, this.mouse, button == null ? Set.of() : Set.of(button),
        axis == null ? Set.of() : Set.of(axis));
  }

  /** A line of the save format: {@code K:SPACE,M:LEFT,B:A,A:LEFT_STICK_LEFT}. */
  String encode() {
    List<String> parts = new ArrayList<>();
    this.keys.forEach(k -> parts.add("K:" + k.name()));
    this.mouse.forEach(m -> parts.add("M:" + m.name()));
    this.buttons.forEach(b -> parts.add("B:" + b.name()));
    this.axes.forEach(a -> parts.add("A:" + a.name()));
    return String.join(",", parts);
  }

  /** Reads {@link #encode()}'s format; parts it does not know (renamed keys) are left out. */
  static Binding decode(String line) {
    List<KeyCode> keys = new ArrayList<>();
    List<MouseCode> mouse = new ArrayList<>();
    List<GamepadButton> buttons = new ArrayList<>();
    List<GamepadAxis> axes = new ArrayList<>();
    for (String part : line.split(",")) {
      int colon = part.indexOf(':');
      if (colon < 0) {
        continue;
      }
      String name = part.substring(colon + 1).trim();
      try {
        switch (part.substring(0, colon).trim()) {
          case "K" -> keys.add(KeyCode.valueOf(name));
          case "M" -> mouse.add(MouseCode.valueOf(name));
          case "B" -> buttons.add(GamepadButton.valueOf(name));
          case "A" -> axes.add(GamepadAxis.valueOf(name));
          default -> { }
        }
      } catch (IllegalArgumentException unknown) {
        // a key this version does not have: drop it, keep the rest
      }
    }
    return NONE.plusKeys(keys).plusMouse(mouse).plusButtons(buttons).plusAxes(axes);
  }

  private static <T> Set<T> union(Set<T> a, List<T> b) {
    Set<T> all = new LinkedHashSet<>(a);
    all.addAll(b);
    return all;
  }
}
