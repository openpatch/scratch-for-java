package org.openpatch.scratch.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;
import org.openpatch.scratch.extension.GamepadInput;

class GlfwGamepadsTest {

  @Test
  void mapsGlfwButtonsAndTriggersToTheStandardLayout() {
    try (GLFWGamepadState raw = GLFWGamepadState.calloc()) {
      raw.buttons().put(GLFW.GLFW_GAMEPAD_BUTTON_START, (byte) 1);
      raw.buttons().put(GLFW.GLFW_GAMEPAD_BUTTON_DPAD_RIGHT, (byte) 1);
      raw.axes().put(GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y, -0.75f);
      raw.axes().put(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER, -1.0f);
      raw.axes().put(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER, 1.0f);

      GamepadInput input = GlfwGamepads.convert(raw, 2);

      assertEquals(new GamepadInput(2, (1 << 9) | (1 << 15), 0, -0.75, 0, 0, 0, 1), input);
    }
  }
}
