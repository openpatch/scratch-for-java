package org.openpatch.scratch.actions;

import java.util.EnumSet;
import java.util.Set;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.extension.Extension;
import org.openpatch.scratch.extension.ExtensionContext;
import org.openpatch.scratch.gamepad.GamepadExtension;
import org.openpatch.scratch.gamepad.GamepadState;

/**
 * Registers the actions extension; found through ServiceLoader, learners never see it. Works out
 * every action once per tick, before {@code run()}, from the stage's keys, the mouse buttons and
 * its own poll of the controllers (not the gamepad extension's state, which may be a tick behind
 * depending on the order extensions run in), and tells {@link ActionListener}s what changed.
 *
 * @ignore-in-docs
 */
public final class ActionsExtension implements Extension {

  private static final ExtensionContext.InputKey<GamepadState> PADS =
      ExtensionContext.InputKey.of("actions-gamepad", GamepadState::new, (from, into) -> into.copyFrom(from));

  private final Set<MouseCode> mouseDown = EnumSet.noneOf(MouseCode.class);
  /**
   * Keys and mouse buttons that went down since the last tick: a tap shorter than a tick (down
   * and up in the same batch) still presses its action for one tick.
   */
  private final Set<KeyCode> keysTapped = EnumSet.noneOf(KeyCode.class);
  private final Set<MouseCode> mouseTapped = EnumSet.noneOf(MouseCode.class);

  @Override
  public String id() {
    return "actions";
  }

  @Override
  public String name() {
    return "Actions";
  }

  @Override
  public String version() {
    return Extension.coreVersion();
  }

  /** First-party extensions are released together with the core. */
  @Override
  public String requires() {
    return Extension.coreVersion();
  }

  @Override
  public void install(ExtensionContext ctx) {
    // window thread: the controllers, through the same source as the gamepad extension
    ctx.onInputPoll(input -> {
      GamepadState pads = input.get(PADS);
      pads.clear();
      GamepadExtension.getSource().read(pads);
    });

    // game thread: taps, and mouse buttons by event (the stage only knows "any button")
    ctx.onKey(event -> {
      if (event.pressed()) {
        this.keysTapped.add(event.key());
      }
    });
    ctx.onMouse(event -> {
      if (event.kind() == ExtensionContext.MouseEvent.Kind.PRESS && event.button() != null) {
        this.mouseDown.add(event.button());
        this.mouseTapped.add(event.button());
      } else if (event.kind() == ExtensionContext.MouseEvent.Kind.RELEASE && event.button() != null) {
        this.mouseDown.remove(event.button());
      }
    });

    ctx.beforeTick(stage -> {
      if (!stage.isMouseDown()) {
        this.mouseDown.clear(); // a release no extension saw (during a transition) frees them
      }
      var changes = ActionState.get().update(
          key -> stage.isKeyPressed(key) || this.keysTapped.contains(key),
          button -> this.mouseDown.contains(button) || this.mouseTapped.contains(button), ctx.input(PADS));
      this.keysTapped.clear();
      this.mouseTapped.clear();
      for (ActionState.Change change : changes) {
        String action = change.action();
        if (change.pressed()) {
          ctx.dispatch(stage, ActionListener.class, l -> l.whenActionPressed(action));
        } else {
          ctx.dispatch(stage, ActionListener.class, l -> l.whenActionReleased(action));
        }
      }
    });
    ctx.onExit(() -> {
      this.mouseDown.clear();
      this.keysTapped.clear();
      this.mouseTapped.clear();
      ActionState.get().clearInput();
    });
  }
}
