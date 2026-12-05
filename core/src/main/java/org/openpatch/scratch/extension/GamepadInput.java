package org.openpatch.scratch.extension;

import java.util.function.Consumer;
import org.openpatch.scratch.internal.platform.Platform;

/**
 * One connected controller in the standard browser gamepad layout. Button bits follow that
 * layout's indices. Stick axes run from -1 to 1 (down is positive), and triggers from 0 to 1.
 *
 * @ignore-in-docs
 */
public record GamepadInput(int player, int buttons, double leftX, double leftY, double rightX,
    double rightY, double leftTrigger, double rightTrigger) {

  /**
   * Polls mapped controllers on the window thread, in device order, with player numbers
   * starting at one. Use from an {@link ExtensionContext#onInputPoll} hook.
   */
  public static void poll(int maxPlayers, Consumer<GamepadInput> read) {
    if (maxPlayers > 0) {
      Platform.get().display().pollGamepads(maxPlayers, read);
    }
  }
}
