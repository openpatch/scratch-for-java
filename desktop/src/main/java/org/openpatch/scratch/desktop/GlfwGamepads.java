package org.openpatch.scratch.desktop;

import java.nio.FloatBuffer;
import java.util.function.Consumer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;
import org.openpatch.scratch.extension.GamepadInput;

/**
 * Reads the controllers through GLFW's gamepad API: polling only, never a callback. Controllers
 * without a known layout (no GLFW gamepad mapping) are skipped, and connect and disconnect are
 * detected by the extension by diffing against the previous tick.
 */
final class GlfwGamepads {

  /** Standard browser indices in GLFW's button order. */
  private static final int[] STANDARD_BUTTONS = {0, 1, 2, 3, 4, 5, 8, 9, 16, 10, 11, 12, 15, 13, 14};

  private final GLFWGamepadState raw = GLFWGamepadState.create();

  /** Fills every player slot that has a controller with a known layout, in joystick-slot order. */
  void poll(int maxPlayers, Consumer<GamepadInput> read) {
    int player = 1;
    for (int jid = GLFW.GLFW_JOYSTICK_1;
        jid <= GLFW.GLFW_JOYSTICK_LAST && player <= maxPlayers; jid++) {
      if (!GLFW.glfwJoystickIsGamepad(jid) || !GLFW.glfwGetGamepadState(jid, this.raw)) {
        continue;
      }
      read.accept(convert(this.raw, player));
      player++;
    }
  }

  static GamepadInput convert(GLFWGamepadState raw, int player) {
    int buttons = 0;
    for (int glfw = 0; glfw < STANDARD_BUTTONS.length; glfw++) {
      if (raw.buttons(glfw) != 0) {
        buttons |= 1 << STANDARD_BUTTONS[glfw];
      }
    }
    FloatBuffer axes = raw.axes();
    // GLFW's triggers go from −1 (rest) to 1 (fully down)
    return new GamepadInput(player, buttons,
        axes.get(GLFW.GLFW_GAMEPAD_AXIS_LEFT_X), axes.get(GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y),
        axes.get(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X), axes.get(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y),
        (axes.get(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER) + 1) / 2,
        (axes.get(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER) + 1) / 2);
  }
}
