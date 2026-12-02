package org.openpatch.scratch.actions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;
import org.openpatch.scratch.gamepad.GamepadState;

/**
 * Every action's bindings and state. {@link #update} runs once per tick on the game thread
 * (before {@code run()}); the rest may be called from any thread, so everything is synchronized.
 */
final class ActionState {

  /** An action starts at half-way (a stick pushed half-way) ... */
  static final double PRESS = 0.5;
  /** ... and ends below this, so a stick held near half-way does not flicker. */
  static final double RELEASE = 0.4;

  private static final KeyCode[] KEYS = KeyCode.values();
  private static final MouseCode[] MICE = MouseCode.values();
  private static final GamepadButton[] BUTTONS = GamepadButton.values();
  private static final GamepadAxis[] AXES = GamepadAxis.values();

  // after the arrays above: the constructor sizes its own by them
  private static final ActionState INSTANCE = new ActionState();

  /** An action going down or up, to tell the listeners about. */
  record Change(String action, boolean pressed) {}

  private final Map<String, Binding> fromCode = new LinkedHashMap<>();
  /** The player's own: rebound or loaded; also for actions not bound yet. */
  private final Map<String, Binding> chosen = new LinkedHashMap<>();
  private final Map<String, Double> values = new HashMap<>();
  private final Set<String> pressed = new HashSet<>();
  private final Set<String> warned = new HashSet<>();

  private final boolean[] keysBefore = new boolean[KEYS.length];
  private final boolean[] miceBefore = new boolean[MICE.length];
  private final boolean[] buttonsBefore = new boolean[BUTTONS.length];
  private final boolean[] axesBefore = new boolean[AXES.length];

  private boolean usingGamepad;
  private String rebinding; // the action waiting for its new input
  private boolean armed; // the tick after rebind(): the press that asked for it is not taken
  private Object waitForRelease; // the input just taken: no action sees it until it is let go

  private ActionState() {
    this.bindDefaults();
  }

  static ActionState get() {
    return INSTANCE;
  }

  // ---- bindings --------------------------------------------------------------------------

  synchronized void bindKeys(String action, List<KeyCode> keys) {
    this.fromCode.put(name(action), this.code(action).plusKeys(keys));
  }

  synchronized void bindMouse(String action, List<MouseCode> buttons) {
    this.fromCode.put(name(action), this.code(action).plusMouse(buttons));
  }

  synchronized void bindButtons(String action, List<GamepadButton> buttons) {
    this.fromCode.put(name(action), this.code(action).plusButtons(buttons));
  }

  synchronized void bindAxes(String action, List<GamepadAxis> axes) {
    this.fromCode.put(name(action), this.code(action).plusAxes(axes));
  }

  synchronized void unbind(String action) {
    this.fromCode.remove(action);
    this.chosen.remove(action);
    this.values.remove(action);
    this.pressed.remove(action);
  }

  /** What the action is bound to now: the player's choice, else the code's; null if unknown. */
  synchronized Binding binding(String action) {
    Binding own = this.chosen.get(action);
    return own != null && this.fromCode.containsKey(action) ? own : this.fromCode.get(action);
  }

  synchronized void resetBindings() {
    this.chosen.clear();
  }

  /** The player's choices as save lines, {@code action=K:SPACE,B:A}. */
  synchronized List<String> chosenLines() {
    List<String> lines = new ArrayList<>();
    this.chosen.forEach((action, binding) -> lines.add(action + "=" + binding.encode()));
    return lines;
  }

  /** Replaces the player's choices with saved lines; actions bound later pick theirs up then. */
  synchronized void useChosenLines(List<String> lines) {
    this.chosen.clear();
    for (String line : lines) {
      int eq = line.indexOf('=');
      if (eq > 0) {
        this.chosen.put(line.substring(0, eq), Binding.decode(line.substring(eq + 1)));
      }
    }
  }

  /** The menu actions every game has, so menus work before the game binds anything. */
  private void bindDefaults() {
    this.defaults("ui_up", List.of(KeyCode.UP, KeyCode.W), List.of(GamepadButton.DPAD_UP),
        List.of(GamepadAxis.LEFT_STICK_UP));
    this.defaults("ui_down", List.of(KeyCode.DOWN, KeyCode.S), List.of(GamepadButton.DPAD_DOWN),
        List.of(GamepadAxis.LEFT_STICK_DOWN));
    this.defaults("ui_left", List.of(KeyCode.LEFT, KeyCode.A), List.of(GamepadButton.DPAD_LEFT),
        List.of(GamepadAxis.LEFT_STICK_LEFT));
    this.defaults("ui_right", List.of(KeyCode.RIGHT, KeyCode.D), List.of(GamepadButton.DPAD_RIGHT),
        List.of(GamepadAxis.LEFT_STICK_RIGHT));
    this.defaults("ui_accept", List.of(KeyCode.ENTER, KeyCode.SPACE), List.of(GamepadButton.A), List.of());
    this.defaults("ui_back", List.of(KeyCode.ESCAPE, KeyCode.BACKSPACE), List.of(GamepadButton.B), List.of());
  }

  private void defaults(String action, List<KeyCode> keys, List<GamepadButton> buttons, List<GamepadAxis> axes) {
    this.fromCode.put(action, Binding.NONE.plusKeys(keys).plusButtons(buttons).plusAxes(axes));
  }

  private Binding code(String action) {
    return this.fromCode.getOrDefault(name(action), Binding.NONE);
  }

  private static String name(String action) {
    if (action == null || action.isBlank()) {
      throw new IllegalArgumentException("An action needs a name, e.g. \"jump\".");
    }
    return action;
  }

  // ---- state -----------------------------------------------------------------------------

  /** 0 to 1; 0 for an unknown action (said once). */
  synchronized double value(String action) {
    if (!this.knows(action)) {
      return 0;
    }
    return this.values.getOrDefault(action, 0.0);
  }

  synchronized boolean isPressed(String action) {
    return this.knows(action) && this.pressed.contains(action);
  }

  synchronized boolean isUsingGamepad() {
    return this.usingGamepad;
  }

  synchronized void rebind(String action) {
    if (!this.knows(action)) {
      return;
    }
    this.rebinding = action;
    this.armed = false;
  }

  synchronized boolean isRebinding() {
    return this.rebinding != null;
  }

  synchronized void cancelRebind() {
    this.rebinding = null;
  }

  private boolean knows(String action) {
    if (action != null && this.fromCode.containsKey(action)) {
      return true;
    }
    if (this.warned.add(String.valueOf(action))) {
      System.err.println("Scratch for Java: there is no action called \"" + action + "\". Bind it first, e.g. "
          + "Actions.bind(\"" + action + "\", KeyCode.SPACE). Actions: " + this.fromCode.keySet());
    }
    return false;
  }

  /**
   * One tick: reads the inputs, takes a rebinding's input, works out every action and returns
   * which started or ended.
   */
  synchronized List<Change> update(Predicate<KeyCode> keyDown, Predicate<MouseCode> mouseDown, GamepadState pads) {
    boolean[] keys = new boolean[KEYS.length];
    boolean[] mice = new boolean[MICE.length];
    boolean[] buttons = new boolean[BUTTONS.length];
    boolean[] axes = new boolean[AXES.length];
    double[] axisValues = new double[AXES.length];
    for (int i = 0; i < KEYS.length; i++) {
      keys[i] = keyDown.test(KEYS[i]);
    }
    for (int i = 0; i < MICE.length; i++) {
      mice[i] = mouseDown.test(MICE[i]);
    }
    for (int player = 1; player <= GamepadState.PLAYERS; player++) {
      if (!pads.connected(player)) {
        continue;
      }
      for (int i = 0; i < BUTTONS.length; i++) {
        buttons[i] |= pads.pressed(player, BUTTONS[i]);
      }
      for (int i = 0; i < AXES.length; i++) {
        axisValues[i] = Math.max(axisValues[i], AXES[i].value(pads, player));
      }
    }
    for (int i = 0; i < AXES.length; i++) {
      axes[i] = axisValues[i] >= PRESS;
    }

    // the first input that went down this tick, and which side it is on
    Object fresh = null;
    for (int i = 0; i < KEYS.length && fresh == null; i++) {
      fresh = keys[i] && !this.keysBefore[i] ? KEYS[i] : null;
    }
    for (int i = 0; i < MICE.length && fresh == null; i++) {
      fresh = mice[i] && !this.miceBefore[i] ? MICE[i] : null;
    }
    for (int i = 0; i < BUTTONS.length && fresh == null; i++) {
      fresh = buttons[i] && !this.buttonsBefore[i] ? BUTTONS[i] : null;
    }
    for (int i = 0; i < AXES.length && fresh == null; i++) {
      fresh = axes[i] && !this.axesBefore[i] ? AXES[i] : null;
    }
    if (fresh != null) {
      this.usingGamepad = fresh instanceof GamepadButton || fresh instanceof GamepadAxis;
    }
    System.arraycopy(keys, 0, this.keysBefore, 0, keys.length);
    System.arraycopy(mice, 0, this.miceBefore, 0, mice.length);
    System.arraycopy(buttons, 0, this.buttonsBefore, 0, buttons.length);
    System.arraycopy(axes, 0, this.axesBefore, 0, axes.length);

    if (this.rebinding != null) {
      if (!this.armed) {
        this.armed = true; // the press that asked for the rebinding is not the new input
      } else if (fresh != null) {
        this.take(this.rebinding, fresh);
        this.rebinding = null;
        this.waitForRelease = fresh;
      }
    }
    if (this.waitForRelease != null && !this.isDown(this.waitForRelease, keys, mice, buttons, axes)) {
      this.waitForRelease = null;
    }
    boolean quiet = this.rebinding != null || this.waitForRelease != null;

    List<Change> changes = new ArrayList<>();
    for (Map.Entry<String, Binding> entry : this.fromCode.entrySet()) {
      String action = entry.getKey();
      Binding binding = this.chosen.getOrDefault(action, entry.getValue());
      double value = quiet ? 0 : value(binding, keys, mice, buttons, axisValues);
      this.values.put(action, value);
      boolean was = this.pressed.contains(action);
      boolean is = was ? value >= RELEASE : value >= PRESS;
      if (is != was) {
        if (is) {
          this.pressed.add(action);
        } else {
          this.pressed.remove(action);
        }
        changes.add(new Change(action, is));
      }
    }
    return changes;
  }

  /** Lets go of everything (the program ends); bindings stay. */
  synchronized void clearInput() {
    this.values.clear();
    this.pressed.clear();
    java.util.Arrays.fill(this.keysBefore, false);
    java.util.Arrays.fill(this.miceBefore, false);
    java.util.Arrays.fill(this.buttonsBefore, false);
    java.util.Arrays.fill(this.axesBefore, false);
    this.rebinding = null;
    this.waitForRelease = null;
    this.usingGamepad = false;
  }

  /** Back to a fresh program: the menu actions only, nothing chosen. For tests. */
  synchronized void reset() {
    this.fromCode.clear();
    this.chosen.clear();
    this.warned.clear();
    this.clearInput();
    this.bindDefaults();
  }

  /** The new input replaces its side of the action's binding; Escape cancels. */
  private void take(String action, Object input) {
    if (input == KeyCode.ESCAPE) {
      return;
    }
    Binding now = this.chosen.getOrDefault(action, this.fromCode.getOrDefault(action, Binding.NONE));
    Binding changed;
    if (input instanceof KeyCode key) {
      changed = now.withKeyboard(key, null);
    } else if (input instanceof MouseCode button) {
      changed = now.withKeyboard(null, button);
    } else if (input instanceof GamepadButton button) {
      changed = now.withGamepad(button, null);
    } else {
      changed = now.withGamepad(null, (GamepadAxis) input);
    }
    this.chosen.put(action, changed);
  }

  private boolean isDown(Object input, boolean[] keys, boolean[] mice, boolean[] buttons, boolean[] axes) {
    if (input instanceof KeyCode key) {
      return keys[key.ordinal()];
    } else if (input instanceof MouseCode button) {
      return mice[button.ordinal()];
    } else if (input instanceof GamepadButton button) {
      return buttons[button.ordinal()];
    }
    return axes[((GamepadAxis) input).ordinal()];
  }

  private static double value(Binding binding, boolean[] keys, boolean[] mice, boolean[] buttons, double[] axes) {
    for (KeyCode key : binding.keys()) {
      if (keys[key.ordinal()]) {
        return 1;
      }
    }
    for (MouseCode button : binding.mouse()) {
      if (mice[button.ordinal()]) {
        return 1;
      }
    }
    for (GamepadButton button : binding.buttons()) {
      if (buttons[button.ordinal()]) {
        return 1;
      }
    }
    double value = 0;
    for (GamepadAxis axis : binding.axes()) {
      value = Math.max(value, axes[axis.ordinal()]);
    }
    return value;
  }
}
